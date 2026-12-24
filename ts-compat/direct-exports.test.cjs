const { test } = require('node:test');
const assert = require('node:assert/strict');
const api = require('../dist');

test('root functions are the common Kotlin exports', () => {
    assert.equal(api.clamp, api.com.equisoft.taxca.utils.clamp);
    assert.equal(api.getCapitalGainsTaxableAmount, api.com.equisoft.taxca.investments.getCapitalGainsTaxableAmount);
    assert.equal(api.getFederalTaxCreditRate, api.com.equisoft.taxca.taxes.getFederalTaxCreditRate);
    assert.equal(api.clamp(12, 0, 10), 10);
    assert.equal(api.roundToPrecision(-1.5), -1);
    assert.equal(api.getCapitalGainsTaxableAmount(1000), 500);
    assert.equal(api.getMinimumWithdrawalPercentage(75), 0.0582);
});

test('direct Kotlin data exports retain values and RESP method defaults', () => {
    assert.equal(api.RRSP.maxContribution, 33810);
    assert.equal(api.RRSP.conversionAge.max, 71);
    assert.equal(api.TFSA.maxContribution, 7000);
    assert.equal(api.DEFINED_BENEFIT.maxContribution, 3932.22);
    assert.equal(api.MONEY_PURCHASE.maxContribution, 35390);
    assert.equal(api.SPP.minAge, 55);
    assert.equal(api.RESP.maxContribution, 50000);
    assert.equal(api.Beneficiary.maxAge, 35);
    assert.equal(api.EI.maxInsurableEarnings, 68900);
    assert.equal(api.QPIP.premiumRates.selfEmployed, 0.00764);
    assert.equal(api.SENIOR_ASSISTANCE.reductionThreshold.withSpouse, 47655);
    assert.equal(api.IPF.returnRates.foreignDevelopedMarketEquities, 0.066);
    assert.equal(api.PPP_INCREASE_FACTOR.firstYear, 0.84);
    assert.equal(api.CanadaLearningBond.getTotalForAYear(0), 100);
    assert.equal(api.CanadaLearningBond.getTotalForAYear(0, 0, true), 500);
    assert.equal(api.BritishColumbiaTrainingAndEducationSavingsGrant.getTotalForAYear(6), 1200);
});

test('direct federal calculations use common tax data instead of facade mutations', () => {
    const bracket = api.TAX_BRACKETS.CA;
    const original = bracket.TAX_CREDIT_RATE;
    const expected = api.getFederalTaxCreditRate();
    try {
        bracket.TAX_CREDIT_RATE = 0;
        assert.equal(api.getFederalTaxCreditRate(), expected);
        assert.equal(api.getFederalBaseCredit(0, 0, 0), api.getFederalBasicPersonalAmount(0, 0, 0) * expected);
    } finally {
        bracket.TAX_CREDIT_RATE = original;
    }
});
