package com.ralphmarondev.registry.mapper

import com.ralphmarondev.registry.dto.RegisterResponse
import com.ralphmarondev.registry.entity.Account

fun Account.toResponse() = RegisterResponse(
    id = id,
    username = username,
    role = role.name
)