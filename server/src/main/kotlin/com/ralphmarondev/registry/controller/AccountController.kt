package com.ralphmarondev.registry.controller

import com.ralphmarondev.registry.dto.*
import com.ralphmarondev.registry.service.AccountService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("account/")
class AccountController(
    private val accountService: AccountService
) {
    @PostMapping("register/")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<RegisterResponse> {
        val user = accountService.register(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(user)
    }

    @PostMapping("login/")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val response = accountService.login(request)
        return ResponseEntity.ok(response)
    }

    @GetMapping
    fun getAll(): ResponseEntity<List<RegisterResponse>> {
        return ResponseEntity.ok(accountService.getAll())
    }

    @GetMapping("{id}/")
    fun getById(@PathVariable("id") id: Long): ResponseEntity<RegisterResponse> {
        return ResponseEntity.ok(accountService.getById(id))
    }

    @PutMapping("change-password/")
    fun changePassword(
        @RequestBody request: ChangePasswordRequest
    ): ResponseEntity<ChangePasswordResponse> {
        return ResponseEntity.ok(accountService.changePassword(request))
    }

    @PutMapping("{id}/")
    fun update(
        @PathVariable("id") id: Long,
        @RequestBody request: RegisterRequest
    ): ResponseEntity<RegisterResponse> {
        return ResponseEntity.ok(accountService.update(id, request))
    }

    @DeleteMapping("{id}/")
    fun delete(@PathVariable("id") id: Long): ResponseEntity<RegisterResponse> {
        return ResponseEntity.ok(accountService.delete(id))
    }
}