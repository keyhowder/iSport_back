package com.isport.service;

import com.isport.model.CourtReservationStatus;
import com.isport.model.Reservation;
import com.isport.model.ReservationRequest;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationService {
    List<CourtReservationStatus> getReservationList(String userId);
    Reservation createReservation(ReservationRequest request);
    boolean cancelReservation(Integer reservationId, String userId);
}
