package com.ralphmarondev.registry.mapper

import com.ralphmarondev.registry.dto.FamilyResponse
import com.ralphmarondev.registry.entity.Family

fun Family.toResponse(): FamilyResponse {
    return FamilyResponse(
        id = id,
        code = code,
        name = name,
        blockNumber = blockNumber,
        barangay = barangay.name,
        city = city,
        province = province,
        landline = landline,
        householdNumber = householdNumber,
        createDate = createDate,
        updateDate = updateDate,
        isDeleted = isDeleted
    )
}