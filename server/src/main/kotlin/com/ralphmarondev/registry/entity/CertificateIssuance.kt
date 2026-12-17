package com.ralphmarondev.registry.entity

import com.ralphmarondev.registry.enums.CertificateType
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "certificate_issuance")
data class CertificateIssuance(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @Enumerated(EnumType.STRING)
    @Column(name = "certificate_type", nullable = false)
    val certificateType: CertificateType,
    @Column(name = "generated_at")
    val generatedAt: LocalDateTime = LocalDateTime.now(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val generatedBy: Account
)