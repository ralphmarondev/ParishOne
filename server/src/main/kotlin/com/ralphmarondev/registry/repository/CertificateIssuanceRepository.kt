package com.ralphmarondev.registry.repository

import com.ralphmarondev.registry.entity.CertificateIssuance
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface CertificateIssuanceRepository : JpaRepository<CertificateIssuance, Long> {
    fun findAllByOrderByGeneratedAtDesc(): List<CertificateIssuance>

    fun findAllByGeneratedAtGreaterThanEqualAndGeneratedAtLessThan(
        start: LocalDateTime,
        end: LocalDateTime
    ): List<CertificateIssuance>

    fun findTop5ByOrderByGeneratedAtDesc(): List<CertificateIssuance>
}