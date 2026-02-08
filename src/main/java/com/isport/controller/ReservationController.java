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

import java.util.List;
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
     * 支持一次性预约多个场地，每个场地可以预约多个小时段
     */
    @PostMapping("/create")
    public Response<?> createReservation(@Valid @RequestBody ReservationRequest request) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            logger.info("创建预约，用户openid: {}, 门店: {}, 预约项数量: {}",
                    openid, request.getShopId(), request.getReservationItems().size());
            List<Reservation> reservations = reservationService.createReservation(request);
            return Response.success(reservations);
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
     * 查询特定门店下，当前用户的所有预约记录
     * 预约类型：RESERVED(已预约), FINISHED（已完成）
     * bizDate默认是今天
     * 支持分页处理
     */
    @PostMapping("/my/list")
    public Response<?> getMyReservations(@Valid @RequestBody MyReservationsRequest request) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            String shopId = request.getShopId();
            String reservationType = request.getReservationType();
            String bizDate = request.getBizDate();
            int pageNum = request.getPageNum();
            int pageSize = request.getPageSize();
            
            // 验证预约类型
            if (!"RESERVED".equals(reservationType) && !"FINISHED".equals(reservationType)) {
                logger.warn("获取我的预约记录失败: 预约类型无效");
                return Response.fail(400, "预约类型无效，必须是RESERVED或FINISHED");
            }
            
            logger.info("获取我的预约记录，用户openid: {}, 门店: {}, 预约类型: {}, 业务日期: {}, 页码: {}, 每页大小: {}", 
                    openid, shopId, reservationType, bizDate, pageNum, pageSize);
            
            var result = reservationService.getMyReservations(openid, shopId, reservationType, bizDate, pageNum, pageSize);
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
