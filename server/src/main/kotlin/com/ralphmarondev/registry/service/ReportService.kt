package com.ralphmarondev.registry.service

import com.ralphmarondev.registry.dto.DashboardReportResponse
import com.ralphmarondev.registry.dto.MonthlyReport
import com.ralphmarondev.registry.dto.RecentActivity
import com.ralphmarondev.registry.repository.CertificateIssuanceRepository
import com.ralphmarondev.registry.repository.FamilyRepository
import com.ralphmarondev.registry.repository.MemberRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.Month
import java.time.Year
import java.time.format.TextStyle
import java.util.*

@Service
@Transactional(readOnly = true)
class ReportService(
    private val familyRepository: FamilyRepository,
    private val memberRepository: MemberRepository,
    private val certificateIssuanceRepository: CertificateIssuanceRepository
) {
    fun getDashboardReport(): DashboardReportResponse {
        val year = Year.now()

        val start = LocalDateTime.of(year.value, 1, 1, 0, 0)
        val end = start.plusYears(1)

        val families = familyRepository
            .findAllByIsDeletedFalseAndCreateDateGreaterThanEqualAndCreateDateLessThan(
                start, end
            )

        val certificates = certificateIssuanceRepository
            .findAllByGeneratedAtGreaterThanEqualAndGeneratedAtLessThan(
                start, end
            )

        return DashboardReportResponse(
            totalFamilies = familyRepository.countByIsDeletedFalse(),
            totalMembers = memberRepository.countByIsDeletedFalse(),
            totalCertificates = certificateIssuanceRepository.count(),
            monthlyFamilyRegistrations = getMonthlyReport(
                families.map { it.createDate }
            ),
            monthlyCertificates = getMonthlyReport(
                certificates.map { it.generatedAt }
            ),
            recentActivities = getRecentActivities()
        )
    }

    private fun getMonthlyReport(
        dates: List<LocalDateTime>
    ): List<MonthlyReport> {
        val counts = dates.groupingBy { it.monthValue }.eachCount()

        return Month.entries.map { month ->
            MonthlyReport(
                month = month.getDisplayName(
                    TextStyle.FULL,
                    Locale.ENGLISH
                ),
                count = counts[month.value]?.toLong() ?: 0L
            )
        }
    }

    private fun getRecentActivities(): List<RecentActivity> {
        val familyActivities = familyRepository
            .findTop5ByIsDeletedFalseOrderByCreateDateDesc()
            .map { family ->
                RecentActivity(
                    title = "New family registered",
                    description = family.name,
                    date = family.createDate,
                    generatedBy = null,
                    type = "FAMILY"
                )
            }

        val memberActivities = memberRepository
            .findTop5ByIsDeletedFalseOrderByCreateDateDesc()
            .map { member ->
                val fullName = listOfNotNull(
                    member.firstName,
                    member.middleName.takeIf { it.isNotBlank() },
                    member.lastName,
                    member.suffix
                ).joinToString(" ")

                RecentActivity(
                    title = "New member added",
                    description = fullName,
                    date = member.createDate,
                    generatedBy = null,
                    type = "MEMBER"
                )
            }

        val certificateActivities = certificateIssuanceRepository
            .findTop5ByOrderByGeneratedAtDesc()
            .map { certificate ->
                RecentActivity(
                    title = "Certificate generated",
                    description = certificate.certificateType.name,
                    date = certificate.generatedAt,
                    generatedBy = certificate.generatedBy.username,
                    type = "CERTIFICATE"
                )
            }

        return (familyActivities + memberActivities + certificateActivities)
            .sortedByDescending { it.date }
            .take(5)
    }
}