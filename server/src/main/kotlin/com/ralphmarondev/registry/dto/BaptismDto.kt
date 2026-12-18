package com.ralphmarondev.registry.dto

import java.time.LocalDate

data class BaptismRequest(
    val memberId: Long,
    val fatherName: String,
    val motherName: String,
    val baptisedDate: LocalDate,
    val baptisedBy: String,
    val sponsor1: String,
    val sponsor2: String,
    val registerBookNo: String,
    val registerPageNo: String,
    val preparedBy: String,
    val parishPriest: String
)

data class BaptismResponse(
    val id: Long,
    val member: Long,
    val name: String,
    val dateOfBirth: LocalDate,
    val addressOfBirth: String,
    val fatherName: String,
    val motherName: String,
    val baptisedDate: LocalDate,
    val baptisedBy: String,
    val sponsor1: String,
    val sponsor2: String,
    val registerBookNo: String,
    val registerPageNo: String,
    val preparedBy: String,
    val parishPriest: String
)