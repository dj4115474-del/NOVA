package com.nova.money

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nova.money.data.*
import com.nova.money.security.LocalSecurity
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val Ink = Color(0xFF080B12)
private val SurfaceDark = Color(0xFF111827)
private val Electric = Color(0xFF2583FF)
private val Soft = Color(0xFF9AA8BD)
private val Positive = Color(0xFF35D49A)
private val Negative = Color(0xFFFF647C)

class MainActivity : FragmentActivity() {
    private lateinit var security: LocalSecurity
    private lateinit var dao: FinanceDao

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        security = LocalSecurity(this)
        dao = FinanceDatabase.get(this).financeDao()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Electric, background = Ink, surface = SurfaceDark,
                onBackground = Color.White, onSurface = Color.White
            )) {
                NovaApp(security, dao, onBiometric = { biometricPrompt() })
            }
        }
    }

    private fun biometricPrompt() {
        val manager = BiometricManager.from(this)
        if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) !=
            BiometricManager.BIOMETRIC_SUCCESS) return
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    biometricSuccess.value = true
                }
            })
        prompt.authenticate(BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock NOVA")
            .setSubtitle("Use your device biometric")
            .setNegativeButtonText("Cancel")
            .build())
    }

    companion object { val biometricSuccess = mutableStateOf(false) }
}

private enum class Page(val label: String) {
    HOME("Home"), TRANSACTIONS("Activity"), BUDGETS("Budgets"),
    GOALS("Goals"), ANALYTICS("Insights"), SETTINGS("Settings")
}

