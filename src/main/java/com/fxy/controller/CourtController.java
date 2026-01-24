package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.CourtService;
import com.fxy.vo.CourtVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/court")
public class CourtController {
    @Autowired
    private CourtService courtService;

    @RequestMapping("/list")
    public ResponseDTO list(CourtVO vo) {
        System.out.println("court list vo = " + vo);
        return courtService.list(vo);
    }

    @RequestMapping("/add")
    public ResponseDTO add(CourtVO vo) {
        return courtService.add(vo);
    }

    @RequestMapping("/update")
    public ResponseDTO update(CourtVO vo) {
        return courtService.update(vo);
    }

    @RequestMapping("/delete")
    public ResponseDTO delete(Long id) {
        return courtService.delete(id);
    }
}
