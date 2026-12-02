package com.example

import com.example.data.VoiceActionTarget
import com.example.data.VoiceCommandParser
import com.example.model.AppLanguage
import com.example.model.BudgetItem
import com.example.model.CurrencyCode
import com.example.model.PaymentChannel
import com.example.model.SavedItemPreset
import com.example.model.ShopEntryType
import com.example.model.TxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun voiceParser_parsesBanglaExpenseWithMfs() {
        val result = VoiceCommandParser.parse(
            transcript = "৫০০ টাকা বাজার বিকাশে",
            activeCurrency = CurrencyCode.BDT,
            language = AppLanguage.BN
        )
        assertTrue(result.isSuccess)
        val action = result.getOrThrow() as VoiceActionTarget.TransactionAction
        assertEquals(TxType.EXPENSE, action.txType)
        assertEquals(PaymentChannel.MFS, action.channel)
        assertEquals(500.0, action.amountBdt, 0.01)
    }

    @Test
    fun voiceParser_parsesShoppingListWithOptionalQuantity() {
        val result = VoiceCommandParser.parse(
            transcript = "Shopping list rice 400, oil 2 liter 350",
            activeCurrency = CurrencyCode.BDT,
            language = AppLanguage.EN
        )
        assertTrue(result.isSuccess)
        val action = result.getOrThrow() as VoiceActionTarget.BudgetAction
        assertEquals(2, action.items.size)
        assertEquals("", action.items[0].quantity)
        assertEquals(400.0, action.items[0].approxPriceBdt, 0.01)
        assertEquals("2 liter", action.items[1].quantity)
        assertEquals(350.0, action.items[1].approxPriceBdt, 0.01)
    }

    @Test
    fun voiceParser_parsesShopDue() {
        val result = VoiceCommandParser.parse(
            transcript = "Shop due Rahim 1200",
            activeCurrency = CurrencyCode.BDT,
            language = AppLanguage.EN
        )
        assertTrue(result.isSuccess)
        val action = result.getOrThrow() as VoiceActionTarget.ShopAction
        assertEquals(ShopEntryType.DUE, action.entryType)
        assertEquals(1200.0, action.amountBdt, 0.01)
    }

    @Test
    fun budgetItem_defaultsQuantityToEmpty() {
        val item = BudgetItem(name = "Milk", approxPriceBdt = 90.0)
        assertEquals("", item.quantity)
    }

    @Test
    fun savedItemPreset_hasGroceryDefaultCategory() {
        val preset = SavedItemPreset(name = "Rice", lastPriceBdt = 400.0)
        assertEquals("Grocery", preset.defaultCategory)
        assertEquals(400.0, preset.lastPriceBdt, 0.01)
    }
}
