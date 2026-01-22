package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.VenueVO;
import org.springframework.stereotype.Service;

@Service
public interface VenueService {
    ResponseDTO list(VenueVO venueVO);
    ResponseDTO add(VenueVO venueVO);
    ResponseDTO update(VenueVO venueVO);
    ResponseDTO delete(Long id);
}
