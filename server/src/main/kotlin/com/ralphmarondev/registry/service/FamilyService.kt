package com.ralphmarondev.registry.service

import com.ralphmarondev.registry.dto.FamilyRequest
import com.ralphmarondev.registry.dto.FamilyResponse
import com.ralphmarondev.registry.entity.Family
import com.ralphmarondev.registry.exception.ResourceAlreadyExistsException
import com.ralphmarondev.registry.exception.ResourceNotFoundException
import com.ralphmarondev.registry.mapper.toResponse
import com.ralphmarondev.registry.repository.FamilyRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class FamilyService(
    private val familyRepository: FamilyRepository
) {
    fun getAll(): List<FamilyResponse> {
        return familyRepository.findAll()
            .filter { !it.isDeleted }
            .map { it.toResponse() }
    }

    fun getById(id: Long): FamilyResponse {
        return familyRepository.findById(id)
            .filter { !it.isDeleted }
            .orElseThrow { ResourceNotFoundException("Family not found.") }
            .toResponse()
    }

    fun getByCode(code: String): FamilyResponse {
        return familyRepository.findByCode(code)
            ?.takeIf { !it.isDeleted }
            ?.toResponse()
            ?: throw ResourceNotFoundException("Family not found.")
    }

    fun create(request: FamilyRequest): FamilyResponse {
        val existingFamily = familyRepository.findByCode(request.code)

        if (existingFamily != null && !existingFamily.isDeleted) {
            throw ResourceNotFoundException("Family not found.")
        }

        val familyEntity = Family(
            code = request.code,
            name = request.name,
            blockNumber = request.blockNumber,
            barangay = request.barangay,
            city = request.city,
            province = request.province,
            landline = request.landline,
            householdNumber = request.householdNumber
        )

        return familyRepository.save(familyEntity).toResponse()
    }

    fun update(id: Long, request: FamilyRequest): FamilyResponse {
        val existingFamily = familyRepository.findById(id)
            .filter { !it.isDeleted }
            .orElseThrow { RuntimeException("Family not found.") }

        val existingWithCode = familyRepository.findByCode(request.code)

        if (existingFamily.code != request.code &&
            existingWithCode != null &&
            !existingWithCode.isDeleted
        ) {
            throw ResourceAlreadyExistsException("Family code '${request.code}' already exists.")
        }

        val updatedFamily = existingFamily.copy(
            code = request.code,
            name = request.name,
            blockNumber = request.blockNumber,
            barangay = request.barangay,
            city = request.city,
            province = request.province,
            landline = request.landline,
            householdNumber = request.householdNumber,
            updateDate = LocalDateTime.now()
        )
        return familyRepository.save(updatedFamily).toResponse()
    }

    fun delete(id: Long) {
        val existingFamily = familyRepository.findById(id)
            .filter { !it.isDeleted }
            .orElseThrow { RuntimeException("Family not found.") }

        val deletedFamily = existingFamily.copy(
            isDeleted = true,
            updateDate = LocalDateTime.now()
        )

        familyRepository.save(deletedFamily)
    }
}