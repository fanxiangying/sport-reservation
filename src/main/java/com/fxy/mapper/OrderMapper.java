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
}
