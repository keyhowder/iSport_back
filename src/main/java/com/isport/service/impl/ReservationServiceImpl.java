package com.isport.service.impl;

import com.isport.common.RequestContext;
import com.isport.mapper.CourtMapper;
import com.isport.mapper.ReservationMapper;
import com.isport.mapper.UserMapper;
import com.isport.model.entity.Court;
import com.isport.model.entity.CourtReservationStatus;
import com.isport.model.entity.Reservation;
import com.isport.model.entity.User;
import com.isport.model.request.ReservationRequest;
import com.isport.model.response.PageResponse;
import com.isport.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
    public List<CourtReservationStatus> getReservationList(String userId, String shopId, String bizDate) {
        List<CourtReservationStatus> result = new ArrayList<>();

        // 检查shopId是否必传
        if (shopId == null || shopId.isEmpty()) {
            throw new IllegalArgumentException("门店ID不能为空");
        }

        // 获取场地，根据shopId进行数据库层面过滤
        List<Court> courts = courtMapper.selectByShopId(shopId);

        // 解析bizDate参数，如果没传则使用今天的日期
        LocalDate targetDate;
        if (bizDate == null || bizDate.isEmpty()) {
            targetDate = LocalDate.now();
        } else {
            targetDate = LocalDate.parse(bizDate);
            // 校验bizDate不能早于今日
            LocalDate today = LocalDate.now();
            if (targetDate.isBefore(today)) {
                throw new IllegalArgumentException("预约日期不能早于今天");
            }
        }

        // 计算目标日期的开始和结束时间
        LocalDateTime startOfDay = targetDate.atStartOfDay();
        LocalDateTime endOfDay = targetDate.atTime(LocalTime.MAX);

        // 获取目标日期的预约，根据shopId进行过滤
        List<Reservation> reservations = reservationMapper.selectByShopIdAndTimeRange(shopId, startOfDay, endOfDay);

        // 为每个场地生成小时级别的预约状态
        for (Court court : courts) {
            LocalDateTime currentTime = startOfDay;
            while (currentTime.isBefore(endOfDay)) {
                LocalDateTime nextHour = currentTime.plusHours(1);
                CourtReservationStatus status = new CourtReservationStatus();
                status.setShopId(court.getShopId());
                status.setShopName(court.getShopName());
                status.setCourtId(court.getCourtId());
                status.setCourtName(court.getCourtName());
                status.setStartTime(currentTime);
                status.setEndTime(nextHour);
                status.setAvailable(true);
                status.setMine(true);

                // 检查是否有预约
                for (Reservation reservation : reservations) {
                    if (reservation.getCourtId().equals(court.getCourtId()) &&
                            !reservation.getStartTime().isAfter(nextHour) &&
                            !reservation.getEndTime().isBefore(currentTime)) {
                        status.setAvailable(false);
                        status.setReservedBy(reservation.getUserName());
                        status.setUserAvatar(reservation.getUserAvatar());
                        if (reservation.getUserId().equals(userId)) {
                            status.setMine(true);
                        }
                        break;
                    }
                }

                result.add(status);
                currentTime = nextHour;
            }
        }

        return result;
    }

    @Override
    @Transactional
    public Reservation createReservation(ReservationRequest request) {
        String shopId = request.getShopId();
        String courtId = request.getCourtId();
        LocalDateTime startTime = request.getStartTime();
        LocalDateTime endTime = request.getEndTime();

        // 检查参数是否为空
        if (shopId == null) {
            throw new IllegalArgumentException("门店ID不能为空");
        }
        if (courtId == null) {
            throw new IllegalArgumentException("场地ID不能为空");
        }
        if (startTime == null) {
            throw new IllegalArgumentException("开始时间不能为空");
        }
        if (endTime == null) {
            throw new IllegalArgumentException("结束时间不能为空");
        }

        // 验证预约时间
        validateReservationTime(startTime, endTime);

        // 从请求上下文获取当前登录用户
        User user = RequestContext.getCurrentUser();
        if (user == null) {
            throw new IllegalArgumentException("用户未登录");
        }

        // 获取场地锁，实现防并发
        ReentrantLock lock = courtLocks.computeIfAbsent(courtId, k -> new ReentrantLock());
        lock.lock();
        try {
            // 检查场地是否存在且属于指定门店
            Court court = courtMapper.selectByShopIdAndCourtId(shopId, courtId);
            if (court == null) {
                throw new IllegalArgumentException("场地不存在或不属于指定门店");
            }

            // 检查场地是否可用
            if (!"AVAILABLE".equals(court.getStatus())) {
                throw new IllegalArgumentException("场地不可用");
            }

            // 检查时间是否冲突
            List<Reservation> conflictingReservations = reservationMapper.selectByCourtAndTimeRange(
                    courtId, startTime, endTime);
            if (!conflictingReservations.isEmpty()) {
                throw new IllegalArgumentException("预约时间冲突");
            }

            // 创建预约
            Reservation reservation = new Reservation();
            reservation.setShopId(court.getShopId());
            reservation.setCourtId(courtId);
            reservation.setUserId(user.getOpenid());
            reservation.setUserName(user.getNickname());
            reservation.setUserAvatar(user.getAvatarUrl());
            reservation.setStartTime(startTime);
            reservation.setEndTime(endTime);
            reservation.setStatus("RESERVED");
            reservation.setBizDate(startTime.toLocalDate().toString());

            // 保存预约
            reservationMapper.insert(reservation);
            logger.info("用户 {} 成功预约场地 {}，时间: {} 到 {}",
                    user.getNickname(), court.getCourtName(), startTime, endTime);

            return reservation;
        } finally {
            lock.unlock();
        }
    }

    @Override
    @Transactional
    public boolean cancelReservation(Integer reservationId, String userId) {
        // 获取预约信息
        Reservation reservation = reservationMapper.selectById(reservationId);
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

        // 检查是否可以取消（必须在开始时间4小时以上才可取消）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cancelDeadline = reservation.getStartTime().minusHours(4);
        if (now.isAfter(cancelDeadline)) {
            throw new IllegalArgumentException("必须在开始时间4小时之前才可取消预约");
        }

        // 取消预约
        int result = reservationMapper.updateStatus(reservationId, "CANCELLED");
        logger.info("用户 {} 成功取消预约 {}，时间: {} 到 {}",
                userId, reservationId, reservation.getStartTime(), reservation.getEndTime());

        return result > 0;
    }

    @Override
    public PageResponse<Reservation> getMyReservations(String userId, String shopId, LocalDate startDate, LocalDate endDate, int pageNum, int pageSize) {
        // 处理日期范围默认值：如果没传，默认是当前日期3个月内
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(3);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        // 计算分页参数
        int offset = (pageNum - 1) * pageSize;

        // 查询预约记录总数
        long total = reservationMapper.countByUserIdAndShopIdAndDateRange(userId, shopId, startDate, endDate);

        // 查询预约记录列表
        List<Reservation> reservations = reservationMapper.selectByUserIdAndShopIdAndDateRange(userId, shopId, startDate, endDate, offset, pageSize);

        // 构建分页响应
        return new PageResponse<>(reservations, total, pageNum, pageSize);
    }

    private void validateReservationTime(LocalDateTime startTime, LocalDateTime endTime) {
        // 检查开始时间是否在当前时间之后
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("开始时间必须在当前时间之后");
        }

        // 检查结束时间是否在开始时间之后
        if (endTime.isBefore(startTime) || endTime.isEqual(startTime)) {
            throw new IllegalArgumentException("结束时间必须在开始时间之后");
        }

        // 检查开始时间是否是整点
        if (startTime.getMinute() != 0 || startTime.getSecond() != 0 || startTime.getNano() != 0) {
            throw new IllegalArgumentException("开始时间必须是整点");
        }

        // 检查结束时间是否是整点
        if (endTime.getMinute() != 0 || endTime.getSecond() != 0 || endTime.getNano() != 0) {
            throw new IllegalArgumentException("结束时间必须是整点");
        }

        // 检查预约时长是否至少1小时
        long hours = java.time.Duration.between(startTime, endTime).toHours();
        if (hours < 1) {
            throw new IllegalArgumentException("预约时长至少1小时");
        }

        // 检查是否在同一天内
        if (!startTime.toLocalDate().equals(endTime.toLocalDate())) {
            throw new IllegalArgumentException("预约必须在同一天内");
        }
    }
}
