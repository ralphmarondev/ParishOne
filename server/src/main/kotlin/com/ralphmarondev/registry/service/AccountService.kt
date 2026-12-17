package com.ralphmarondev.registry.service

import com.ralphmarondev.registry.config.CurrentUserProvider
import com.ralphmarondev.registry.config.JwtService
import com.ralphmarondev.registry.dto.*
import com.ralphmarondev.registry.entity.Account
import com.ralphmarondev.registry.exception.InvalidCredentialsException
import com.ralphmarondev.registry.exception.PasswordEncodingException
import com.ralphmarondev.registry.exception.ResourceAlreadyExistsException
import com.ralphmarondev.registry.exception.ResourceNotFoundException
import com.ralphmarondev.registry.mapper.toResponse
import com.ralphmarondev.registry.repository.AccountRepository
import com.ralphmarondev.registry.repository.RoleRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class AccountService(
    private val accountRepository: AccountRepository,
    private val roleRepository: RoleRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val currentUserProvider: CurrentUserProvider
) {
    fun getAll(): List<RegisterResponse> {
        return accountRepository.findAll()
            .filter { !it.isDeleted }
            .map { it.toResponse() }
    }

    fun getById(id: Long): RegisterResponse {
        currentUserProvider.checkOwnershipOrRole(id)

        val account = accountRepository.findById(id)
            .filter { !it.isDeleted }
            .orElseThrow { ResourceNotFoundException("Account with id $id not found.") }
        return account.toResponse()
    }

    fun register(request: RegisterRequest): RegisterResponse {
        if (accountRepository.findByUsername(request.username) != null) {
            throw ResourceAlreadyExistsException("Username already taken.")
        }
        val role = roleRepository.findById(request.roleId)
            .orElseThrow { ResourceNotFoundException("Role with id ${request.roleId} not found.") }

        val password = passwordEncoder.encode(request.password)
            ?: throw PasswordEncodingException("Failed to encode password.")

        val account = Account(
            username = request.username,
            password = password,
            role = role
        )
        val saved = accountRepository.save(account)
        return saved.toResponse()
    }

    fun login(request: LoginRequest): LoginResponse {
        val account = accountRepository.findByUsername(request.username)
            ?.takeIf { !it.isDeleted }
            ?: throw InvalidCredentialsException()

        if (!passwordEncoder.matches(request.password, account.password)) {
            throw InvalidCredentialsException()
        }
        val accessToken = jwtService.generateAccessToken(
            userId = account.id,
            username = account.username,
            role = account.role.name
        )
        val refreshToken = jwtService.generateRefreshToken(
            userId = account.id,
            username = account.username
        )
        return LoginResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            username = account.username,
            role = account.role.name,
            id = account.id
        )
    }

    fun update(id: Long, request: RegisterRequest): RegisterResponse {
        currentUserProvider.checkOwnershipOrRole(id)

        val account = accountRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Account with id $id not found.") }

        if (account.username != request.username && accountRepository.findByUsername(request.username) != null) {
            throw ResourceAlreadyExistsException("Username already taken.")
        }
        val role = roleRepository.findById(request.roleId)
            .orElseThrow {
                ResourceNotFoundException("Role with id ${request.roleId} not found.")
            }
        val password = passwordEncoder.encode(request.password)
            ?: throw PasswordEncodingException("Failed to encode password.")

        val updatedAccount = account.copy(
            username = request.username,
            password = password,
            role = role,
            updateDate = LocalDateTime.now()
        )
        return accountRepository.save(updatedAccount).toResponse()
    }

    fun delete(id: Long): RegisterResponse {
        currentUserProvider.checkOwnershipOrRole(id)

        val account = accountRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("Account with id $id not found.") }
        val deletedAccount = account.copy(
            isDeleted = true,
            updateDate = LocalDateTime.now()
        )
        return accountRepository.save(deletedAccount).toResponse()
    }

    fun changePassword(request: ChangePasswordRequest): ChangePasswordResponse {
        val accountId = currentUserProvider.getCurrentUserId()
        val account = accountRepository.findById(accountId)
            .filter { !it.isDeleted }
            .orElseThrow {
                ResourceNotFoundException("Account not found.")
            }

        if (!passwordEncoder.matches(request.currentPassword, account.password)) {
            throw InvalidCredentialsException("Current password is incorrect.")
        }

        if (passwordEncoder.matches(request.newPassword, account.password)) {
            throw IllegalArgumentException("New password must be different from your current password.")
        }

        val updatedPassword = passwordEncoder.encode(request.newPassword)
            ?: throw PasswordEncodingException("Failed to encode password.")
        val updatedAccount = account.copy(
            password = updatedPassword,
            updateDate = LocalDateTime.now()
        )
        accountRepository.save(updatedAccount)
        return ChangePasswordResponse(
            message = "Password updated successfully."
        )
    }
}