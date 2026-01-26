package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import java.util.HashMap;

public interface OrderService {
    ResponseDTO createByReservation(Long reservationId, Long userId);
    ResponseDTO myPage(Long userId, Integer payStatus, Integer currentPage, Integer pageSize);
    ResponseDTO detail(String orderNo, Long userId);

    HashMap<String, Object> getPayableOrder(String orderNo, Long userId);
    // return 回调直接改库
    void markPaidByReturn(String orderNo);
    void handleAlipaySuccess(String orderNo, String tradeNo, String totalAmount);
}
