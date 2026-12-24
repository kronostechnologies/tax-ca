# Next-version migration guide

Migration is in progress. Some npm exports now use their `commonMain` Kotlin
types directly; other exports still use the JS compatibility boundary.

## Package and version

- npm: `@equisoft/tax-ca`
- Maven: `com.equisoft:tax-ca`
- npm and Maven remain on the same version and are built from the same commit.

## npm compatibility

The package root remains the supported import path:

```typescript
import { CPP, OAS, TAX_BRACKETS, getEffectiveRate } from '@equisoft/tax-ca';
```

The existing deep-import shim remains available:

```typescript
import { PROVINCIAL_CODES, FEDERAL_CODE } from '@equisoft/tax-ca/dist/misc/code-types';
```

No top-level export is intentionally removed. The following data exports have
changed from uppercase plain-object properties to Kotlin data-class properties:

| Export | Before | After |
|---|---|---|
| `DEFINED_BENEFIT` | `MAX_CONTRIBUTION` | `maxContribution` |
| `MONEY_PURCHASE` | `MAX_CONTRIBUTION` | `maxContribution` |
| `SPP` | `MAX_BRIDGE_BENEFIT_AGE`, `MIN_AGE` | `maxBridgeBenefitAge`, `minAge` |
| `RRSP` | `MAX_CONTRIBUTION`, `CONVERSION_AGE.MIN`, `CONVERSION_AGE.MAX` | `maxContribution`, `conversionAge.min`, `conversionAge.max` |
| `TFSA` | `MAX_CONTRIBUTION`, `UNROUNDED_MAX_CONTRIBUTION`, `ROUNDING_FACTOR`, `UPDATE_YEAR` | `maxContribution`, `unroundedMaxContribution`, `roundingFactor`, `updateYear` |
| `RESP` | `MAX_CONTRIBUTION` | `maxContribution` |
| `Beneficiary` | `MAX_AGE` | `maxAge` |
| `CanadaLearningBond` | `OPENING_YEAR_CLB`, `YEARLY_CLB`, `MAX_BENEFICIARY_AGE` | `openingYearClb`, `yearlyClb`, `maxBeneficiaryAge` |
| `BritishColumbiaTrainingAndEducationSavingsGrant` | `BENEFICIARY_AGE_ALLOCATION`, `MAX_GRANT` | `beneficiaryAgeAllocation`, `maxGrant` |
| `EI` | `MAX_INSURABLE_EARNINGS`, `PREMIUM_RATES.CA`, `PREMIUM_RATES.QC` | `maxInsurableEarnings`, `premiumRates.ca`, `premiumRates.qc` |
| `QPIP` | `MAX_INSURABLE_EARNINGS`, `PREMIUM_RATES.SELF_EMPLOYED`, `PREMIUM_RATES.SALARIED` | `maxInsurableEarnings`, `premiumRates.selfEmployed`, `premiumRates.salaried` |
| `SENIOR_ASSISTANCE` | `MAXIMUM_AMOUNT`, `REDUCTION_RATE`, `ELIGIBILITY_AGE`, `REDUCTION_THRESHOLD.WITH_SPOUSE`, `REDUCTION_THRESHOLD.WITHOUT_SPOUSE` | `maximumAmount`, `reductionRate`, `eligibilityAge`, `reductionThreshold.withSpouse`, `reductionThreshold.withoutSpouse` |
| `IPF` | `INFLATION`, `PERFORMANCE_RATE`, `YMPE_GROWTH_RATE`, `BORROWING_RATE`, `RETURN_RATES` | `inflation`, `performanceRate`, `ympeGrowthRate`, `borrowingRate`, `returnRates` |
| `PPP_INCREASE_FACTOR` | `FIRST_YEAR` through `SEVENTH_YEAR` | `firstYear` through `seventhYear` |

For example:

```typescript
// Before
const limit = RRSP.MAX_CONTRIBUTION;
// After
const limit = RRSP.maxContribution;
```

These values are Kotlin class instances rather than plain objects. Their generated
TypeScript types expose readonly properties and Kotlin class methods; object identity,
prototype, type assignability and mutation assumptions may differ. The learning bond
and BC grant methods now live on their class prototypes rather than as own properties.
Consumers should
read the properties rather than mutate or rely on plain-object identity. The Kotlin
data classes can be constructed or copied when a separate value is needed.
`IPF.RETURN_RATES` members also use camelCase. In particular,
`INTL_DEVELOPED_MARKET_EQUITIES` and `FOREIGN_DEVELOPED_MARKET_EQUITIES` both
become `IPF.returnRates.foreignDevelopedMarketEquities`. The remaining members are
`shortTerm`, `fixedIncome`, `canadianEquities`, `usEquities`,
`emergingMarketEquities`, `conservativePortfolio`, `balancedPortfolio` and
`dynamicPortfolio`.

## JVM migration

Common code remains `Double`-based. Maven consumers that require decimal arithmetic
or `java.time` keep the boundary APIs under `com.equisoft.taxca.jvm`.

```kotlin
val baseRate = Cpp.contributionRates.base.toDecimal()
val factor = Cpp.getRequestDateFactor(
    java.time.LocalDate.of(1960, 1, 1),
    java.time.LocalDate.of(2026, 1, 1),
)
```

Existing JVM package names and BigDecimal/java.time overloads are additive
compatibility surfaces. A Kotlin signature or type change must be documented with
its before/after form before it is shipped.

## Migration actions

1. Rebuild against the new package version.
2. Keep npm imports at the package root or the documented deep-import shim.
3. Update property accesses and stop relying on plain-object identity for the
   migrated data exports listed above.
4. JVM consumers should use `com.equisoft.taxca.jvm` for `BigDecimal` and
   `java.time` boundaries.

## Unchanged public contract

The following surfaces require no migration action:

- Package-root npm imports.
- Deep-import `@equisoft/tax-ca/dist/misc/code-types`.
- All legacy top-level function and constant names in
  `js-export-inventory.txt`.
- Legacy methods on `CPP`, `QPP`, `OAS`, RESP grant objects, tuition fees,
  and pension/investment objects in `js-object-method-inventory.txt`.
- BigDecimal conversion through `toDecimal()` and `java.time` overloads in
  `com.equisoft.taxca.jvm`.

Other exports still use the JS compatibility boundary; further changes will need
their own migration entries before the boundary is removed.

`getFederalBaseTaxAmount`, `getFederalTaxCreditRate`,
`getFederalBasicPersonalAmount`, and `getFederalBaseCredit` now use the shared
Kotlin tax data. Mutating the legacy `TAX_BRACKETS` JS object no longer changes
their results.
