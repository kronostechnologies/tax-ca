/*
Sources
    https://www.rqap.gouv.qc.ca/fr/a-propos-du-regime/information-generale/cotisations-et-revenu-maximal-assurable
    https://www.canada.ca/en/revenue-agency/services/forms-publications/payroll/t4127-payroll-deductions-formulas/t4127-jan/t4127-jan-payroll-deductions-formulas-computer-programs.html

Revised
    2026-12-18
*/
package com.equisoft.taxca.taxes

data class PremiumRates(
    val selfEmployed: Double,
    val salaried: Double,
)

data class QuebecParentalInsurancePlan(
    val maxInsurableEarnings: Double,
    val premiumRates: PremiumRates,
)

val Qpip: QuebecParentalInsurancePlan = QuebecParentalInsurancePlan(
    maxInsurableEarnings = 106000.0,
    premiumRates = PremiumRates(
        selfEmployed = 0.00764,
        salaried = 0.0043,
    ),
)
