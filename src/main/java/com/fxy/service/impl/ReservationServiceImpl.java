package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.CourtMapper;
import com.fxy.mapper.ReservationMapper;
import com.fxy.mapper.SlotMapper;
import com.fxy.service.ReservationService;
import com.fxy.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private SlotMapper slotMapper;
    @Autowired
    private CourtMapper courtMapper;
    @Autowired
    private com.fxy.service.SlotService slotService;

    @Override
    @Transactional
    public ResponseDTO create(ReservationVO vo) {
        // ===== 新增：预约日期限制（未来7天内）=====
        LocalDate slotDate = LocalDate.parse(vo.getSlotDate());
        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusDays(7);

        if (slotDate.isBefore(today) || slotDate.isAfter(maxDate)) {
            return ResponseDTO.error("只能预约未来7天内的时间");
        }
        // ========== 0. 参数校验 ==========
        if (vo == null) return ResponseDTO.error("参数不能为空");
        if (vo.getUserId() == null) return ResponseDTO.error("userId不能为空");
        if (vo.getVenueId() == null) return ResponseDTO.error("venueId不能为空");
        if (vo.getCourtId() == null) return ResponseDTO.error("courtId不能为空");
        if (!StringUtils.hasText(vo.getSlotDate())) return ResponseDTO.error("slotDate不能为空");
        if (!StringUtils.hasText(vo.getSlotIds())) return ResponseDTO.error("slotIds不能为空");
        // 解析 slotIds（支持多段）
        String[] arr = vo.getSlotIds().split(",");
        List<Long> slotIdList = new ArrayList<>();
        for (String s : arr) {
            if (StringUtils.hasText(s)) {
                slotIdList.add(Long.parseLong(s.trim()));
            }
        }
        if (slotIdList.isEmpty()) return ResponseDTO.error("slotIds格式不正确");
        // ========== 1. 场地必须可用 ==========
        HashMap<String, Object> court = courtMapper.getById(vo.getCourtId());
        if (court == null) return ResponseDTO.error("场地不存在");
        // 兼容不同字段命名：isDeleted / is_deleted
        Object isDeletedObj = court.containsKey("isDeleted") ? court.get("isDeleted") : court.get("is_deleted");
        Object statusObj = court.get("status");
        Object venueIdObj = court.get("venueId") != null ? court.get("venueId") : court.get("venue_id");
        if (isDeletedObj != null && Integer.parseInt(isDeletedObj.toString()) == 1) {
            return ResponseDTO.error("场地已删除");
        }
        // 约定：status=1 可用（如果你定义不是 1，改这里）
        if (statusObj == null || Integer.parseInt(statusObj.toString()) != 1) {
            return ResponseDTO.error("场地不可用（停用/维护中）");
        }
        if (venueIdObj != null && !vo.getVenueId().toString().equals(venueIdObj.toString())) {
            return ResponseDTO.error("场地不属于该场馆");
        }
        // ====== 1.1 读取单价（做法B：创建预约时就写入 reservation_slot.price）======
        Object pObj = court.get("pricePerSlot");
        if (pObj == null) return ResponseDTO.error("场地未配置单价");
        java.math.BigDecimal pricePerSlot = new java.math.BigDecimal(pObj.toString());
        if (pricePerSlot.compareTo(java.math.BigDecimal.ZERO) < 0) {
            return ResponseDTO.error("场地单价不合法");
        }
        // ========== 2. 校验 slot 属于同一 场馆/场地/日期 ==========
        int okCount = slotMapper.countMatchVenueCourtDate(
                vo.getVenueId(), vo.getCourtId(), vo.getSlotDate(), slotIdList
        );
        if (okCount != slotIdList.size()) {
            return ResponseDTO.error("所选时间段不合法或已删除");
        }
        // ========== 3. 时间段必须在开放规则内（最小规则版：用场馆 open/close） ==========
        HashMap<String, Object> vt = slotMapper.getVenueOpenCloseTime(vo.getVenueId());
        if (vt == null || vt.get("openTime") == null || vt.get("closeTime") == null) {
            return ResponseDTO.error("场馆营业时间未配置");
        }
        LocalTime open = LocalTime.parse(vt.get("openTime").toString());
        LocalTime close = LocalTime.parse(vt.get("closeTime").toString());
        // 需要 SlotMapper.listByIds 方法（下面第2部分给你）
        List<HashMap<String, Object>> slotRows = slotMapper.listByIds(slotIdList);
        if (slotRows == null || slotRows.size() != slotIdList.size()) {
            return ResponseDTO.error("所选时间段不存在或已删除");
        }
        for (HashMap<String, Object> row : slotRows) {
            Object stObj = row.get("startTime");
            Object etObj = row.get("endTime");
            if (stObj == null || etObj == null) {
                return ResponseDTO.error("时间段数据异常");
            }
            LocalTime st = LocalTime.parse(stObj.toString());
            LocalTime et = LocalTime.parse(etObj.toString());

            if (st.isBefore(open) || et.isAfter(close)) {
                return ResponseDTO.error("所选时间段不在场馆开放时间内");
            }
        }
        // 生成预约单号（保证唯一即可：时间戳+随机数）
        String reservationNo = "R" + System.currentTimeMillis() + (int)(Math.random() * 900 + 100);
        vo.setReservationNo(reservationNo);
        // ========== 4. 创建预约（待支付） ==========
        vo.setStatus(0); // 0=待支付
        reservationMapper.insert(vo);
        Long reservationId = vo.getId();
        if (reservationId == null) throw new RuntimeException("创建预约失败（未返回id）");
        // ========== 5. 锁定 slot（并发安全） ==========
        String expireTime = LocalDateTime.now().plusMinutes(15)
                .toString().replace("T", " ");
        int locked = slotMapper.lockSlots(reservationId, expireTime, slotIdList);
        if (locked != slotIdList.size()) {
            throw new RuntimeException("时间段已被占用或锁定");
        }
        // ====== 6. 写 reservation_slot（写入单价 pricePerSlot）======
        int rel = reservationMapper.batchInsertSlots(reservationId, slotIdList, pricePerSlot);
        if (rel != slotIdList.size()) {
            throw new RuntimeException("写入预约时间段失败");
        }
        // ====== 6.1 写入预约总金额：段数 * 单价 ======
        java.math.BigDecimal totalAmount = pricePerSlot.multiply(new java.math.BigDecimal(slotIdList.size()));
        int upd = reservationMapper.updateTotalAmount(reservationId, totalAmount);
        if (upd <= 0) {
            throw new RuntimeException("更新预约总金额失败");
        }
        // ========== 7. 返回 ==========
        Map<String, Object> data = new HashMap<>();
        data.put("reservationId", reservationId);
        data.put("reservationNo", reservationNo);
        data.put("lockExpireTime", expireTime);
        data.put("slotIds", slotIdList);
        data.put("pricePerSlot", pricePerSlot);
        data.put("slotCount", slotIdList.size());
        data.put("totalAmount", totalAmount);
        return ResponseDTO.success(data);
    }

    @Override
    public ResponseDTO myPage(ReservationVO vo) {
        if (vo == null) return ResponseDTO.error("参数不能为空");
        if (vo.getUserId() == null) return ResponseDTO.error("userId不能为空");
        Integer currentPage = (vo.getCurrentPage() == null || vo.getCurrentPage() < 1) ? 1 : vo.getCurrentPage();
        Integer pageSize = (vo.getPageSize() == null || vo.getPageSize() < 1) ? 10 : vo.getPageSize();
        int start = (currentPage - 1) * pageSize;
        Integer total = reservationMapper.queryCountMy(vo);
        List<ReservationVO> list = reservationMapper.myPage(vo, start, pageSize);
        ReservationVO res = new ReservationVO();
        res.setTotal(total);
        res.setList(list);
        return ResponseDTO.success(res);
    }

    @Override
    public ResponseDTO detail(Long id, Long userId) {
        if (id == null) return ResponseDTO.error("id不能为空");
        if (userId == null) return ResponseDTO.error("userId不能为空");
        // 1) 查预约主信息（带场馆/场地名地址）
        ReservationVO info = reservationMapper.getDetailBase(id, userId);
        if (info == null) {
            return ResponseDTO.error("预约不存在或无权限查看");
        }
        // 2) 查时间段列表（通过 s_reservation_slot -> s_slot）
        List<com.fxy.vo.SlotVO> slotList = reservationMapper.getDetailSlots(id);
        info.setSlotList(slotList);
        return ResponseDTO.success(info);
    }

    @Override
    @Transactional
    public ResponseDTO expireOverdue() {
        // 1) 先解锁 slot（你已有实现）
        ResponseDTO unlockRes = slotService.unlockExpired();
        // 2) 再把超时未支付预约置为已过期
        String nowTime = LocalDateTime.now().toString().replace("T", " ");
        int minutes = 1;
        Integer overdueCount = reservationMapper.countOverdueUnpaid(nowTime, minutes);
        int expired = 0;
        if (overdueCount != null && overdueCount > 0) {
            expired = reservationMapper.markOverdueUnpaidExpired(nowTime, minutes);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("nowTime", nowTime);
        data.put("minutes", minutes);
        // slot 解锁结果（保持你原返回结构）
        data.put("unlockResult", unlockRes.getData());
        // reservation 过期结果
        data.put("overdueCount", overdueCount == null ? 0 : overdueCount);
        data.put("expired", expired);
        return ResponseDTO.success(data);
    }

    @Override
    @Transactional
    public ResponseDTO cancel(Long id, Long userId, Integer minutes) {
        if (id == null) return ResponseDTO.error("id不能为空");
        if (userId == null) return ResponseDTO.error("userId不能为空");
        int m = (minutes == null || minutes <= 0) ? 60 : minutes;
        Integer status = reservationMapper.getStatus(id, userId);
        if (status == null) return ResponseDTO.error("预约不存在或无权限");
        if (status == 2) return ResponseDTO.error("已完成不可取消");
        if (status == 3) return ResponseDTO.error("已取消无需重复取消");
        if (status == 4) return ResponseDTO.error("已过期不可取消");
        // 计算开始时间
        String startDtStr = reservationMapper.getStartDateTime(id, userId);
        if (!StringUtils.hasText(startDtStr)) {
            return ResponseDTO.error("预约时间段数据异常");
        }
        // startDtStr = "yyyy-MM-dd HH:mm:ss"
        java.time.LocalDateTime startDt = java.time.LocalDateTime.parse(
                startDtStr.replace(" ", "T")
        );
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        // 必须在开始前 m 分钟之前
        if (!now.isBefore(startDt.minusMinutes(m))) {
            return ResponseDTO.error("已超过可取消时间（需在开始前" + m + "分钟取消）");
        }
        // 1) 更新预约为取消
        int updated = reservationMapper.cancel(id, userId);
        if (updated <= 0) {
            return ResponseDTO.error("取消失败（状态不允许或预约不存在）");
        }
        // 2) 释放slot（关键：释放 lock_reservation_id 指向该预约的slot）
        int released = slotMapper.releaseByReservationId(id);
        Map<String, Object> data = new HashMap<>();
        data.put("reservationId", id);
        data.put("releasedSlots", released);
        data.put("minutesRule", m);
        return ResponseDTO.success(data);
    }

    @Override
    public ResponseDTO adminPage(ReservationVO vo) {
        // 管理端允许不传 userId
        Integer currentPage = (vo == null || vo.getCurrentPage() == null || vo.getCurrentPage() < 1) ? 1 : vo.getCurrentPage();
        Integer pageSize = (vo == null || vo.getPageSize() == null || vo.getPageSize() < 1) ? 10 : vo.getPageSize();
        int start = (currentPage - 1) * pageSize;
        Integer total = reservationMapper.queryCountAdmin(vo);
        List<ReservationVO> list = reservationMapper.adminPage(vo, start, pageSize);
        ReservationVO res = new ReservationVO();
        res.setTotal(total == null ? 0 : total);
        res.setList(list);
        return ResponseDTO.success(res);
    }

    @Override
    public ResponseDTO adminDetail(Long id) {
        if (id == null) return ResponseDTO.error("id不能为空");
        ReservationVO info = reservationMapper.getAdminDetailBase(id);
        if (info == null) {
            return ResponseDTO.error("预约不存在");
        }
        List<com.fxy.vo.SlotVO> slotList = reservationMapper.getDetailSlots(id);
        info.setSlotList(slotList);
        return ResponseDTO.success(info);
    }

    @Override
    @Transactional
    public ResponseDTO adminCancel(Long id, String reason) {
        if (id == null) return ResponseDTO.error("id不能为空");
        // 仅允许取消：0待支付 / 1已预约
        Integer status = reservationMapper.getStatusById(id);
        if (status == null) return ResponseDTO.error("预约不存在");
        if (status == 2) return ResponseDTO.error("已完成不可强制取消");
        if (status == 3) return ResponseDTO.error("已取消无需重复取消");
        if (status == 4) return ResponseDTO.error("已过期不可强制取消");
        String finalReason = (reason == null) ? "" : reason.trim();
        if (finalReason.length() > 200) {
            finalReason = finalReason.substring(0, 200);
        }
        int updated = reservationMapper.adminCancel(id, finalReason);
        if (updated <= 0) {
            return ResponseDTO.error("强制取消失败（状态不允许或预约不存在）");
        }
        // 释放该预约占用/锁定的slot
        int released = slotMapper.releaseByReservationId(id);
        Map<String, Object> data = new HashMap<>();
        data.put("reservationId", id);
        data.put("releasedSlots", released);
        data.put("reason", finalReason);
        return ResponseDTO.success(data);
    }

    @Override
    @Transactional
    public void expireUnpaidReservations(int expireMinutes) {
        // 1) 先解锁 slot（按 lock_expire_time）
        String nowTime = LocalDateTime.now().toString().replace("T", " ");
        int b = slotMapper.unlockExpiredSlots(nowTime);
        System.out.println("[ExpireJob] unlocked slots = " + b);
        // 2) 再把超时未支付预约置为已过期
        int a = reservationMapper.expireUnpaidReservations(expireMinutes);
        System.out.println("[ExpireJob] expired reservations = " + a);
    }

}
