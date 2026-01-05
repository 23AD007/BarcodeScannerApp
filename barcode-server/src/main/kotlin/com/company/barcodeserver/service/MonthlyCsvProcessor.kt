package com.company.barcodeserver.service

import com.company.barcodeserver.config.PathConfig
import com.company.barcodeserver.entity.Employee
import com.company.barcodeserver.repository.EmployeeRepository
import com.company.barcodeserver.util.generateBarcode
import com.company.barcodeserver.util.normalizeName
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.io.File
import java.nio.file.Paths
import java.time.YearMonth

@Service
class MonthlyCsvProcessor(
    private val employeeRepo: EmployeeRepository,
    private val pathConfig: PathConfig
) {

    private val logger = LoggerFactory.getLogger(MonthlyCsvProcessor::class.java)

    @Transactional
    fun processCsv() {
        val csvFile = Paths.get(pathConfig.csvInput).toFile()
        if (csvFile.exists()) {
            process(csvFile, YearMonth.now())
        } else {
            logger.warn("CSV file not found at: {}", pathConfig.csvInput)
        }
    }

    @Transactional
    fun process(csvFile: File, month: YearMonth) {
        val namesInCsv = csvFile.readLines()
            .drop(1) // header
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        logger.info("Starting CSV processing for {} with {} names.", month, namesInCsv.size)

        // 1. Process present names
        namesInCsv.forEach { name ->
            val existingByName = employeeRepo.findByName(name)
            val barcode = normalizeName(name)

            if (existingByName != null) {
                // Employee exists, update their status
                existingByName.active = true
                existingByName.lastSeenMonth = month
                employeeRepo.save(existingByName)
                generateBarcode(existingByName.barcode, name, Paths.get(pathConfig.barcodeImages))

            } else {
                // This is a new employee, but we must check for barcode collision
                val existingByBarcode = employeeRepo.findByBarcode(barcode)
                if (existingByBarcode != null) {
                    // Barcode collision detected! Another employee has this normalized barcode.
                    logger.warn(
                        "Barcode collision detected for name '{}'. The barcode '{}' is already used by '{}'. Skipping.",
                        name, barcode, existingByBarcode.name
                    )
                } else {
                    // No collision, safe to create the new employee
                    val newEmployee = Employee(
                        name = name,
                        barcode = barcode,
                        active = true,
                        lastSeenMonth = month
                    )
                    val saved = employeeRepo.save(newEmployee)
                    generateBarcode(saved.barcode, name, Paths.get(pathConfig.barcodeImages))
                    logger.info("Created new employee: {} with barcode: {}", name, barcode)
                }
            }
        }

        // 2. Deactivate missing names efficiently
        val deactivatedCount = employeeRepo.deactivateEmployeesNotInMonth(month)
        logger.info("Deactivated {} employees.", deactivatedCount)
        logger.info("CSV processing finished for {}.", month)
    }
}