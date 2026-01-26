package com.fxy.mapper;

import com.fxy.vo.ReservationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

@Mapper
public interface ReservationMapper {
    Integer insert(@Param("vo") ReservationVO vo);

    Integer batchInsertSlots(@Param("reservationId") Long reservationId,
                             @Param("slotIds") List<Long> slotIds,
                             @Param("price") java.math.BigDecimal price);
    // 我的预约：总数
    Integer queryCountMy(@Param("vo") ReservationVO vo);
    // 我的预约：分页列表
    List<ReservationVO> myPage(@Param("vo") ReservationVO vo,
                               @Param("start") Integer start,
                               @Param("pageSize") Integer pageSize);
    // 详情：主信息（校验 userId）
    ReservationVO getDetailBase(@Param("id") Long id, @Param("userId") Long userId);
    // 详情：时间段列表
    List<com.fxy.vo.SlotVO> getDetailSlots(@Param("reservationId") Long reservationId);
    Integer countOverdueUnpaid(@Param("nowTime") String nowTime, @Param("minutes") Integer minutes);
    Integer markOverdueUnpaidExpired(@Param("nowTime") String nowTime, @Param("minutes") Integer minutes);
    // 取消资格校验：查预约开始时间（slot_date + min(start_time)）
    String getStartDateTime(@Param("id") Long id, @Param("userId") Long userId);
    // 取消：更新预约状态为已取消
    Integer cancel(@Param("id") Long id, @Param("userId") Long userId);
    // （可选）查当前状态，避免重复取消/已完成/已过期等
    Integer getStatus(@Param("id") Long id, @Param("userId") Long userId);
    // ===== 管理端：分页 =====
    Integer queryCountAdmin(@Param("vo") ReservationVO vo);
    List<ReservationVO> adminPage(@Param("vo") ReservationVO vo,
                                  @Param("start") Integer start,
                                  @Param("pageSize") Integer pageSize);
    // ===== 管理端：详情（不校验userId） =====
    ReservationVO getAdminDetailBase(@Param("id") Long id);
    // ===== 管理端：强制取消 =====
    Integer getStatusById(@Param("id") Long id);
    Integer adminCancel(@Param("id") Long id, @Param("reason") String reason);
    //订单使用
    HashMap<String, Object> getByIdBase(@Param("id") Long id);
    Integer countSlotsByReservationId(@Param("reservationId") Long reservationId);
    Integer updateReservationSlotPrice(@Param("reservationId") Long reservationId,@Param("price") BigDecimal price);
    Integer updateTotalAmount(@Param("id") Long id,@Param("totalAmount") BigDecimal totalAmount);
    int markReservedAfterPay(@Param("id") Long id);

    int expireUnpaidReservations(@Param("expireMinutes") int expireMinutes);
}
