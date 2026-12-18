package com.ralphmarondev.registry.service

import com.ralphmarondev.registry.dto.BaptismRequest
import com.ralphmarondev.registry.dto.BaptismResponse
import com.ralphmarondev.registry.entity.Baptism
import com.ralphmarondev.registry.exception.ResourceNotFoundException
import com.ralphmarondev.registry.mapper.toResponse
import com.ralphmarondev.registry.repository.BaptismRepository
import com.ralphmarondev.registry.repository.MemberRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
@Transactional
class BaptismService(
    private val baptismRepository: BaptismRepository,
    private val memberRepository: MemberRepository
) {
    fun getAll(): List<BaptismResponse> {
        return baptismRepository.findAll()
            .filter { !it.isDeleted }
            .map { it.toResponse() }
    }

    fun getById(id: Long): BaptismResponse {
        val baptism = baptismRepository.findById(id)
            .filter { !it.isDeleted }
            .orElseThrow { ResourceNotFoundException("Baptismal record not found.") }
        return baptism.toResponse()
    }

    fun getByMemberId(id: Long): BaptismResponse {
        val baptism = baptismRepository.findByMemberId(id)
            ?: throw ResourceNotFoundException("Baptismal record not found.")

        if (baptism.isDeleted) {
            throw ResourceNotFoundException("Baptismal record not found.")
        }
        return baptism.toResponse()
    }

    fun create(request: BaptismRequest): BaptismResponse {
        val member = memberRepository.findById(request.memberId)
            .filter { !it.isDeleted }
            .orElseThrow { ResourceNotFoundException("Member not found.") }

        val baptism = Baptism(
            member = member,
            fatherName = request.fatherName,
            motherName = request.motherName,
            baptisedDate = request.baptisedDate,
            baptisedBy = request.baptisedBy,
            sponsor1 = request.sponsor1,
            sponsor2 = request.sponsor2,
            registerBookNo = request.registerBookNo,
            registerPageNo = request.registerPageNo,
            preparedBy = request.preparedBy,
            parishPriest = request.parishPriest
        )

        return baptismRepository.save(baptism).toResponse()
    }

    fun update(id: Long, request: BaptismRequest): BaptismResponse {
        val existing = baptismRepository.findById(id)
            .filter { !it.isDeleted }
            .orElseThrow { ResourceNotFoundException("Baptismal record not found.") }

        val updated = existing.copy(
            fatherName = request.fatherName,
            motherName = request.motherName,
            baptisedDate = request.baptisedDate,
            baptisedBy = request.baptisedBy,
            sponsor1 = request.sponsor1,
            sponsor2 = request.sponsor2,
            registerBookNo = request.registerBookNo,
            registerPageNo = request.registerPageNo,
            preparedBy = request.preparedBy,
            parishPriest = request.parishPriest
        )
        return baptismRepository.save(updated).toResponse()
    }

    fun delete(id: Long) {
        val existing = baptismRepository.findById(id)
            .filter { !it.isDeleted }
            .orElseThrow { ResourceNotFoundException("Baptismal record not found.") }
        val deleted = existing.copy(
            isDeleted = true,
            updateDate = LocalDateTime.now()
        )
        baptismRepository.save(deleted)
    }
}