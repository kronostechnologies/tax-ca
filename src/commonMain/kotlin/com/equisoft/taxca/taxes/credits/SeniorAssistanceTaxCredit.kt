/*
Sources
    https://www.quebec.ca/gouvernement/ministeres-organismes/finances/publications#c321883

Revised
    2026-12-14
*/
package com.equisoft.taxca.taxes.credits

import kotlin.js.JsExport
import kotlin.js.JsName

@JsExport
data class SeniorAssistanceReductionThreshold(
    val withSpouse: Double,
    val withoutSpouse: Double,
)

@JsExport
data class SeniorAssistanceTaxCredit(
    val maximumAmount: Double,
    val reductionThreshold: SeniorAssistanceReductionThreshold,
    val reductionRate: Double,
    val eligibilityAge: Int,
)

@JsExport
@JsName("SENIOR_ASSISTANCE")
val SeniorAssistance: SeniorAssistanceTaxCredit = SeniorAssistanceTaxCredit(
    maximumAmount = 2000.0,
    reductionThreshold = SeniorAssistanceReductionThreshold(
        withSpouse = 47655.0,
        withoutSpouse = 29300.0,
    ),
    reductionRate = 0.0558,
    eligibilityAge = 70,
)
