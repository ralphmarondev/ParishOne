package com.ralphmarondev.registry.mapper

import com.ralphmarondev.registry.dto.BaptismResponse
import com.ralphmarondev.registry.entity.Baptism

fun Baptism.toResponse(): BaptismResponse {
    return BaptismResponse(
        id = id,
        member = member.id,
        name = "${member.firstName} ${member.lastName}",
        dateOfBirth = member.dateOfBirth,
        addressOfBirth = member.placeOfBirth,
        fatherName = fatherName,
        motherName = motherName,
        baptisedDate = baptisedDate,
        baptisedBy = baptisedBy,
        sponsor1 = sponsor1,
        sponsor2 = sponsor2,
        registerBookNo = registerBookNo,
        registerPageNo = registerPageNo,
        preparedBy = preparedBy,
        parishPriest = parishPriest
    )
}