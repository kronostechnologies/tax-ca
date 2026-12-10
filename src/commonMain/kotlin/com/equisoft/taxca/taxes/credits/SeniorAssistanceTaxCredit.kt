/*
Sources
    https://www.quebec.ca/gouvernement/ministeres-organismes/finances/publications#c321883

Revised
    2026-12-09
*/
package com.equisoft.taxca.taxes.taxcredits

object SeniorAssistanceTaxCredit {
    data class ReductionThreshold(
        val withSpouse: Double,
        val withoutSpouse: Double,
    )

    const val maximumAmount: Double = 2000.0
    val reductionThreshold: ReductionThreshold = ReductionThreshold(
        withSpouse = 46200.0,
        withoutSpouse = 28405.0,
    )
    const val reductionRate: Double = 0.0547
    const val eligibilityAge: Int = 70
}
