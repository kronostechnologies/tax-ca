/*
Sources
    https://www.canada.ca/en/revenue-agency/services/tax/registered-plans-administrators/pspa/mp-rrsp-dpsp-tfsa-limits-ympe.html
    https://www.canada.ca/en/revenue-agency/services/tax/businesses/topics/payroll/payroll-deductions-contributions/canada-pension-plan-cpp/cpp-contribution-rates-maximums-exemptions.html
    https://www.canada.ca/en/services/benefits/publicpensions/cpp/payment-amounts.html
    https://www.canada.ca/en/services/benefits/publicpensions/cpp/receive-benefits/consumer-price-index.html
    https://www.canada.ca/en/employment-social-development/programs/pensions/pension/statistics/2024-quarterly-january-march.html
    https://www.canada.ca/en/employment-social-development/programs/pensions/pension/statistics/2025-quarterly-january-march.html
    Decomissionned https://www.canada.ca/en/services/benefits/publicpensions/cpp/old-age-security/cpp-price.html

Revised
    2026-12-18
*/

package com.equisoft.taxca.pension

import com.equisoft.taxca.utils.roundToPrecision
import kotlin.math.max
import kotlin.math.min
import kotlinx.datetime.LocalDate
import kotlinx.datetime.monthsUntil

val Cpp: PublicPensionPlan = PublicPensionPlan(
    pensionableEarnings = PensionableEarnings(
        basicExemption = 3500.0,
        // Year's maximum pensionable earnings (YMPE)
        ympe = 76700.0,
        // Average YMPE of the last 5 year (including current year)
        ympeAvg5 = 71540.0,
        // Year's additional maximum pensionable earnings (YAMPE)
        yampe = 87400.0,
        // Year's additional maximum pensionable earnings (YAMPE) of the last 5 year (including current year)
        // YMPE growth factor of a specific year is used to project YAMPE of that specific year + rounded,
        // to stay conservative in our projections.
        // 2026 five-year average retained; the projected 2023 component is not documented.
        yampeAvg5 = 75985.0,
    ),
    contributionRates = ContributionRates(
        base = 0.0575,
        enhancementStep2 = 0.04,
    ),
    deathBenefit = DeathBenefit(rate = 0.5),
    defaultReferenceAge = 65,
    flatBenefit = FlatBenefit(
        // Survivors' benefits
        orphan = 3693.72,
        // Disability benefits
        disability = 20894.40,
        // Surviving spouse's pension
        under45 = 9642.48,
        under45WithChild = 9642.48,
        under45Disabled = 9642.48,
        from45To64 = 9642.48,
        over64WithoutPension = 10855.08,
    ),
    indexationRateReferences = listOf( // Previous year inflation used as indexation
        2007 to 0.020,
        2008 to 0.022,
        2009 to 0.023,
        2010 to 0.003,
        2011 to 0.018,
        2012 to 0.029,
        2013 to 0.015,
        2014 to 0.009,
        2015 to 0.020,
        2016 to 0.011,
        2017 to 0.014,
        2018 to 0.016,
        2019 to 0.023,
        2020 to 0.019,
        2021 to 0.010,
        2022 to 0.027,
        2023 to 0.065,
        2024 to 0.044,
        2025 to 0.026,
        2026 to 0.020,
        2027 to 0.027,
    ),
    maxIncome = mapOf(
        1966 to 5000.0,
        1967 to 5000.0,
        1968 to 5100.0,
        1969 to 5200.0,
        1970 to 5300.0,
        1971 to 5400.0,
        1972 to 5500.0,
        1973 to 5900.0,
        1974 to 6600.0,
        1975 to 7400.0,
        1976 to 8300.0,
        1977 to 9300.0,
        1978 to 10400.0,
        1979 to 11700.0,
        1980 to 13100.0,
        1981 to 14700.0,
        1982 to 16500.0,
        1983 to 18500.0,
        1984 to 20800.0,
        1985 to 23400.0,
        1986 to 25800.0,
        1987 to 25900.0,
        1988 to 26500.0,
        1989 to 27700.0,
        1990 to 28900.0,
        1991 to 30500.0,
        1992 to 32200.0,
        1993 to 33400.0,
        1994 to 34400.0,
        1995 to 34900.0,
        1996 to 35400.0,
        1997 to 35800.0,
        1998 to 36900.0,
        1999 to 37400.0,
        2000 to 37600.0,
        2001 to 38300.0,
        2002 to 39100.0,
        2003 to 39900.0,
        2004 to 40500.0,
        2005 to 41100.0,
        2006 to 42100.0,
        2007 to 43700.0,
        2008 to 44900.0,
        2009 to 46300.0,
        2010 to 47200.0,
        2011 to 48300.0,
        2012 to 50100.0,
        2013 to 51100.0,
        2014 to 52500.0,
        2015 to 53600.0,
        2016 to 54900.0,
        2017 to 55300.0,
        2018 to 55900.0,
        2019 to 57400.0,
        2020 to 58700.0,
        2021 to 61600.0,
        2022 to 64900.0,
        2023 to 66600.0,
        2024 to 68500.0,
        2025 to 71300.0,
        2026 to 74600.0,
        2027 to 76700.0,
    ),
    maxPension = MaxPension(
        // The published CPP benefit amounts are for 2026.
        retirement = 18091.80, // Max amount at age 65
        combinedRetirementSurvivor = 18378.72,
        deathBenefit = 2500.0,
    ),
    maxRequestAge = 70,
    minRequestAge = 60,
    monthlyDelay = MonthlyDelay(
        bonus = 0.0070,
        penalty = 0.0060,
    ),
    replacementFactor = 0.25,
    survivorRates = SurvivorRate(
        over64 = 0.6,
        under65 = 0.375,
    ),
    yearsToFullPension = 40.0,
    // The legacy source rounds the CPP average indexation rate to 3 digits.
    averageIndexationRatePrecision = 3,
)

