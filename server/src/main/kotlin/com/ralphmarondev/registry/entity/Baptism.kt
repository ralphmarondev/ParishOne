package com.ralphmarondev.registry.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "baptismal_record")
data class Baptism(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    val member: Member,
    @Column(name = "father_name")
    val fatherName: String,
    @Column(name = "mother_name")
    val motherName: String,
    @Column(name = "baptised_date")
    val baptisedDate: LocalDate,
    @Column(name = "baptised_by")
    val baptisedBy: String,
    val sponsor1: String,
    val sponsor2: String,
    @Column(name = "register_book_no")
    val registerBookNo: String,
    @Column(name = "register_page_no")
    val registerPageNo: String,
    @Column(name = "prepared_by")
    val preparedBy: String,
    @Column(name = "parish_priest")
    val parishPriest: String,
    @Column(name = "is_deleted")
    val isDeleted: Boolean = false,
    @Column(name = "create_date")
    val createDate: LocalDateTime = LocalDateTime.now(),
    @Column(name = "update_date")
    val updateDate: LocalDateTime? = null
)