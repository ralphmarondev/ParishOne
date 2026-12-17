package com.ralphmarondev.registry.repository

import com.ralphmarondev.registry.entity.CertificateIssuance
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CertificateIssuanceRepository : JpaRepository<CertificateIssuance, Long> {
    fun findAllByOrderByGeneratedAtDesc(): List<CertificateIssuance>
}