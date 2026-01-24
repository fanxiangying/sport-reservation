package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import org.springframework.stereotype.Service;

@Service
public interface OrderService {
    ResponseDTO createByReservation(Long reservationId, Long userId);
}
