package com.isport.service;

import com.isport.model.entity.Reservation;
import com.isport.model.request.ReservationRequest;
import com.isport.model.response.PageResponse;
import com.isport.model.response.ReservationListResponse;
import java.time.LocalDate;
import java.util.List;

public interface ReservationService {
    List<ReservationListResponse> getReservationList(String userId, String shopId, String bizDate);
    List<Reservation> createReservation(ReservationRequest request);
    boolean cancelReservation(Integer reservationId, String userId);
    PageResponse<Reservation> getMyReservations(String userId, String shopId, String reservationType, String bizDate, int pageNum, int pageSize);
}
