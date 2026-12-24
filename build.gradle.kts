import org.gradle.api.publish.maven.tasks.AbstractPublishToMaven

plugins {
    kotlin("multiplatform") version "2.3.21"
    `maven-publish`
}

group = "com.equisoft"
version = project.findProperty("application.version")?.toString() ?: "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(17)

    jvm()

    js {
        nodejs()
        useCommonJs()
        binaries.library()
        generateTypeScriptDefinitions()
    }

    sourceSets {
        all {
            languageSettings.optIn("kotlin.js.ExperimentalJsExport")
        }
        commonMain {
            dependencies {
                api("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")
            }
        }
        commonTest {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}

// Hand-maintained TypeScript declaration overlay (dts/overlay.d.ts, appended) plus
// declaration patches. The facade exports data as PLAIN JS objects (consumers spread and
// mutate them), so the generated d.ts types them `any`; every such const must be mapped
// to its legacy type below — an unmapped `any` const fails the build on purpose, as does
// a patch line the generator no longer emits (drift detection both ways).
val dtsConstTypes = mapOf(
    "province1MaxWithdrawalPct" to "MaxWithdrawalPctByAge",
    "province2MaxWithdrawalPct" to "MaxWithdrawalPctByAge",
    "othersMaxWithdrawalPct" to "MaxWithdrawalPctByAge",
    "federalMaxWithdrawalPct" to "MaxWithdrawalPctByAge",
    "CAPITAL_GAINS_BRACKETS" to "Rate[]",
    "RRIF" to "RegisteredRetirementIncomeFund",
    "PROVINCIAL_CODES" to "{ [key in ProvinceName]: ProvinceCode }",
    "CONSUMER_PRICE_INDEX" to "ConsumerPriceIndex",
    "LIFE_EXPECTANCY" to "CombinedLifeExpectancy",
    "OAS" to "OldAgeSecurity",
    "CPP" to "PublicPensionPlan",
    "QPP" to "PublicPensionPlan",
    "IncomeLevel" to "IncomeLevel",
    "CanadaEducationSavingsGrant" to "SavingsGrant",
    "QuebecEducationSavingsIncentive" to "SavingsGrant",
    "TuitionFees" to "TuitionFees",
    "TAX_BRACKETS" to "TaxBrackets",
    "NON_ELIGIBLE_DIVIDEND" to "DividendTaxCreditRate",
    "ELIGIBLE_DIVIDEND" to "DividendTaxCreditRate",
)

// Exact-line signature patches (legacy signatures; overlay declares the types).
val dtsLinePatches = mapOf(
    "const FEDERAL_CODE: string;"
        to "const FEDERAL_CODE: FederalCode;",
    "export declare function getConversionRules(jurisdiction: string): any;"
        to "export declare function getConversionRules(jurisdiction: string): ConversionRule | null;",
    "export declare function getPublicPensionRequestDateFactor(plan: any, birthDate: Date, requestDate: Date, customReferenceDate?: Nullable<Date>): number;"
        to "export declare function getPublicPensionRequestDateFactor(plan: PublicPensionPlan, birthDate: Date, requestDate: Date, customReferenceDate?: Nullable<Date>): number;",
    "export declare function initializeSavingsGrant(SavingsGrantConfig: SavingsGrantConfigInput): any;"
        to "export declare function initializeSavingsGrant(SavingsGrantConfig: SavingsGrantConfig): SavingsGrant;",
    "export declare function getTaxAmount(rates: Array<RateInput>, income: number, inflationRate: number, yearsToInflate: number): number;"
        to "export declare function getTaxAmount(rates: Rate[], income: number, inflationRate: number, yearsToInflate: number): number;",
    "export declare function getRate(brackets: Array<RateInput>, grossIncome: number, inflationRate: number, yearsToInflate: number): number;"
        to "export declare function getRate(brackets: Rate[], grossIncome: number, inflationRate: number, yearsToInflate: number): number;",
    "export declare function getTaxRates(code: string): any;"
        to "export declare function getTaxRates(code: string): Rate[];",
    "export declare function getFederalTaxRates(): any;"
        to "export declare function getFederalTaxRates(): Rate[];",
)

// The overlay declares `export declare enum IncomeLevelType` (value + type), so the
// generated any-const must be removed rather than retyped.
val dtsDeletedLines = listOf(
    "export declare const IncomeLevelType: any;",
)

tasks.named("jsNodeProductionLibraryDistribution") {
    inputs.file("dts/overlay.d.ts")
    doLast {
        val dts = layout.buildDirectory.file("dist/js/productionLibrary/tax-ca.d.ts").get().asFile
        var content = dts.readText()
        for ((from, into) in dtsLinePatches) {
            require(content.contains(from)) { "d.ts patch target not found (generator drifted?): $from" }
            content = content.replace(from, into)
        }
        for (line in dtsDeletedLines) {
            require(content.contains(line)) { "d.ts deletion target not found (generator drifted?): $line" }
            content = content.replace(line + "\n", "")
        }
        val anyConst = Regex("^export declare const (\\w+): any;$", RegexOption.MULTILINE)
        content = anyConst.replace(content) { m ->
            val name = m.groupValues[1]
            val type = dtsConstTypes[name]
                ?: error("any-typed export '$name' has no entry in dtsConstTypes — type it deliberately")
            "export declare const $name: $type;"
        }
        require(!content.contains(": any;")) {
            "untyped declarations remain in tax-ca.d.ts:\n" +
                content.lines().filter { it.contains(": any;") }.joinToString("\n")
        }
        dts.writeText(content + "\n" + file("dts/overlay.d.ts").readText())
    }
}

val verifyJsExportInventory by tasks.registering {
    dependsOn("jsNodeProductionLibraryDistribution")
    val dtsFile = layout.buildDirectory.file("dist/js/productionLibrary/tax-ca.d.ts")
    val inventoryFile = layout.projectDirectory.file("docs/kmp-migration/js-export-inventory.txt")
    val objectMethodInventoryFile = layout.projectDirectory.file("docs/kmp-migration/js-object-method-inventory.txt")
    inputs.file(inventoryFile)
    inputs.file(objectMethodInventoryFile)
    inputs.file(dtsFile)
    doLast {
        val declarations = dtsFile.get().asFile.readText()
        val missing = inventoryFile.asFile.readLines()
            .map(String::trim)
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .filter { name ->
                !Regex("""\b(?:(?:export declare )?(?:const|function|enum))\s+${Regex.escape(name)}\b""")
                    .containsMatchIn(declarations)
            }
        require(missing.isEmpty()) {
            "The new JS contract removed legacy exports: ${missing.joinToString(", ")}"
        }
    }
}

tasks.named("build") {
    dependsOn(verifyJsExportInventory)
}

// Assemble the npm payload into dist/: the shipped @equisoft/tax-ca package keeps its
// root package.json identity (name, license, README) and the existing CI publish flow;
// only dist/ contents switch from tsc output to the Kotlin/JS build.
val assembleNpmDist by tasks.registering(Copy::class) {
    dependsOn("jsNodeProductionLibraryDistribution")
    from(layout.buildDirectory.dir("dist/js/productionLibrary")) {
        exclude("package.json") // root package.json is the package identity
    }
    into(layout.projectDirectory.dir("dist"))
    doLast {
        val dist = layout.projectDirectory.dir("dist").asFile
        dist.resolve("index.js").writeText(
            """
            const api = require('./tax-ca.js');
            module.exports = Object.assign(api, api.com.equisoft.taxca.utils, api.com.equisoft.taxca.investments, api.com.equisoft.taxca.investments.resp, api.com.equisoft.taxca.pension, api.com.equisoft.taxca.misc, api.com.equisoft.taxca.taxes, api.com.equisoft.taxca.taxes.credits);
            """.trimIndent() + "\n",
        )
        dist.resolve("index.d.ts").writeText(
            """
            import { com } from './tax-ca';
            export * from './tax-ca';
            export import clamp = com.equisoft.taxca.utils.clamp;
            export import roundToPrecision = com.equisoft.taxca.utils.roundToPrecision;
            export import getCapitalGainsTaxableAmount = com.equisoft.taxca.investments.getCapitalGainsTaxableAmount;
            export import getMinimumWithdrawalPercentage = com.equisoft.taxca.investments.getMinimumWithdrawalPercentage;
            export import RRSP = com.equisoft.taxca.investments.RRSP;
            export import TFSA = com.equisoft.taxca.investments.TFSA;
            export import DEFINED_BENEFIT = com.equisoft.taxca.pension.DEFINED_BENEFIT;
            export import MONEY_PURCHASE = com.equisoft.taxca.pension.MONEY_PURCHASE;
            export import SPP = com.equisoft.taxca.pension.SPP;
            export import MAX_CONVERSION_AGE = com.equisoft.taxca.investments.MAX_CONVERSION_AGE;
            export import FEDERAL_CODE = com.equisoft.taxca.misc.FEDERAL_CODE;
            export import RESP = com.equisoft.taxca.investments.resp.RESP;
            export import Beneficiary = com.equisoft.taxca.investments.resp.Beneficiary;
            export import CanadaLearningBond = com.equisoft.taxca.investments.resp.CanadaLearningBond;
            export import BritishColumbiaTrainingAndEducationSavingsGrant = com.equisoft.taxca.investments.resp.BritishColumbiaTrainingAndEducationSavingsGrant;
            export import getFederalBaseTaxAmount = com.equisoft.taxca.taxes.getFederalBaseTaxAmount;
            export import getFederalTaxCreditRate = com.equisoft.taxca.taxes.getFederalTaxCreditRate;
            export import getFederalBasicPersonalAmount = com.equisoft.taxca.taxes.getFederalBasicPersonalAmount;
            export import getFederalBaseCredit = com.equisoft.taxca.taxes.getFederalBaseCredit;
            export import EI = com.equisoft.taxca.taxes.EI;
            export import QPIP = com.equisoft.taxca.taxes.QPIP;
            export import SENIOR_ASSISTANCE = com.equisoft.taxca.taxes.credits.SENIOR_ASSISTANCE;
            export import IPF = com.equisoft.taxca.misc.IPF;
            export import PPP_INCREASE_FACTOR = com.equisoft.taxca.misc.PPP_INCREASE_FACTOR;
            """.trimIndent() + "\n",
        )
        // Deep-import shim: fna-engine imports @equisoft/tax-ca/dist/misc/code-types
        // (18 call sites) — keep that path alive (decision D5).
        val misc = dist.resolve("misc").apply { mkdirs() }
        misc.resolve("code-types.js").writeText("module.exports = require('../index.js');\n")
        misc.resolve("code-types.d.ts").writeText(
            "export { PROVINCIAL_CODES, FEDERAL_CODE } from '../index';\n" +
                "export type { ProvinceCode, FederalCode, FederalName, ProvinceName, ByProvince, ByJurisdiction } from '../index';\n",
        )
    }
}

publishing {
    publications.named<MavenPublication>("jvm") {
        artifactId = "tax-ca"
    }
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("tax-ca")
            description.set("Canadian tax data and calculation functions.")
            url.set("https://github.com/kronostechnologies/tax-ca")
            licenses {
                license {
                    name.set("LGPL-3.0-only")
                    url.set("https://www.gnu.org/licenses/lgpl-3.0.html")
                }
            }
        }
    }
    repositories {
        maven {
            name = "equisoft-tax-ca"
            url = uri("https://maven.pkg.github.com/kronostechnologies/tax-ca")
            credentials {
                username = project.findProperty("gpr.write.user")?.toString()
                    ?: System.getenv("GPR_USER")
                password = project.findProperty("gpr.write.key")?.toString()
                    ?: System.getenv("GPR_KEY")
            }
        }
    }
}

tasks.withType<AbstractPublishToMaven>().configureEach {
    onlyIf("Only the JVM artifact is published to Maven") {
        publication.name == "jvm"
    }
}

tasks.register("publishTaxCa") {
    group = "publishing"
    description = "Publishes the JVM tax-ca artifact to GitHub Packages."
    dependsOn("publishJvmPublicationToEquisoft-tax-caRepository")
}
