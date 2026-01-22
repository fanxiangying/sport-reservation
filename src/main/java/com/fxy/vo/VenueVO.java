package com.fxy.vo;

import lombok.Data;

import java.util.List;
@Data
public class VenueVO {
    private Long id;
    private String name;
    private Integer type;
    private String address;
    private String openTime;
    private String closeTime;
    private String intro;
    private Integer status;
    // 分页参数
    private Integer currentPage;
    private Integer pageSize;
    // 返回用
    private Integer total;
    private List<VenueVO> list;
    private String queryTime;   // 开放时间查询（如 "10:30:00"）
}
