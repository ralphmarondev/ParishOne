package com.ralphmarondev.registry.mapper

import com.ralphmarondev.registry.dto.CertificateIssuanceResponse
import com.ralphmarondev.registry.entity.CertificateIssuance

fun CertificateIssuance.toResponse(): CertificateIssuanceResponse {
    return CertificateIssuanceResponse(
        id = id,
        certificateType = certificateType,
        generatedAt = generatedAt,
        generatedBy = generatedBy.username
    )
}