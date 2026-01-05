package com.company.barcodeserver.controller

import com.company.barcodeserver.dto.ScanRequest
import com.company.barcodeserver.dto.ScanResponse
import com.company.barcodeserver.service.ScanService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class ScanController(
    private val scanService: ScanService
) {

    @PostMapping("/scan")
    fun scan(@RequestBody request: ScanRequest): ScanResponse {
        return scanService.handleScan(request)
    }
}
