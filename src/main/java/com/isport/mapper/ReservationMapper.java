package com.isport.mapper;

import com.isport.model.entity.Reservation;
import java.time.LocalDate;
import java.util.List;

public interface ReservationMapper {
    int insert(Reservation reservation);
    int softDelete(Integer id);
    List<Reservation> selectByShopCourtDateHour(String shopId, String courtId, String bizDate, Integer bizHour);
    List<Reservation> selectByShopIdAndBizDate(String shopId, String bizDate);
    Reservation selectById(Integer id);
    Reservation selectByIdWithDeleted(Integer id);
    long countByUserIdAndShopIdAndDateRange(String userId, String shopId, LocalDate startDate, LocalDate endDate);
    List<Reservation> selectByUserIdAndShopIdAndDateRange(String userId, String shopId, LocalDate startDate, LocalDate endDate, int offset, int limit);
    long countByUserIdAndShopIdAndBizDateAfter(String userId, String shopId, String bizTime);
    List<Reservation> selectByUserIdAndShopIdAndBizDateAfter(String userId, String shopId, String bizTime, int offset, int limit);
    long countByUserIdAndShopIdAndBizDateBefore(String userId, String shopId, String bizTime);
    List<Reservation> selectByUserIdAndShopIdAndBizDateBefore(String userId, String shopId, String bizTime, int offset, int limit);
}
