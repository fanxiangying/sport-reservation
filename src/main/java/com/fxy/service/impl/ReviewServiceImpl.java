package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.ReviewMapper;
import com.fxy.service.ReviewService;
import com.fxy.vo.ReviewVO;
import com.fxy.vo.VenueRatingSummaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {
    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ResponseDTO submit(ReviewVO vo) {
        if (vo == null || vo.getReservationId() == null || vo.getUserId() == null) {
            return ResponseDTO.error("参数缺失");
        }
        if (vo.getRating() == null || vo.getRating() < 1 || vo.getRating() > 5) {
            return ResponseDTO.error("评分必须为1~5");
        }
        if (vo.getContent() != null && vo.getContent().length() > 500) {
            return ResponseDTO.error("评价内容不能超过500字");
        }
        // 1) 校验：reservation存在且属于该用户，且状态=1(已预约)
        HashMap<String, Object> r = reviewMapper.getReservationForReview(vo.getReservationId(), vo.getUserId());
        if (r == null || r.get("id") == null) {
            return ResponseDTO.error("预约不存在或不属于当前用户");
        }
        Integer status = r.get("status") == null ? null : Integer.parseInt(r.get("status").toString());
        Integer isDeleted = r.get("isDeleted") == null ? null : Integer.parseInt(r.get("isDeleted").toString());
        if (isDeleted != null && isDeleted == 1) {
            return ResponseDTO.error("预约已删除");
        }
        if (status == null || status != 1) {
            return ResponseDTO.error("当前预约状态不允许评价（需已预约）");
        }
        Long venueId = Long.parseLong(r.get("venueId").toString());
        Long courtId = Long.parseLong(r.get("courtId").toString());
        // 2) 校验：订单已支付（pay_status=1）
        Integer paidCnt = reviewMapper.countPaidOrder(vo.getReservationId());
        if (paidCnt == null || paidCnt <= 0) {
            return ResponseDTO.error("未支付，不能评价");
        }
        // 3) 防重复：已评价则直接返回（也可以选择覆盖更新，这里按“只允许一次”）
        Integer exists = reviewMapper.countReviewByReservationId(vo.getReservationId());
        if (exists != null && exists > 0) {
            return ResponseDTO.error("该预约已评价，无需重复提交");
        }
        // 4) 插入评价
        int a = reviewMapper.insertReview(vo.getReservationId(), vo.getUserId(), venueId, courtId, vo.getRating(), vo.getContent());
        if (a <= 0) {
            return ResponseDTO.error("评价提交失败");
        }
        // 5) 提交评价后：预约状态改为已完成(2)
        int b = reviewMapper.markReservationFinished(vo.getReservationId());
        if (b <= 0) {
            // 理论上不会失败，但如果失败，让事务回滚，避免“已评价但预约未完成”
            throw new RuntimeException("更新预约状态失败");
        }
        return ResponseDTO.success("评价提交成功");
    }

    @Override
    public ResponseDTO page(ReviewVO vo) {
        if (vo == null || vo.getVenueId() == null) {
            return ResponseDTO.error("venueId不能为空");
        }
        int currentPage = (vo.getCurrentPage() == null || vo.getCurrentPage() < 1) ? 1 : vo.getCurrentPage();
        int pageSize = (vo.getPageSize() == null || vo.getPageSize() < 1) ? 10 : vo.getPageSize();
        int start = (currentPage - 1) * pageSize;
        Integer total = reviewMapper.countPage(vo);
        List<HashMap<String, Object>> list = reviewMapper.page(vo, start, pageSize);
        HashMap<String, Object> data = new HashMap<>();
        data.put("total", total == null ? 0 : total);
        data.put("list", list);
        return ResponseDTO.success(data);
    }

    @Override
    public ResponseDTO adminDelete(Long id) {
        if (id == null) {
            return ResponseDTO.error("id不能为空");
        }
        // 可选：先判断是否存在/是否已删除（给更友好的提示）
        Integer exists = reviewMapper.countNotDeletedById(id);
        if (exists == null || exists == 0) {
            return ResponseDTO.error("评价不存在或已删除");
        }
        int rows = reviewMapper.logicDelete(id);
        return rows > 0 ? ResponseDTO.success() : ResponseDTO.error("删除失败");
    }

    /**
     * 场馆评分汇总（用于首页“高评分推荐”）
     */
    @Override
    public ResponseDTO venueSummary(ReviewVO vo) {
        if (vo == null) vo = new ReviewVO();
        Integer currentPage = (vo.getCurrentPage() == null || vo.getCurrentPage() < 1) ? 1 : vo.getCurrentPage();
        Integer pageSize = (vo.getPageSize() == null || vo.getPageSize() < 1) ? 10 : vo.getPageSize();
        Integer start = (currentPage - 1) * pageSize;
        Integer total = reviewMapper.venueSummaryCount(vo);
        List<VenueRatingSummaryVO> list = reviewMapper.venueSummaryPage(vo, start, pageSize);
        if (list != null) {
            for (VenueRatingSummaryVO item : list) {
                item.setCoverUrl(getCoverUrlByVenueId(item.getVenueId()));
            }
        }
        HashMap<String, Object> data = new HashMap<>();
        data.put("total", total == null ? 0 : total);
        data.put("list", list);
        return ResponseDTO.success(data);
    }

    /**
     * 根据场馆ID返回封面图（简单映射）
     */
    private String getCoverUrlByVenueId(Long venueId) {
        if (venueId == null) return "/venue/venue_citizen.jpg";
        switch (venueId.intValue()) {
            case 1: // 体育中心篮球馆
                return "/venue/venue_basketball.jpg";
            case 2: // 全民健身羽毛球馆
                return "/venue/venue_badminton.jpg";
            case 3: // 城市网球馆
                return "/venue/venue_tennis.jpg";
            case 4: // 大学体育馆
                return "/venue/venue_university.jpg";
            case 5:
                return "/venue/venue_citizen.jpg";
            case 6:
                return "/venue/venue_younger.jpg";
            default:
                return "/venue/venue_tennis_center.jpg";
        }
    }


    @Override
    public ResponseDTO adminPage(ReviewVO vo) {
        Integer currentPage = (vo == null || vo.getCurrentPage() == null) ? 1 : vo.getCurrentPage();
        Integer pageSize = (vo == null || vo.getPageSize() == null) ? 10 : vo.getPageSize();
        int start = (currentPage - 1) * pageSize;
        int total = reviewMapper.adminCount(vo);
        java.util.List<java.util.HashMap<String,Object>> list = reviewMapper.adminPage(vo, start, pageSize);
        java.util.HashMap<String,Object> data = new java.util.HashMap<>();
        data.put("total", total);
        data.put("list", list);
        return ResponseDTO.success(data);
    }

}
