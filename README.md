# tax-ca

## Description

The `tax-ca` library contains up-to-date provincial and federal tax data and calculation functions.

We built it so that we would have a single source of truth for taxes data across all of our applications.

The library is implemented in **Kotlin Multiplatform**: a single code base (`src/commonMain`) holds all data and logic, and two artifacts are published from it —

| Ecosystem | Artifact | Consumers |
|---|---|---|
| npm | `@equisoft/tax-ca` | TypeScript/JavaScript applications (fna-engine, kronos-fna, ...) |
| Maven | `com.equisoft:tax-ca` | JVM/Kotlin services (financial-api, ...) |

Both artifacts share the same version number, so one yearly data revision reaches every consumer in a single release.

## Installation & usage — npm (TypeScript / JavaScript)

```
yarn add @equisoft/tax-ca
# or: npm install @equisoft/tax-ca --save
```

All modules are exported flat at the package root, with full TypeScript declarations:

```typescript
import { CPP, OAS, TAX_BRACKETS, getEffectiveRate, ProvinceCode } from '@equisoft/tax-ca';

console.log('OAS maximum age:', OAS.MAX_AGE); // 70
console.log('QC first bracket rate:', TAX_BRACKETS.QC.RATES[0].RATE);

const province: ProvinceCode = 'QC';
const rate = getEffectiveRate(province, 100_000, 0.02, 10);
const rateWithCredits = getEffectiveRate(province, 100_000, 0.02, 10, 2_000, 1_000, 500, 300);
```

The optional credit arguments are provincial and federal non-refundable credits,
followed by provincial and federal refundable credits, in dollars; each defaults to
zero. `getProvincialTaxAmount` and `getFederalTaxAmount` may return negative amounts
when refundable credits exceed the tax remaining after non-refundable credits.
`getTotalTaxAmount` and `getEffectiveRate` floor each jurisdiction's amount at zero
before combining them, so refundable reimbursements do not reduce the other
jurisdiction's tax or make the total tax negative. The total may be zero.

The npm package continues the historical TypeScript library's export names, object
shapes, and function signatures. Exportable Kotlin scalar values and functions are
exported directly; a small JS boundary preserves plain mutable objects, JS `Date`,
object-method dispatch, and deep-import compatibility. TypeScript declarations and
runtime exports are checked against the consumer import surface, while tax data and
calculation behavior are tested in Kotlin.

## Installation & usage — Maven (Kotlin / JVM)

```kotlin
// build.gradle.kts
dependencies {
    implementation("com.equisoft:tax-ca:<version>")
}
```

The JVM API is idiomatic Kotlin — camelCase data classes in `com.equisoft.taxca.*`:

```kotlin
import com.equisoft.taxca.pension.Cpp
import com.equisoft.taxca.pension.Oas
import com.equisoft.taxca.taxes.TaxBrackets

println("OAS maximum age: ${Oas.maxAge}")            // 70
println("CPP base rate: ${Cpp.contributionRates.base}")
```

For services that work in `BigDecimal` and `java.time` (e.g. financial-api), the
`com.equisoft.taxca.jvm` package provides the boundary layer:

```kotlin
import com.equisoft.taxca.jvm.toDecimal
import com.equisoft.taxca.jvm.getRequestDateFactor
import java.time.LocalDate

// Exact decimal literals: BigDecimal("0.0595"), not binary noise
val baseRate = Cpp.contributionRates.base.toDecimal()

// java.time overloads for all date-taking functions
val factor = Cpp.getRequestDateFactor(LocalDate.of(1960, 1, 1), LocalDate.of(2026, 1, 1))
```

Numbers are stored as `Double` in common code (required for bit-for-bit parity with the
historical JavaScript package); `toDecimal()` converts with `BigDecimal.valueOf`
(string-round-trip) semantics so constants come back as exact decimal literals, and
functions with precision-sensitive arithmetic also ship a BigDecimal-exact JVM variant
(e.g. `calculateCppContributionCoverageFactorDecimal`).

