package com.company.barcodeserver.entity

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
data class PeopleMonthStatus(
    @EmbeddedId
    val id: PeopleMonthStatusId
) {
    constructor() : this(PeopleMonthStatusId())
}
