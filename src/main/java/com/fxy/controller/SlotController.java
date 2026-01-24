package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.service.SlotService;
import com.fxy.vo.SlotVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/slot")
public class SlotController {
    @Autowired
    private SlotService slotService;
    @RequestMapping("/list")
    public ResponseDTO list(SlotVO vo) {
        return slotService.list(vo);
    }

    @RequestMapping("/add")
    public ResponseDTO add(SlotVO vo) {
        return slotService.add(vo);
    }

    @RequestMapping("/update")
    public ResponseDTO update(SlotVO vo) {
        return slotService.update(vo);
    }

    @RequestMapping("/delete")
    public ResponseDTO delete(Long id) {
        return slotService.delete(id);
    }

    @RequestMapping("/generate")
    public ResponseDTO generate(SlotVO vo) {
        return slotService.generate(vo);
    }

    @RequestMapping("/availableList")
    public ResponseDTO availableList(SlotVO vo) {
        return slotService.availableList(vo);
    }

    @RequestMapping("/unlockExpired")
    public ResponseDTO unlockExpired() {
        return slotService.unlockExpired();
    }


}
