package com.fxy.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlipayVO {
    //前端的重定向地址
    private String returnUrl;
    //总金额
    private Double totalAmount;
    //主题
    private String subject;
    //阿里的流水号
    private String alipayTraceNo;
    //商户订单号
    private String orderNo;
    private Long userId;
}