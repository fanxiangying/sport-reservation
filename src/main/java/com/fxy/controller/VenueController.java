package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.ReviewService;
import com.fxy.service.VenueService;
import com.fxy.vo.ReviewVO;
import com.fxy.vo.VenueVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/venue")
public class VenueController {
    @Autowired
    private VenueService venueService;
    @Autowired
    private ReviewService reviewService;
    //分页展示
    @RequestMapping("/list")
    public ResponseDTO list(VenueVO  venueVO){
        return venueService.list(venueVO);
    }
    //添加场馆
    @RequestMapping("/add")
    public ResponseDTO add(VenueVO  venueVO){
        return venueService.add(venueVO);
    }
    //修改场馆
    @RequestMapping("/update")
    public ResponseDTO update(VenueVO venueVO) {
        return venueService.update(venueVO);
    }
    //删除场馆
    @RequestMapping("/delete")
    public ResponseDTO delete(Long id) {
        return venueService.delete(id);
    }

}
