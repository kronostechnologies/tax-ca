/*
Sources
    https://www.taxtips.ca/nrcredits/tax-credits-2026.htm

Revised
    2026-12-23
*/
package com.equisoft.taxca.taxes.credits

import com.equisoft.taxca.misc.Jurisdiction

data class AgeAmountTaxCreditParameters(
    val eligibleAmount: Double,
    val reductionThreshold: Double,
    val reductionRate: Double,
    val taxCreditRate: Double,
    val maximumCredit: Double,
)

data class AgeAmountTaxCreditConfiguration(
    val eligibilityAge: Int,
    val federal: AgeAmountTaxCreditParameters,
    val federalWithQuebecAbatement: AgeAmountTaxCreditParameters,
    val provincial: Map<Jurisdiction, AgeAmountTaxCreditParameters>,
)

val AgeAmountTaxCredits = AgeAmountTaxCreditConfiguration(
    eligibilityAge = 65,
    federal = AgeAmountTaxCreditParameters(
        eligibleAmount = 9208.0,
        reductionThreshold = 46432.0,
        reductionRate = 0.15,
        taxCreditRate = 0.14,
        maximumCredit = 1289.0,
    ),
    federalWithQuebecAbatement = AgeAmountTaxCreditParameters(
        eligibleAmount = 9208.0,
        reductionThreshold = 46432.0,
        reductionRate = 0.15,
        taxCreditRate = 0.1169,
        maximumCredit = 1076.0,
    ),
    provincial = mapOf(
        Jurisdiction.AB to AgeAmountTaxCreditParameters(6345.0, 47234.0, 0.15, 0.08, 508.0),
        Jurisdiction.BC to AgeAmountTaxCreditParameters(5927.0, 44119.0, 0.15, 0.056, 332.0),
        Jurisdiction.MB to AgeAmountTaxCreditParameters(3728.0, 27749.0, 0.15, 0.108, 403.0),
        Jurisdiction.NB to AgeAmountTaxCreditParameters(6158.0, 45844.0, 0.15, 0.094, 579.0),
        Jurisdiction.NL to AgeAmountTaxCreditParameters(7142.0, 39138.0, 0.15, 0.087, 621.0),
        Jurisdiction.NS to AgeAmountTaxCreditParameters(5826.0, 30828.0, 0.15, 0.0879, 512.0),
        Jurisdiction.PE to AgeAmountTaxCreditParameters(6510.0, 36600.0, 0.15, 0.095, 618.0),
        Jurisdiction.ON to AgeAmountTaxCreditParameters(6342.0, 47210.0, 0.15, 0.0505, 320.0),
        Jurisdiction.QC to AgeAmountTaxCreditParameters(3986.0, 42955.0, 0.1875, 0.14, 558.0),
        Jurisdiction.SK to AgeAmountTaxCreditParameters(5901.0, 43927.0, 0.15, 0.105, 620.0),
        Jurisdiction.NT to AgeAmountTaxCreditParameters(8902.0, 46432.0, 0.15, 0.059, 525.0),
        Jurisdiction.NU to AgeAmountTaxCreditParameters(12550.0, 46432.0, 0.15, 0.04, 502.0),
        Jurisdiction.YT to AgeAmountTaxCreditParameters(9208.0, 46432.0, 0.15, 0.064, 589.0),
    ),
)
