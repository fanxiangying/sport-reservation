package com.fxy.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.HashMap;

@Mapper
public interface OrderMapper {
    HashMap<String, Object> getByReservationId(@Param("reservationId") Long reservationId);
    Integer insert(@Param("orderNo") String orderNo,
                   @Param("reservationId") Long reservationId,
                   @Param("userId") Long userId,
                   @Param("amount") BigDecimal amount,
                   @Param("payMethod") Integer payMethod,
                   @Param("payStatus") Integer payStatus,
                   @Param("closeReason") Integer closeReason);
    HashMap<String, Object> getByOrderNo(@Param("orderNo") String orderNo);

    Integer queryCountMy(@Param("userId") Long userId, @Param("payStatus") Integer payStatus);
    java.util.List<HashMap<String,Object>> myPage(@Param("userId") Long userId,
                                                  @Param("payStatus") Integer payStatus,
                                                  @Param("start") Integer start,
                                                  @Param("pageSize") Integer pageSize);
    HashMap<String,Object> getDetail(@Param("orderNo") String orderNo, @Param("userId") Long userId);

    int markPaid(@Param("orderNo") String orderNo,
                 @Param("tradeNo") String tradeNo,
                 @Param("payTime") String payTime);


    HashMap<String, Object> getPayableOrder(@Param("orderNo") String orderNo, @Param("userId") Long userId);

    int markPaidByReturn(@Param("orderNo") String orderNo);
    int markReservedAfterPay(@Param("id") Long reservationId);
}
