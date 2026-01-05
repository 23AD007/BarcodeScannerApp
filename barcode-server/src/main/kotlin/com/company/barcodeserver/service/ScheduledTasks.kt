package com.company.barcodeserver.service

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class ScheduledTasks(private val dailyReportService: DailyExcelReportService) {

    @Scheduled(cron = "0 5 0 * * ?") // every day at 12:05 AM
    fun dailyExport() {
        dailyReportService.generate(LocalDate.now().minusDays(1))
    }
}
