/*
Sources
    https://www.canada.ca/en/revenue-agency/services/tax/registered-plans-administrators/pspa/mp-rrsp-dpsp-tfsa-limits-ympe.html

Revised
    2026-12-18
 */

package com.equisoft.taxca.pension

data class DefinedBenefitPensionPlan(
    val maxContribution: Double,
)

val DefinedBenefit: DefinedBenefitPensionPlan = DefinedBenefitPensionPlan(
    maxContribution = 4043.33,
)
