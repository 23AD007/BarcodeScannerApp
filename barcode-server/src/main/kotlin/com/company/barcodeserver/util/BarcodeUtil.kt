package com.company.barcodeserver.util

import com.google.zxing.BarcodeFormat
import com.google.zxing.client.j2se.MatrixToImageWriter
import com.google.zxing.oned.Code128Writer
import java.awt.Color
import java.awt.Font
import java.awt.image.BufferedImage
import java.nio.file.Path
import javax.imageio.ImageIO

fun normalizeName(name: String): String {
    return name
        .trim()
        .uppercase()
        .replace(Regex("\\s+"), "_")
        .replace(Regex("[^A-Z_]"), "")
}

fun generateBarcode(barcodeValue: String, employeeName: String, outputDir: Path) {
    val writer = Code128Writer()
    val bitMatrix = writer.encode(barcodeValue, BarcodeFormat.CODE_128, 400, 100)
    val barcodeImage = MatrixToImageWriter.toBufferedImage(bitMatrix)

    val combinedImage = BufferedImage(400, 150, BufferedImage.TYPE_INT_RGB)
    val g = combinedImage.createGraphics()

    g.color = Color.WHITE
    g.fillRect(0, 0, 400, 150)

    g.drawImage(barcodeImage, 0, 0, null)

    g.color = Color.BLACK
    g.font = Font("Arial", Font.BOLD, 16)
    g.drawString(employeeName, 10, 130)

    g.font = Font("Arial", Font.PLAIN, 12)
    g.drawString(barcodeValue, 10, 145)

    g.dispose()

    val outputFile = outputDir.resolve("$barcodeValue.png")
    ImageIO.write(combinedImage, "PNG", outputFile.toFile())
}
