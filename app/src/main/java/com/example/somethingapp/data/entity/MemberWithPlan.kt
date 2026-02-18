package com.example.somethingapp.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class MemberWithPlan(
    @Embedded val member: Member,
    @Relation(
        parentColumn = "plan_id",
        entityColumn = "id"
    )
    val plan: Plan?
)
