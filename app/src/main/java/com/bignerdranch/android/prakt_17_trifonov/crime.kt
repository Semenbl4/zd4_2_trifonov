package com.bignerdranch.android.prakt_17_trifonov

import java.util.UUID
import java.util.Date

data class Crime(
    val id: UUID = UUID.randomUUID(),
    var title: String = "",
    var date: Date = Date(),
    var solved: Boolean = false,
    var suspect: String = "",
    var phone: String = "",
    var category: String = "Административное"
)