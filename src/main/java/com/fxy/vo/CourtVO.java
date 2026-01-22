package com.fxy.vo;

import lombok.Data;

import java.util.List;
@Data
public class CourtVO {
    private Long id;
    private Long venueId;          // 筛选：所属场馆
    private String venueName;      // 展示：所属场馆名称（联表）
    private String code;           // 展示：场地编号
    private String name;           // 展示：场地名称
    private Integer type;          // 展示：类型
    private Integer pricePerSlot;  // 展示：单价
    private Integer status;        // 展示：状态（1可用2停用3维护）
    // 分页参数
    private Integer currentPage;
    private Integer pageSize;
    // 返回用
    private Integer total;
    private List<CourtVO> list;
    private Integer minPrice;      // 最低价
    private Integer maxPrice;      // 最高价

}