@Composable
private fun NovaApp(security: LocalSecurity, dao: FinanceDao, onBiometric: () -> Unit) {
    var unlocked by remember { mutableStateOf(!security.isConfigured()) }
    var setup by remember { mutableStateOf(!security.isConfigured()) }
    var page by remember { mutableStateOf(Page.HOME) }
    val biometric by MainActivity.biometricSuccess
    LaunchedEffect(biometric) { if (biometric) unlocked = true }
    Surface(Modifier.fillMaxSize(), color = Ink) {
        if (!unlocked) {
            LockScreen(security, setup, onBiometric) {
                unlocked = true
                setup = false
            }
        } else {
            val transactions by dao.transactions().collectAsStateWithLifecycle(emptyList())
            val accounts by dao.accounts().collectAsStateWithLifecycle(emptyList())
            val budgets by dao.budgets().collectAsStateWithLifecycle(emptyList())
            val goals by dao.goals().collectAsStateWithLifecycle(emptyList())
            Scaffold(
                containerColor = Ink,
                bottomBar = {
                    NavigationBar(containerColor = SurfaceDark) {
                        listOf(Page.HOME, Page.TRANSACTIONS, Page.BUDGETS, Page.GOALS, Page.ANALYTICS).forEach { p ->
                            NavigationBarItem(
                                selected = page == p,
                                onClick = { page = p },
                                icon = {
                                    Icon(when (p) {
                                        Page.HOME -> Icons.Default.Home
                                        Page.TRANSACTIONS -> Icons.Default.ReceiptLong
                                        Page.BUDGETS -> Icons.Default.PieChart
                                        Page.GOALS -> Icons.Default.Savings
                                        else -> Icons.Default.Insights
                                    }, contentDescription = p.label)
                                },
                                label = { Text(p.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    Header(page) { page = Page.SETTINGS }
                    when (page) {
                        Page.HOME -> Dashboard(transactions, accounts, goals, onAdd = { page = Page.TRANSACTIONS })
                        Page.TRANSACTIONS -> TransactionsPage(transactions, accounts, dao)
                        Page.BUDGETS -> BudgetsPage(budgets, dao)
                        Page.GOALS -> GoalsPage(goals, dao)
                        Page.ANALYTICS -> AnalyticsPage(transactions)
                        Page.SETTINGS -> SettingsPage(accounts, dao, onLock = { unlocked = false })
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(page: Page, onSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = com.nova.money.R.mipmap.ic_launcher),
            contentDescription = "NOVA logo",
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("NOVA", color = Electric, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(page.label, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = Soft) }
    }
}

@Composable
private fun Dashboard(
    tx: List<FinanceTransaction>, accounts: List<Account>, goals: List<SavingsGoal>, onAdd: () -> Unit
) {
    val income = tx.filter { it.type == "INCOME" }.sumOf { it.amount }
    val expense = tx.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val balance = accounts.sumOf { it.openingBalance } + income - expense
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF102A50)),
                shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp)) {
                    Text("TOTAL NET POSITION", color = Color(0xFFB8D7FF), style = MaterialTheme.typography.labelMedium)
                    Text(money(balance, "NGN"), color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("Combined account estimate • NGN-equivalent not calculated", color = Color(0xFFB8D7FF), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Income", money(income, "NGN"), Positive, Modifier.weight(1f))
                MetricCard("Expenses", money(expense, "NGN"), Negative, Modifier.weight(1f))
            }
        }
        item { SectionTitle("Recent activity") }
        if (tx.isEmpty()) item { EmptyState("No transactions yet", "Add your first income or expense to start tracking.") }
        items(tx.take(6)) { TransactionRow(it) }
        item { SectionTitle("Savings goals") }
        if (goals.isEmpty()) item { Text("Create a goal to track what you're saving for.", color = Soft) }
        items(goals.take(3)) { GoalRow(it) }
        item { Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Add transaction") } }
    }
}

@Composable
private fun MetricCard(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Soft)
            Text(value, color = tint, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun TransactionsPage(tx: List<FinanceTransaction>, accounts: List<Account>, dao: FinanceDao) {
    var show by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Button(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("New transaction")
        }
        Spacer(Modifier.height(12.dp))
        if (tx.isEmpty()) EmptyState("Nothing recorded", "Your transactions will appear here.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(tx) { TransactionRow(it, onDelete = { item -> kotlinx.coroutines.GlobalScope.launch { dao.deleteTransaction(item) } }) } }
    }
    if (show) TransactionDialog(accounts, dao) { show = false }
}

@Composable
private fun TransactionDialog(accounts: List<Account>, dao: FinanceDao, close: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("NGN") }
    var type by remember { mutableStateOf("EXPENSE") }
    var category by remember { mutableStateOf("General") }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = close,
        title = { Text("Add transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Description") }, singleLine = true)
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(currency, { currency = it.uppercase().take(3) }, label = { Text("Currency code (e.g. NGN, USD)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(type == "EXPENSE", { type = "EXPENSE" }, label = { Text("Expense") })
                    FilterChip(type == "INCOME", { type = "INCOME" }, label = { Text("Income") })
                }
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = amount.toDoubleOrNull()
                if (title.isNotBlank() && value != null && value > 0 && currency.length == 3) {
                    scope.launch { dao.addTransaction(FinanceTransaction(title = title.trim(), amount = value, currency = currency, type = type, category = category.ifBlank { "General" })) }
                    close()
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } }
    )
}

@Composable
private fun BudgetsPage(budgets: List<Budget>, dao: FinanceDao) {
    var show by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Button(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Text("Create budget") }
        Spacer(Modifier.height(12.dp))
        if (budgets.isEmpty()) EmptyState("No budgets", "Set category spending limits to stay on track.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(budgets) { b ->
                Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text(b.category, fontWeight = FontWeight.SemiBold); Text("Monthly limit", color = Soft) }
                        Text(money(b.limitAmount, b.currency), color = Electric, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { kotlinx.coroutines.GlobalScope.launch { dao.deleteBudget(b) } }) { Icon(Icons.Default.Delete, "Delete", tint = Negative) }
                    }
                }
            }
        }
    }
    if (show) {
        var category by remember { mutableStateOf("") }; var amount by remember { mutableStateOf("") }; var currency by remember { mutableStateOf("NGN") }
        val scope = rememberCoroutineScope()
        AlertDialog(onDismissRequest = { show = false }, title = { Text("New budget") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(category, { category = it }, label = { Text("Category") })
                OutlinedTextField(amount, { amount = it }, label = { Text("Limit") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(currency, { currency = it.uppercase().take(3) }, label = { Text("Currency") })
            } },
            confirmButton = { TextButton(onClick = {
                val n = amount.toDoubleOrNull()
                if (category.isNotBlank() && n != null && n > 0 && currency.length == 3) {
                    scope.launch { dao.addBudget(Budget(category = category, limitAmount = n, currency = currency, monthKey = java.time.YearMonth.now().toString())) }
                    show = false
                }
            }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Cancel") } })
    }
}

@Composable
private fun GoalsPage(goals: List<SavingsGoal>, dao: FinanceDao) {
    var show by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Button(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Text("New savings goal") }
        Spacer(Modifier.height(12.dp))
        if (goals.isEmpty()) EmptyState("No savings goals", "Create a target and track your progress.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) { items(goals) { GoalRow(it) } }
    }
    if (show) {
        var title by remember { mutableStateOf("") }; var target by remember { mutableStateOf("") }; var currency by remember { mutableStateOf("NGN") }
        val scope = rememberCoroutineScope()
        AlertDialog(onDismissRequest = { show = false }, title = { Text("Create savings goal") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Goal name") })
                OutlinedTextField(target, { target = it }, label = { Text("Target amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(currency, { currency = it.uppercase().take(3) }, label = { Text("Currency") })
            } },
            confirmButton = { TextButton(onClick = {
                val n = target.toDoubleOrNull()
                if (title.isNotBlank() && n != null && n > 0 && currency.length == 3) {
                    scope.launch { dao.addGoal(SavingsGoal(title = title, targetAmount = n, currency = currency)) }
                    show = false
                }
            }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Cancel") } })
    }
}

@Composable
private fun AnalyticsPage(tx: List<FinanceTransaction>) {
    val income = tx.filter { it.type == "INCOME" }.sumOf { it.amount }
    val expense = tx.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("All-time recorded totals • mixed currencies are not converted", color = Soft) }
        item { MetricCard("Income total", money(income, "NGN*"), Positive, Modifier.fillMaxWidth()) }
        item { MetricCard("Expense total", money(expense, "NGN*"), Negative, Modifier.fillMaxWidth()) }
        item { MetricCard("Net recorded", money(income - expense, "NGN*"), Electric, Modifier.fillMaxWidth()) }
        item { Text("*Amounts are summed as entered. Use one currency at a time until exchange-rate API integration is enabled.", color = Soft, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun SettingsPage(accounts: List<Account>, dao: FinanceDao, onLock: () -> Unit) {
    var show by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }; var currency by remember { mutableStateOf("NGN") }; var opening by remember { mutableStateOf("0") }
    val scope = rememberCoroutineScope()
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("Accounts & wallets") }
        item { Button(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Text("Add account") } }
        items(accounts) { a ->
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(a.name, fontWeight = FontWeight.SemiBold); Text(a.currency, color = Soft) }
                    Text(money(a.openingBalance, a.currency), color = Electric)
                }
            }
        }
        item { SectionTitle("Security") }
        item { OutlinedButton(onClick = onLock, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Lock, null); Spacer(Modifier.width(8.dp)); Text("Lock NOVA") } }
        item { SectionTitle("About") }
        item { Text("NOVA 1.0.0 • Offline-first personal finance tracker", color = Soft) }
        item { Text("Exchange rates and cloud backup are prepared as integration contracts. No API is connected yet.", color = Soft) }
    }
    if (show) AlertDialog(onDismissRequest = { show = false }, title = { Text("Add wallet/account") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Account name") })
            OutlinedTextField(currency, { currency = it.uppercase().take(3) }, label = { Text("Currency code") })
            OutlinedTextField(opening, { opening = it }, label = { Text("Opening balance") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        } },
        confirmButton = { TextButton(onClick = {
            val n = opening.toDoubleOrNull()
            if (name.isNotBlank() && n != null && currency.length == 3) {
                scope.launch { dao.addAccount(Account(name = name, currency = currency, openingBalance = n)) }
                show = false
            }
        }) { Text("Save") } },
        dismissButton = { TextButton(onClick = { show = false }) { Text("Cancel") } })
}

@Composable
private fun LockScreen(security: LocalSecurity, setup: Boolean, onBiometric: () -> Unit, onUnlocked: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(26.dp), verticalArrangement = Arrangement.Center) {
        Text("NOVA", color = Electric, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
        Text(if (setup) "Secure your money space" else "Welcome back", color = Color.White, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(22.dp))
        OutlinedTextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(8) }, modifier = Modifier.fillMaxWidth(), label = { Text("PIN") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true)
        if (error.isNotBlank()) Text(error, color = Negative)
        Spacer(Modifier.height(18.dp))
        Button(onClick = {
            try {
                if (setup) {
                    security.configure(password, pin)
                    onUnlocked()
                } else if (security.verify(password, pin)) onUnlocked()
                else error = "Incorrect password or PIN."
            } catch (e: Exception) { error = e.message ?: "Unable to continue." }
        }, modifier = Modifier.fillMaxWidth()) { Text(if (setup) "Create secure lock" else "Unlock NOVA") }
        if (!setup) {
            TextButton(onClick = onBiometric, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Fingerprint, null); Spacer(Modifier.width(8.dp)); Text("Use device biometrics") }
        }
        Text("Your records stay on this device in this offline build.", color = Soft, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TransactionRow(item: FinanceTransaction, onDelete: ((FinanceTransaction) -> Unit)? = null) {
    Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("${item.category} • ${item.currency}", color = Soft, style = MaterialTheme.typography.bodySmall)
            }
            Text((if (item.type == "INCOME") "+" else "−") + money(item.amount, item.currency),
                color = if (item.type == "INCOME") Positive else Negative, fontWeight = FontWeight.Bold)
            if (onDelete != null) IconButton(onClick = { onDelete(item) }) { Icon(Icons.Default.Delete, "Delete", tint = Negative) }
        }
    }
}

@Composable
private fun GoalRow(goal: SavingsGoal) {
    val progress = if (goal.targetAmount > 0) (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
    Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(goal.title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text("${(progress * 100).toInt()}%", color = Electric)
            }
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Electric)
            Text("${money(goal.savedAmount, goal.currency)} of ${money(goal.targetAmount, goal.currency)}", color = Soft, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.AccountBalanceWallet, null, tint = Electric, modifier = Modifier.size(38.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(message, color = Soft, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

private fun money(value: Double, currency: String): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "$currency ${nf.format(value)}"
}
