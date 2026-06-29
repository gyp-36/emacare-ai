package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 报告列表查询请求参数
 */
@Data
public class ReportListRequest {

    private Integer page;

    private Integer size;

    /**
     * 类型过滤：1=周报, 2=月报
     */
    private Integer type;

    /**
     * 周期开始日期
     */
    private String periodStart;

    /**
     * 周期结束日期
     */
    private String periodEnd;

    /**
     * 关键词（模糊匹配 emotionSummary、trendAnalysis、advice）
     */
    private String keyword;

    /**
     * 创建时间（模糊匹配）
     */
    private String createTime;
}
