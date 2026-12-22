package com.equisoft.taxca.taxes

import com.equisoft.taxca.misc.Jurisdiction
import com.equisoft.taxca.utils.roundToPrecision
import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertEquals

// Ported from src/taxes/tests/income-tax.spec.ts ("getTaxAMount" suite).
class IncomeTaxTest {
    @Test
    fun refundableCreditsCanMakeJurisdictionTaxNegative() {
        val income = 100000.0
        val provincialWithoutRefundableCredits = getProvincialTaxAmount(
            Jurisdiction.ON,
            income,
            nonRefundableTaxCredits = 100000.0,
        )
        val federalWithoutRefundableCredits = getFederalTaxAmount(
            Jurisdiction.ON,
            income,
            nonRefundableTaxCredits = 100000.0,
        )
        val provincial = getProvincialTaxAmount(
            Jurisdiction.ON,
            income,
            nonRefundableTaxCredits = 0.0,
            refundableTaxCredits = 100000.0,
        )
        val federal = getFederalTaxAmount(
            Jurisdiction.ON,
            income,
            nonRefundableTaxCredits = 0.0,
            refundableTaxCredits = 100000.0,
        )

        assertEquals(0.0, provincialWithoutRefundableCredits)
        assertEquals(0.0, federalWithoutRefundableCredits)
        assertEquals(true, provincial < 0.0)
        assertEquals(true, federal < 0.0)
    }

    @Test
    fun totalTaxKeepsJurisdictionsIsolated() {
        val income = 100000.0

        val provincialNegative = getTotalTaxAmount(
            Jurisdiction.ON,
            income,
            0.0,
            0.0,
            provincialNonRefundableTaxCredits = 0.0,
            federalNonRefundableTaxCredits = 0.0,
            provincialRefundableTaxCredits = 100000.0,
            federalRefundableTaxCredits = 0.0,
        )
        val federalNegative = getTotalTaxAmount(
            Jurisdiction.ON,
            income,
            0.0,
            0.0,
            provincialNonRefundableTaxCredits = 0.0,
            federalNonRefundableTaxCredits = 0.0,
            provincialRefundableTaxCredits = 0.0,
            federalRefundableTaxCredits = 100000.0,
        )

        assertEquals(getFederalTaxAmount(Jurisdiction.ON, income), provincialNegative)
        assertEquals(getProvincialTaxAmount(Jurisdiction.ON, income), federalNegative)
    }

    @Test
    fun refundableCreditDefaultsToZero() {
        val provincial = getProvincialTaxAmount(Jurisdiction.ON, 100000.0)
        val federal = getFederalTaxAmount(Jurisdiction.ON, 100000.0)

        assertEquals(provincial, getProvincialTaxAmount(Jurisdiction.ON, 100000.0, 0.0, 0.0, 0.0, 0.0))
        assertEquals(federal, getFederalTaxAmount(Jurisdiction.ON, 100000.0, 0.0, 0.0, 0.0, 0.0))
    }

    @Test
    fun effectiveRateAppliesEachCreditUsingQuebecAbatement() {
        val income = 100000.0
        val baseline = 0.25647395375

        assertEquals(baseline, getEffectiveRate(Jurisdiction.QC, income), 1e-12)
        assertEquals(baseline, getEffectiveRate(Jurisdiction.QC, income, 0.0, 0.0, 0.0, 0.0), 1e-12)
        assertEquals(
            baseline - 2000.0 / income,
            getEffectiveRate(Jurisdiction.QC, income, provincialNonRefundableTaxCredits = 2000.0),
            1e-12,
        )
        assertEquals(
            baseline - 835.0 / income,
            getEffectiveRate(Jurisdiction.QC, income, federalNonRefundableTaxCredits = 1000.0),
            1e-12,
        )
        assertEquals(0.22812395375, getEffectiveRate(Jurisdiction.QC, income, 0.0, 0.0, 2000.0, 1000.0), 1e-12)
        assertEquals(
            22812.395375,
            getTotalTaxAmount(
                Jurisdiction.QC,
                income,
                provincialNonRefundableTaxCredits = 2000.0,
                federalNonRefundableTaxCredits = 1000.0,
            ),
            1e-8,
        )
    }

    @Test
    fun effectiveRateAppliesOntarioCreditAfterSurtax() {
        val income = 207000.0
        val baselineFederal = getFederalTaxAmount(Jurisdiction.ON, income)
        val rate = getEffectiveRate(Jurisdiction.ON, income, provincialNonRefundableTaxCredits = 2000.0)

        assertEquals((25233.06376 - 2000.0 + baselineFederal) / income, rate, 1e-12)
    }

    @Test
    fun effectiveRateCapsEachJurisdictionSeparately() {
        val income = 100000.0
        assertEquals(
            12017.925375 / income,
            getEffectiveRate(Jurisdiction.QC, income, provincialNonRefundableTaxCredits = 20000.0),
            1e-12,
        )
        assertEquals(
            13629.47 / income,
            getEffectiveRate(Jurisdiction.QC, income, federalNonRefundableTaxCredits = 20000.0),
            1e-12,
        )
        assertEquals(0.0, getEffectiveRate(Jurisdiction.QC, income, 0.0, 0.0, 20000.0, 20000.0))
    }

