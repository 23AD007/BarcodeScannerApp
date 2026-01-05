package com.company.barcodeserver.service

import com.company.barcodeserver.config.PathConfig
import com.company.barcodeserver.repository.EmployeeRepository
import com.company.barcodeserver.repository.ScanLogRepository
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.springframework.stereotype.Service
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class DailyExcelReportService(
    private val employeeRepo: EmployeeRepository,
    private val scanRepo: ScanLogRepository,
    private val pathConfig: PathConfig
) {

    private val outputDir = Paths.get(pathConfig.dailyReports)

    init {
        if (!Files.exists(outputDir)) {
            Files.createDirectories(outputDir)
        }
    }

    fun generate(date: LocalDate) {
        val from = date.atStartOfDay()
        val to = date.plusDays(1).atStartOfDay()

        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Daily Scan Report")

        // Header
        val header = sheet.createRow(0)
        listOf(
            "Barcode",
            "Name",
            "Scan Count",
            "First Scan",
            "Last Scan"
        ).forEachIndexed { i, title ->
            header.createCell(i).setCellValue(title)
        }

        var rowIdx = 1

        employeeRepo.findAll().forEach { employee ->
            val scans = scanRepo.findScansInRange(
                employee.barcode,
                from,
                to
            )

            if (scans.isNotEmpty()) {
                val row = sheet.createRow(rowIdx++)

                row.createCell(0).setCellValue(employee.barcode)
                row.createCell(1).setCellValue(employee.name)
                row.createCell(2).setCellValue(scans.size.toDouble())
                row.createCell(3).setCellValue(scans.minOf { it.scannedAt!! }.toString())
                row.createCell(4).setCellValue(scans.maxOf { it.scannedAt!! }.toString())
            }
        }

        val filePath = outputDir.resolve("scan_report_$date.xlsx")
        FileOutputStream(filePath.toFile()).use {
            workbook.write(it)
        }

        workbook.close()
    }
}