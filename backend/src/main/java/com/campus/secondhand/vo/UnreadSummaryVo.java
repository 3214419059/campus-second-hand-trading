package com.campus.secondhand.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 顶部导航与消息中心未读提醒聚合统计 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnreadSummaryVo {

    private int chatUnread;

    private int consultUnread;

    private int orderUnread;

    private int reviewUnread;

    private int systemUnread;

    private int notificationUnread;

    private int totalUnread;
}
