package com.ralphmarondev.registry.dto

import com.ralphmarondev.registry.enums.CertificateType
import java.time.LocalDateTime

data class CertificateIssuanceRequest(
    val certificateType: CertificateType
)

data class CertificateIssuanceResponse(
    val id: Long,
    val certificateType: CertificateType,
    val generatedAt: LocalDateTime,
    val generatedBy: String
)