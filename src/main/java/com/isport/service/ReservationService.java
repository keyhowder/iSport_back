package com.isport.service;

import com.isport.model.entity.CourtReservationStatus;
import com.isport.model.entity.Reservation;
import com.isport.model.request.ReservationRequest;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {
    List<CourtReservationStatus> getReservationList(String userId);
    Reservation createReservation(ReservationRequest request);
    boolean cancelReservation(Integer reservationId, String userId);
}
