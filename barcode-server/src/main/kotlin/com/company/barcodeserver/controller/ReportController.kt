package com.company.barcodeserver.controller

import com.company.barcodeserver.service.DailyExcelReportService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/admin/reports")
class ReportController(
    private val service: DailyExcelReportService
) {

    @PostMapping("/daily")
    fun generate(@RequestParam date: String) {
        service.generate(LocalDate.parse(date))
    }
}