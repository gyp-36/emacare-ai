package com.emocare.ai.task;

import com.emocare.ai.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 定时生成报告任务
 */
@Slf4j
@Component
public class ReportGenerateTask {

    private final ReportService reportService;

    public ReportGenerateTask(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * 每周日晚23点执行周报生成
     * cron: 秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 0 23 ? * SUN")
    public void generateWeeklyReports() {
        log.info("定时任务：开始生成周报");
        try {
            reportService.generateAllUsersWeeklyReports();
            log.info("定时任务：周报生成完成");
        } catch (Exception e) {
            log.error("定时任务：周报生成失败", e);
        }
    }

    /**
     * 每月最后一天23点执行月报生成
     */
    @Scheduled(cron = "0 0 23 L * ?")
    public void generateMonthlyReports() {
        log.info("定时任务：开始生成月报");
        try {
            reportService.generateAllUsersMonthlyReports();
            log.info("定时任务：月报生成完成");
        } catch (Exception e) {
            log.error("定时任务：月报生成失败", e);
        }
    }
}
