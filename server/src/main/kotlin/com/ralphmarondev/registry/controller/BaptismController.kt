package com.ralphmarondev.registry.controller

import com.ralphmarondev.registry.dto.BaptismRequest
import com.ralphmarondev.registry.dto.BaptismResponse
import com.ralphmarondev.registry.service.BaptismService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("baptism/")
class BaptismController(
    private val baptismService: BaptismService
) {
    @GetMapping
    fun getAll(): ResponseEntity<List<BaptismResponse>> {
        return ResponseEntity.ok(baptismService.getAll())
    }

    @GetMapping("{id}/")
    fun getById(@PathVariable id: Long): ResponseEntity<BaptismResponse> {
        return ResponseEntity.ok(baptismService.getById(id))
    }

    @GetMapping("member/{memberId}/")
    fun getByMemberId(@PathVariable memberId: Long): ResponseEntity<BaptismResponse> {
        return ResponseEntity.ok(baptismService.getByMemberId(memberId))
    }

    @PostMapping
    fun create(@RequestBody request: BaptismRequest): ResponseEntity<BaptismResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(baptismService.create(request))
    }

    @PutMapping("{id}/")
    fun update(
        @PathVariable id: Long,
        @RequestBody request: BaptismRequest
    ): ResponseEntity<BaptismResponse> {
        return ResponseEntity.ok(baptismService.update(id, request))
    }

    @DeleteMapping("{id}/")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        baptismService.delete(id)
        return ResponseEntity.noContent().build()
    }
}