package com.ralphmarondev.registry.dto

import com.ralphmarondev.registry.enums.Barangay
import java.time.LocalDateTime

data class FamilyRequest(
    val code: String,
    val name: String,
    val blockNumber: String,
    val barangay: Barangay,
    val city: String,
    val province: String,
    val landline: String? = null,
    val householdNumber: String? = null
)

data class FamilyResponse(
    val id: Long,
    val code: String,
    val name: String,
    val blockNumber: String,
    val barangay: Barangay,
    val city: String,
    val province: String,
    val landline: String? = null,
    val householdNumber: String? = null,
    val isDeleted: Boolean = false,
    val createDate: LocalDateTime,
    val updateDate: LocalDateTime?
)