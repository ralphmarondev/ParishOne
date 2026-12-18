package com.ralphmarondev.registry.repository

import com.ralphmarondev.registry.entity.Baptism
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BaptismRepository : JpaRepository<Baptism, Long> {
    fun findByMemberId(memberId: Long): Baptism?
}