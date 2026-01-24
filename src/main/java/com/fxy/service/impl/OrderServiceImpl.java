package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.CourtMapper;
import com.fxy.mapper.OrderMapper;
import com.fxy.mapper.ReservationMapper;
import com.fxy.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
