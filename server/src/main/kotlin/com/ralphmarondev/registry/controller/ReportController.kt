package com.ralphmarondev.registry.controller

import com.ralphmarondev.registry.dto.DashboardReportResponse
import com.ralphmarondev.registry.service.ReportService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("report/")
class ReportController(
    private val reportService: ReportService
) {
    @GetMapping("dashboard/")
    fun getDashboardReport(): ResponseEntity<DashboardReportResponse> {
        return ResponseEntity.ok(reportService.getDashboardReport())
    }
}