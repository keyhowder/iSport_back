package com.isport.controller;

import com.isport.common.RequestContext;
import com.isport.common.Response;
import com.isport.model.entity.Reservation;
import com.isport.model.request.ReservationRequest;
import com.isport.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Validated
public class ReservationController {

    private static final Logger logger = LoggerFactory.getLogger(ReservationController.class);

    @Autowired
    private ReservationService reservationService;

    /**
     * 获取预约列表
     * 展示从当前时段到当天24点的所有状态，包含可预约和已预约
     * 如果已经被预约返回预约人的头像
     * 如果是本人预约，打上本人标，用于前端高亮展示
     */
    @GetMapping("/list")
    public Response<?> getReservationList() {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            logger.info("获取预约列表，用户openid: {}", openid);
            var result = reservationService.getReservationList(openid);
            return Response.success(result);
        } catch (Exception e) {
            logger.error("获取预约列表失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取预约列表失败: " + e.getMessage());
        }
    }

    /**
     * 创建预约
     * 每次预约可以预约1小时及以上，但必须连续
     */
    @PostMapping("/create")
    public Response<?> createReservation(@Valid @RequestBody ReservationRequest request) {
        try {
            logger.info("创建预约，用户: {}, 场地: {}, 时间: {} 到 {}",
                    request.getUserName(), request.getCourtId(), request.getStartTime(), request.getEndTime());
            Reservation reservation = reservationService.createReservation(request);
            return Response.success(reservation);
        } catch (IllegalArgumentException e) {
            logger.error("创建预约失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("创建预约失败: {}", e.getMessage(), e);
            return Response.fail(500, "创建预约失败: " + e.getMessage());
        }
    }

    /**
     * 取消预约
     */
    @PostMapping("/cancel/{id}")
    public Response<?> cancelReservation(@PathVariable @NotNull(message = "预约ID不能为空") Integer id) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = com.isport.common.RequestContext.getOpenid();
            logger.info("取消预约，预约ID: {}, 用户openid: {}", id, openid);
            boolean result = reservationService.cancelReservation(id, openid);
            if (result) {
                return Response.success("取消预约成功");
            } else {
                return Response.fail(400, "取消预约失败");
            }
        } catch (IllegalArgumentException e) {
            logger.error("取消预约失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("取消预约失败: {}", e.getMessage(), e);
            return Response.fail(500, "取消预约失败: " + e.getMessage());
        }
    }
}
