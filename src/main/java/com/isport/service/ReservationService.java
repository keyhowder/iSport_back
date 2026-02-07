package com.isport.service;

import com.isport.model.entity.CourtReservationStatus;
import com.isport.model.entity.Reservation;
import com.isport.model.request.ReservationRequest;
import com.isport.model.response.PageResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {
    List<CourtReservationStatus> getReservationList(String userId, String shopId, String bizDate);
    Reservation createReservation(ReservationRequest request);
    boolean cancelReservation(Integer reservationId, String userId);
    PageResponse<Reservation> getMyReservations(String userId, String shopId, LocalDate startDate, LocalDate endDate, int pageNum, int pageSize);
}
