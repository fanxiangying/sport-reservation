package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;

    /**
     * 生成订单（幂等：同一 reservation 只会生成一笔未删除订单）
     * http://localhost:8080/order/createByReservation?reservationId=1&userId=4
     */
    @RequestMapping("/createByReservation")
    public ResponseDTO createByReservation(Long reservationId, Long userId) {
        return orderService.createByReservation(reservationId, userId);
    }

    //我的订单分页
    @RequestMapping("/myPage")
    public ResponseDTO myPage(Long userId, Integer payStatus, Integer currentPage, Integer pageSize) {
        return orderService.myPage(userId, payStatus, currentPage, pageSize);
    }

    //订单详情
    @RequestMapping("/detail")
    public ResponseDTO detail(String orderNo, Long userId) {
        return orderService.detail(orderNo, userId);
    }

}
