package com.fxy.job;

import com.fxy.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationExpireJob {
    @Autowired
    private ReservationService reservationService;
    // 每 20 秒跑一次（测试更快看到效果）
    //@Scheduled(fixedDelay = 20000)
    public void run() {
        // 先测试 1 分钟
        reservationService.expireUnpaidReservations(10);
    }
}
