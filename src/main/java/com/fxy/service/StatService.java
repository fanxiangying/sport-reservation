package com.fxy.service;

import com.fxy.dto.ResponseDTO;

public interface StatService {
    ResponseDTO bookingTrend(String rangeType, String startDate, String endDate);

    ResponseDTO topVenue(String startDate, String endDate, Integer topN);

    ResponseDTO payRatio(String startDate, String endDate);

    ResponseDTO revenueTrend(String rangeType, String startDate, String endDate);
}
