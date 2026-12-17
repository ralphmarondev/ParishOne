package com.ralphmarondev.registry.controller

import com.ralphmarondev.registry.dto.CertificateIssuanceRequest
import com.ralphmarondev.registry.dto.CertificateIssuanceResponse
import com.ralphmarondev.registry.service.CertificateIssuanceService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("certificate-issuance/")
class CertificateIssuanceController(
    private val certificateIssuanceService: CertificateIssuanceService
) {
    @PostMapping
    fun create(
        @RequestBody request: CertificateIssuanceRequest
    ): ResponseEntity<CertificateIssuanceResponse> {
        val response = certificateIssuanceService.create(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getAll(): ResponseEntity<List<CertificateIssuanceResponse>> {
        return ResponseEntity.ok(certificateIssuanceService.getAll())
    }
}