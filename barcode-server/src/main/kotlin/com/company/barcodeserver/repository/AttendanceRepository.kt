package com.company.barcodeserver.repository

import com.company.barcodeserver.entity.Attendance
import org.springframework.data.jpa.repository.JpaRepository

interface AttendanceRepository : JpaRepository<Attendance, Long>
