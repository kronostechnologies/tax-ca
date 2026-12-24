package com.equisoft.taxca.investments.resp

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
data class RegisteredEducationSavingsPlan(
    val maxContribution: Double,
)

@JsExport
@JsName("RESP")
val Resp: RegisteredEducationSavingsPlan = RegisteredEducationSavingsPlan(
    maxContribution = 50000.0,
)
