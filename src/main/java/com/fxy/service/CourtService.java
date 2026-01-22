package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.CourtVO;
import org.springframework.stereotype.Service;

@Service
public interface CourtService {
    ResponseDTO list(CourtVO vo);
    ResponseDTO add(CourtVO vo);
    ResponseDTO update(CourtVO vo);
    ResponseDTO delete(Long id);
}