> Maven releases are published to GitHub Packages at
> `https://maven.pkg.github.com/kronostechnologies/tax-ca`. Consumers need a GitHub
> token with read access to the package. Only the JVM artifact is published, under
> `com.equisoft:tax-ca`; no multiplatform root or JS Maven artifact is published.
> The JS build is published separately to npm as `@equisoft/tax-ca`.
> For local publishing,
> `./gradlew publishToMavenLocal -Papplication.version=<version>` publishes locally —
> see [docs/kmp-migration/testing-in-consumers.md](docs/kmp-migration/testing-in-consumers.md).

## Versions

The `major` portion of the library version is named according to the year of the dataset it contains. There could be breaking changes (such as modifications to the data structure) in both `major` and `minor` updates.

Updates at the `patch` level are reserved for bug fixes, non-breaking changes and minor improvements.

We suggest you lock the library dependency to the `minor` version and execute exhaustive testing before migrating to a new version to avoid unintentional regression. The npm and Maven artifacts of a given version are built from the same commit and always carry the same data.

## Modules

Data and functions live in `src/commonMain/kotlin/com/equisoft/taxca/`:

```
investments   LifeIncomeFund, LockedInRetirementAccount, NonRegisteredSavingsPlan,
              RegisteredRetirementIncomeFund, RegisteredRetirementSavingsPlan,
              TaxFreeSavingsAccount, resp/ (RESP grants: CESG, CLB, QESI, BCTESG...)
pension       CanadaPensionPlan, QuebecPensionPlan, OldAgeSecurity, PublicPensionPlan,
              DefinedBenefit/MoneyPurchase/Supplemental pension plans
taxes         IncomeTax (all federal/provincial brackets), DividendCredit,
              EmploymentInsurance, QuebecParentalInsurancePlan
misc          CodeTypes (jurisdictions), ConsumerPriceIndex, IpfStats, LifeExpectancy,
              PppIncreaseFactor
utils         date, math, collections helpers
```

Each data file keeps a `Sources` / `Revised` header documenting where the values come
from and when they were last updated.

## Development

This library is maintained by the _Equisoft/plan_ product team in Quebec City, QC, Canada.

We strongly value [inner source](https://en.wikipedia.org/wiki/Inner_source) practices within Equisoft and encourage contributors external to the FNA team to submit issues (including feature requests) and pull requests to the repository.

Build and test everything (JVM + JS targets):

```
./gradlew build          # compile all targets, run the test suite on JVM and Node
yarn build               # assemble the npm package into dist/
yarn compat              # TypeScript consumer-surface check (see below)
```

Yearly data revisions follow the workflow in [src/README.md](src/README.md); update the
affected Kotlin test expectations along with the tax data.

## Documentation map

Focused READMEs live next to what they document:

| Where | What |
|---|---|
| [src/README.md](src/README.md) | Architecture (source sets), commonMain conventions, **yearly data revision workflow** |
| [src/jsMain/README.md](src/jsMain/README.md) | The npm compatibility facade: plain-object rules, mutation/spyOn semantics, adding an export |
| [src/jvmMain/README.md](src/jvmMain/README.md) | **The numeric policy (Double vs BigDecimal)**, `toDecimal()`, BigDecimal-exact variants, java.time overloads |
| [ts-compat/README.md](ts-compat/README.md) | Strict TypeScript check of the npm consumer import surface |
| [dts/README.md](dts/README.md) | The TypeScript declaration overlay and patch mechanism |
| [docs/kmp-migration/README.md](docs/kmp-migration/README.md) | Migration history, decisions (D1–D6), validation summary, open items |
| [docs/kmp-migration/next-version-migration-guide.md](docs/kmp-migration/next-version-migration-guide.md) | Breaking-change inventory and before/after actions for the next npm and Maven migration |

## Release

Versions of this package are built by GitHub Actions.
All you need to do is create a new tag and release using the Github Interface. The
pipeline publishes the npm package and the Maven artifact to GitHub Packages from the
same build.
