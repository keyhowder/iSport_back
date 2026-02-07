package com.isport.mapper;

import com.isport.model.entity.Reservation;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationMapper {
    int insert(Reservation reservation);
    int updateStatus(Integer id, String status);
    List<Reservation> selectByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    List<Reservation> selectByShopIdAndTimeRange(String shopId, LocalDateTime startTime, LocalDateTime endTime);
    List<Reservation> selectByCourtAndTimeRange(String courtId, LocalDateTime startTime, LocalDateTime endTime);
    Reservation selectById(Integer id);
    List<Reservation> selectByUserId(String userId);
    List<Reservation> selectActiveReservations(String courtId, LocalDateTime startTime, LocalDateTime endTime);
    long countByUserIdAndShopIdAndDateRange(String userId, String shopId, LocalDate startDate, LocalDate endDate);
    List<Reservation> selectByUserIdAndShopIdAndDateRange(String userId, String shopId, LocalDate startDate, LocalDate endDate, int offset, int limit);
}
