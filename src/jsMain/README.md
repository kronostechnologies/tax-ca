# jsMain — the npm compatibility boundary

This source set makes the Kotlin build a **drop-in continuation** of the historical
TypeScript package. Files here use the **root package** (no `package` declaration) so
exports land flat at the module root, matching
`import { CPP, getEffectiveRate } from '@equisoft/tax-ca'`.

`DirectExports.kt` exports scalar values and functions directly from Kotlin common
implementations. `*Facade.kt` files remain only for JS-specific adaptation: plain mutable
objects, legacy property names, JS `Date`, object-method dispatch, or types that Kotlin
2.3.21 cannot export directly.

The Gradle build verifies the legacy top-level export inventory from
`docs/kmp-migration/js-export-inventory.txt`. Direct-export migrations must preserve
every listed name and its consumer-facing behavior, or add an explicit, reviewed
entry to `docs/kmp-migration/next-version-migration-guide.md`.

The facade's shape was driven by testing against the real consumers (kronos-fna,
fna-engine) — their test suites revealed usage patterns that value-equality checks
cannot see. These are now hard rules:

## Rules (violations break real consumers)

1. **Exported data objects are plain JS objects** (`@JsExport val X: dynamic` built via
   `js("{}")`), never `@JsExport` class instances. Consumers spread them (`{ ...QPP }`)
   and mutate them in tests (`OAS.MONTHLY_PAYMENT_MAX = 1000`); Kotlin class instances
   keep properties on the prototype as read-only getters and break both *silently*.
2. **Property order matches the legacy build** — consumers enumerate keys, so preserve
   the established property order when changing facade objects.
3. **Methods re-read the object's current property values on every call** (rebuild the
   common data class from the JS object, e.g. `Oas.copy(monthlyPaymentMax = o.MONTHLY_PAYMENT_MAX ...)`)
   so consumer mutations affect computations, like legacy `this.X` reads did. **Income-tax
   amount, total, and effective-rate calculations are the exception:** they delegate to
   `commonMain` tax data and do not observe mutations to exported JS tax data.
4. **Methods dispatch through the object where legacy used `this.method()`**
   (see `OasFacade.kt`): consumer suites `jest.spyOn` individual methods and expect
   internal calls to hit the mock. Where legacy used closure-captured helpers instead
   (RESP savings grants), delegate to common code — mocking must NOT intercept there.
5. **Structured inputs use `external interface`** (no name mangling on plain JS
   objects); **structured outputs are fresh plain objects per call** (legacy
   `structuredClone` semantics — mutating a returned rate must not corrupt the source).
   Except for the delegated income-tax amount, total, and effective-rate calculations,
   functions that legacy read from module state at call time (e.g. tax data readers)
   must read the exported object's *current* state, not a snapshot. This exception does
   not weaken runtime mutation behavior for other JS APIs.
6. **JS `Date` converts at the boundary** via `toLocalDateUtc()` (UTC fields, like the
   legacy code); `now()` keeps the legacy `NODE_ENV === 'test'` frozen-clock hook;
   `resetTime` keeps its legacy *local-time* semantics. `OAS.validateRequestDate`
   uses UTC dates and the same bounds as `OAS.getMonthlyOASAmount`.

## Adding a new export

1. Implement in `commonMain`; add the facade declaration here (plain-object recipe).
2. Type it: entry in `dtsConstTypes`/`dtsLinePatches` in `build.gradle.kts` + interface
   in `dts/overlay.d.ts` ([../../dts/README.md](../../dts/README.md)). An untyped `any`
   export fails the build on purpose.
3. Add consumer-facing usage to `ts-compat/smoke.ts` and run the strict declaration
   check ([../../ts-compat/README.md](../../ts-compat/README.md)).
