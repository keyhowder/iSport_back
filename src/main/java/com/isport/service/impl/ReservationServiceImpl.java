package com.isport.service.impl;

import com.isport.mapper.CourtMapper;
import com.isport.mapper.ReservationMapper;
import com.isport.model.entity.Court;
import com.isport.model.entity.CourtReservationStatus;
import com.isport.model.entity.Reservation;
import com.isport.model.request.ReservationRequest;
import com.isport.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    // 使用ConcurrentHashMap存储锁对象，实现场地级别的并发控制
    private final ConcurrentHashMap<String, ReentrantLock> courtLocks = new ConcurrentHashMap<>();

    @Override
    public List<CourtReservationStatus> getReservationList(String userId) {
        List<CourtReservationStatus> result = new ArrayList<>();

        // 获取所有场地
        List<Court> courts = courtMapper.selectAll();

        // 获取当前时间和当天24点
        LocalDateTime now = LocalDateTime.now();
        // 调整到当前小时的开始
        now = now.withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = now.withHour(23).withMinute(59).withSecond(59).withNano(999999999);

        // 获取从当前时间到当天24点的所有预约
        List<Reservation> reservations = reservationMapper.selectByTimeRange(now, endOfDay);

        // 为每个场地生成小时级别的预约状态
        for (Court court : courts) {
            LocalDateTime currentTime = now;
            while (currentTime.isBefore(endOfDay)) {
                LocalDateTime nextHour = currentTime.plusHours(1);
                CourtReservationStatus status = new CourtReservationStatus();
                status.setCourtId(court.getCourtId());
                status.setCourtName(court.getCourtName());
                status.setStartTime(currentTime);
                status.setEndTime(nextHour);
                status.setAvailable(true);
                status.setMine(true);

                // 检查是否有预约
                for (Reservation reservation : reservations) {
                    if (reservation.getCourtId().equals(court.getId()) &&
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
        String courtId = request.getCourtId();
        LocalDateTime startTime = request.getStartTime();
        LocalDateTime endTime = request.getEndTime();

        // 验证预约时间
        validateReservationTime(startTime, endTime);

        // 获取场地锁，实现防并发
        ReentrantLock lock = courtLocks.computeIfAbsent(courtId, k -> new ReentrantLock());
        lock.lock();
        try {
            // 检查场地是否存在
            Court court = courtMapper.selectById(courtId);
            if (court == null) {
                throw new IllegalArgumentException("场地不存在");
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
            reservation.setCourtId(courtId);
            reservation.setUserId(request.getUserId());
            reservation.setUserName(request.getUserName());
            reservation.setUserAvatar(request.getUserAvatar());
            reservation.setStartTime(startTime);
            reservation.setEndTime(endTime);
            reservation.setStatus("RESERVED");

            // 保存预约
            reservationMapper.insert(reservation);
            logger.info("用户 {} 成功预约场地 {}，时间: {} 到 {}",
                    request.getUserName(), court.getCourtName(), startTime, endTime);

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

        // 检查是否可以取消（预约开始前才能取消）
        if (reservation.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("预约已经开始，无法取消");
        }

        // 取消预约
        int result = reservationMapper.updateStatus(reservationId, "CANCELLED");
        logger.info("用户 {} 成功取消预约 {}，时间: {} 到 {}",
                userId, reservationId, reservation.getStartTime(), reservation.getEndTime());

        return result > 0;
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
