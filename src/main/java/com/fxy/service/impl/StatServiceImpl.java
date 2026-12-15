package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.StatMapper;
import com.fxy.service.StatService;
import com.fxy.vo.StatVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class StatServiceImpl implements StatService {

    @Autowired
    private StatMapper statMapper;

    /**
     * 预约趋势统计（折线图
     */
    @Override
    public ResponseDTO bookingTrend(String rangeType, String startDate, String endDate) {
        if (rangeType == null || rangeType.trim().isEmpty()) rangeType = "day";
        if (startDate == null || endDate == null) return ResponseDTO.error("startDate/endDate不能为空");
        List<HashMap> rows;
        if ("week".equalsIgnoreCase(rangeType)) {
            rows = statMapper.bookingTrendWeek(startDate, endDate);
        } else if ("month".equalsIgnoreCase(rangeType)) {
            rows = statMapper.bookingTrendMonth(startDate, endDate);
        } else {
            rows = statMapper.bookingTrendDay(startDate, endDate);
        }
        List<String> x = new ArrayList<>();
        List<Number> y = new ArrayList<>();
        for (HashMap r : rows) {
            x.add(String.valueOf(r.get("label")));
            y.add((Number) r.get("cnt"));
        }
        StatVO vo = new StatVO();
        vo.setX(x);
        vo.setY(y);
        return ResponseDTO.success(vo);
    }

    /**
     * 热门场馆排行（柱图
     */
    @Override
    public ResponseDTO topVenue(String startDate, String endDate, Integer topN) {
        List<HashMap> rows = statMapper.topVenue(startDate, endDate, topN);
        List<String> names = new ArrayList<>();
        List<Number> counts = new ArrayList<>();
        for (HashMap r : rows) {
            names.add(String.valueOf(r.get("venueName")));
            counts.add((Number) r.get("cnt"));
        }
        StatVO vo = new StatVO();
        vo.setNames(names);
        vo.setCounts(counts);
        return ResponseDTO.success(vo);
    }

    /**
     * 支付比例统计（饼图
     */
    @Override
    public ResponseDTO payRatio(String startDate, String endDate) {
        Integer paid = statMapper.paidOrderCount(startDate, endDate);
        Integer unpaid = statMapper.unpaidOrderCount(startDate, endDate);
        StatVO vo = new StatVO();
        vo.setPaid(paid == null ? 0 : paid);
        vo.setUnpaid(unpaid == null ? 0 : unpaid);
        return ResponseDTO.success(vo);
    }

    /**
     * 收入趋势统计（折线图
     */
    @Override
    public ResponseDTO revenueTrend(String rangeType, String startDate, String endDate) {
        if (rangeType == null || rangeType.trim().isEmpty()) rangeType = "day";
        if (startDate == null || endDate == null) return ResponseDTO.error("startDate/endDate不能为空");
        if ("week".equalsIgnoreCase(rangeType)) rangeType = "day";
        List<HashMap> rows = "month".equalsIgnoreCase(rangeType)
                ? statMapper.revenueTrendMonth(startDate, endDate)
                : statMapper.revenueTrendDay(startDate, endDate);
        List<String> x = new ArrayList<>();
        List<Number> y = new ArrayList<>();
        for (HashMap r : rows) {
            x.add(String.valueOf(r.get("label")));
            Object amt = r.get("amt");
            if (amt instanceof BigDecimal) {
                y.add(((BigDecimal) amt).doubleValue());
            } else if (amt instanceof Number) {
                y.add((Number) amt);
            } else {
                y.add(0);
            }
        }
        StatVO vo = new StatVO();
        vo.setX(x);
        vo.setY(y);
        return ResponseDTO.success(vo);
    }
}
