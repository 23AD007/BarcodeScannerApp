package com.company.barcodeserver.repository

import com.company.barcodeserver.entity.PeopleMonthStatus
import com.company.barcodeserver.entity.PeopleMonthStatusId
import org.springframework.data.jpa.repository.JpaRepository
import java.time.YearMonth

interface PeopleMonthStatusRepository : JpaRepository<PeopleMonthStatus, PeopleMonthStatusId> {
    fun findByIdPersonIdAndIdActiveMonth(personId: Long, activeMonth: YearMonth): PeopleMonthStatus?
}
