package com.isport.mapper;

import com.isport.model.entity.Reservation;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationMapper {
    int insert(Reservation reservation);
    int updateStatus(Integer id, String status);
    List<Reservation> selectByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    List<Reservation> selectByCourtAndTimeRange(String courtId, LocalDateTime startTime, LocalDateTime endTime);
    Reservation selectById(Integer id);
    List<Reservation> selectByUserId(String userId);
    List<Reservation> selectActiveReservations(String courtId, LocalDateTime startTime, LocalDateTime endTime);
}
