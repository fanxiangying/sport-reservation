package com.fxy.vo;

import lombok.Data;

import java.util.Date;

@Data
public class ReviewVO {
    private Long id;
    private Long reservationId;
    private Long userId;
    // 评价内容
    private Integer rating;     // 1~5
    private String content;     // <=500
    // 分页/列表
    private Integer currentPage;
    private Integer pageSize;

    private Long venueId;
    private Long courtId;
    // 排序：timeDesc / timeAsc / ratingDesc / ratingAsc
    private String sort;
    //评价展示
    private String nickname;
    private String avatarUrl;
    private Date createTime;
    // ====== 给“首页场馆评分摘要”用的筛选字段 ======
    private String venueName;   // 场馆名模糊查询（可选）
    private Integer venueType;  // 场馆类型（可选，对应 s_venue.type）
    private Integer venueStatus;// 场馆状态（可选，对应 s_venue.status）
    private String keyword; // 管理端模糊搜索：评价内容/用户昵称/场馆名/场地名
    private String coverUrl;
}
