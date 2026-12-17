package com.ralphmarondev.registry.repository

import com.ralphmarondev.registry.entity.Family
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface FamilyRepository : JpaRepository<Family, Long> {
    fun findByCode(familyCode: String): Family?
    fun findFirstByCodeStartingWithOrderByCodeDesc(prefix: String): Family?

    fun countByIsDeletedFalse(): Long

    fun findAllByIsDeletedFalseAndCreateDateGreaterThanEqualAndCreateDateLessThan(
        start: LocalDateTime,
        end: LocalDateTime
    ): List<Family>

    fun findTop5ByIsDeletedFalseOrderByCreateDateDesc(): List<Family>
}