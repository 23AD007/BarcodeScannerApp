package com.company.barcodeserver

import com.company.barcodeserver.config.PathConfig
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties(PathConfig::class)
class BarcodeServerApplication

fun main(args: Array<String>) {
    System.setProperty("java.awt.headless", "true")
    runApplication<BarcodeServerApplication>(*args)
}
