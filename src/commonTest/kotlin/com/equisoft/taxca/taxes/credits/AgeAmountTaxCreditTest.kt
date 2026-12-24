package com.equisoft.taxca.taxes.credits

import com.equisoft.taxca.misc.Jurisdiction
import kotlin.test.Test
import kotlin.test.assertEquals

class AgeAmountTaxCreditTest {
    @Test
    fun shouldExposeFederalAndQuebecAbatedParametersFor2026() {
        assertEquals(65, AgeAmountTaxCredits.eligibilityAge)
        assertEquals(
            AgeAmountTaxCreditParameters(9208.0, 46432.0, 0.15, 0.14),
            AgeAmountTaxCredits.federal,
        )
        assertEquals(
            AgeAmountTaxCreditParameters(9208.0, 46432.0, 0.15, 0.1169),
            AgeAmountTaxCredits.federalWithQuebecAbatement,
        )
    }

    @Test
    fun shouldExpose2026ParametersForEveryProvinceAndTerritory() {
        assertEquals(Jurisdiction.provinces.toSet(), AgeAmountTaxCredits.provincial.keys)
        assertEquals(
            mapOf(
                Jurisdiction.AB to AgeAmountTaxCreditParameters(6345.0, 47234.0, 0.15, 0.08),
                Jurisdiction.BC to AgeAmountTaxCreditParameters(5927.0, 44119.0, 0.15, 0.056),
                Jurisdiction.MB to AgeAmountTaxCreditParameters(3728.0, 27749.0, 0.15, 0.108),
                Jurisdiction.NB to AgeAmountTaxCreditParameters(6158.0, 45844.0, 0.15, 0.094),
                Jurisdiction.NL to AgeAmountTaxCreditParameters(7142.0, 39138.0, 0.15, 0.087),
                Jurisdiction.NS to AgeAmountTaxCreditParameters(5826.0, 30828.0, 0.15, 0.0879),
                Jurisdiction.PE to AgeAmountTaxCreditParameters(6510.0, 36600.0, 0.15, 0.095),
                Jurisdiction.ON to AgeAmountTaxCreditParameters(6342.0, 47210.0, 0.15, 0.0505),
                Jurisdiction.QC to AgeAmountTaxCreditParameters(3986.0, 42955.0, 0.1875, 0.14),
                Jurisdiction.SK to AgeAmountTaxCreditParameters(5901.0, 43927.0, 0.15, 0.105),
                Jurisdiction.NT to AgeAmountTaxCreditParameters(8902.0, 46432.0, 0.15, 0.059),
                Jurisdiction.NU to AgeAmountTaxCreditParameters(12550.0, 46432.0, 0.15, 0.04),
                Jurisdiction.YT to AgeAmountTaxCreditParameters(9208.0, 46432.0, 0.15, 0.064),
            ),
            AgeAmountTaxCredits.provincial,
        )
    }

    @Test
    fun maximumCreditsShouldMatchThe2026Table() {
        assertEquals(1289.0, AgeAmountTaxCredits.federal.maximumCredit)
        assertEquals(1076.0, AgeAmountTaxCredits.federalWithQuebecAbatement.maximumCredit)
        assertEquals(
            mapOf(
                Jurisdiction.AB to 508.0,
                Jurisdiction.BC to 332.0,
                Jurisdiction.MB to 403.0,
                Jurisdiction.NB to 579.0,
                Jurisdiction.NL to 621.0,
                Jurisdiction.NS to 512.0,
                Jurisdiction.PE to 618.0,
                Jurisdiction.ON to 320.0,
                Jurisdiction.QC to 558.0,
                Jurisdiction.SK to 620.0,
                Jurisdiction.NT to 525.0,
                Jurisdiction.NU to 502.0,
                Jurisdiction.YT to 589.0,
            ),
            AgeAmountTaxCredits.provincial.mapValues { (_, parameters) -> parameters.maximumCredit },
        )
    }
}
