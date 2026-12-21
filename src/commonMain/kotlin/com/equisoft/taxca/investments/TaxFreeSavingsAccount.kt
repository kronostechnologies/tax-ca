/*
Sources
    https://www.canada.ca/en/revenue-agency/services/tax/registered-plans-administrators/pspa/mp-rrsp-dpsp-tfsa-limits-ympe.html
    https://www.taxtips.ca/tfsa/tfsa-contribution-rules-and-limits.htm

Revised
    2026-12-18
 */

package com.equisoft.taxca.investments

data class TaxFreeSavingsAccount(
    val maxContribution: Double,
    /**
     * Legacy projection anchor; neither it nor its year has been independently verified.
     */
    val unroundedMaxContribution: Double,
    val roundingFactor: Double,
    val updateYear: Int,
)

val Tfsa: TaxFreeSavingsAccount = TaxFreeSavingsAccount(
    maxContribution = 7500.0,
    unroundedMaxContribution = 6893.0,
    roundingFactor = 500.0,
    updateYear = 2024,
)
