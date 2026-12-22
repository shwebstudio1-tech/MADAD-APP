package com.example

import com.example.core.LocationHelper
import com.example.core.PaymentValidationHelper
import com.example.data.model.WithdrawalMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Section2FeaturesUnitTest {

    @Test
    fun findNearestMardanArea_matchesExpectedTowns() {
        val (maltoonArea, maltoonDist) = LocationHelper.findNearestMardanArea(34.1808, 72.0199)
        assertEquals("sheikh_maltoon", maltoonArea.areaId)
        assertTrue(maltoonDist < 0.5)

        val (parHotiArea, parHotiDist) = LocationHelper.findNearestMardanArea(34.2050, 72.0540)
        assertEquals("par_hoti", parHotiArea.areaId)
        assertTrue(parHotiDist < 0.5)

        val (bazaarArea, _) = LocationHelper.findNearestMardanArea(34.1986, 72.0404)
        assertEquals("city_bazaar", bazaarArea.areaId)
    }

    @Test
    fun haversineKm_computesSymmetricDistance() {
        val d1 = LocationHelper.haversineKm(34.1806, 72.0195, 34.2055, 72.0545)
        val d2 = LocationHelper.haversineKm(34.2055, 72.0545, 34.1806, 72.0195)
        assertEquals(d1, d2, 0.0001)
        assertTrue(d1 in 3.0..6.0)
    }

    @Test
    fun bookingPaymentValidation_enforcesTidOnlyOnNonCash() {
        val cod = PaymentValidationHelper.validateBookingPaymentInput("CASH_ON_DELIVERY", "")
        assertTrue(cod.valid)
        assertEquals("CASH", cod.normalizedChannel)

        val invalidJazz = PaymentValidationHelper.validateBookingPaymentInput("JAZZCASH", "123")
        assertFalse(invalidJazz.valid)
        assertEquals("INVALID_TID", invalidJazz.errorKey)

        val validEasy = PaymentValidationHelper.validateBookingPaymentInput("EASYPAISA", "TID-84920144")
        assertTrue(validEasy.valid)
        assertEquals("EASYPAISA", validEasy.normalizedChannel)
        assertEquals("TID-84920144", validEasy.normalizedReference)
    }

    @Test
    fun withdrawalValidation_validatesWalletPhonesAndBankIban() {
        val badTitle = PaymentValidationHelper.validateWithdrawalInput(
            method = WithdrawalMethod.JAZZCASH,
            accountRaw = "03001234567",
            holderTitle = "A",
            bankName = ""
        )
        assertFalse(badTitle.valid)
        assertEquals("INVALID_HOLDER_TITLE", badTitle.errorKey)

        val badWalletPhone = PaymentValidationHelper.validateWithdrawalInput(
            method = WithdrawalMethod.EASYPAISA,
            accountRaw = "12345",
            holderTitle = "Kamran Khan",
            bankName = ""
        )
        assertFalse(badWalletPhone.valid)
        assertEquals("INVALID_WALLET_PHONE", badWalletPhone.errorKey)

        val goodJazz = PaymentValidationHelper.validateWithdrawalInput(
            method = WithdrawalMethod.JAZZCASH,
            accountRaw = "03001234567",
            holderTitle = "Kamran Khan",
            bankName = ""
        )
        assertTrue(goodJazz.valid)
        assertTrue(goodJazz.formattedAccountLabel.contains("+923001234567"))

        val badBank = PaymentValidationHelper.validateWithdrawalInput(
            method = WithdrawalMethod.BANK_TRANSFER,
            accountRaw = "PK36MEZN0002",
            holderTitle = "Kamran Khan",
            bankName = "Meezan Bank"
        )
        assertFalse(badBank.valid)
        assertEquals("INVALID_BANK_ACCOUNT", badBank.errorKey)

        val goodIban = PaymentValidationHelper.validateWithdrawalInput(
            method = WithdrawalMethod.BANK_TRANSFER,
            accountRaw = "PK36 MEZN 0002 1201 0123 4567",
            holderTitle = "Kamran Khan",
            bankName = "Meezan Bank"
        )
        assertTrue(goodIban.valid)
        assertTrue(goodIban.formattedAccountLabel.contains("Meezan Bank"))
        assertTrue(goodIban.formattedAccountLabel.contains("PK36"))
    }
}
