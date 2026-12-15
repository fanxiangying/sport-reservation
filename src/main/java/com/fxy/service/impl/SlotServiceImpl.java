package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.SlotMapper;
import com.fxy.service.SlotService;
import com.fxy.vo.SlotVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SlotServiceImpl implements SlotService {
    @Autowired
    private SlotMapper slotMapper;
    /**
     * 分页查询时间段
     */
    @Override
    public ResponseDTO list(SlotVO vo) {
        Integer currentPage = (vo.getCurrentPage() == null || vo.getCurrentPage() < 1) ? 1 : vo.getCurrentPage();
        Integer pageSize = (vo.getPageSize() == null || vo.getPageSize() < 1) ? 20 : vo.getPageSize();
        int start = (currentPage - 1) * pageSize;
        // 查询总数
        Integer total = slotMapper.queryCount(vo);
        // 查询列表
        List<SlotVO> list = slotMapper.list(vo, start, pageSize);
        SlotVO res = new SlotVO();
        res.setTotal(total);
        res.setList(list);
        return ResponseDTO.success(res);
    }

    /**
     * 新增时间段（单个）
     */
    @Override
    public ResponseDTO add(SlotVO vo) {
        if (vo == null) {
            return ResponseDTO.error("参数不能为空");
        }
        if (vo.getVenueId() == null) {
            return ResponseDTO.error("venueId不能为空");
        }
        if (vo.getCourtId() == null) {
            return ResponseDTO.error("courtId不能为空");
        }
        if (!StringUtils.hasText(vo.getSlotDate())) {
            return ResponseDTO.error("slotDate不能为空");
        }
        if (!StringUtils.hasText(vo.getStartTime())) {
            return ResponseDTO.error("startTime不能为空");
        }
        if (!StringUtils.hasText(vo.getEndTime())) {
            return ResponseDTO.error("endTime不能为空");
        }
        LocalTime st = LocalTime.parse(vo.getStartTime());
        LocalTime et = LocalTime.parse(vo.getEndTime());
        if (!st.isBefore(et)) {
            return ResponseDTO.error("开始时间必须早于结束时间");
        }
        if (vo.getStatus() == null) vo.setStatus(1);
        int conflict = slotMapper.countConflictOnAdd(vo);
        if (conflict > 0) {
            return ResponseDTO.error("时间段与已有时间段冲突");
        }
        int rows = slotMapper.add(vo);
        return rows > 0 ? ResponseDTO.success() : ResponseDTO.error("新增失败");
    }

    /**
     * 修改时间段
     */
    @Override
    public ResponseDTO update(SlotVO vo) {
        if (vo == null || vo.getId() == null) return ResponseDTO.error("id不能为空");
        // 至少改一项
        boolean hasStart = StringUtils.hasText(vo.getStartTime());
        boolean hasEnd = StringUtils.hasText(vo.getEndTime());
        boolean hasStatus = vo.getStatus() != null;
        if (!hasStart && !hasEnd && !hasStatus) {
            return ResponseDTO.error("请至少修改一项");
        }
        // 如果修改了时间，则必须保证 start<end（两者都传最好）
        if (hasStart && hasEnd) {
            LocalTime st = LocalTime.parse(vo.getStartTime());
            LocalTime et = LocalTime.parse(vo.getEndTime());
            if (!st.isBefore(et)) {
                return ResponseDTO.error("开始时间必须早于结束时间");
            }
        }
        // 为了做冲突校验，需要先查出原记录的 venueId/courtId/slotDate（避免你前端不传这些）
        SlotVO db = slotMapper.getById(vo.getId());
        if (db == null) return ResponseDTO.error("记录不存在或已删除");
        // 组装用于冲突校验的“最终时间”
        String finalStart = hasStart ? vo.getStartTime() : db.getStartTime();
        String finalEnd = hasEnd ? vo.getEndTime() : db.getEndTime();
        LocalTime st2 = LocalTime.parse(finalStart);
        LocalTime et2 = LocalTime.parse(finalEnd);
        if (!st2.isBefore(et2)) {
            return ResponseDTO.error("开始时间必须早于结束时间");
        }
        // 冲突校验：排除自身 id
        SlotVO check = new SlotVO();
        check.setId(vo.getId());
        check.setVenueId(db.getVenueId());
        check.setCourtId(db.getCourtId());
        check.setSlotDate(db.getSlotDate());
        check.setStartTime(finalStart);
        check.setEndTime(finalEnd);
        int conflict = slotMapper.countConflictOnUpdate(check);
        if (conflict > 0) {
            return ResponseDTO.error("时间段与已有时间段冲突");
        }
        int rows = slotMapper.update(vo);
        return rows > 0 ? ResponseDTO.success() : ResponseDTO.error("修改失败");
    }

    /**
     * 删除时间段（逻辑删除）
     */
    @Override
    public ResponseDTO delete(Long id) {
        if (id == null) return ResponseDTO.error("id不能为空");
        int rows = slotMapper.logicDelete(id);
        return rows > 0 ? ResponseDTO.success() : ResponseDTO.error("删除失败（不存在或已删除）");
    }

    /**
     * 批量生成时间段
     */
    @Override
    public ResponseDTO generate(SlotVO vo) {
        if (vo == null) return ResponseDTO.error("参数不能为空");
        if (vo.getVenueId() == null) return ResponseDTO.error("venueId不能为空");
        if (vo.getCourtId() == null) return ResponseDTO.error("courtId不能为空");
        if (vo.getMode() == null) return ResponseDTO.error("mode不能为空（1长期/2特定日期）");
        if (vo.getMinutes() == null || vo.getMinutes() <= 0) return ResponseDTO.error("minutes不能为空");
        // === 2) 开放星期解析（可选） ===
        // weekdays: "1,2,3,4,5"
        java.util.Set<Integer> weekdaySet = new java.util.HashSet<>();
        if (StringUtils.hasText(vo.getWeekdays())) {
            String[] arr = vo.getWeekdays().split(",");
            for (String s : arr) {
                if (!StringUtils.hasText(s)) continue;
                int v = Integer.parseInt(s.trim());
                if (v < 1 || v > 7) return ResponseDTO.error("weekdays只能是1-7（周一到周日）");
                weekdaySet.add(v);
            }
            if (weekdaySet.isEmpty()) return ResponseDTO.error("weekdays格式不正确");
        }
        // === 4) 排除日期集合（可选） ===
        java.util.Set<String> excludeSet = new java.util.HashSet<>();
        if (StringUtils.hasText(vo.getExcludeDates())) {
            String[] arr = vo.getExcludeDates().split(",");
            for (String s : arr) {
                if (StringUtils.hasText(s)) excludeSet.add(s.trim());
            }
        }
        // === 日期范围 ===
        LocalDate startDate;
        LocalDate endDate;
        if (vo.getMode() == 1) {
            if (vo.getDays() == null || vo.getDays() <= 0) return ResponseDTO.error("days不能为空");
            startDate = LocalDate.now();
            endDate = startDate.plusDays(vo.getDays() - 1L);
        } else if (vo.getMode() == 2) {
            if (!StringUtils.hasText(vo.getStartDate())) return ResponseDTO.error("startDate不能为空");
            startDate = LocalDate.parse(vo.getStartDate());
            endDate = StringUtils.hasText(vo.getEndDate()) ? LocalDate.parse(vo.getEndDate()) : startDate;
            if (startDate.isAfter(endDate)) return ResponseDTO.error("startDate不能晚于endDate");
        } else {
            return ResponseDTO.error("mode只能是1或2");
        }
        // === 3) 每日开放时间：优先用参数；未传则读 s_venue ===
        String openStr = vo.getDayOpenTime();
        String closeStr = vo.getDayCloseTime();
        if (!StringUtils.hasText(openStr) || !StringUtils.hasText(closeStr)) {
            HashMap<String, Object> venueTime = slotMapper.getVenueOpenCloseTime(vo.getVenueId());
            if (venueTime == null || venueTime.get("openTime") == null || venueTime.get("closeTime") == null) {
                return ResponseDTO.error("未传dayOpenTime/dayCloseTime，且场馆未配置open_time/close_time");
            }
            openStr = String.valueOf(venueTime.get("openTime"));
            closeStr = String.valueOf(venueTime.get("closeTime"));
        }
        LocalTime open = LocalTime.parse(openStr);
        LocalTime close = LocalTime.parse(closeStr);
        if (!open.isBefore(close)) return ResponseDTO.error("开放开始时间必须早于结束时间");
        int inserted = 0;
        int skipped = 0;
        for (LocalDate d = startDate; !d.isAfter(endDate); d = d.plusDays(1)) {
            // 4) 节假日/排除日期跳过
            if (excludeSet.contains(d.toString())) {
                continue;
            }
            // 2) 星期过滤：若配置了 weekdays，只生成匹配星期
            if (!weekdaySet.isEmpty()) {
                int dow = d.getDayOfWeek().getValue(); // 1=周一...7=周日
                if (!weekdaySet.contains(dow)) {
                    continue;
                }
            }
            LocalTime st = open;
            while (!st.plusMinutes(vo.getMinutes()).isAfter(close)) {
                LocalTime et = st.plusMinutes(vo.getMinutes());
                String stStr = st.toString().length() == 5 ? st + ":00" : st.toString();
                String etStr = et.toString().length() == 5 ? et + ":00" : et.toString();
                int exists = slotMapper.countExactExists(vo.getVenueId(), vo.getCourtId(), d.toString(), stStr, etStr);
                if (exists > 0) {
                    skipped++;
                } else {
                    SlotVO ins = new SlotVO();
                    ins.setVenueId(vo.getVenueId());
                    ins.setCourtId(vo.getCourtId());
                    ins.setSlotDate(d.toString());
                    ins.setStartTime(stStr);
                    ins.setEndTime(etStr);
                    ins.setStatus(1);
                    inserted += slotMapper.add(ins);
                }
                st = et;
            }
        }
        Map<String, Object> data = new HashMap<>();
        data.put("inserted", inserted);
        data.put("skipped", skipped);
        data.put("startDate", startDate.toString());
        data.put("endDate", endDate.toString());
        data.put("openTime", openStr);
        data.put("closeTime", closeStr);
        data.put("weekdays", vo.getWeekdays());
        data.put("excludeDates", vo.getExcludeDates());
        return ResponseDTO.success(data);
    }

    /**
     * 查询某天可预约时间段
     */
    @Override
    public ResponseDTO availableList(SlotVO vo) {
        if (vo == null) return ResponseDTO.error("参数不能为空");
        if (vo.getVenueId() == null) return ResponseDTO.error("venueId不能为空");
        if (vo.getCourtId() == null) return ResponseDTO.error("courtId不能为空");
        if (!StringUtils.hasText(vo.getSlotDate())) return ResponseDTO.error("slotDate不能为空");
        // 默认：只返回可预约 status=1
        // 如果前端要包含锁定状态，再做扩展
        List<HashMap<String,Object>> list=slotMapper.daySlotList(vo.getVenueId(),vo.getCourtId(),vo.getSlotDate());
        return ResponseDTO.success(list);
    }

    /**
     * 释放过期锁（并发控制）
     */
    @Override
    public ResponseDTO unlockExpired() {
        String nowTime = LocalDateTime.now().toString().replace("T", " ");
        Integer expiredCount = slotMapper.countExpiredLockedSlots(nowTime);
        int unlocked = 0;
        if (expiredCount != null && expiredCount > 0) {
            unlocked = slotMapper.unlockExpiredSlots(nowTime);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("nowTime", nowTime);
        data.put("expiredCount", expiredCount == null ? 0 : expiredCount);
        data.put("unlocked", unlocked);
        return ResponseDTO.success(data);
    }


}