// --- CPP contribution coverage factor ---
// Ported from financial-api (infrastructure/taxca/constants/pension/CanadaPensionPlan.kt)
// as part of the KMP unification; not part of the legacy npm API.

private const val MONTHS_AT_MAJORITY: Int = 216 // 18 yo
private const val CONTRIBUTION_MAX_AGE_IN_MONTHS: Int = 840 // 70 yo
private val CPP_START_DATE: LocalDate = LocalDate(1966, 1, 1) // Start of the Canada Pension Plan
private const val DROP_OUT_RATIO: Double = 0.17
private const val MIN_DENOMINATOR_MONTHS: Int = 120
private const val MONTHS_IN_YEAR: Int = 12
// Mirrors financial-api's BigDecimal scale-10 division; the jvmMain overload reproduces
// the exact BigDecimal pipeline for consumers that compare BigDecimal values.
private const val COVERAGE_PRECISION: Int = 10

fun calculateCppContributionCoverageFactor(
    birthDate: LocalDate,
    pensionStartDate: LocalDate,
    contributionYears: Int?,
): Double {
    if (contributionYears == null) {
        return 1.0
    }

    val monthsToContributionStartDate = max(
        MONTHS_AT_MAJORITY,
        birthDate.monthsUntil(CPP_START_DATE),
    )
    val monthsToContributionEndDate = min(
        CONTRIBUTION_MAX_AGE_IN_MONTHS,
        birthDate.monthsUntil(pensionStartDate),
    )
    val contributionLength = (monthsToContributionEndDate - monthsToContributionStartDate).toDouble()

    // apply a 17% drop-out rate to represent months in life where no contributions are made
    // (studies, unemployment, etc.)
    val generalDropOutDenominator = min(
        DROP_OUT_RATIO * contributionLength,
        contributionLength - MIN_DENOMINATOR_MONTHS,
    )
    val maxContributionMonths = contributionLength - generalDropOutDenominator

    val contributoryMonths = (contributionYears * MONTHS_IN_YEAR).toDouble()

    return roundToPrecision(min(contributoryMonths, maxContributionMonths) / maxContributionMonths, COVERAGE_PRECISION)
}
