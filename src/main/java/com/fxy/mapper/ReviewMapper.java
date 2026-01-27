package com.fxy.mapper;

import com.fxy.vo.ReviewVO;
import com.fxy.vo.VenueRatingSummaryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.HashMap;
import java.util.List;

@Mapper
public interface ReviewMapper {
    // 取预约信息：校验归属/状态，并拿到venueId/courtId
    HashMap<String, Object> getReservationForReview(@Param("reservationId") Long reservationId,
                                                    @Param("userId") Long userId);
    // 是否存在已支付订单
    Integer countPaidOrder(@Param("reservationId") Long reservationId);
    // 是否已评价
    Integer countReviewByReservationId(@Param("reservationId") Long reservationId);
    // 插入评价
    int insertReview(@Param("reservationId") Long reservationId,
                     @Param("userId") Long userId,
                     @Param("venueId") Long venueId,
                     @Param("courtId") Long courtId,
                     @Param("rating") Integer rating,
                     @Param("content") String content);
    // 更新预约为已完成(2)
    int markReservationFinished(@Param("reservationId") Long reservationId);
    // ===== 评价展示分页 =====
    Integer countPage(@Param("vo") com.fxy.vo.ReviewVO vo);
    List<HashMap<String, Object>> page(@Param("vo") com.fxy.vo.ReviewVO vo,
                                       @Param("start") Integer start,
                                       @Param("pageSize") Integer pageSize);
    //评价删除
    Integer countNotDeletedById(@Param("id") Long id);
    int logicDelete(@Param("id") Long id);
    //首页展示
    Integer venueSummaryCount(@Param("vo") ReviewVO vo);
    List<VenueRatingSummaryVO> venueSummaryPage(@Param("vo") ReviewVO vo,
                                                @Param("start") Integer start,
                                                @Param("pageSize") Integer pageSize);
    //管理员查询评价
    Integer adminCount(@Param("vo") ReviewVO vo);
    java.util.List<HashMap<String,Object>> adminPage(@Param("vo") ReviewVO vo,
                                                     @Param("start") Integer start,
                                                     @Param("pageSize") Integer pageSize);

}
