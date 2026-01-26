package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.ReservationVO;

public interface ReservationService {
    ResponseDTO create(ReservationVO vo);
    ResponseDTO myPage(ReservationVO vo);
    ResponseDTO detail(Long id, Long userId);

    // 过期扫描
    ResponseDTO expireOverdue();
    ResponseDTO cancel(Long id, Long userId, Integer minutes);

    //管理端预约管理
    ResponseDTO adminPage(ReservationVO vo);
    ResponseDTO adminDetail(Long id);
    ResponseDTO adminCancel(Long id,String reason);
    //过期扫描
    void expireUnpaidReservations(int expireMinutes);

}
