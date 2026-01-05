package com.company.barcodeserver.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.paths")
data class PathConfig(
    val csvInput: String,
    val barcodeImages: String,
    val dailyReports: String
)
