package com.isport.controller;

import com.isport.common.RequestContext;
import com.isport.common.Response;
import com.isport.model.entity.Reservation;
import com.isport.model.request.MyReservationsRequest;
import com.isport.model.request.ReservationRequest;
import com.isport.service.ReservationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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
    @PostMapping("/list")
    public Response<?> getReservationList(@RequestBody Map<String, Object> request) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            String shopId = (String) request.get("shopId");
            String bizDate = (String) request.get("bizDate");
            
            // 检查shopId是否必传
            if (shopId == null || shopId.isEmpty()) {
                logger.warn("获取预约列表失败: 门店ID不能为空");
                return Response.fail(400, "门店ID不能为空");
            }
            
            logger.info("获取预约列表，用户openid: {}, shopId: {}, bizDate: {}", openid, shopId, bizDate);
            var result = reservationService.getReservationList(openid, shopId, bizDate);
            return Response.success(result);
        } catch (IllegalArgumentException e) {
            logger.error("获取预约列表失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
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
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            logger.info("创建预约，用户openid: {}, 门店: {}, 场地: {}, 时间: {} 到 {}",
                    openid, request.getShopId(), request.getCourtId(), request.getStartTime(), request.getEndTime());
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
            String openid = RequestContext.getOpenid();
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

    /**
     * 获取我的预约记录
     * 查询起始日期内、特定门店下，当前用户的所有预约记录
     * 起始日期如果没传，默认是当前日期3个月内
     * 输出结果按照预约操作的时间倒序
     * 支持分页处理
     */
    @PostMapping("/my/list")
    public Response<?> getMyReservations(@Valid @RequestBody MyReservationsRequest request) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            String shopId = request.getShopId();
            java.time.LocalDate startDate = request.getStartDate();
            java.time.LocalDate endDate = request.getEndDate();
            int pageNum = request.getPageNum();
            int pageSize = request.getPageSize();
            
            logger.info("获取我的预约记录，用户openid: {}, 门店: {}, 开始日期: {}, 结束日期: {}, 页码: {}, 每页大小: {}", 
                    openid, shopId, startDate, endDate, pageNum, pageSize);
            
            var result = reservationService.getMyReservations(openid, shopId, startDate, endDate, pageNum, pageSize);
            return Response.success(result);
        } catch (IllegalArgumentException e) {
            logger.error("获取我的预约记录失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("获取我的预约记录失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取我的预约记录失败: " + e.getMessage());
        }
    }
}
