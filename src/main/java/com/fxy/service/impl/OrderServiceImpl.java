package com.fxy.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.CourtMapper;
import com.fxy.mapper.OrderMapper;
import com.fxy.mapper.ReservationMapper;
import com.fxy.mapper.SlotMapper;
import com.fxy.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private CourtMapper courtMapper;
    @Autowired
    private SlotMapper slotMapper;

    @Override
    public ResponseDTO createByReservation(Long reservationId, Long userId) {
        if (reservationId == null) return ResponseDTO.error("reservationId不能为空");
        if (userId == null) return ResponseDTO.error("userId不能为空");
        // 1) 校验预约
        HashMap<String, Object> r = reservationMapper.getByIdBase(reservationId);
        if (r == null) return ResponseDTO.error("预约不存在");
        Object isDeletedObj = r.get("isDeleted");
        if (isDeletedObj != null && Integer.parseInt(isDeletedObj.toString()) == 1) {
            return ResponseDTO.error("预约已删除");
        }
        Long dbUserId = r.get("userId") == null ? null : Long.parseLong(r.get("userId").toString());
        if (dbUserId == null || !dbUserId.equals(userId)) {
            return ResponseDTO.error("无权限操作该预约");
        }
        Integer status = r.get("status") == null ? null : Integer.parseInt(r.get("status").toString());
        // 只允许待支付(0)生成订单
        if (status == null || status != 0) {
            return ResponseDTO.error("当前预约状态不允许生成订单");
        }
        Long courtId = r.get("courtId") == null ? null : Long.parseLong(r.get("courtId").toString());
        if (courtId == null) return ResponseDTO.error("预约缺少courtId");
        // 2) 幂等：该预约是否已有订单（未逻辑删除）
        HashMap<String, Object> exist = orderMapper.getByReservationId(reservationId);
        if (exist != null && exist.get("id") != null) {
            // 直接返回已有订单（避免重复生成）
            Map<String, Object> data = new HashMap<>();
            data.put("orderId", exist.get("id"));
            data.put("orderNo", exist.get("orderNo"));
            data.put("amount", exist.get("amount"));
            data.put("payStatus", exist.get("payStatus"));
            return ResponseDTO.success(data);
        }
        // 3) 计算金额：段数 * 单价
        Integer slotCount = reservationMapper.countSlotsByReservationId(reservationId);
        if (slotCount == null || slotCount <= 0) return ResponseDTO.error("该预约未选择任何时间段");
        BigDecimal pricePerSlot = courtMapper.selectPricePerSlot(courtId);
        if (pricePerSlot == null) return ResponseDTO.error("场地单价不存在");
        BigDecimal amount = pricePerSlot.multiply(new BigDecimal(slotCount));
        // 4) 回填 reservation_slot.price（解决你现在 rs.price 全是 0 的问题）
        reservationMapper.updateReservationSlotPrice(reservationId, pricePerSlot);
        // 5) 更新预约总金额（建议做，后面列表/详情直接用 r.total_amount）
        reservationMapper.updateTotalAmount(reservationId, amount);
        // 6) 插入订单
        String orderNo = genOrderNo();
        int rows = orderMapper.insert(orderNo, reservationId, userId, amount, 0, 0, 0);
        if (rows <= 0) return ResponseDTO.error("生成订单失败");
        // 7) 返回新订单
        HashMap<String, Object> newest = orderMapper.getByOrderNo(orderNo);
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", newest.get("id"));
        data.put("orderNo", newest.get("orderNo"));
        data.put("amount", newest.get("amount"));
        data.put("payStatus", newest.get("payStatus"));
        return ResponseDTO.success(data);
    }

    private String genOrderNo() {
        // 时间戳 + 4位随机（足够你的毕设）
        long ts = System.currentTimeMillis();
        int r = new Random().nextInt(9000) + 1000;
        return "O" + ts + r;
    }

    @Override
    public ResponseDTO myPage(Long userId, Integer payStatus, Integer currentPage, Integer pageSize) {
        if (userId == null) return ResponseDTO.error("userId不能为空");
        int cp = (currentPage == null || currentPage < 1) ? 1 : currentPage;
        int ps = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        int start = (cp - 1) * ps;
        Integer total = orderMapper.queryCountMy(userId, payStatus);
        java.util.List<java.util.HashMap<String,Object>> list = orderMapper.myPage(userId, payStatus, start, ps);
        java.util.Map<String,Object> data = new java.util.HashMap<>();
        data.put("total", total == null ? 0 : total);
        data.put("list", list);
        return ResponseDTO.success(data);
    }

    @Override
    public ResponseDTO detail(String orderNo, Long userId) {
        if (!org.springframework.util.StringUtils.hasText(orderNo)) return ResponseDTO.error("orderNo不能为空");
        if (userId == null) return ResponseDTO.error("userId不能为空");
        HashMap<String,Object> o = orderMapper.getDetail(orderNo, userId);
        if (o == null) return ResponseDTO.error("订单不存在");
        // 附带时间段列表（复用你已有 reservationMapper.getDetailSlots）
        Object reservationIdObj = o.get("reservationId");
        if (reservationIdObj != null) {
            Long rid = Long.parseLong(reservationIdObj.toString());
            java.util.List<com.fxy.vo.SlotVO> slots = reservationMapper.getDetailSlots(rid);
            o.put("slotList", slots);
        }
        return ResponseDTO.success(o);
    }
    public HashMap<String,Object> getPayableOrder(String orderNo, Long userId){
        return orderMapper.getPayableOrder(orderNo, userId);
    }

    /**
     * 支付宝支付成功回调（核心事务逻辑）
     */
    @Override
    @org.springframework.transaction.annotation.Transactional
    public void handleAlipaySuccess(String orderNo, String tradeNo, String totalAmount) {
        if (!org.springframework.util.StringUtils.hasText(orderNo)) return;
        // 1) 查订单
        HashMap<String, Object> order = orderMapper.getByOrderNo(orderNo);
        if (order == null || order.get("id") == null) return;
        // 2) 已支付则直接返回（幂等）
        Object ps = order.get("payStatus");
        if (ps != null && Integer.parseInt(ps.toString()) == 1) {
            return;
        }
        // 1️⃣ 更新订单支付状态
        String payTime = java.time.LocalDateTime.now().toString().replace("T", " ");
        int a = orderMapper.markPaid(orderNo, tradeNo, payTime);
        System.out.println("markPaid rows=" + a + ", orderNo=" + orderNo);
        // 2️⃣ 取 reservationId
        Object ridObj = order.get("reservationId");
        if (ridObj == null) {
            System.out.println("reservationId is null, skip reservation update");
            return;
        }
        Long reservationId = Long.parseLong(ridObj.toString());
        // 3️⃣ 更新预约状态
        int b = reservationMapper.markReservedAfterPay(reservationId);
        System.out.println("markReservedAfterPay rows=" + b + ", reservationId=" + reservationId);
        // 6) 关键：slot 固化占用（lock_expire_time 置空，保持 status=3）
        int c = slotMapper.confirmByReservationId(reservationId);
        System.out.println("confirmByReservationId rows=" + c + ", reservationId=" + reservationId);
    }

    /**
     * 同步return回调处理（项目采用的简化支付方案）
     */
    @Override
    @Transactional // 保证订单与预约同时成功
    public void markPaidByReturn(String orderNo) {
        if (!StringUtils.hasText(orderNo)) return;
        // 1) 查订单
        HashMap<String, Object> order = orderMapper.getByOrderNo(orderNo);
        if (order == null || order.get("id") == null) return;
        // 2) 幂等：已支付则直接返回
        Object ps = order.get("payStatus");
        if (ps != null && Integer.parseInt(ps.toString()) == 1) {
            return;
        }
        // 3) 更新订单为已支付（只更新 pay_status=0 的）
        int a = orderMapper.markPaidByReturn(orderNo);
        System.out.println("markPaidByReturn rows=" + a + ", orderNo=" + orderNo);
        // 4) 更新预约状态 0->1
        Object ridObj = order.get("reservationId");
        if (ridObj != null) {
            Long reservationId = Long.parseLong(ridObj.toString());
            int b = reservationMapper.markReservedAfterPay(reservationId);
            System.out.println("markReservedAfterPay rows=" + b + ", reservationId=" + reservationId);
        }
    }

}
