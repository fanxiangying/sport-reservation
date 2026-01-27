package com.fxy.vo;

import lombok.Data;

import java.util.List;

@Data
public class StatVO {

    /* ========= 通用趋势类（折线 / 柱状） ========= */
    private List<String> x;        // x 轴：日期 / 周 / 月
    private List<Number> y;        // y 轴：数量 / 金额

    /* ========= Top 排行类 ========= */
    private List<String> names;    // 场馆名 / 分类名
    private List<Number> counts;   // 对应数量

    /* ========= 占比类（饼图） ========= */
    private Integer paid;          // 支付成功数
    private Integer unpaid;        // 未支付 / 失败数

}
