package com.isport.service.impl;

import com.isport.common.RequestContext;
import com.isport.mapper.CourtMapper;
import com.isport.mapper.ReservationMapper;
import com.isport.mapper.UserMapper;
import com.isport.model.entity.Court;
import com.isport.model.entity.Reservation;
import com.isport.model.entity.User;
import com.isport.model.request.ReservationRequest;
import com.isport.model.response.PageResponse;
import com.isport.model.response.ReservationListResponse;
import com.isport.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class ReservationServiceImpl implements ReservationService {

    private static final Logger logger = LoggerFactory.getLogger(ReservationServiceImpl.class);

    @Autowired
    private CourtMapper courtMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private UserMapper userMapper;

    // 使用ConcurrentHashMap存储锁对象，实现场地级别的并发控制
    private final ConcurrentHashMap<String, ReentrantLock> courtLocks = new ConcurrentHashMap<>();

    @Override
    public List<ReservationListResponse> getReservationList(String userId, String shopId, String bizDate) {
        // 检查shopId是否必传
        if (shopId == null || shopId.isEmpty()) {
            throw new IllegalArgumentException("门店ID不能为空");
        }

        // 解析bizDate参数，如果没传则使用今天的日期
        String targetBizDate;
        if (bizDate == null || bizDate.isEmpty()) {
            targetBizDate = LocalDate.now().toString();
        } else {
            // 校验bizDate不能早于今日
            LocalDate targetDate = LocalDate.parse(bizDate);
            LocalDate today = LocalDate.now();
            if (targetDate.isBefore(today)) {
                throw new IllegalArgumentException("预约日期不能早于今天");
            }
            targetBizDate = bizDate;
        }

        // 获取目标日期的预约，根据shopId和bizDate进行过滤
        List<Reservation> reservations = reservationMapper.selectByShopIdAndBizDate(shopId, targetBizDate);

        // 转换为响应对象列表
        List<ReservationListResponse> result = new ArrayList<>();
        for (Reservation reservation : reservations) {
            ReservationListResponse response = new ReservationListResponse();
            response.setShopId(reservation.getShopId());
            response.setCourtId(reservation.getCourtId());
            response.setBizDate(reservation.getBizDate());
            response.setBizHour(reservation.getBizHour());
            response.setMine(reservation.getUserId().equals(userId));
            response.setUserAvatar(reservation.getUserAvatar());
            result.add(response);
        }

        return result;
    }

    @Override
    @Transactional
    public List<Reservation> createReservation(ReservationRequest request) {
        String shopId = request.getShopId();
        List<ReservationRequest.ReservationItem> reservationItems = request.getReservationItems();

        // 检查参数是否为空
        if (shopId == null) {
            throw new IllegalArgumentException("门店ID不能为空");
        }
        if (reservationItems == null || reservationItems.isEmpty()) {
            throw new IllegalArgumentException("预约项不能为空");
        }

        // 从请求上下文获取当前登录用户
        User user = RequestContext.getCurrentUser();
        if (user == null) {
            throw new IllegalArgumentException("用户未登录");
        }

        List<Reservation> createdReservations = new ArrayList<>();
        
        // 遍历每个预约项
        for (ReservationRequest.ReservationItem item : reservationItems) {
            String courtId = item.getCourtId();
            String bizDate = item.getBizDate();
            String bizHourStr = item.getBizHour();

            // 检查预约项参数
            if (courtId == null) {
                throw new IllegalArgumentException("场地ID不能为空");
            }
            if (bizDate == null) {
                throw new IllegalArgumentException("业务日期不能为空");
            }
            if (bizHourStr == null || bizHourStr.isEmpty()) {
                throw new IllegalArgumentException("预约时段不能为空");
            }
            
            // 解析bizHour为整数
            Integer bizHour;
            try {
                bizHour = Integer.parseInt(bizHourStr);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("预约时段格式不正确，应为0~23的数字: " + bizHourStr);
            }
            
            // 验证bizHour范围
            if (bizHour < 0 || bizHour > 23) {
                throw new IllegalArgumentException("预约时段小时数无效，应为0~23: " + bizHour);
            }

            // 获取场地锁，实现防并发
            ReentrantLock lock = courtLocks.computeIfAbsent(courtId, k -> new ReentrantLock());
            lock.lock();
            try {
                // 检查场地是否存在且属于指定门店
                Court court = courtMapper.selectByShopIdAndCourtId(shopId, courtId);
                if (court == null) {
                    throw new IllegalArgumentException("场地不存在或不属于指定门店: " + courtId);
                }

                // 检查场地是否可用
                if (!"AVAILABLE".equals(court.getStatus())) {
                    throw new IllegalArgumentException("场地不可用: " + courtId);
                }

                // 解析业务日期
                LocalDate targetDate = LocalDate.parse(bizDate);
                
                // 校验bizDate不能早于今日
                LocalDate today = LocalDate.now();
                if (targetDate.isBefore(today)) {
                    throw new IllegalArgumentException("预约日期不能早于今天: " + bizDate);
                }

                // 检查时间是否冲突
                List<Reservation> conflictingReservations = reservationMapper.selectByShopCourtDateHour(
                        shopId, courtId, bizDate, bizHour);
                if (!conflictingReservations.isEmpty()) {
                    throw new IllegalArgumentException("预约时间冲突: " + bizDate + " " + bizHour + " 场地: " + courtId);
                }

                // 创建预约
                Reservation reservation = new Reservation();
                reservation.setShopId(court.getShopId());
                reservation.setCourtId(courtId);
                reservation.setUserId(user.getOpenid());
                reservation.setUserName(user.getNickname());
                reservation.setUserAvatar(user.getAvatarUrl());
                reservation.setStatus("RESERVED");
                reservation.setBizDate(bizDate);
                reservation.setBizHour(bizHour);
                // 生成bizTime字段，格式：2025-01-01-00
                String bizTime = String.format("%s-%02d", bizDate, bizHour);
                reservation.setBizTime(bizTime);

                // 保存预约
                reservationMapper.insert(reservation);
                logger.info("用户 {} 成功预约场地 {}，时间: {} {}",
                        user.getNickname(), court.getCourtName(), bizDate, bizHour);

                createdReservations.add(reservation);
            } finally {
                lock.unlock();
            }
        }

        return createdReservations;
    }

    @Override
    @Transactional
    public boolean cancelReservation(Integer reservationId, String userId) {
        // 获取预约信息（包括已删除的）
        Reservation reservation = reservationMapper.selectByIdWithDeleted(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("预约不存在");
        }

        // 检查是否是本人预约
        if (!reservation.getUserId().equals(userId)) {
            throw new IllegalArgumentException("只能取消自己的预约");
        }

        // 检查预约状态
        if (!"RESERVED".equals(reservation.getStatus())) {
            throw new IllegalArgumentException("预约已经取消或结束");
        }

        // 计算预约开始时间（基于bizDate和bizHour）
        LocalDate bizDate = LocalDate.parse(reservation.getBizDate());
        Integer bizHour = reservation.getBizHour();
        if (bizHour == null) {
            throw new IllegalArgumentException("预约时段不能为空");
        }
        LocalDateTime startTime = bizDate.atTime(bizHour, 0, 0);
        
        // 检查是否可以取消（必须在开始时间4小时以上才可取消）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cancelDeadline = startTime.minusHours(4);
        if (now.isAfter(cancelDeadline)) {
            throw new IllegalArgumentException("必须在开始时间4小时之前才可取消预约");
        }

        // 检查是否已经被删除（软删除）
        if (reservation.getDeletedAt() != null) {
            throw new IllegalArgumentException("预约已经取消");
        }

        // 软删除预约
        int result = reservationMapper.softDelete(reservationId);
        logger.info("用户 {} 成功取消预约 {}，时间: {} {}",
                userId, reservationId, reservation.getBizDate(), reservation.getBizHour());

        return result > 0;
    }

    @Override
    public PageResponse<Reservation> getMyReservations(String userId, String shopId, String reservationType, int pageNum, int pageSize) {

        // 生成当前时间的bizTime格式，格式：2025-01-01-00
        LocalDate today = LocalDate.now();
        String bizTime = String.format("%s-00", today.toString());

        // 计算分页参数
        int offset = (pageNum - 1) * pageSize;

        // 根据预约类型查询不同时间范围的记录
        long total;
        List<Reservation> reservations;
        
        if ("RESERVED".equals(reservationType)) {
            // 已预约：从今天开始往未来的预约记录，按照biz_date正序
            total = reservationMapper.countByUserIdAndShopIdAndBizDateAfter(userId, shopId, bizTime);
            reservations = reservationMapper.selectByUserIdAndShopIdAndBizDateAfter(userId, shopId, bizTime, offset, pageSize);
        } else {
            // 已完成：从今天往回推的预约记录，按照biz_date倒序
            total = reservationMapper.countByUserIdAndShopIdAndBizDateBefore(userId, shopId, bizTime);
            reservations = reservationMapper.selectByUserIdAndShopIdAndBizDateBefore(userId, shopId, bizTime, offset, pageSize);
        }

        // 构建分页响应
        return new PageResponse<>(reservations, total, pageNum, pageSize);
    }


}
