package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stat")
public class StatController {

    @Autowired
    private StatService statService;
    /**
     * 预约次数趋势：按日/周/月
     * rangeType: day/week/month
     * startDate/endDate: yyyy-MM-dd（统计按 slot_date）
     */
    @RequestMapping("/bookingTrend")
    public ResponseDTO bookingTrend(String rangeType, String startDate, String endDate) {
        return statService.bookingTrend(rangeType, startDate, endDate);
    }

    /**
     * Top 场馆预约排行
     */
    @RequestMapping("/topVenue")
    public ResponseDTO topVenue(String startDate, String endDate, Integer topN) {
        return statService.topVenue(startDate, endDate, topN);
    }

    /**
     * 支付成功占比（成功 vs 未支付/失败）
     * 统计按 s_order.create_time（你也可改 pay_time）
     */
    @RequestMapping("/payRatio")
    public ResponseDTO payRatio(String startDate, String endDate) {
        return statService.payRatio(startDate, endDate);
    }

    /**
     * 收入趋势：按日/按月（pay_status=1 的 amount 求和）
     * rangeType: day/month（如果传 week，我这里会当 day 处理）
     * 统计按 s_order.pay_time
     */
    @RequestMapping("/revenueTrend")
    public ResponseDTO revenueTrend(String rangeType, String startDate, String endDate) {
        return statService.revenueTrend(rangeType, startDate, endDate);
    }
}
