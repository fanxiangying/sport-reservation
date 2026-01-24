package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.ReservationService;
import com.fxy.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reservation")
public class ReservationController {
    @Autowired
    private ReservationService reservationService;

    @RequestMapping("/create")
    public ResponseDTO create(ReservationVO vo) {
        return reservationService.create(vo);
    }

    @RequestMapping("/myPage")
    public ResponseDTO myPage(ReservationVO vo) {
        return reservationService.myPage(vo);
    }

    @RequestMapping("/detail")
    public ResponseDTO detail(Long id, Long userId) {
        return reservationService.detail(id, userId);
    }

    @RequestMapping("/expireOverdue")
    public ResponseDTO expireOverdue() {
        return reservationService.expireOverdue();
    }

    @RequestMapping("/cancel")
    public ResponseDTO cancel(Long id, Long userId, Integer minutes) {
        return reservationService.cancel(id, userId, minutes);
    }

}
