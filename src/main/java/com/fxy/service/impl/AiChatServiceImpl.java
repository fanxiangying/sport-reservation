package com.fxy.service.impl;

import com.fxy.mapper.AiChatMapper;
import com.fxy.service.AiChatService;
import com.fxy.vo.VenueRatingSummaryVO;
import com.fxy.vo.VenueSimpleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiChatServiceImpl implements AiChatService {
    @Autowired
    private AiChatMapper aiChatMapper;
    // 你项目里 court.type 的枚举如果不是这样，改这里即可
    private static final int COURT_TYPE_BASKETBALL = 1;
    private static final int COURT_TYPE_BADMINTON = 2;
    private static final int COURT_TYPE_TENNIS = 3;

    @Override
    public String reply(String text) {
        String q = (text == null ? "" : text.trim());
        if (q.isEmpty()) {
            return help();
        }
        // ① 查询“某类场地在哪些场馆”
        Integer courtType = parseCourtType(q);
        if (courtType != null) {
            String sportName = courtTypeName(courtType);
            return replyVenuesByCourtType(courtType, sportName);
        }
        // ② “评分高/高分/口碑”场馆
        if (containsAny(q, "评分高", "高分", "口碑", "推荐", "排行", "排名")) {
            return replyTopRatedVenues(5);
        }
        // ③ “有哪些场馆/场馆列表”
        if (containsAny(q, "有哪些场馆", "场馆列表", "全部场馆", "场馆有什么")) {
            return replyAllVenues(10);
        }
        // ④ 业务帮助类
        if (containsAny(q, "预约", "怎么订", "怎么预定")) {
            return "预约流程：进入【去预约】→选择场馆→场地→日期→时间段→提交生成预约（待支付）→完成支付即可。";
        }
        if (containsAny(q, "取消", "退订")) {
            return "取消预约：进入【我的预约】→选择对应预约→满足取消规则时可取消，系统会释放时间段。";
        }
        if (containsAny(q, "支付", "付款", "怎么付")) {
            return "支付：在预约/订单详情页点击【去支付】完成支付，状态会更新为已预约/已完成等。";
        }
        if (containsAny(q, "评价", "评论")) {
            return "评价：预约完成后可以对场馆进行评分与文字评价，评价会用于首页口碑场馆展示。";
        }
        return "我目前可以帮你查：篮球/羽毛球/网球场馆、评分高的场馆、预约/取消/支付/评价说明。你可以换个问法试试～";
    }

    private String replyVenuesByCourtType(int courtType, String sportName) {
        List<VenueSimpleVO> list = aiChatMapper.selectVenuesByCourtType(courtType);
        if (list == null || list.isEmpty()) {
            return "暂时没有查到提供【" + sportName + "】场地的场馆。";
        }
        // 最多展示 6 个，避免太长
        List<VenueSimpleVO> top = list.stream().limit(6).collect(Collectors.toList());
        String names = top.stream()
                .map(v -> v.getVenueName() + (v.getAddress() == null ? "" : "（" + v.getAddress() + "）"))
                .collect(Collectors.joining("、"));
        String more = (list.size() > 6) ? (" 另外还有" + (list.size() - 6) + "个场馆未展示。") : "";
        return "提供【" + sportName + "】的场馆有：" + names + "。" + more;
    }

    /**查询评分最高的场馆*/
    private String replyTopRatedVenues(int limit) {
        // 查询评分统计（平均分 + 评论数）
        List<VenueRatingSummaryVO> list = aiChatMapper.selectTopRatedVenues(limit);
        if (list == null || list.isEmpty()) {
            return "目前评价数据较少，暂时无法统计评分排行。";
        }
        // 拼接结果
        String result = list.stream()
                .map(v -> v.getVenueName()
                        + "（均分" + safe(v.getAvgRating()) + "，" + safeInt(v.getReviewCount()) + "条）")
                .collect(Collectors.joining("；"));
        return "当前评分较高的场馆有：" + result + "。";
    }

    /**
     * 查询全部场馆（简要列表）
     */
    private String replyAllVenues(int limit) {
        List<VenueSimpleVO> list = aiChatMapper.selectAllVenues(limit);
        if (list == null || list.isEmpty()) {
            return "目前系统里还没有场馆数据。";
        }
        String names = list.stream()
                .map(v -> v.getVenueName())
                .collect(Collectors.joining("、"));
        return "目前场馆有：" + names + "。";
    }

    /**
     * 帮助提示
     */
    private String help() {
        return "你可以问我：\n"
                + "1）我要篮球场 / 羽毛球场 / 网球场\n"
                + "2）评分高的场馆有哪些\n"
                + "3）有哪些场馆\n"
                + "4）怎么预约/怎么取消/怎么支付/怎么评价";
    }

    /**
     * 解析用户输入中的场地类型（关键词识别）
     */
    private Integer parseCourtType(String q) {
        // 你也可以再加“足球/游泳”等
        if (q.contains("篮球")) return COURT_TYPE_BASKETBALL;
        if (q.contains("羽毛球")) return COURT_TYPE_BADMINTON;
        if (q.contains("网球")) return COURT_TYPE_TENNIS;
        return null;
    }

    /**
     * 场地类型 → 中文名称
     */
    private String courtTypeName(int type) {
        if (type == COURT_TYPE_BASKETBALL) return "篮球";
        if (type == COURT_TYPE_BADMINTON) return "羽毛球";
        if (type == COURT_TYPE_TENNIS) return "网球";
        return "运动";
    }

    /**
     * 判断是否包含任意关键词（工具方法）
     */
    private boolean containsAny(String text, String... keys) {
        for (String k : keys) {
            if (text.contains(k)) return true;
        }
        return false;
    }

    /**
     * BigDecimal安全处理（保留1位小数）
     */
    private String safe(BigDecimal v) {
        if (v == null) return "0.0";
        return v.setScale(1, BigDecimal.ROUND_HALF_UP).toPlainString();
    }

    /**
     * Integer安全处理
     */
    private int safeInt(Integer v) {
        return v == null ? 0 : v;
    }
}
