package com.fxy.mapper;

import com.fxy.vo.VenueRatingSummaryVO;
import com.fxy.vo.VenueSimpleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
@Mapper
public interface AiChatMapper {
    // 某运动类型有哪些场馆（根据 s_court.type）
    List<VenueSimpleVO> selectVenuesByCourtType(@Param("courtType") Integer courtType);
    // 评分 TOP
    List<VenueRatingSummaryVO> selectTopRatedVenues(@Param("limit") Integer limit);
    // 场馆列表（可选）
    List<VenueSimpleVO> selectAllVenues(@Param("limit") Integer limit);
}
