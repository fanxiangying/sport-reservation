package com.fxy.vo;

import lombok.Data;

import java.util.List;
@Data
public class ReservationVO {

    private Long id;
    private Long userId;
    private Long venueId;
    private Long courtId;
    private String slotDate;
    // 发起预约
    private String slotIds;
    private String remark;
    // 状态
    private Integer status;
    private String lockExpireTime;
    private String createTime;

    // 展示
    private String venueName;
    private String courtName;
    private List<SlotVO> slotList;

    // 分页
    private Integer currentPage;
    private Integer pageSize;
    private Integer total;
    private List<ReservationVO> list;
    private String reservationNo;

    // ReservationVO 增加
    private java.math.BigDecimal totalAmount;  // 对应 s_reservation.total_amount
    private String venueAddress;               // 详情要用：场馆地址
    private String reserveDate;
    private String cancelTime;
    private String finishTime;

    //模糊查询
    private String userPhone;    // 用户手机号 like
    private String userNickname; // 用户昵称 like
    private String venueNameLike; // 场馆名 like（避免和展示字段 venueName 冲突）

    public String getReservationNo() {
        return reservationNo;
    }
    public void setReservationNo(String reservationNo) {
        this.reservationNo = reservationNo;
    }

}
