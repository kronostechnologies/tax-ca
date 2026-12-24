/*
Sources
    https://www.canada.ca/en/revenue-agency/services/tax/registered-plans-administrators/pspa/mp-rrsp-dpsp-tfsa-limits-ympe.html

Note
    Must use RRSP dollar limit and not DB limit

Revised
    2025-12-22
*/

package com.equisoft.taxca.investments

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
data class ConversionAge(
    val min: Int,
    val max: Int,
)

@JsExport
data class RegisteredRetirementSavingsPlan(
    val conversionAge: ConversionAge,
    val maxContribution: Double,
)

@JsExport
@JsName("RRSP")
val Rrsp: RegisteredRetirementSavingsPlan = RegisteredRetirementSavingsPlan(
    conversionAge = ConversionAge(
        min = 0,
        max = 71,
    ),
    maxContribution = 33810.0,
)
