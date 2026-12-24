/*
Sources
    https://www.canada.ca/en/treasury-board-secretariat/services/pension-plan/plan-information/retirement-income-sources.html

    NOT USED IN FNA-ENGINE

Last revision
    2024-12-24
*/

package com.equisoft.taxca.pension

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
data class SupplementalPensionPlan(
    val maxBridgeBenefitAge: Int,
    val minAge: Int,
)

@JsExport
@JsName("SPP")
val Spp: SupplementalPensionPlan = SupplementalPensionPlan(
    maxBridgeBenefitAge = 65,
    minAge = 55,
)
