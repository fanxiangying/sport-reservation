package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.ReviewService;
import com.fxy.vo.ReviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/review")
public class ReviewController {
    @Autowired
    private ReviewService reviewService;
    //提交评价
    @RequestMapping("/submit")
    public ResponseDTO submit(@RequestBody ReviewVO vo) {
        return reviewService.submit(vo);
    }
    //展示评价
    @RequestMapping("/page")
    public ResponseDTO page(ReviewVO vo) {
        return reviewService.page(vo);
    }

    @RequestMapping("/admin/delete")
    public ResponseDTO adminDelete(Long id) {
        return reviewService.adminDelete(id);
    }

    @RequestMapping("/venueSummary")
    public ResponseDTO venueSummary(ReviewVO vo) {
        return reviewService.venueSummary(vo);
    }

    @RequestMapping("/admin/page")
    public ResponseDTO adminPage(ReviewVO vo) {
        return reviewService.adminPage(vo);
    }

}
