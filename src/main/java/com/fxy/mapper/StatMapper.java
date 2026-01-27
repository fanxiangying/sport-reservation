package com.fxy.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;
import java.util.List;

@Mapper
public interface StatMapper {

    // booking trend
    List<HashMap> bookingTrendDay(@Param("startDate") String startDate,
                                  @Param("endDate") String endDate);

    List<HashMap> bookingTrendWeek(@Param("startDate") String startDate,
                                   @Param("endDate") String endDate);

    List<HashMap> bookingTrendMonth(@Param("startDate") String startDate,
                                    @Param("endDate") String endDate);

    // top venues
    List<HashMap> topVenue(@Param("startDate") String startDate,
                           @Param("endDate") String endDate,
                           @Param("topN") Integer topN);

    // pay ratio
    Integer paidOrderCount(@Param("startDate") String startDate,
                           @Param("endDate") String endDate);

    Integer unpaidOrderCount(@Param("startDate") String startDate,
                             @Param("endDate") String endDate);

    // revenue trend
    List<HashMap> revenueTrendDay(@Param("startDate") String startDate,
                                  @Param("endDate") String endDate);

    List<HashMap> revenueTrendMonth(@Param("startDate") String startDate,
                                    @Param("endDate") String endDate);
}
