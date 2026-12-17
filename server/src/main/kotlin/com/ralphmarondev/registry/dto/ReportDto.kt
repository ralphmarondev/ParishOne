package com.ralphmarondev.registry.dto

import java.time.LocalDateTime

data class DashboardReportResponse(
    val totalFamilies: Long,
    val totalMembers: Long,
    val totalCertificates: Long,
    val monthlyFamilyRegistrations: List<MonthlyReport>,
    val monthlyCertificates: List<MonthlyReport>,
    val recentActivities: List<RecentActivity>
)

data class MonthlyReport(
    val month: String,
    val count: Long
)

data class RecentActivity(
    val title: String,
    val description: String,
    val date: LocalDateTime,
    val generatedBy: String?,
    val type: String
)