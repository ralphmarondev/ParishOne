package com.ralphmarondev.registry.service

import com.ralphmarondev.registry.config.CurrentUserProvider
import com.ralphmarondev.registry.dto.CertificateIssuanceRequest
import com.ralphmarondev.registry.dto.CertificateIssuanceResponse
import com.ralphmarondev.registry.entity.CertificateIssuance
import com.ralphmarondev.registry.exception.ResourceNotFoundException
import com.ralphmarondev.registry.mapper.toResponse
import com.ralphmarondev.registry.repository.AccountRepository
import com.ralphmarondev.registry.repository.CertificateIssuanceRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service

@Service
@Transactional
class CertificateIssuanceService(
    private val certificateRepository: CertificateIssuanceRepository,
    private val accountRepository: AccountRepository,
    private val currentUserProvider: CurrentUserProvider
) {
    fun create(request: CertificateIssuanceRequest): CertificateIssuanceResponse {
        val accountId = currentUserProvider.getCurrentUserId()
        val account = accountRepository.findById(accountId)
            .filter { !it.isDeleted }
            .orElseThrow {
                ResourceNotFoundException("Account not found.")
            }

        val issuance = CertificateIssuance(
            certificateType = request.certificateType,
            generatedBy = account
        )
        return certificateRepository.save(issuance).toResponse()
    }

    fun getAll(): List<CertificateIssuanceResponse> {
        return certificateRepository
            .findAllByOrderByGeneratedAtDesc()
            .map { it.toResponse() }
    }
}