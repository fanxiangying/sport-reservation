package com.fxy.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class VenueRatingSummaryVO {
    private Long venueId;
    private String venueName;
    private Integer venueType;
    private String address;

    private BigDecimal avgRating;   // 平均评分（1位小数）
    private Integer reviewCount;    // 评价数
    private String coverUrl;
}