    @Test
    fun effectiveRatePreservesInflationAndNonpositiveIncomeBehavior() {
        val province = Jurisdiction.QC
        val income = 100000.0
        val inflationRate = 0.02
        val years = 10.0
        val expected = (
            getProvincialTaxAmount(province, income, inflationRate, years, 2000.0) +
                getFederalTaxAmount(province, income, inflationRate, years, 1000.0)
            ) / income
        assertEquals(expected, getEffectiveRate(province, income, inflationRate, years, 2000.0, 1000.0), 1e-12)
        assertEquals(
            0.0,
            getEffectiveRate(
                province,
                0.0,
                provincialNonRefundableTaxCredits = 2000.0,
                federalNonRefundableTaxCredits = 1000.0,
            ),
        )
        assertEquals(
            0.0,
            getEffectiveRate(
                province,
                -1.0,
                provincialNonRefundableTaxCredits = 2000.0,
                federalNonRefundableTaxCredits = 1000.0,
            ),
        )
    }

    @Test
    fun getProvincialTaxAmountShouldCalculateOperationsInTheRightOrderForOn() {
        val province = Jurisdiction.ON
        val grossIncome = 207000.0
        val inflationRate = 0.021
        val yearsToInflate = 0.0
        val taxCredit = 20700.0
        val baseTaxAmount = getProvincialBaseTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
        )
        val baseCredit = getProvincialBaseCredit(province, inflationRate, yearsToInflate)
        val tax = max(baseTaxAmount - baseCredit, 0.0)
        val surTax = getProvincialSurtaxAmount(province, tax, inflationRate, yearsToInflate)
        val expectedTax = max(tax + surTax - taxCredit, 0.0)

        val provincialTaxAmount = getProvincialTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
            taxCredit,
        )

        assertEquals(expectedTax, provincialTaxAmount)
    }

    @Test
    fun getProvincialTaxAmountShouldCalculateOperationsInTheRightOrderForQc() {
        val province = Jurisdiction.QC
        val grossIncome = 209000.0
        val inflationRate = 0.021
        val yearsToInflate = 0.0
        val taxCredit = 20900.0
        val baseTaxAmount = getProvincialBaseTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
        )
        val baseCredit = getProvincialBaseCredit(province, inflationRate, yearsToInflate)
        val tax = max(baseTaxAmount - baseCredit, 0.0)
        val surTax = getProvincialSurtaxAmount(province, tax, inflationRate, yearsToInflate)
        val expectedTax = max(tax + surTax - taxCredit, 0.0)

        val provincialTaxAmount = getProvincialTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
            taxCredit,
        )

        assertEquals(expectedTax, provincialTaxAmount)
    }

    @Test
    fun getFederalTaxAmountShouldCalculateOperationsInTheRightOrder() {
        val province = Jurisdiction.QC
        val grossIncome = 100000.0
        val inflationRate = 2.1
        val yearsToInflate = 0.0
        val taxCredit = 1000.0
        val federalBaseTaxAmount = getFederalBaseTaxAmount(grossIncome, inflationRate, yearsToInflate)
        val baseCredit = getFederalBaseCredit(grossIncome, inflationRate, yearsToInflate)
        val federalTax = max(federalBaseTaxAmount - baseCredit - taxCredit, 0.0)
        val abatement = getProvincialAbatement(province, federalTax)

        val federalTaxAmount = getFederalTaxAmount(
            province,
            grossIncome,
            inflationRate,
            yearsToInflate,
            taxCredit,
        )

        assertEquals(federalTax - abatement, federalTaxAmount)
    }

    @Test
    fun getFederalBasePersonalAmountShouldReturnExpectedBpaForIncome() {
        val cases = listOf(
            Pair(60000.0, 16452.00),
            Pair(150000.0, 16452.00),
            Pair(181440.0, 16452.00),
            Pair(210000.0, 15850.34),
            Pair(221435.0, 15609.45),
            Pair(258482.0, 14829.00),
            Pair(300000.0, 14829.00),
        )
        for ((grossIncome, expectedBPA) in cases) {
            val bpa = getFederalBasicPersonalAmount(grossIncome, 0.0, 0.0)
            assertEquals(expectedBPA, roundToPrecision(bpa, 2), "should return BPA=$expectedBPA for income $grossIncome")
        }
    }

    @Test
    fun getFederalBaseCreditShouldReturnExpectedCreditForIncome() {
        val cases = listOf(
            Pair(60000.0, 2303.28),
            Pair(150000.0, 2303.28),
            Pair(181440.0, 2303.28),
            Pair(210000.0, 2219.05),
            Pair(221435.0, 2185.32),
            Pair(258482.0, 2076.06),
            Pair(300000.0, 2076.06),
        )
        for ((grossIncome, expectedCredit) in cases) {
            val credit = getFederalBaseCredit(grossIncome, 0.0, 0.0)
            assertEquals(
                expectedCredit,
                roundToPrecision(credit, 2),
                "should return credit=$expectedCredit for income $grossIncome",
            )
        }
    }
}
