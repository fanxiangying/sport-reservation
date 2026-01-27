package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.ReviewVO;

public interface ReviewService {
    ResponseDTO submit(ReviewVO vo);
    ResponseDTO page(ReviewVO vo);
    ResponseDTO adminDelete(Long id);
    ResponseDTO venueSummary(ReviewVO vo);
    ResponseDTO adminPage(ReviewVO vo);

}
