package com.example.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.BudgetItem
import com.example.model.BudgetPlan
import com.example.model.BudgetType
import com.example.model.CategoryItem
import com.example.model.CurrencyCode
import com.example.model.FinanceTransaction
import com.example.model.LoanDirection
import com.example.model.LoanRecord
import com.example.model.PaymentChannel
import com.example.model.SavedItemPreset
import com.example.model.ShopEntry
import com.example.model.ShopEntryType
import com.example.model.TxType
import com.example.util.AppStrings
import com.example.util.ContactPickerHelper
import com.example.util.CurrencyFormatter

@Composable
private fun FormSheetHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = onDismiss) {
            Text("✕")
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    language: AppLanguage,
    currency: CurrencyCode,
    categories: List<CategoryItem>,
    initialType: TxType = TxType.EXPENSE,
    onManageCategories: () -> Unit,
    onSave: (FinanceTransaction) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = AppStrings.get(language)
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var txType by remember { mutableStateOf(initialType) }
    var channel by remember { mutableStateOf(PaymentChannel.CASH) }
    var amountInput by remember { mutableStateOf("") }
    val matchingCats = remember(categories, txType) {
        val list = categories.filter { it.txTypeEnum() == txType }.map { it.name }
        list.ifEmpty { AppStrings.defaultCategories(language) }
    }
    var category by remember(txType, matchingCats) { mutableStateOf(matchingCats.first()) }
    var accountLabel by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormSheetHeader(
                title = strings.addTransaction,
                subtitle = if (language == AppLanguage.BN) "আয় বা ব্যয়ের হিসাব যোগ করুন" else "Record income or expense",
                icon = Icons.Default.Payments,
                onDismiss = onDismiss
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TxType.entries.forEach { t ->
                    FilterChip(
                        selected = txType == t,
                        onClick = { txType = t },
                        label = { Text(if (language == AppLanguage.BN) t.labelBn else t.labelEn) }
                    )
                }
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("${strings.amount} (${currency.symbol} ${currency.code})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("tx_amount_input")
            )

            Text(strings.channel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentChannel.entries.forEach { ch ->
                    FilterChip(
                        selected = channel == ch,
                        onClick = { channel = ch },
                        label = {
                            Text(
                                when (ch) {
                                    PaymentChannel.CASH -> strings.cash
                                    PaymentChannel.BANK -> strings.bank
                                    PaymentChannel.MFS -> strings.mfs
                                }
                            )
                        }
                    )
                }
            }

            if (channel != PaymentChannel.CASH) {
                OutlinedTextField(
                    value = accountLabel,
                    onValueChange = { accountLabel = it },
                    label = { Text(if (channel == PaymentChannel.MFS) "bKash / Nagad / Rocket" else "Bank Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onManageCategories) {
                    Text(strings.manageCategories, style = MaterialTheme.typography.labelMedium)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                matchingCats.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat, maxLines = 1) }
                    )
                }
            }

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text(strings.category) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(strings.note) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val amt = amountInput.toDoubleOrNull() ?: 0.0
                    if (amt > 0.0) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave(
                            FinanceTransaction(
                                type = txType.name,
                                amountBdt = CurrencyFormatter.toBdt(amt, currency),
                                category = category.ifBlank { "General" },
                                channel = channel.name,
                                accountLabel = accountLabel.takeIf { it.isNotBlank() },
                                note = note,
                                txTimeMillis = System.currentTimeMillis()
                            )
                        )
                        onDismiss()
                    }
                },
                enabled = (amountInput.toDoubleOrNull() ?: 0.0) > 0.0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_tx_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.save)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BudgetEditorSheet(
    language: AppLanguage,
    currency: CurrencyCode,
    categories: List<CategoryItem> = emptyList(),
    savedItems: List<SavedItemPreset> = emptyList(),
    existing: BudgetPlan? = null,
    onAddCategory: (String, TxType) -> Unit = { _, _ -> },
    onSaveItemPreset: (String, String, Double) -> Unit = { _, _, _ -> },
    onDeleteItemPreset: (String) -> Unit = {},
    onSave: (BudgetPlan) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = AppStrings.get(language)
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val availableCategories = remember(categories, language) {
        val expenseCats = categories.filter { it.txTypeEnum() == TxType.EXPENSE }.map { it.name }
        val otherCats = categories.filter { it.txTypeEnum() != TxType.EXPENSE }.map { it.name }
        val defaults = AppStrings.defaultCategories(language)
        (expenseCats + otherCats + defaults)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
    }

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var budgetType by remember { mutableStateOf(existing?.budgetTypeEnum() ?: BudgetType.SHOPPING) }
    var channel by remember { mutableStateOf(existing?.channelEnum() ?: PaymentChannel.CASH) }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    val items = remember {
        mutableStateListOf<BudgetItem>().apply {
            if (existing != null && existing.items.isNotEmpty()) addAll(existing.items)
        }
    }
    var newName by remember { mutableStateOf("") }
    var newQty by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newCat by remember(availableCategories) {
        mutableStateOf(availableCategories.firstOrNull { it.equals("Grocery", ignoreCase = true) } ?: availableCategories.firstOrNull() ?: "Grocery")
    }

    var itemDropdownExpanded by remember { mutableStateOf(false) }
    var catDropdownExpanded by remember { mutableStateOf(false) }

    val filteredSavedItems = remember(savedItems, newName) {
        val q = newName.trim()
        if (q.isBlank() || savedItems.any { it.name.equals(q, ignoreCase = true) }) {
            savedItems
        } else {
            savedItems.filter {
                it.name.contains(q, ignoreCase = true) || it.defaultCategory.contains(q, ignoreCase = true)
            }
        }
    }
    val isNewItemTyped = remember(savedItems, newName) {
        val q = newName.trim()
        q.isNotBlank() && savedItems.none { it.name.equals(q, ignoreCase = true) }
    }

    val filteredCategories = remember(availableCategories, newCat) {
        val q = newCat.trim()
        if (q.isBlank() || availableCategories.any { it.equals(q, ignoreCase = true) }) {
            availableCategories
        } else {
            availableCategories.filter { it.contains(q, ignoreCase = true) }
        }
    }
    val isNewCategoryTyped = remember(availableCategories, newCat) {
        val q = newCat.trim()
        q.isNotBlank() && availableCategories.none { it.equals(q, ignoreCase = true) }
    }

    val persistCurrentCategoryIfNew: (String) -> String = { rawCat ->
        val clean = rawCat.trim().ifBlank { "General" }
        if (availableCategories.none { it.equals(clean, ignoreCase = true) }) {
            onAddCategory(clean, TxType.EXPENSE)
        }
        clean
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormSheetHeader(
                title = if (existing == null) strings.addBudget else "${strings.edit}: ${existing.title}",
                subtitle = if (language == AppLanguage.BN) {
                    "সংরক্ষিত আইটেম ও ক্যাটাগরি বাছুন অথবা নতুন যোগ করুন"
                } else {
                    "Pick saved items & categories or type new ones to save"
                },
                icon = Icons.Default.ShoppingBag,
                onDismiss = onDismiss
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.title) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("budget_title_input")
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BudgetType.entries.forEach { bt ->
                    FilterChip(
                        selected = budgetType == bt,
                        onClick = { budgetType = bt },
                        label = { Text(if (language == AppLanguage.BN) bt.labelBn else bt.labelEn) }
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentChannel.entries.forEach { ch ->
                    FilterChip(
                        selected = channel == ch,
                        onClick = { channel = ch },
                        label = { Text(ch.name) }
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.addMoreItems, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

                    // Item Dropdown (Pre-added + User-saved items, or type new & save)
                    ExposedDropdownMenuBox(
                        expanded = itemDropdownExpanded,
                        onExpandedChange = { itemDropdownExpanded = !itemDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = {
                                newName = it
                                itemDropdownExpanded = true
                            },
                            label = { Text(strings.itemName) },
                            placeholder = {
                                Text(
                                    if (language == AppLanguage.BN) "আইটেম বাছুন বা নতুন লিখুন" else "Select or type new item",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = itemDropdownExpanded)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                                .fillMaxWidth()
                                .testTag("budget_item_dropdown_input")
                        )

                        ExposedDropdownMenu(
                            expanded = itemDropdownExpanded,
                            onDismissRequest = { itemDropdownExpanded = false }
                        ) {
                            if (isNewItemTyped) {
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.BookmarkAdd,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    text = {
                                        Text(
                                            if (language == AppLanguage.BN) "সংরক্ষণ ও ব্যবহার করুন: \"${newName.trim()}\""
                                            else "Save & use \"${newName.trim()}\"",
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    onClick = {
                                        val cleanCat = persistCurrentCategoryIfNew(newCat)
                                        val pBdt = CurrencyFormatter.toBdt(newPrice.toDoubleOrNull() ?: 0.0, currency)
                                        onSaveItemPreset(newName.trim(), cleanCat, pBdt)
                                        itemDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("save_new_item_preset_option")
                                )
                            }

                            filteredSavedItems.forEach { preset ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                preset.name,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val priceInfo = if (preset.lastPriceBdt > 0.0) {
                                                " • ${CurrencyFormatter.format(preset.lastPriceBdt, currency)}"
                                            } else ""
                                            Text(
                                                "${preset.defaultCategory}$priceInfo",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { onDeleteItemPreset(preset.id) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = strings.delete,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        newName = preset.name
                                        if (preset.defaultCategory.isNotBlank()) {
                                            newCat = preset.defaultCategory
                                        }
                                        if (newPrice.isBlank() && preset.lastPriceBdt > 0.0) {
                                            newPrice = String.format("%.0f", CurrencyFormatter.fromBdt(preset.lastPriceBdt, currency))
                                        }
                                        itemDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newQty,
                            onValueChange = { newQty = it },
                            label = { Text(strings.quantityOptional) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newPrice,
                            onValueChange = { newPrice = it },
                            label = { Text("${strings.approxPrice} (${currency.symbol})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    // Category Dropdown (Pre-added + User-added categories, or type new & save)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ExposedDropdownMenuBox(
                            expanded = catDropdownExpanded,
                            onExpandedChange = { catDropdownExpanded = !catDropdownExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = newCat,
                                onValueChange = {
                                    newCat = it
                                    catDropdownExpanded = true
                                },
                                label = { Text(strings.category) },
                                placeholder = {
                                    Text(
                                        if (language == AppLanguage.BN) "ক্যাটাগরি বাছুন বা লিখুন" else "Select or type category",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = catDropdownExpanded)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                                    .fillMaxWidth()
                                    .testTag("budget_category_dropdown_input")
                            )

                            ExposedDropdownMenu(
                                expanded = catDropdownExpanded,
                                onDismissRequest = { catDropdownExpanded = false }
                            ) {
                                if (isNewCategoryTyped) {
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        text = {
                                            Text(
                                                if (language == AppLanguage.BN) "নতুন ক্যাটাগরি সেভ: \"${newCat.trim()}\""
                                                else "Save category \"${newCat.trim()}\"",
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        onClick = {
                                            val saved = persistCurrentCategoryIfNew(newCat)
                                            newCat = saved
                                            catDropdownExpanded = false
                                        },
                                        modifier = Modifier.testTag("save_new_category_option")
                                    )
                                }

                                filteredCategories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        onClick = {
                                            newCat = cat
                                            catDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (newName.isNotBlank()) {
                                    val cleanName = newName.trim()
                                    val cleanCat = persistCurrentCategoryIfNew(newCat)
                                    val priceVal = newPrice.toDoubleOrNull() ?: 0.0
                                    val priceBdt = CurrencyFormatter.toBdt(priceVal, currency)
                                    onSaveItemPreset(cleanName, cleanCat, priceBdt)
                                    items.add(
                                        BudgetItem(
                                            name = cleanName,
                                            quantity = newQty.trim(),
                                            approxPriceBdt = priceBdt,
                                            category = cleanCat,
                                            purchased = false
                                        )
                                    )
                                    newName = ""
                                    newQty = ""
                                    newPrice = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(52.dp).testTag("add_budget_item_button")
                        ) {
                            Icon(Icons.Default.PlaylistAdd, contentDescription = strings.addMoreItems)
                        }
                    }

                    if (isNewItemTyped || isNewCategoryTyped) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isNewItemTyped) {
                                AssistChip(
                                    onClick = {
                                        val cleanCat = persistCurrentCategoryIfNew(newCat)
                                        val pBdt = CurrencyFormatter.toBdt(newPrice.toDoubleOrNull() ?: 0.0, currency)
                                        onSaveItemPreset(newName.trim(), cleanCat, pBdt)
                                    },
                                    leadingIcon = { Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = {
                                        Text(
                                            if (language == AppLanguage.BN) "আইটেম সেভ: ${newName.trim()}"
                                            else "Save item \"${newName.trim()}\"",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("chip_save_new_item")
                                )
                            }
                            if (isNewCategoryTyped) {
                                AssistChip(
                                    onClick = {
                                        newCat = persistCurrentCategoryIfNew(newCat)
                                    },
                                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = {
                                        Text(
                                            if (language == AppLanguage.BN) "ক্যাটাগরি সেভ: ${newCat.trim()}"
                                            else "Save category \"${newCat.trim()}\"",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("chip_save_new_category")
                                )
                            }
                        }
                    }
                }
            }

            items.forEachIndexed { idx, item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            val qtySuffix = if (item.quantity.isNotBlank()) " (${item.quantity})" else ""
                            Text("${item.name}$qtySuffix", fontWeight = FontWeight.Medium)
                            Text(
                                "${item.category} • ${CurrencyFormatter.format(item.approxPriceBdt, currency)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { items.removeAt(idx) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove item", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(strings.note) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    val finalItems = items.toMutableList()
                    if (newName.isNotBlank()) {
                        val cleanName = newName.trim()
                        val cleanCat = persistCurrentCategoryIfNew(newCat)
                        val priceVal = newPrice.toDoubleOrNull() ?: 0.0
                        val priceBdt = CurrencyFormatter.toBdt(priceVal, currency)
                        onSaveItemPreset(cleanName, cleanCat, priceBdt)
                        finalItems.add(
                            BudgetItem(
                                name = cleanName,
                                quantity = newQty.trim(),
                                approxPriceBdt = priceBdt,
                                category = cleanCat
                            )
                        )
                    }
                    val plan = (existing ?: BudgetPlan()).copy(
                        title = title.trim().ifBlank { "My Budget" },
                        budgetType = budgetType.name,
                        channel = channel.name,
                        items = finalItems,
                        note = note
                    )
                    onSave(plan)
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_budget_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.save)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LoanEditorSheet(
    language: AppLanguage,
    currency: CurrencyCode,
    existing: LoanRecord? = null,
    onSave: (LoanRecord) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = AppStrings.get(language)
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var direction by remember { mutableStateOf(existing?.directionEnum() ?: LoanDirection.LENT) }
    var personName by remember { mutableStateOf(existing?.personName ?: "") }
    var personPhone by remember { mutableStateOf(existing?.personPhone ?: "") }
    var amountInput by remember {
        mutableStateOf(
            if (existing != null) String.format("%.0f", CurrencyFormatter.fromBdt(existing.amountBdt, currency)) else ""
        )
    }
    var channel by remember { mutableStateOf(existing?.channelEnum() ?: PaymentChannel.CASH) }
    var dueDays by remember { mutableIntStateOf(7) }
    var reminderEnabled by remember { mutableStateOf(existing?.reminderEnabled ?: true) }
    var reminderMinutes by remember { mutableIntStateOf((existing?.reminderMinutesBefore ?: 60L).toInt()) }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    val contactLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            ContactPickerHelper.extractContact(context, result.data?.data)?.let { picked ->
                personName = picked.name
                personPhone = picked.phone.orEmpty()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormSheetHeader(
                title = strings.addLoan,
                subtitle = if (language == AppLanguage.BN) "ব্যক্তিগত ধার বা পাওনা হিসাব" else "Personal borrowing or lending",
                icon = Icons.Default.AccountBalanceWallet,
                onDismiss = onDismiss
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LoanDirection.entries.forEach { dir ->
                    FilterChip(
                        selected = direction == dir,
                        onClick = { direction = dir },
                        label = { Text(if (language == AppLanguage.BN) dir.labelBn else dir.labelEn) }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text(strings.personName) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { contactLauncher.launch(ContactPickerHelper.createPhonePickIntent()) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(Icons.Default.Contacts, contentDescription = strings.pickFromContacts, modifier = Modifier.size(20.dp))
                }
            }

            OutlinedTextField(
                value = personPhone,
                onValueChange = { personPhone = it },
                label = { Text(strings.phoneNumber) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("${strings.amount} (${currency.symbol} ${currency.code})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentChannel.entries.forEach { ch ->
                    FilterChip(selected = channel == ch, onClick = { channel = ch }, label = { Text(ch.name) })
                }
            }

            Text(
                if (language == AppLanguage.BN) "পরিশোধের সময়: $dueDays দিন পর" else "Due in: $dueDays days",
                style = MaterialTheme.typography.labelMedium
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 3, 7, 15, 30).forEach { d ->
                    FilterChip(selected = dueDays == d, onClick = { dueDays = d }, label = { Text("${d}d") })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.reminderBeforeDue)
                Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
            }

            if (reminderEnabled) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30 to "30m", 60 to "1h", 1440 to "1d").forEach { (mins, lbl) ->
                        FilterChip(selected = reminderMinutes == mins, onClick = { reminderMinutes = mins }, label = { Text(lbl) })
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(strings.note) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val amt = amountInput.toDoubleOrNull() ?: 0.0
                    if (personName.isNotBlank() && amt > 0.0) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val base = existing ?: LoanRecord()
                        onSave(
                            base.copy(
                                direction = direction.name,
                                personName = personName.trim(),
                                personPhone = personPhone.trim().takeIf { it.isNotBlank() },
                                amountBdt = CurrencyFormatter.toBdt(amt, currency),
                                channel = channel.name,
                                dueTimeMillis = if (existing != null) existing.dueTimeMillis else System.currentTimeMillis() + dueDays * 86_400_000L,
                                reminderMinutesBefore = reminderMinutes.toLong(),
                                reminderEnabled = reminderEnabled,
                                note = note
                            )
                        )
                        onDismiss()
                    }
                },
                enabled = personName.isNotBlank() && (amountInput.toDoubleOrNull() ?: 0.0) > 0.0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.save)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ShopEditorSheet(
    language: AppLanguage,
    currency: CurrencyCode,
    existing: ShopEntry? = null,
    defaultEntryType: ShopEntryType = ShopEntryType.CASH_BUY,
    onSave: (ShopEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = AppStrings.get(language)
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var entryType by remember { mutableStateOf(existing?.entryTypeEnum() ?: defaultEntryType) }
    var customerName by remember { mutableStateOf(existing?.customerName ?: "") }
    var customerPhone by remember { mutableStateOf(existing?.customerPhone ?: "") }
    var itemSummary by remember { mutableStateOf(existing?.itemSummary ?: "") }
    var amountInput by remember {
        mutableStateOf(
            if (existing != null) String.format("%.0f", CurrencyFormatter.fromBdt(existing.amountBdt, currency)) else ""
        )
    }
    var channel by remember { mutableStateOf(existing?.channelEnum() ?: PaymentChannel.CASH) }
    var dueDays by remember { mutableIntStateOf(3) }
    var reminderEnabled by remember { mutableStateOf(existing?.reminderEnabled ?: true) }
    var reminderMinutes by remember { mutableIntStateOf((existing?.reminderMinutesBefore ?: 60L).toInt()) }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    val contactLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            ContactPickerHelper.extractContact(context, result.data?.data)?.let { picked ->
                customerName = picked.name
                customerPhone = picked.phone.orEmpty()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormSheetHeader(
                title = strings.addShopEntry,
                subtitle = if (language == AppLanguage.BN) "দোকানের খরচ, নগদ বিক্রি বা বাকি" else "Shop expense, cash sale or due",
                icon = Icons.Default.Storefront,
                onDismiss = onDismiss
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShopEntryType.entries.forEach { et ->
                    FilterChip(
                        selected = entryType == et,
                        onClick = { entryType = et },
                        label = { Text(if (language == AppLanguage.BN) et.labelBn else et.labelEn) }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = {
                        Text(
                            if (entryType == ShopEntryType.CASH_BUY) {
                                if (language == AppLanguage.BN) "সরবরাহকারী / দোকানের নাম" else "Vendor / Expense Title"
                            } else strings.personName
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { contactLauncher.launch(ContactPickerHelper.createPhonePickIntent()) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(Icons.Default.Contacts, contentDescription = strings.pickFromContacts, modifier = Modifier.size(20.dp))
                }
            }

            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it },
                label = { Text(strings.phoneNumber) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = itemSummary,
                onValueChange = { itemSummary = it },
                label = { Text(if (language == AppLanguage.BN) "পণ্য বা খরচের বিবরণ" else "Items / Expense Description") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("${strings.amount} (${currency.symbol} ${currency.code})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentChannel.entries.forEach { ch ->
                    FilterChip(selected = channel == ch, onClick = { channel = ch }, label = { Text(ch.name) })
                }
            }

            if (entryType == ShopEntryType.DUE) {
                Text(
                    if (language == AppLanguage.BN) "বাকি পরিশোধের দিন: $dueDays দিন পর" else "Due in: $dueDays days",
                    style = MaterialTheme.typography.labelMedium
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 3, 7, 15).forEach { d ->
                        FilterChip(selected = dueDays == d, onClick = { dueDays = d }, label = { Text("${d}d") })
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.reminderBeforeDue)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                if (reminderEnabled) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30 to "30m", 60 to "1h", 1440 to "1d").forEach { (mins, lbl) ->
                            FilterChip(selected = reminderMinutes == mins, onClick = { reminderMinutes = mins }, label = { Text(lbl) })
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(strings.note) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val amt = amountInput.toDoubleOrNull() ?: 0.0
                    if (customerName.isNotBlank() && amt > 0.0) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val amtBdt = CurrencyFormatter.toBdt(amt, currency)
                        val isDue = entryType == ShopEntryType.DUE
                        val base = existing ?: ShopEntry()
                        onSave(
                            base.copy(
                                entryType = entryType.name,
                                customerName = customerName.trim(),
                                customerPhone = customerPhone.trim().takeIf { it.isNotBlank() },
                                itemSummary = itemSummary.trim(),
                                amountBdt = amtBdt,
                                paidAmountBdt = if (isDue) base.paidAmountBdt else amtBdt,
                                channel = channel.name,
                                settled = if (isDue) base.settled else true,
                                dueTimeMillis = if (existing != null) existing.dueTimeMillis else System.currentTimeMillis() + dueDays * 86_400_000L,
                                reminderMinutesBefore = reminderMinutes.toLong(),
                                reminderEnabled = isDue && reminderEnabled,
                                note = note
                            )
                        )
                        onDismiss()
                    }
                },
                enabled = customerName.isNotBlank() && (amountInput.toDoubleOrNull() ?: 0.0) > 0.0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.save)
            }
        }
    }
}
