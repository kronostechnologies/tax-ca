# Next-version migration guide

This release keeps the historical npm contract while the implementation moves toward
Kotlin Multiplatform. The compatibility boundary may be removed only after every
legacy export has a verified replacement.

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

No export is intentionally removed. Data objects, function names, object methods,
default parameters, null semantics, and the legacy UTC/date behavior must remain
compatible unless a later issue explicitly approves a breaking change.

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
3. Keep mutations and method spies for legacy object behavior until a separate,
   explicitly approved breaking change is released.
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

No intentional signature, property shape, import path, or JS/JVM behavior
change is included in this migration. Any later breaking change must add an
old/new entry here before it can ship.
