/*
Sources
    https://www.canada.ca/en/employment-social-development/news/2026/09/canada-employment-insurance-commission-confirms-2027-employment-insurance-premium-rate.html

Notes
    The URL is based on a specific year.

Revised
    2026-12-18
 */
package com.equisoft.taxca.taxes

data class PremiumRate(
    val ca: Double,
    val qc: Double,
)

data class EmploymentInsurance(
    val maxInsurableEarnings: Double,
    val premiumRates: PremiumRate,
)

val Ei: EmploymentInsurance = EmploymentInsurance(
    maxInsurableEarnings = 70800.0,
    premiumRates = PremiumRate(
        ca = 0.0164,
        qc = 0.0129,
    ),
)
