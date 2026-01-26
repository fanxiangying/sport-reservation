package com.fxy.mapper;

import com.fxy.vo.SlotVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper
public interface SlotMapper {
    Integer queryCount(@Param("vo") SlotVO vo);
    List<SlotVO> list(@Param("vo") SlotVO vo,
                      @Param("start") Integer start,
                      @Param("pageSize") Integer pageSize);
    Integer add(@Param("vo") SlotVO vo);
    Integer update(@Param("vo") SlotVO vo);
    Integer logicDelete(@Param("id") Long id);

    SlotVO getById(@Param("id") Long id);
    Integer countConflictOnAdd(@Param("vo") SlotVO vo);
    Integer countConflictOnUpdate(@Param("vo") SlotVO vo);

    //判重
    Integer countExactExists(@Param("venueId") Long venueId,
                             @Param("courtId") Long courtId,
                             @Param("slotDate") String slotDate,
                             @Param("startTime") String startTime,
                             @Param("endTime") String endTime);
    List<HashMap<String, Object>> availableList(
            @Param("venueId") Long venueId,
            @Param("courtId") Long courtId,
            @Param("slotDate") String slotDate,
            @Param("includeLocked") Integer includeLocked
    );
    HashMap<String, Object> getVenueOpenCloseTime(@Param("venueId") Long venueId);
    List<HashMap<String, Object>> daySlotList(@Param("venueId") Long venueId,
                                              @Param("courtId") Long courtId,
                                              @Param("slotDate") String slotDate);
    int lockSlots(@Param("reservationId") Long reservationId,
                  @Param("expireTime") String expireTime,
                  @Param("ids") List<Long> ids);

    int countMatchVenueCourtDate(@Param("venueId") Long venueId,
                                 @Param("courtId") Long courtId,
                                 @Param("slotDate") String slotDate,
                                 @Param("ids") List<Long> ids);
    List<HashMap<String, Object>> listByIds(@Param("ids") List<Long> ids);

    int unlockExpiredSlots(@Param("nowTime") String nowTime);

    int countExpiredLockedSlots(@Param("nowTime") String nowTime);

    // 取消/过期释放：按 reservationId 释放其占用/锁定的slot
    Integer releaseByReservationId(@Param("reservationId") Long reservationId);
    int confirmByReservationId(@Param("reservationId") Long reservationId);

}
