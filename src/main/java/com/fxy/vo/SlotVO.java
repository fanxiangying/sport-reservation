package com.fxy.vo;

import lombok.Data;

import java.util.List;
@Data
public class SlotVO {
    private Long id;
    private Long venueId;
    private Long courtId;
    private String slotDate;      // yyyy-MM-dd
    private String startTime;     // HH:mm:ss
    private String endTime;       // HH:mm:ss
    private Integer status;       // 0/1/2...（你后续统一定义）
    private Long lockReservationId;
    private String lockExpireTime;
    private Integer currentPage;
    private Integer pageSize;
    private Integer total;
    private List<SlotVO> list;

    private Integer mode;        // 1长期 2特定日期
    private Integer days;        // 长期：未来N天
    private String startDate;    // 特定日期：起始 yyyy-MM-dd
    private String endDate;      // 特定日期：结束 yyyy-MM-dd（不传=单日）
    //3.每日开放时间
    private String dayOpenTime;  // 每天开始时间 HH:mm:ss
    private String dayCloseTime; // 每天结束时间 HH:mm:ss
    private Integer minutes;     // 每段时长（30/60）
    private Integer includeLocked;
    //2.开放星期1-7
    private String weekdays;
    //4.节假日不开
    private String excludeDates;
    private java.math.BigDecimal price;

}
