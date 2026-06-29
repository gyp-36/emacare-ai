package com.emocare.ai.service;

import com.emocare.ai.entity.Report;

import java.util.List;

/**
 * 报告生成服务接口
 */
public interface ReportService {

    /**
     * 生成周报
     */
    Report generateWeeklyReport(Long userId);

    /**
     * 生成月报
     */
    Report generateMonthlyReport(Long userId);

    /**
     * 获取用户报告列表
     */
    List<Report> getUserReports(Long userId);

    /**
     * 定时任务：为所有用户生成周报
     */
    void generateAllUsersWeeklyReports();

    /**
     * 定时任务：为所有用户生成月报
     */
    void generateAllUsersMonthlyReports();
}
