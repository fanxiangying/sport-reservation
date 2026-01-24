package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.SlotVO;
import org.springframework.stereotype.Service;

@Service
public interface SlotService {
    ResponseDTO list(SlotVO vo);
    ResponseDTO add(SlotVO vo);
    ResponseDTO update(SlotVO vo);
    ResponseDTO delete(Long id);
    ResponseDTO generate(SlotVO vo);
    ResponseDTO availableList(SlotVO vo);
    ResponseDTO unlockExpired();
}
