package com.example.tradeprofit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.Intent
import android.os.Bundle
import android.util.AtomicFile
import android.util.LruCache
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.tradeprofit.core.DEFAULT_FEE_BASIS_POINTS
import com.example.tradeprofit.core.AppUpdate
import com.example.tradeprofit.core.AppUpdateChecker
import com.example.tradeprofit.core.ListingEvent
import com.example.tradeprofit.core.MAX_FEE_BASIS_POINTS
import com.example.tradeprofit.core.TradeCalculation
import com.example.tradeprofit.core.TradeMath
import com.example.tradeprofit.core.TradePriceHistory
import com.example.tradeprofit.core.TradeRecord
import com.example.tradeprofit.core.TradeStatus
import com.example.tradeprofit.core.UpdatePlatform
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Semaphore
import kotlin.math.ceil

private const val MILLIS_PER_DAY = 86_400_000L

private val KamasFormatter = object : ThreadLocal<NumberFormat>() {
    override fun initialValue(): NumberFormat = NumberFormat.getIntegerInstance()
}

private val RoiFormatter = object : ThreadLocal<NumberFormat>() {
    override fun initialValue(): NumberFormat = NumberFormat.getNumberInstance().apply {
        maximumFractionDigits = 1
    }
}

private val MediumDateFormatter = object : ThreadLocal<DateFormat>() {
    override fun initialValue(): DateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM)
}

private val DofusColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFF2C94C),
    onPrimary = Color(0xFF241A00),
    primaryContainer = Color(0xFF332C17),
    onPrimaryContainer = Color(0xFFF2C94C),
    secondary = Color(0xFFAAAEB6),
    onSecondary = Color(0xFF101114),
    secondaryContainer = Color(0xFF202329),
    onSecondaryContainer = Color(0xFFF3F1EC),
    tertiary = Color(0xFF71D58A),
    onTertiary = Color(0xFF003918),
    background = Color(0xFF101114),
    onBackground = Color(0xFFF3F1EC),
    surface = Color(0xFF15171B),
    onSurface = Color(0xFFF3F1EC),
    surfaceVariant = Color(0xFF202329),
    onSurfaceVariant = Color(0xFFAAAEB6),
    error = Color(0xFFFFB4AB),
    outline = Color(0xFF343941)
)

private enum class AppPage(val label: String) {
    DASHBOARD("Dashboard"),
    WATCHLIST("Watchlist"),
    TRADES("Trades"),
    INSIGHTS("Insights")
}

private enum class SortOption(val label: String) {
    MOST_PROFIT("Most profit"),
    HIGHEST_ROI("Highest ROI"),
    PROFIT_PER_DAY("Profit per day"),
    OLDEST_LISTING("Oldest listing"),
    NEWEST("Newest"),
    NAME("Name")
}

private data class DofusItem(
    val name: String,
    val level: Int?,
    val type: String?,
    val ankamaId: Int? = null,
    val iconUrl: String? = null
)

private data class DofusCatalogIndex(
    val byAnkamaId: Map<Int, DofusItem>,
    val byUniqueName: Map<String, DofusItem>
) {
    fun find(record: TradeRecord): DofusItem? =
        record.ankamaId?.let(byAnkamaId::get)
            ?: byUniqueName[record.name.catalogKey()]

    companion object {
        fun from(items: List<DofusItem>): DofusCatalogIndex {
            val byId = items.mapNotNull { item ->
                item.ankamaId?.let { it to item }
            }.toMap()
            val byName = items
                .groupBy { it.name.catalogKey() }
                .mapNotNull { (key, matches) ->
                    matches.singleOrNull()?.let { key to it }
                }
                .toMap()
            return DofusCatalogIndex(byId, byName)
        }
    }
}

private data class StorageLoadResult(
    val records: List<TradeRecord>,
    val message: String? = null
)

private sealed interface StorageWriteResult {
    data object Success : StorageWriteResult
    data class Failure(val message: String) : StorageWriteResult
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidCloudAuth.handleIntent(intent)
        setContent {
            MaterialTheme(colorScheme = DofusColors) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TradeProfitApp()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        AndroidCloudAuth.handleIntent(intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TradeProfitApp() {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    var records by remember { mutableStateOf(emptyList<TradeRecord>()) }
    var catalogItems by remember { mutableStateOf(emptyList<DofusItem>()) }
    var isLoaded by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var currentPageName by rememberSaveable { mutableStateOf(AppPage.DASHBOARD.name) }
    var editorRecord by remember { mutableStateOf<TradeRecord?>(null) }
    var editorDefaultStatus by remember { mutableStateOf(TradeStatus.WATCHLIST) }
    var editorIsNew by remember { mutableStateOf(true) }
    var editorVisible by remember { mutableStateOf(false) }
    var saleRecord by remember { mutableStateOf<TradeRecord?>(null) }
    var listingRecord by remember { mutableStateOf<TradeRecord?>(null) }
    var listingIsRelist by remember { mutableStateOf(false) }
    var stageRecord by remember { mutableStateOf<TradeRecord?>(null) }
    var deleteRecord by remember { mutableStateOf<TradeRecord?>(null) }
    var historyRecord by remember { mutableStateOf<TradeRecord?>(null) }
    var accountDialogVisible by remember { mutableStateOf(false) }
    var signOutDialogVisible by remember { mutableStateOf(false) }
    var cloudEmail by remember { mutableStateOf<String?>(null) }
    var isCloudSyncing by remember { mutableStateOf(false) }
    var cloudSyncNonce by remember { mutableStateOf(0) }
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var updateDialogVisible by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isInstallingUpdate by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val currentPage = AppPage.valueOf(currentPageName)
    val catalogIndex = remember(catalogItems) { DofusCatalogIndex.from(catalogItems) }
    val watchlistRecords = remember(records) {
        records.filter { it.status == TradeStatus.WATCHLIST }
    }
    val tradeRecords = remember(records) {
        records.filter { it.status != TradeStatus.WATCHLIST }
    }
    val showFloatingAdd = when (currentPage) {
        AppPage.DASHBOARD -> false
        AppPage.WATCHLIST -> watchlistRecords.isNotEmpty()
        AppPage.TRADES -> tradeRecords.isNotEmpty()
        AppPage.INSIGHTS -> false
    }

    fun persist(
        updatedRecords: List<TradeRecord>,
        successMessage: String,
        onSuccess: () -> Unit = {}
    ) {
        if (isSaving) return
        isSaving = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                TradeStorage.save(context, updatedRecords)
            }
            isSaving = false
            when (result) {
                StorageWriteResult.Success -> {
                    records = updatedRecords
                    onSuccess()
                    snackbarHostState.showSnackbar(successMessage)
                    if (cloudEmail != null && !isCloudSyncing) {
                        scope.launch {
                            isCloudSyncing = true
                            runCatching {
                                val merged = withContext(Dispatchers.IO) {
                                    AndroidCloudAuth.sync(context, updatedRecords)
                                }
                                val write = withContext(Dispatchers.IO) {
                                    TradeStorage.save(context, merged)
                                }
                                if (write is StorageWriteResult.Failure) {
                                    error(write.message)
                                }
                                records = merged
                            }.onFailure {
                                snackbarHostState.showSnackbar(
                                    "Saved locally; cloud sync failed: ${it.message ?: "unknown error"}"
                                )
                            }
                            isCloudSyncing = false
                        }
                    }
                }
                is StorageWriteResult.Failure -> snackbarHostState.showSnackbar(result.message)
            }
        }
    }

    fun openNew(status: TradeStatus) {
        editorRecord = null
        editorDefaultStatus = status
        editorIsNew = true
        editorVisible = true
    }

    fun openEdit(record: TradeRecord) {
        editorRecord = record
        editorDefaultStatus = record.status
        editorIsNew = false
        editorVisible = true
    }

    fun openRepeat(record: TradeRecord) {
        editorRecord = record.copy(
            id = UUID.randomUUID().toString(),
            status = TradeStatus.BOUGHT,
            actualSalePricePerUnit = null,
            otherCosts = 0L,
            listingPricePerUnit = null,
            listingEvents = emptyList(),
            createdAt = 0L,
            updatedAt = 0L,
            boughtAt = null,
            listedAt = null,
            soldAt = null
        )
        editorDefaultStatus = TradeStatus.BOUGHT
        editorIsNew = true
        editorVisible = true
    }

    fun openListing(record: TradeRecord, isRelist: Boolean) {
        listingRecord = record
        listingIsRelist = isRelist
    }

    fun checkForUpdates(reportCurrent: Boolean) {
        if (isCheckingUpdate) return
        isCheckingUpdate = true
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    AppUpdateChecker.check(BuildConfig.VERSION_NAME, UpdatePlatform.ANDROID)
                }
            }.onSuccess { update ->
                availableUpdate = update
                updateDialogVisible = update != null
                if (update == null && reportCurrent) {
                    snackbarHostState.showSnackbar("Trade Profit is up to date.")
                }
            }.onFailure {
                if (reportCurrent) {
                    snackbarHostState.showSnackbar(
                        "Could not check for updates: ${it.message ?: "network unavailable"}"
                    )
                }
            }
            isCheckingUpdate = false
        }
    }

    fun advance(record: TradeRecord) {
        when (val next = record.status.next()) {
            TradeStatus.SOLD -> saleRecord = record
            TradeStatus.LISTED -> openListing(record, false)
            null -> Unit
            else -> {
                val updated = record.moveTo(next, System.currentTimeMillis())
                persist(records.replace(updated), "Moved to ${next.label}.")
            }
        }
    }

    LaunchedEffect(context) {
        val (loadResult, localCatalog) = withContext(Dispatchers.IO) {
            TradeStorage.loadOrMigrate(context) to DofusItemCatalog.loadOptional(context)
        }
        records = loadResult.records
        catalogItems = localCatalog
        isLoaded = true
        loadResult.message?.let { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(Unit) {
        val client = AndroidCloudAuth.client ?: return@LaunchedEffect
        client.auth.awaitInitialization()
        cloudEmail = client.auth.currentUserOrNull()?.email
        client.auth.sessionStatus.collect {
            cloudEmail = client.auth.currentUserOrNull()?.email
        }
    }

    LaunchedEffect(Unit) {
        val update = withContext(Dispatchers.IO) {
            runCatching {
                AppUpdateChecker.check(BuildConfig.VERSION_NAME, UpdatePlatform.ANDROID)
            }.getOrNull()
        }
        if (update != null) {
            availableUpdate = update
            updateDialogVisible = true
        }
    }

    LaunchedEffect(isLoaded, cloudEmail, cloudSyncNonce) {
        if (!isLoaded || cloudEmail == null || isCloudSyncing) return@LaunchedEffect
        isCloudSyncing = true
        runCatching {
            val merged = withContext(Dispatchers.IO) {
                AndroidCloudAuth.sync(context, records)
            }
            val write = withContext(Dispatchers.IO) {
                TradeStorage.save(context, merged)
            }
            if (write is StorageWriteResult.Failure) error(write.message)
            records = merged
        }.onSuccess {
            snackbarHostState.showSnackbar("Cloud sync complete.")
        }.onFailure {
            snackbarHostState.showSnackbar(
                "Cloud sync failed: ${it.message ?: "unknown error"}"
            )
        }
        isCloudSyncing = false
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_kamas),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp)
                        )
                        Text("Trade Profit", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { accountDialogVisible = true },
                        enabled = !isCloudSyncing
                    ) {
                        if (isCloudSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Outlined.Sync, contentDescription = "Sync")
                        }
                    }
                    IconButton(
                        onClick = { accountDialogVisible = true },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            cloudEmail
                                ?.substringBefore("@")
                                ?.firstOrNull()
                                ?.uppercase()
                                ?: "···",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                AppPage.entries.forEach { page ->
                    NavigationBarItem(
                        selected = currentPage == page,
                        onClick = { currentPageName = page.name },
                        icon = {
                            Icon(
                                imageVector = when (page) {
                                    AppPage.DASHBOARD -> Icons.Outlined.Dashboard
                                    AppPage.WATCHLIST -> Icons.Outlined.StarBorder
                                    AppPage.TRADES -> Icons.Outlined.SwapHoriz
                                    AppPage.INSIGHTS -> Icons.Outlined.BarChart
                                },
                                contentDescription = null
                            )
                        },
                        label = { Text(page.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (showFloatingAdd) {
                ExtendedFloatingActionButton(
                    onClick = {
                        openNew(
                            if (currentPage == AppPage.TRADES) TradeStatus.BOUGHT
                            else TradeStatus.WATCHLIST
                        )
                    },
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = { Text("Add item") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (!isLoaded) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else when (currentPage) {
            AppPage.DASHBOARD -> DashboardPage(
                records = records,
                catalogIndex = catalogIndex,
                contentPadding = padding,
                onAdd = { openNew(TradeStatus.WATCHLIST) },
                onEdit = ::openEdit
            )
            AppPage.WATCHLIST -> RecordsPage(
                title = "Watchlist",
                subtitle = "Potential purchases and their expected returns.",
                records = watchlistRecords,
                catalogIndex = catalogIndex,
                contentPadding = padding,
                availableFilters = emptyList(),
                allowTimingSorts = false,
                defaultSort = SortOption.MOST_PROFIT,
                emptyMessage = "No opportunities yet. Add an item to start your watchlist.",
                onAdd = { openNew(TradeStatus.WATCHLIST) },
                onEdit = ::openEdit,
                onAdvance = ::advance,
                onRecordSale = { saleRecord = it },
                onUpdateListing = { openListing(it, true) },
                onBuyAgain = ::openRepeat,
                onChangeStage = { stageRecord = it },
                onHistory = { historyRecord = it },
                onDelete = { deleteRecord = it }
            )
            AppPage.TRADES -> RecordsPage(
                title = "Trades",
                subtitle = "Track purchases, listings, and completed sales.",
                records = tradeRecords,
                catalogIndex = catalogIndex,
                contentPadding = padding,
                availableFilters = listOf(
                    TradeStatus.BOUGHT,
                    TradeStatus.LISTED,
                    TradeStatus.SOLD
                ),
                allowTimingSorts = true,
                defaultSort = SortOption.NEWEST,
                emptyMessage = "No active or sold trades yet.",
                onAdd = { openNew(TradeStatus.BOUGHT) },
                onEdit = ::openEdit,
                onAdvance = ::advance,
                onRecordSale = { saleRecord = it },
                onUpdateListing = { openListing(it, true) },
                onBuyAgain = ::openRepeat,
                onChangeStage = { stageRecord = it },
                onHistory = { historyRecord = it },
                onDelete = { deleteRecord = it }
            )
            AppPage.INSIGHTS -> InsightsPage(
                records = records,
                catalogIndex = catalogIndex,
                contentPadding = padding
            )
        }

    }

    if (editorVisible) {
        TradeEditorDialog(
            record = editorRecord,
            isNew = editorIsNew,
            defaultStatus = editorDefaultStatus,
            catalogItems = catalogItems,
            isSaving = isSaving,
            onDismiss = { editorVisible = false },
            onSave = { savedRecord ->
                val isNew = editorIsNew
                val nextRecords = if (isNew) records + savedRecord else records.replace(savedRecord)
                persist(nextRecords, if (isNew) "Trade saved." else "Trade updated.") {
                    editorVisible = false
                }
            }
        )
    }

    saleRecord?.let { record ->
        RecordSaleDialog(
            record = record,
            onDismiss = { saleRecord = null },
            onConfirm = { soldQuantity, actualPrice ->
                val replacements = record.recordSale(
                    soldQuantity = soldQuantity,
                    actualPricePerUnit = actualPrice,
                    now = System.currentTimeMillis()
                )
                val message = if (soldQuantity == record.quantity) {
                    "Sale recorded."
                } else {
                    "Partial sale recorded. ${record.quantity - soldQuantity} still open."
                }
                persist(records.replaceWith(record.id, replacements), message) {
                    saleRecord = null
                }
            }
        )
    }

    listingRecord?.let { record ->
        ListingDialog(
            record = record,
            isRelist = listingIsRelist,
            onDismiss = { listingRecord = null },
            onConfirm = { pricePerUnit, addedCost ->
                val updated = record.recordListing(
                    pricePerUnit = pricePerUnit,
                    addedCost = addedCost,
                    now = System.currentTimeMillis()
                )
                persist(
                    records.replace(updated),
                    if (listingIsRelist) "Listing updated." else "Moved to Listed."
                ) {
                    listingRecord = null
                }
            }
        )
    }

    stageRecord?.let { record ->
        ChangeStageDialog(
            record = record,
            onDismiss = { stageRecord = null },
            onSelected = { selected ->
                if (selected == TradeStatus.SOLD) {
                    stageRecord = null
                    saleRecord = record
                } else if (selected == TradeStatus.LISTED) {
                    stageRecord = null
                    openListing(record, record.status == TradeStatus.LISTED)
                } else {
                    val updated = record.moveTo(selected, System.currentTimeMillis())
                    persist(records.replace(updated), "Moved to ${selected.label}.") {
                        stageRecord = null
                    }
                }
            }
        )
    }

    deleteRecord?.let { record ->
        AlertDialog(
            onDismissRequest = { deleteRecord = null },
            title = { Text("Delete ${record.name}?") },
            text = { Text("This removes the record from your journal. This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        if (cloudEmail == null) {
                            persist(records.filterNot { it.id == record.id }, "Trade deleted.") {
                                deleteRecord = null
                            }
                        } else {
                            scope.launch {
                                isCloudSyncing = true
                                runCatching {
                                    withContext(Dispatchers.IO) {
                                        AndroidCloudAuth.delete(context, record.id)
                                    }
                                }.onSuccess {
                                    isCloudSyncing = false
                                    persist(
                                        records.filterNot { it.id == record.id },
                                        "Trade deleted and synced."
                                    ) {
                                        deleteRecord = null
                                    }
                                }.onFailure {
                                    isCloudSyncing = false
                                    snackbarHostState.showSnackbar(
                                        "Delete was not applied: ${it.message ?: "cloud unavailable"}"
                                    )
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteRecord = null }) { Text("Cancel") }
            }
        )
    }

    if (accountDialogVisible) {
        AlertDialog(
            onDismissRequest = { accountDialogVisible = false },
            title = { Text("Account") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (cloudEmail == null) {
                        Text("Sign in to use the same journal on this phone and your PC.")
                        if (!AndroidCloudAuth.isConfigured) {
                            Text(
                                "Google sign-in is not available in this build.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        Text(
                            "Signed in",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            cloudEmail.orEmpty(),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (isCloudSyncing) "Syncing journal..." else "Journal sync is on.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            accountDialogVisible = false
                            checkForUpdates(reportCurrent = true)
                        },
                        enabled = !isCheckingUpdate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isCheckingUpdate) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                availableUpdate?.let { "Install version ${it.version}" }
                                    ?: "Check for updates"
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (cloudEmail == null) {
                    Button(
                        enabled = AndroidCloudAuth.isConfigured && !isCloudSyncing,
                        onClick = {
                            scope.launch {
                                runCatching { AndroidCloudAuth.signInWithGoogle() }
                                    .onFailure {
                                        snackbarHostState.showSnackbar(
                                            "Google sign-in failed: ${it.message ?: "provider not configured"}"
                                        )
                                    }
                            }
                        }
                    ) { Text("Sign in with Google") }
                } else {
                    Button(
                        enabled = !isCloudSyncing,
                        onClick = {
                            accountDialogVisible = false
                            cloudSyncNonce += 1
                        }
                    ) { Text("Sync now") }
                }
            },
            dismissButton = {
                Row {
                    if (cloudEmail != null) {
                        TextButton(
                            enabled = !isCloudSyncing,
                            onClick = {
                                accountDialogVisible = false
                                signOutDialogVisible = true
                            }
                        ) { Text("Sign out") }
                    }
                    TextButton(onClick = { accountDialogVisible = false }) { Text("Close") }
                }
            }
        )
    }

    if (signOutDialogVisible) {
        AlertDialog(
            onDismissRequest = {
                if (!isCloudSyncing) signOutDialogVisible = false
            },
            title = { Text("Sign out and clear this phone?") },
            text = {
                Text(
                    "Your journal will sync first, then its local copy will be removed from this phone. " +
                        "Your cloud journal stays available when this account reconnects."
                )
            },
            confirmButton = {
                Button(
                    enabled = !isCloudSyncing,
                    onClick = {
                        scope.launch {
                            isCloudSyncing = true
                            runCatching {
                                val merged = withContext(Dispatchers.IO) {
                                    AndroidCloudAuth.sync(context, records)
                                }
                                withContext(Dispatchers.IO) {
                                    when (val synced = TradeStorage.save(context, merged)) {
                                        StorageWriteResult.Success -> Unit
                                        is StorageWriteResult.Failure -> error(synced.message)
                                    }
                                    when (val cleared = TradeStorage.save(context, emptyList())) {
                                        StorageWriteResult.Success -> Unit
                                        is StorageWriteResult.Failure -> error(cleared.message)
                                    }
                                }
                                AndroidCloudAuth.signOut()
                            }.onSuccess {
                                records = emptyList()
                                cloudEmail = null
                                deleteRecord = null
                                historyRecord = null
                                editorVisible = false
                                signOutDialogVisible = false
                                snackbarHostState.showSnackbar(
                                    "Signed out. This phone no longer keeps that journal."
                                )
                            }.onFailure {
                                snackbarHostState.showSnackbar(
                                    "Could not safely sign out: ${it.message ?: "sync unavailable"}"
                                )
                            }
                            isCloudSyncing = false
                        }
                    }
                ) {
                    if (isCloudSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Syncing")
                    } else {
                        Text("Sign out & clear phone")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isCloudSyncing,
                    onClick = { signOutDialogVisible = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    val update = availableUpdate
    if (update != null && updateDialogVisible) {
        AlertDialog(
            onDismissRequest = { updateDialogVisible = false },
            title = { Text("Version ${update.version} is available") },
            text = {
                Text(
                    "Trade Profit will verify the GitHub release download, then Android will ask you to approve the installation."
                )
            },
            confirmButton = {
                Button(
                    enabled = !isInstallingUpdate,
                    onClick = {
                        isInstallingUpdate = true
                        scope.launch {
                            runCatching {
                                AppUpdateInstaller.install(context, update)
                            }.onSuccess { result ->
                                updateDialogVisible = false
                                val message = when (result) {
                                    InstallStartResult.STARTED ->
                                        "Update downloaded. Approve the Android installation prompt."
                                    InstallStartResult.NEEDS_PERMISSION ->
                                        "Allow installs from Trade Profit, then tap Install update again."
                                }
                                snackbarHostState.showSnackbar(message)
                            }.onFailure {
                                snackbarHostState.showSnackbar(
                                    "Update failed: ${it.message ?: "download unavailable"}"
                                )
                            }
                            isInstallingUpdate = false
                        }
                    }
                ) {
                    if (isInstallingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Install update")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isInstallingUpdate,
                    onClick = { updateDialogVisible = false }
                ) { Text("Later") }
            }
        )
    }

    historyRecord?.let { selectedRecord ->
        ItemHistoryDialog(
            selectedRecord = selectedRecord,
            matchingRecords = records.filter { it.sameItemAs(selectedRecord) },
            item = catalogIndex.find(selectedRecord),
            onDismiss = { historyRecord = null },
            onEdit = { record ->
                historyRecord = null
                openEdit(record)
            },
            onBuyAgain = { record ->
                historyRecord = null
                openRepeat(record)
            }
        )
    }
}

@Composable
private fun DashboardPage(
    records: List<TradeRecord>,
    catalogIndex: DofusCatalogIndex,
    contentPadding: PaddingValues,
    onAdd: () -> Unit,
    onEdit: (TradeRecord) -> Unit
) {
    val calculations = remember(records) {
        records.associate { it.id to TradeMath.calculate(it) }
    }
    val sold = remember(records) { records.filter { it.status == TradeStatus.SOLD } }
    val active = remember(records) {
        records.filter { it.status == TradeStatus.BOUGHT || it.status == TradeStatus.LISTED }
    }
    val bestOpportunity = remember(records, calculations) {
        records
            .filter { it.status != TradeStatus.SOLD }
            .maxByOrNull { calculations[it.id]?.profit ?: Long.MIN_VALUE }
    }
    val recentActivity = remember(records) {
        records.sortedByDescending { it.updatedAt }.take(3)
    }
    val realizedProfit = remember(sold, calculations) {
        safeSum(sold.mapNotNull { calculations[it.id]?.profit })
    }
    val invested = remember(active, calculations) {
        safeSum(active.mapNotNull {
            calculations[it.id]?.let { calculation ->
                safeAdd(calculation.purchaseTotal, it.otherCosts)
            }
        })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Your trading journal",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Prices are entered by you",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            DashboardSummaryStrip(
                realizedProfit = realizedProfit,
                invested = invested,
                activeListings = active.count { it.status == TradeStatus.LISTED }
            )
        }
        item {
            DashboardSectionTitle(
                title = "Best opportunity",
                subtitle = "Ranked using only the prices you entered"
            )
        }
        if (bestOpportunity == null) {
            item {
                DashboardEmptyCard(
                    icon = Icons.Outlined.StarBorder,
                    title = "No opportunity yet",
                    message = "Add an item and your most profitable option will appear here.",
                    actionLabel = "Add item",
                    onAction = onAdd
                )
            }
        } else {
            item {
                CompactOpportunity(
                    rank = 1,
                    record = bestOpportunity,
                    item = catalogIndex.find(bestOpportunity),
                    calculation = calculations[bestOpportunity.id],
                    onClick = { onEdit(bestOpportunity) }
                )
            }
        }
        item {
            DashboardSectionTitle(
                title = "Recent activity",
                subtitle = "Your latest item changes"
            )
        }
        if (recentActivity.isEmpty()) {
            item {
                DashboardEmptyCard(
                    icon = Icons.Outlined.Inventory2,
                    title = "Nothing recorded yet",
                    message = "Your latest watchlist and trade updates will appear here."
                )
            }
        } else {
            items(
                items = recentActivity,
                key = { "recent-${it.id}" },
                contentType = { "recent" }
            ) { record ->
                DashboardRecentRecord(
                    record = record,
                    item = catalogIndex.find(record),
                    calculation = calculations[record.id],
                    onClick = { onEdit(record) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun DashboardSummaryStrip(
    realizedProfit: Long?,
    invested: Long?,
    activeListings: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardSummaryValue(
                label = "Realized",
                value = realizedProfit?.let { "${it.kamasText()} K" } ?: "Too large",
                valueColor = realizedProfit?.profitColor(),
                modifier = Modifier.weight(1f)
            )
            DashboardSummaryDivider()
            DashboardSummaryValue(
                label = "Invested",
                value = invested?.let { "${it.kamasText()} K" } ?: "Too large",
                modifier = Modifier.weight(1f)
            )
            DashboardSummaryDivider()
            DashboardSummaryValue(
                label = "Active",
                value = activeListings.toString(),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DashboardSummaryValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor ?: MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DashboardSummaryDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(42.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    )
}

@Composable
private fun DashboardSectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DashboardEmptyCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                actionLabel?.let {
                    TextButton(
                        onClick = onAction,
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                    ) {
                        Text(it)
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardRecentRecord(
    record: TradeRecord,
    item: DofusItem?,
    calculation: TradeCalculation?,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ItemArtwork(item, record.iconUrl, record.name, Modifier.size(42.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    record.name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    record.status.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusTextColor(record.status)
                )
            }
            calculation?.let {
                Text(
                    "${it.profit.kamasText()} K",
                    fontWeight = FontWeight.Bold,
                    color = it.profit.profitColor()
                )
            }
        }
    }
}

@Composable
private fun LegacyDashboardPage(
    records: List<TradeRecord>,
    catalogIndex: DofusCatalogIndex,
    contentPadding: PaddingValues,
    onAdd: () -> Unit,
    onEdit: (TradeRecord) -> Unit
) {
    val calculations = remember(records) {
        records.associate { it.id to TradeMath.calculate(it) }
    }
    val sold = remember(records) { records.filter { it.status == TradeStatus.SOLD } }
    val active = remember(records) {
        records.filter { it.status == TradeStatus.BOUGHT || it.status == TradeStatus.LISTED }
    }
    val opportunities = remember(records, calculations) {
        records
            .filter { it.status != TradeStatus.SOLD }
            .sortedByDescending { calculations[it.id]?.profit ?: Long.MIN_VALUE }
            .take(5)
    }
    val realizedProfit = remember(sold, calculations) {
        safeSum(sold.mapNotNull { calculations[it.id]?.profit })
    }
    val invested = remember(active, calculations) {
        safeSum(active.mapNotNull {
            calculations[it.id]?.let { calculation ->
                safeAdd(calculation.purchaseTotal, it.otherCosts)
            }
        })
    }
    val expectedProfit = remember(active, calculations) {
        safeSum(active.mapNotNull { calculations[it.id]?.profit })
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Your trading results at a glance.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            MetricCard(
                label = "Realized profit",
                value = realizedProfit,
                detail = "${sold.size} sold ${if (sold.size == 1) "record" else "records"}",
                valueColor = realizedProfit?.profitColor(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    label = "Kamas invested",
                    value = invested,
                    detail = "Bought + listed",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Expected profit",
                    value = expectedProfit,
                    detail = "Bought + listed",
                    modifier = Modifier.weight(1f),
                    valueColor = expectedProfit?.profitColor()
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Top opportunities", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (opportunities.isNotEmpty()) {
                        TextButton(onClick = onAdd) { Text("Add item") }
                    }
                }
                Text(
                    "Ranked from your own target prices—no live market data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (opportunities.isEmpty()) {
            item {
                EmptyState(
                    message = "Add a watchlist item to compare expected profit and ROI.",
                    actionLabel = "Add opportunity",
                    onAction = onAdd
                )
            }
        } else {
            itemsIndexed(opportunities, key = { _, record -> record.id }) { index, record ->
                CompactOpportunity(
                    rank = index + 1,
                    record = record,
                    item = catalogIndex.find(record),
                    calculation = calculations[record.id],
                    onClick = { onEdit(record) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

private data class ItemPerformance(
    val name: String,
    val type: String,
    val iconUrl: String?,
    val sales: Int,
    val units: Long,
    val profit: Long,
    val averageDays: Double?
)

private data class TypePerformance(
    val type: String,
    val sales: Int,
    val profit: Long
)

@Composable
private fun InsightsPage(
    records: List<TradeRecord>,
    catalogIndex: DofusCatalogIndex,
    contentPadding: PaddingValues
) {
    val now = System.currentTimeMillis()
    val calculations = remember(records) {
        records.associate { it.id to TradeMath.calculate(it) }
    }
    val soldRecords = remember(records) {
        records.filter { it.status == TradeStatus.SOLD }
    }
    val activeRecords = remember(records) {
        records.filter { it.status == TradeStatus.BOUGHT || it.status == TradeStatus.LISTED }
    }
    val soldWithCalculations = remember(soldRecords, calculations) {
        soldRecords.mapNotNull { record ->
            calculations[record.id]?.let { record to it }
        }
    }
    val lockedKamas = remember(activeRecords, calculations) {
        safeSum(activeRecords.mapNotNull { record ->
            calculations[record.id]?.let { calculation ->
                safeAdd(calculation.purchaseTotal, record.otherCosts)
            }
        })
    }
    val sevenDayProfit = remember(soldWithCalculations, now) {
        val profits = soldWithCalculations
            .filter { (record, _) -> record.soldAt?.let { it >= now - 7L * MILLIS_PER_DAY } == true }
            .map { it.second.profit }
        profits.takeIf { it.isNotEmpty() }?.let(::safeSum)
    }
    val thirtyDayProfit = remember(soldWithCalculations, now) {
        val profits = soldWithCalculations
            .filter { (record, _) -> record.soldAt?.let { it >= now - 30L * MILLIS_PER_DAY } == true }
            .map { it.second.profit }
        profits.takeIf { it.isNotEmpty() }?.let(::safeSum)
    }
    val timedDurations = remember(soldRecords) { soldRecords.mapNotNull { it.saleDurationDays() } }
    val averageDays = timedDurations.takeIf { it.isNotEmpty() }?.average()
    val targetDifference = remember(soldWithCalculations) {
        val differences = soldWithCalculations.mapNotNull { (record, actual) ->
            TradeMath.calculateExpected(record)?.let { expected ->
                runCatching { Math.subtractExact(actual.profit, expected.profit) }.getOrNull()
            }
        }
        differences.takeIf { it.isNotEmpty() }?.let(::safeSum)
    }
    val listedRecords = remember(records) { records.filter { it.status == TradeStatus.LISTED } }
    val freshListings = listedRecords.count { it.listingAgeDays(now) in 0..2 }
    val agingListings = listedRecords.count { it.listingAgeDays(now) in 3..6 }
    val staleListings = listedRecords.count { it.listingAgeDays(now) >= 7 }
    val unknownListingAge = listedRecords.count { it.lastListingActivityAt() == null }
    val itemPerformance = remember(soldWithCalculations, catalogIndex) {
        soldWithCalculations
            .groupBy { (record, _) -> record.itemGroupKey() }
            .mapNotNull { (_, entries) ->
                val firstRecord = entries.first().first
                val catalogItem = catalogIndex.find(firstRecord)
                val profits = entries.map { it.second.profit }
                val units = safeSum(entries.map { it.first.quantity }) ?: return@mapNotNull null
                val profit = safeSum(profits) ?: return@mapNotNull null
                val durations = entries.mapNotNull { it.first.saleDurationDays() }
                ItemPerformance(
                    name = firstRecord.name,
                    type = catalogItem?.type ?: "Custom items",
                    iconUrl = catalogItem?.iconUrl ?: firstRecord.iconUrl,
                    sales = entries.size,
                    units = units,
                    profit = profit,
                    averageDays = durations.takeIf { it.isNotEmpty() }?.average()
                )
            }
    }
    val repeatableWinners = itemPerformance
        .filter { it.sales >= 2 && it.profit > 0L }
        .sortedByDescending { it.profit }
        .take(5)
    val topItems = itemPerformance
        .sortedByDescending { it.profit }
        .take(5)
    val typePerformance = itemPerformance
        .groupBy { it.type }
        .mapNotNull { (type, items) ->
            safeSum(items.map { it.profit })?.let { profit ->
                TypePerformance(type, items.sumOf { it.sales }, profit)
            }
        }
        .sortedByDescending { it.profit }
        .take(5)
    val losses = soldWithCalculations
        .filter { it.second.profit < 0L }
        .sortedBy { it.second.profit }
    val totalLoss = losses.takeIf { it.isNotEmpty() }?.let {
        safeSum(it.map { entry -> entry.second.profit })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Insights",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Calculated only from your recorded trades.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    label = "Kamas locked",
                    value = lockedKamas,
                    detail = "${activeRecords.size} bought + listed",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Profit · 30 days",
                    value = thirtyDayProfit,
                    detail = "Sales with real dates",
                    valueColor = thirtyDayProfit?.profitColor(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HistoryMetric(
                    label = "Average sell time",
                    value = averageDays?.let { "${it.oneDecimalText()} days" } ?: "—",
                    detail = "${timedDurations.size} timed sales",
                    modifier = Modifier.weight(1f)
                )
                HistoryMetric(
                    label = "Actual vs target",
                    value = targetDifference?.let { "${it.kamasText()} K" } ?: "—",
                    detail = "Profit difference",
                    valueColor = targetDifference?.profitColor(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            InsightSection(title = "Recent performance") {
                InsightValueRow("Last 7 days", sevenDayProfit?.let { "${it.kamasText()} K" } ?: "—")
                InsightValueRow("Last 30 days", thirtyDayProfit?.let { "${it.kamasText()} K" } ?: "—")
                Text(
                    "Older records without real sale timestamps are excluded.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            InsightSection(title = "Listing age") {
                InsightValueRow("Fresh · under 3 days", freshListings.toString())
                InsightValueRow("Aging · 3–6 days", agingListings.toString())
                InsightValueRow("Needs attention · 7+ days", staleListings.toString())
                if (unknownListingAge > 0) {
                    InsightValueRow("Date unavailable", unknownListingAge.toString())
                }
            }
        }
        item {
            InsightSection(title = "Profit by item") {
                if (topItems.isEmpty()) {
                    Text(
                        "Complete a sale to rank items.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    topItems.forEachIndexed { index, item ->
                        InsightRankRow(
                            rank = index + 1,
                            label = item.name,
                            detail = "${item.sales} ${if (item.sales == 1) "sale" else "sales"} · ${item.units} units",
                            amount = item.profit,
                            iconUrl = item.iconUrl
                        )
                    }
                }
            }
        }
        item {
            InsightSection(title = "Repeatable winners") {
                if (repeatableWinners.isEmpty()) {
                    Text(
                        "Record at least two profitable completed sales of the same item.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    repeatableWinners.forEachIndexed { index, item ->
                        InsightRankRow(
                            rank = index + 1,
                            label = item.name,
                            detail = "${item.sales} sales · ${item.units} units" +
                                (item.averageDays?.let { " · ${it.oneDecimalText()}d avg" } ?: ""),
                            amount = item.profit,
                            iconUrl = item.iconUrl
                        )
                    }
                }
            }
        }
        item {
            InsightSection(title = "Profit by item type") {
                if (typePerformance.isEmpty()) {
                    Text(
                        "Complete a sale to compare item types.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    typePerformance.forEachIndexed { index, type ->
                        InsightRankRow(
                            rank = index + 1,
                            label = type.type,
                            detail = "${type.sales} completed ${if (type.sales == 1) "sale" else "sales"}",
                            amount = type.profit
                        )
                    }
                }
            }
        }
        item {
            InsightSection(title = "Loss report") {
                if (losses.isEmpty()) {
                    Text(
                        "No recorded sold trades have a loss.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    InsightValueRow("Total loss", "${totalLoss?.kamasText() ?: "—"} K")
                    losses.take(3).forEach { (record, calculation) ->
                        InsightRankRow(
                            rank = null,
                            label = record.name,
                            detail = "${record.quantity} unit${if (record.quantity == 1L) "" else "s"}",
                            amount = calculation.profit,
                            iconUrl = catalogIndex.find(record)?.iconUrl ?: record.iconUrl
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun InsightSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun InsightValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InsightRankRow(
    rank: Int?,
    label: String,
    detail: String,
    amount: Long,
    iconUrl: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        rank?.let {
            Text(
                "#$it",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        iconUrl?.let {
            ItemArtwork(
                item = null,
                fallbackIconUrl = it,
                itemName = label,
                modifier = Modifier.size(38.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            "${amount.kamasText()} K",
            fontWeight = FontWeight.Bold,
            color = amount.profitColor()
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: Long?,
    detail: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            if (value == null) {
                Text(
                    "Total too large",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                KamasAmount(
                    value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = valueColor ?: Color.Unspecified
                )
            }
            Text(
                detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompactOpportunity(
    rank: Int,
    record: TradeRecord,
    item: DofusItem?,
    calculation: TradeCalculation?,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ItemArtwork(item, record.iconUrl, record.name, Modifier.size(46.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("#$rank  ${record.name}", fontWeight = FontWeight.SemiBold)
                Text(
                    "${record.status.label} · ${record.quantity} unit${if (record.quantity == 1L) "" else "s"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (calculation != null) {
                Column(horizontalAlignment = Alignment.End) {
                    KamasAmount(
                        calculation.profit,
                        fontWeight = FontWeight.Bold,
                        color = calculation.profit.profitColor()
                    )
                    Text(
                        calculation.roi.roiText(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordsPage(
    title: String,
    subtitle: String,
    records: List<TradeRecord>,
    catalogIndex: DofusCatalogIndex,
    contentPadding: PaddingValues,
    availableFilters: List<TradeStatus>,
    allowTimingSorts: Boolean,
    defaultSort: SortOption,
    emptyMessage: String,
    onAdd: () -> Unit,
    onEdit: (TradeRecord) -> Unit,
    onAdvance: (TradeRecord) -> Unit,
    onRecordSale: (TradeRecord) -> Unit,
    onUpdateListing: (TradeRecord) -> Unit,
    onBuyAgain: (TradeRecord) -> Unit,
    onChangeStage: (TradeRecord) -> Unit,
    onHistory: (TradeRecord) -> Unit,
    onDelete: (TradeRecord) -> Unit
) {
    var search by rememberSaveable(title) { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<TradeStatus?>(null) }
    var sortName by rememberSaveable(title) { mutableStateOf(defaultSort.name) }
    val sortOption = SortOption.valueOf(sortName)
    val now = System.currentTimeMillis()
    val calculations = remember(records) {
        records.associate { it.id to TradeMath.calculate(it) }
    }
    val visibleRecords = remember(records, calculations, search, selectedStatus, sortOption) {
        val filtered = records
            .filter { it.name.contains(search.trim(), ignoreCase = true) }
            .filter { selectedStatus == null || it.status == selectedStatus }
        when (sortOption) {
            SortOption.MOST_PROFIT ->
                filtered.sortedByDescending { calculations[it.id]?.profit ?: Long.MIN_VALUE }
            SortOption.HIGHEST_ROI ->
                filtered.sortedByDescending { calculations[it.id]?.roi ?: Double.NEGATIVE_INFINITY }
            SortOption.PROFIT_PER_DAY ->
                filtered.sortedByDescending {
                    it.realizedProfitPerDay(calculations[it.id]) ?: Long.MIN_VALUE
                }
            SortOption.OLDEST_LISTING ->
                filtered.sortedWith(
                    compareBy<TradeRecord> { it.status != TradeStatus.LISTED || it.listedAt == null }
                        .thenBy { it.listedAt ?: Long.MAX_VALUE }
                )
            SortOption.NEWEST -> filtered.sortedByDescending { it.createdAt }
            SortOption.NAME -> filtered.sortedBy { it.name.lowercase(Locale.getDefault()) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search by item name") },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null)
                },
                singleLine = true
            )
        }
        if (availableFilters.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null },
                        label = { Text("All") }
                    )
                    availableFilters.forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(status.label) }
                        )
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${visibleRecords.size} ${if (visibleRecords.size == 1) "item" else "items"}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SortMenu(
                    selected = sortOption,
                    options = if (allowTimingSorts) SortOption.entries else {
                        SortOption.entries.filterNot {
                            it == SortOption.PROFIT_PER_DAY || it == SortOption.OLDEST_LISTING
                        }
                    },
                    onSelected = { sortName = it.name }
                )
            }
        }

        if (visibleRecords.isEmpty()) {
            item {
                EmptyState(
                    message = if (records.isEmpty()) emptyMessage else "No items match your search and filters.",
                    actionLabel = if (records.isEmpty()) "Add item" else null,
                    onAction = onAdd
                )
            }
        } else {
            items(
                items = visibleRecords,
                key = { it.id },
                contentType = { it.status }
            ) { record ->
                TradeCard(
                    record = record,
                    item = catalogIndex.find(record),
                    calculation = calculations[record.id],
                    now = now,
                    onEdit = { onEdit(record) },
                    onAdvance = { onAdvance(record) },
                    onRecordSale = { onRecordSale(record) },
                    onUpdateListing = { onUpdateListing(record) },
                    onBuyAgain = { onBuyAgain(record) },
                    onChangeStage = { onChangeStage(record) },
                    onHistory = { onHistory(record) },
                    onDelete = { onDelete(record) }
                )
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun SortMenu(
    selected: SortOption,
    options: List<SortOption>,
    onSelected: (SortOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(selected.label)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyState(message: String, actionLabel: String?, onAction: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            actionLabel?.let {
                Button(onClick = onAction) { Text(it) }
            }
        }
    }
}

@Composable
private fun TradeCard(
    record: TradeRecord,
    item: DofusItem?,
    calculation: TradeCalculation?,
    now: Long,
    onEdit: () -> Unit,
    onAdvance: () -> Unit,
    onRecordSale: () -> Unit,
    onUpdateListing: () -> Unit,
    onBuyAgain: () -> Unit,
    onChangeStage: () -> Unit,
    onHistory: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember(record.id) { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ItemArtwork(item, record.iconUrl, record.name, Modifier.size(44.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            record.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${record.status.label} · ${record.quantity} unit${if (record.quantity == 1L) "" else "s"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = statusTextColor(record.status)
                        )
                    }
                }
                if (calculation != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${calculation.profit.kamasText()} K",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = calculation.profit.profitColor()
                        )
                        Text(
                            calculation.roi.roiText(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (calculation == null) {
                Text(
                    "Calculation unavailable: values are too large.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                val revenueLabel = when (record.status) {
                    TradeStatus.SOLD -> "Sold"
                    TradeStatus.LISTED -> if (record.listingPricePerUnit != null) "Listed" else "Target"
                    TradeStatus.WATCHLIST, TradeStatus.BOUGHT -> "Target"
                }
                Text(
                    "Cost ${calculation.totalCost.kamasText()} K  ·  " +
                        "$revenueLabel ${calculation.revenue.kamasText()} K  ·  " +
                        "Fee ${record.feeBasisPoints.feeText()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                record.timingSummary(calculation, now)?.let { summary ->
                    Text(
                        summary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (record.status == TradeStatus.LISTED && record.listingAgeDays(now) >= 7L) {
                    Text(
                        "Needs attention · listing unchanged for ${record.listingAgeDays(now)}d",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (record.status != TradeStatus.SOLD) {
                    Button(
                        onClick = if (record.status == TradeStatus.LISTED) onRecordSale else onAdvance,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            when (record.status) {
                                TradeStatus.WATCHLIST -> "Mark bought"
                                TradeStatus.BOUGHT -> "Mark listed"
                                TradeStatus.LISTED -> "Record sale"
                                TradeStatus.SOLD -> ""
                            }
                        )
                    }
                } else {
                    OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                        Text("Edit sale")
                    }
                }
                TextButton(onClick = onChangeStage) { Text("Status") }
                Box {
                    TextButton(onClick = { menuExpanded = true }) { Text("More") }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        if (record.status != TradeStatus.SOLD) {
                            DropdownMenuItem(
                                text = { Text("Edit trade") },
                                onClick = {
                                    menuExpanded = false
                                    onEdit()
                                }
                            )
                        }
                        if (record.status == TradeStatus.LISTED) {
                            DropdownMenuItem(
                                text = { Text("Update listing") },
                                onClick = {
                                    menuExpanded = false
                                    onUpdateListing()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Item history") },
                            onClick = {
                                menuExpanded = false
                                onHistory()
                            }
                        )
                        if (record.status != TradeStatus.WATCHLIST) {
                            DropdownMenuItem(
                                text = { Text("Buy again") },
                                onClick = {
                                    menuExpanded = false
                                    onBuyAgain()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemArtwork(
    item: DofusItem?,
    fallbackIconUrl: String?,
    itemName: String,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val iconUrl = item?.iconUrl ?: fallbackIconUrl
    var bitmap by remember(iconUrl) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(iconUrl) {
        bitmap = if (iconUrl == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                DofusIconCache.load(context, iconUrl)
            }
        }
    }

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
    ) {
        val loadedBitmap = bitmap
        if (loadedBitmap == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    itemName.trim().firstOrNull()?.uppercase() ?: "?",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Image(
                bitmap = loadedBitmap.asImageBitmap(),
                contentDescription = "$itemName icon",
                modifier = Modifier.fillMaxSize().padding(4.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun ItemHistoryDialog(
    selectedRecord: TradeRecord,
    matchingRecords: List<TradeRecord>,
    item: DofusItem?,
    onDismiss: () -> Unit,
    onEdit: (TradeRecord) -> Unit,
    onBuyAgain: (TradeRecord) -> Unit
) {
    val calculations = remember(matchingRecords) {
        matchingRecords.associate { it.id to TradeMath.calculate(it) }
    }
    val soldRecords = remember(matchingRecords) {
        matchingRecords.filter { it.status == TradeStatus.SOLD }
    }
    val sortedRecords = remember(matchingRecords) {
        matchingRecords.sortedByDescending { it.soldAt ?: it.updatedAt }
    }
    val soldCalculations = soldRecords.mapNotNull { calculations[it.id] }
    val totalProfit = soldCalculations.takeIf { it.isNotEmpty() }?.let { calculationsForSales ->
        safeSum(calculationsForSales.map { it.profit })
    }
    val totalUnits = safeSum(soldRecords.map { it.quantity })
    val averageBuyPrice = if (totalUnits != null && totalUnits > 0L) {
        safeSum(soldCalculations.map { it.purchaseTotal })?.div(totalUnits)
    } else null
    val averageSalePrice = if (totalUnits != null && totalUnits > 0L) {
        safeSum(soldCalculations.map { it.revenue })?.div(totalUnits)
    } else null
    val averageRoi = soldCalculations.map { it.roi }.takeIf { it.isNotEmpty() }?.average()
    val saleDurations = soldRecords.mapNotNull { it.saleDurationDays() }
    val averageDays = saleDurations.takeIf { it.isNotEmpty() }?.average()
    val openCount = matchingRecords.count { it.status != TradeStatus.SOLD }
    val listingEvents = matchingRecords
        .flatMap { it.listingEvents }
        .distinctBy { it.id }
        .sortedByDescending { it.timestamp }
    val priceHistory = remember(matchingRecords, selectedRecord) {
        TradePriceHistory.forItem(matchingRecords, selectedRecord)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.9f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ItemArtwork(
                        item = item,
                        fallbackIconUrl = selectedRecord.iconUrl,
                        itemName = selectedRecord.name,
                        modifier = Modifier.size(58.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            selectedRecord.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        val details = listOfNotNull(
                            item?.type,
                            item?.level?.let { "Level $it" }
                        ).joinToString(" · ")
                        Text(
                            details.ifEmpty { "Your recorded history" },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        if (selectedRecord.status != TradeStatus.WATCHLIST) {
                            TextButton(onClick = { onBuyAgain(selectedRecord) }) { Text("Buy again") }
                        }
                        TextButton(onClick = onDismiss) { Text("Close") }
                    }
                }
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            "Your results",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HistoryMetric(
                                label = "Total profit",
                                value = totalProfit?.let { "${it.kamasText()} K" } ?: "—",
                                detail = "${soldRecords.size} completed",
                                modifier = Modifier.weight(1f),
                                valueColor = totalProfit?.profitColor()
                            )
                            HistoryMetric(
                                label = "Average ROI",
                                value = averageRoi?.roiText() ?: "—",
                                detail = "$openCount still open",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HistoryMetric(
                                label = "Average buy",
                                value = averageBuyPrice?.let { "${it.kamasText()} K" } ?: "—",
                                detail = "Per unit · sold trades",
                                modifier = Modifier.weight(1f)
                            )
                            HistoryMetric(
                                label = "Average sale",
                                value = averageSalePrice?.let { "${it.kamasText()} K" } ?: "—",
                                detail = "Per unit · sold trades",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        HistoryMetric(
                            label = "Average time to sell",
                            value = averageDays?.let { "${it.oneDecimalText()} days" } ?: "—",
                            detail = if (saleDurations.isEmpty()) {
                                "Available after a bought-to-sold cycle is tracked"
                            } else {
                                "${saleDurations.size} timed ${if (saleDurations.size == 1) "sale" else "sales"}"
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Text(
                            "Your price history",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (priceHistory.isEmpty()) {
                        item {
                            Text(
                                "Save a non-zero trade price to start the history.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(priceHistory, key = { it.id }) { point ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(point.kind.label, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${point.timestamp.shortDate()} · ${point.quantity} unit${if (point.quantity == 1L) "" else "s"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        "${point.pricePerUnit.kamasText()} K / unit",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            "Listing history",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (listingEvents.isEmpty()) {
                        item {
                            Text(
                                "No listing changes have been recorded yet.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(listingEvents, key = { it.id }) { event ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(event.timestamp.shortDate(), fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (event.addedCost > 0L) {
                                                "Added cost ${event.addedCost.kamasText()} K"
                                            } else {
                                                "No extra cost recorded"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        "${event.pricePerUnit.kamasText()} K",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            "All records",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(
                        items = sortedRecords,
                        key = { it.id },
                        contentType = { it.status }
                    ) { record ->
                        val calculation = calculations[record.id]
                        Card(
                            onClick = { onEdit(record) },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ItemArtwork(
                                    item = item,
                                    fallbackIconUrl = record.iconUrl,
                                    itemName = record.name,
                                    modifier = Modifier.size(40.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${record.status.label} · ${record.quantity} unit${if (record.quantity == 1L) "" else "s"}",
                                        fontWeight = FontWeight.SemiBold,
                                        color = statusTextColor(record.status)
                                    )
                                    Text(
                                        "Updated ${record.updatedAt.shortDate()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    calculation?.let {
                                        record.timingSummary(it, System.currentTimeMillis())?.let { summary ->
                                            Text(
                                                summary,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                calculation?.let {
                                    Text(
                                        "${it.profit.kamasText()} K",
                                        fontWeight = FontWeight.Bold,
                                        color = it.profit.profitColor()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryMetric(
    label: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor ?: Color.Unspecified,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                detail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChangeStageDialog(
    record: TradeRecord,
    onDismiss: () -> Unit,
    onSelected: (TradeStatus) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change status") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    record.name,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Current: ${record.status.statusChoiceTitle()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusTextColor(record.status)
                )
                TradeStatus.entries.forEachIndexed { index, status ->
                    StatusChoice(
                        number = index + 1,
                        status = status,
                        isCurrent = status == record.status,
                        onClick = { onSelected(status) }
                    )
                }
                Text(
                    "Listed asks for a price. Moving backward clears later-stage data. Sold asks for the actual sale price.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep current") }
        }
    )
}

@Composable
private fun StatusChoice(
    number: Int,
    status: TradeStatus,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = !isCurrent,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.primaryContainer,
            disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = RoundedCornerShape(50),
                color = if (isCurrent) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        number.toString(),
                        fontWeight = FontWeight.Bold,
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(status.statusChoiceTitle(), fontWeight = FontWeight.SemiBold)
                Text(
                    status.statusChoiceDescription(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (isCurrent) {
                Text(
                    "Current",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(status: TradeStatus) {
    val (background, foreground) = when (status) {
        TradeStatus.WATCHLIST -> Color(0xFF343239) to Color(0xFFE2DCE7)
        TradeStatus.BOUGHT -> Color(0xFF413514) to Color(0xFFFFDC79)
        TradeStatus.LISTED -> Color(0xFF16384A) to Color(0xFF9DD9F8)
        TradeStatus.SOLD -> Color(0xFF163A25) to Color(0xFF98E4AF)
    }
    Surface(color = background, shape = RoundedCornerShape(50)) {
        Text(
            status.label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = foreground,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ResultLine(label: String, amount: Long) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        KamasAmount(amount, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun KamasAmount(
    amount: Long,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified
) {
    val formattedAmount = remember(amount) { amount.kamasText() }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(formattedAmount, style = style, fontWeight = fontWeight, color = color)
        Spacer(Modifier.width(4.dp))
        Image(
            painter = painterResource(R.drawable.ic_kamas),
            contentDescription = "Kamas",
            modifier = Modifier.size(if (style.fontSize.value >= 20f) 22.dp else 17.dp)
        )
    }
}

@Composable
private fun TradeEditorDialog(
    record: TradeRecord?,
    isNew: Boolean,
    defaultStatus: TradeStatus,
    catalogItems: List<DofusItem>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (TradeRecord) -> Unit
) {
    val stateKey = "${if (isNew) "new" else "edit"}-${record?.id ?: defaultStatus.name}"
    var name by remember(stateKey) { mutableStateOf(record?.name.orEmpty()) }
    var quantity by remember(stateKey) { mutableStateOf(record?.quantity?.toString() ?: "1") }
    var buyPrice by remember(stateKey) { mutableStateOf(record?.buyPricePerUnit?.groupedInput().orEmpty()) }
    var targetPrice by remember(stateKey) { mutableStateOf(record?.targetSalePricePerUnit?.groupedInput().orEmpty()) }
    var listingPrice by remember(stateKey) {
        mutableStateOf(record?.listingPricePerUnit?.groupedInput().orEmpty())
    }
    var actualPrice by remember(stateKey) { mutableStateOf(record?.actualSalePricePerUnit?.groupedInput().orEmpty()) }
    var feePercent by remember(stateKey) {
        mutableStateOf((record?.feeBasisPoints ?: DEFAULT_FEE_BASIS_POINTS).feeText())
    }
    var otherCosts by remember(stateKey) { mutableStateOf(record?.otherCosts?.groupedInput() ?: "0") }
    var notes by remember(stateKey) { mutableStateOf(record?.notes.orEmpty()) }
    var ankamaId by remember(stateKey) { mutableStateOf(record?.ankamaId) }
    var iconUrl by remember(stateKey) { mutableStateOf(record?.iconUrl) }
    val status = record?.status ?: defaultStatus
    var error by remember(stateKey) { mutableStateOf<String?>(null) }
    val editorTitle = when {
        !isNew -> "Edit trade"
        record != null -> "Buy again"
        defaultStatus == TradeStatus.WATCHLIST -> "Add opportunity"
        else -> "Add purchase"
    }
    val saveLabel = when {
        !isNew -> "Save changes"
        record != null -> "Add purchase"
        defaultStatus == TradeStatus.WATCHLIST -> "Add opportunity"
        else -> "Add purchase"
    }

    fun buildRecord(): TradeRecord? {
        val parsedQuantity = quantity.parseLongInput()
        val parsedBuy = buyPrice.parseLongInput()
        val parsedTarget = targetPrice.parseLongInput()
        val parsedListing = listingPrice.parseLongInput()
        val parsedActual = actualPrice.parseLongInput()
        val parsedFee = feePercent.parseFeeBasisPoints()
        val parsedOther = otherCosts.ifBlank { "0" }.parseLongInput()

        error = when {
            name.trim().isEmpty() -> "Enter an item name."
            parsedQuantity == null || parsedQuantity < 1L -> "Quantity must be at least 1."
            parsedBuy == null -> "Enter a valid buy price per unit."
            parsedTarget == null -> "Enter a valid target sale price per unit."
            status == TradeStatus.LISTED && parsedListing == null ->
                "Enter the current listing price per unit."
            parsedFee == null || parsedFee !in 0..MAX_FEE_BASIS_POINTS ->
                "Market fee must be between 0% and 100%, with up to two decimal places."
            parsedOther == null -> "Enter valid other total costs."
            status == TradeStatus.SOLD && parsedActual == null ->
                "Actual sale price per unit is required for a sold trade."
            else -> null
        }
        if (error != null) return null

        val now = System.currentTimeMillis()
        val candidate = TradeRecord(
            id = if (isNew) UUID.randomUUID().toString() else requireNotNull(record).id,
            name = name.trim(),
            quantity = parsedQuantity!!,
            buyPricePerUnit = parsedBuy!!,
            targetSalePricePerUnit = parsedTarget!!,
            actualSalePricePerUnit = parsedActual,
            feeBasisPoints = parsedFee!!,
            otherCosts = parsedOther!!,
            notes = notes.trim(),
            status = status,
            createdAt = if (isNew) now else requireNotNull(record).createdAt,
            updatedAt = now,
            ankamaId = ankamaId,
            iconUrl = iconUrl,
            boughtAt = if (isNew) {
                if (status == TradeStatus.BOUGHT) now else null
            } else record?.boughtAt,
            listedAt = if (isNew) {
                if (status == TradeStatus.LISTED) now else null
            } else record?.listedAt,
            soldAt = if (isNew) {
                if (status == TradeStatus.SOLD) now else null
            } else record?.soldAt,
            listingPricePerUnit = if (status == TradeStatus.LISTED) parsedListing else {
                record?.listingPricePerUnit
            },
            listingEvents = if (
                isNew && status == TradeStatus.LISTED && parsedListing != null
            ) {
                listOf(
                    ListingEvent(
                        id = UUID.randomUUID().toString(),
                        timestamp = now,
                        pricePerUnit = parsedListing,
                        addedCost = 0L
                    )
                )
            } else {
                record?.listingEvents.orEmpty()
            }
        )
        if (TradeMath.calculate(candidate) == null) {
            error = "These values are too large to calculate safely. Reduce one or more amounts."
            return null
        }
        return candidate
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.94f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            editorTitle,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(12.dp))
                        StatusBadge(status)
                    }
                    ItemNameField(
                        value = name,
                        selectedIconUrl = iconUrl,
                        catalogItems = catalogItems,
                        onValueChange = {
                            name = it
                            ankamaId = null
                            iconUrl = null
                        },
                        onItemSelected = { item ->
                            name = item.name
                            ankamaId = item.ankamaId
                            iconUrl = item.iconUrl
                        }
                    )
                    WholeNumberField(
                        label = "Quantity",
                        value = quantity,
                        onValueChange = { quantity = it.filter(Char::isDigit) },
                        showKamas = false
                    )
                    WholeNumberField("Buy price per unit", buyPrice, { buyPrice = it })
                    WholeNumberField("Target sale price per unit", targetPrice, { targetPrice = it })
                    if (status == TradeStatus.LISTED) {
                        WholeNumberField(
                            label = "Current listing price per unit",
                            value = listingPrice,
                            onValueChange = { listingPrice = it },
                            supportingText = "Kept separate from your original target."
                        )
                    }
                    OutlinedTextField(
                        value = feePercent,
                        onValueChange = { feePercent = it.formatFeeInput() },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Market fee % (editable)") },
                        supportingText = {
                            Text("Starts at 2%. Verify your rate; enter relisting costs below.")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    WholeNumberField(
                        label = "Other total costs",
                        value = otherCosts,
                        onValueChange = { otherCosts = it },
                        supportingText = "Include relisting or other manual costs."
                    )
                    if (status == TradeStatus.SOLD) {
                        WholeNumberField(
                            label = "Actual sale price per unit",
                            value = actualPrice,
                            onValueChange = { actualPrice = it },
                            supportingText = "Required before this trade can be saved as sold."
                        )
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Notes") },
                        minLines = 3,
                        maxLines = 6
                    )

                    EditorPreview(
                        quantity = quantity.parseLongInput(),
                        buyPrice = buyPrice.parseLongInput(),
                        targetPrice = targetPrice.parseLongInput(),
                        listingPrice = listingPrice.parseLongInput(),
                        actualPrice = actualPrice.parseLongInput(),
                        feeBasisPoints = feePercent.parseFeeBasisPoints(),
                        otherCosts = otherCosts.ifBlank { "0" }.parseLongInput(),
                        status = status
                    )
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = !isSaving,
                        onClick = {
                            val candidate = buildRecord()
                            if (candidate != null) {
                                onSave(candidate)
                            }
                        }
                    ) {
                        Text(
                            if (isSaving) "Saving…"
                            else saveLabel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemNameField(
    value: String,
    selectedIconUrl: String?,
    catalogItems: List<DofusItem>,
    onValueChange: (String) -> Unit,
    onItemSelected: (DofusItem) -> Unit
) {
    var showSuggestions by remember { mutableStateOf(false) }
    val query = value.trim()
    val matches = remember(catalogItems, query) {
        if (query.length < 2) emptyList()
        else catalogItems.filter { it.name.contains(query, ignoreCase = true) }.take(6)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                showSuggestions = true
            },
            modifier = Modifier.fillMaxWidth().onFocusChanged { focusState ->
                if (!focusState.isFocused) showSuggestions = false
            },
            label = { Text("Item name") },
            placeholder = { Text("Type any item name") },
            leadingIcon = selectedIconUrl?.let { url ->
                {
                    ItemArtwork(
                        item = null,
                        fallbackIconUrl = url,
                        itemName = value,
                        modifier = Modifier.size(38.dp)
                    )
                }
            },
            supportingText = {
                Text("Choose a catalog item to cache its icon. Manual names still work.")
            },
            singleLine = true
        )
        if (showSuggestions && matches.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().heightIn(max = 210.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    matches.forEach { item ->
                        TextButton(
                            onClick = {
                                onItemSelected(item)
                                showSuggestions = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ItemArtwork(
                                item = item,
                                fallbackIconUrl = null,
                                itemName = item.name,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            val detail = listOfNotNull(
                                item.type,
                                item.level?.let { "level $it" }
                            ).joinToString(" · ")
                            Text(
                                if (detail.isEmpty()) item.name else "${item.name} — $detail",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WholeNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    showKamas: Boolean = true,
    supportingText: String? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val fieldValue = remember(value) {
        TextFieldValue(value, selection = TextRange(value.length))
    }
    val digits = value.filter(Char::isDigit)

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        OutlinedTextField(
            value = fieldValue,
            onValueChange = { onValueChange(it.text.formatWholeNumberInput()) },
            modifier = Modifier.fillMaxWidth().onFocusChanged { isFocused = it.isFocused },
            label = { Text(label) },
            prefix = if (showKamas) {
                {
                    Image(
                        painter = painterResource(R.drawable.ic_kamas),
                        contentDescription = "Kamas",
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else null,
            supportingText = supportingText?.let { text -> { Text(text) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            singleLine = true
        )
        if (showKamas && isFocused) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Quick input",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    enabled = digits.isNotEmpty() && digits != "0",
                    onClick = {
                        onValueChange((digits + "000").take(18).formatWholeNumberInput())
                    }
                ) { Text("+000") }
                TextButton(
                    enabled = digits.isNotEmpty() && digits != "0",
                    onClick = {
                        onValueChange((digits + "000000").take(18).formatWholeNumberInput())
                    }
                ) { Text("+000 000") }
                TextButton(
                    enabled = digits.isNotEmpty(),
                    onClick = { onValueChange("") }
                ) { Text("Clear") }
            }
        }
    }
}

@Composable
private fun EditorPreview(
    quantity: Long?,
    buyPrice: Long?,
    targetPrice: Long?,
    listingPrice: Long?,
    actualPrice: Long?,
    feeBasisPoints: Int?,
    otherCosts: Long?,
    status: TradeStatus
) {
    if (
        quantity == null || quantity < 1L || buyPrice == null || targetPrice == null ||
        feeBasisPoints == null || feeBasisPoints !in 0..MAX_FEE_BASIS_POINTS ||
        otherCosts == null || (status == TradeStatus.LISTED && listingPrice == null) ||
        (status == TradeStatus.SOLD && actualPrice == null)
    ) return

    val preview = TradeRecord(
        id = "preview",
        name = "Preview",
        quantity = quantity,
        buyPricePerUnit = buyPrice,
        targetSalePricePerUnit = targetPrice,
        actualSalePricePerUnit = actualPrice,
        feeBasisPoints = feeBasisPoints,
        otherCosts = otherCosts,
        notes = "",
        status = status,
        createdAt = 0,
        updatedAt = 0,
        listingPricePerUnit = listingPrice
    )
    val calculation = TradeMath.calculate(preview) ?: return
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                if (status == TradeStatus.SOLD) "Realized result" else "Expected result",
                fontWeight = FontWeight.Bold
            )
            ResultLine("Revenue", calculation.revenue)
            ResultLine("Market fee", -calculation.marketFee)
            ResultLine("Total cost", calculation.totalCost)
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Profit", fontWeight = FontWeight.Bold)
                Column(horizontalAlignment = Alignment.End) {
                    KamasAmount(
                        calculation.profit,
                        fontWeight = FontWeight.Bold,
                        color = calculation.profit.profitColor()
                    )
                    Text(calculation.roi.roiText(), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun RecordSaleDialog(
    record: TradeRecord,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long) -> Unit
) {
    var actualPrice by remember(record.id) {
        mutableStateOf(record.actualSalePricePerUnit?.groupedInput().orEmpty())
    }
    var soldQuantity by remember(record.id) { mutableStateOf(record.quantity.toString()) }
    var error by remember(record.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record sale") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${record.name} · ${record.quantity} available")
                if (record.quantity > 1L) {
                    WholeNumberField(
                        label = "Quantity sold",
                        value = soldQuantity,
                        onValueChange = { soldQuantity = it.filter(Char::isDigit) },
                        showKamas = false,
                        supportingText = "The unsold quantity stays ${record.status.label.lowercase()}."
                    )
                }
                WholeNumberField(
                    label = "Actual sale price per unit",
                    value = actualPrice,
                    onValueChange = { actualPrice = it }
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedQuantity = soldQuantity.parseLongInput()
                    val parsedPrice = actualPrice.parseLongInput()
                    if (parsedQuantity == null || parsedQuantity !in 1..record.quantity) {
                        error = "Quantity sold must be between 1 and ${record.quantity}."
                    } else if (parsedPrice == null) {
                        error = "Enter the actual sale price per unit."
                    } else {
                        val candidate = record.saleFragment(parsedQuantity, parsedPrice, 0L)
                        if (candidate == null || TradeMath.calculate(candidate) == null) {
                            error = "This amount is too large to calculate safely."
                        } else {
                            onConfirm(parsedQuantity, parsedPrice)
                        }
                    }
                }
            ) { Text("Save sale") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ListingDialog(
    record: TradeRecord,
    isRelist: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long) -> Unit
) {
    var price by remember(record.id, isRelist) {
        mutableStateOf(
            (record.listingPricePerUnit ?: record.targetSalePricePerUnit).groupedInput()
        )
    }
    var addedCost by remember(record.id, isRelist) { mutableStateOf("0") }
    var error by remember(record.id, isRelist) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isRelist) "Update listing" else "List item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${record.name} · ${record.quantity} unit${if (record.quantity == 1L) "" else "s"}")
                WholeNumberField(
                    label = "Current listing price per unit",
                    value = price,
                    onValueChange = { price = it },
                    supportingText = "Your target stays ${record.targetSalePricePerUnit.kamasText()} K."
                )
                WholeNumberField(
                    label = if (isRelist) "Additional relisting cost" else "Additional listing cost",
                    value = addedCost,
                    onValueChange = { addedCost = it },
                    supportingText = "Use 0 when the fee is already covered by your percentage."
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedPrice = price.parseLongInput()
                    val parsedCost = addedCost.ifBlank { "0" }.parseLongInput()
                    error = when {
                        parsedPrice == null -> "Enter a valid listing price per unit."
                        parsedCost == null -> "Enter a valid additional cost."
                        safeAdd(record.otherCosts, parsedCost) == null ->
                            "The additional cost is too large."
                        else -> null
                    }
                    if (error == null) onConfirm(parsedPrice!!, parsedCost!!)
                }
            ) { Text(if (isRelist) "Save listing" else "Mark listed") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private object TradeStorage {
    private const val FILE_NAME = "trade_records_v2.json"
    private const val DOCUMENT_VERSION = 4
    private const val LEGACY_PREFERENCES = "trade_profit"
    private const val LEGACY_KEY = "saved_trades"

    fun loadOrMigrate(context: Context): StorageLoadResult {
        val baseFile = File(context.filesDir, FILE_NAME)
        if (baseFile.exists()) return read(baseFile)

        val imported = readLegacy(context)
        return when (val write = save(context, imported)) {
            StorageWriteResult.Success -> StorageLoadResult(
                records = imported,
                message = if (imported.isNotEmpty()) {
                    "Imported ${imported.size} saved ${if (imported.size == 1) "sale" else "sales"} from v2."
                } else null
            )
            is StorageWriteResult.Failure -> StorageLoadResult(
                records = imported,
                message = "Could not create local storage. ${write.message}"
            )
        }
    }

    fun save(context: Context, records: List<TradeRecord>): StorageWriteResult {
        val atomicFile = AtomicFile(File(context.filesDir, FILE_NAME))
        var output: FileOutputStream? = null
        return try {
            val root = JSONObject().apply {
                put("version", DOCUMENT_VERSION)
                put("records", JSONArray().apply {
                    records.forEach { put(it.toJson()) }
                })
            }
            val bytes = root.toString().toByteArray(StandardCharsets.UTF_8)
            output = atomicFile.startWrite()
            output.write(bytes)
            output.flush()
            atomicFile.finishWrite(output)
            StorageWriteResult.Success
        } catch (error: Exception) {
            output?.let { stream -> runCatching { atomicFile.failWrite(stream) } }
            StorageWriteResult.Failure(
                "Save failed; your last change was not applied. ${error.message ?: "Unknown storage error."}"
            )
        }
    }

    private fun read(baseFile: File): StorageLoadResult = runCatching {
        val root = AtomicFile(baseFile).openRead().bufferedReader(StandardCharsets.UTF_8).use {
            JSONObject(it.readText())
        }
        require(root.getInt("version") in 2..DOCUMENT_VERSION) {
            "Unsupported data version."
        }
        val array = root.getJSONArray("records")
        val records = buildList {
            repeat(array.length()) { index ->
                array.optJSONObject(index)?.toTradeRecordOrNull()?.let(::add)
            }
        }
        val skipped = array.length() - records.size
        StorageLoadResult(
            records = records,
            message = if (skipped > 0) {
                "$skipped saved ${if (skipped == 1) "record was" else "records were"} invalid and could not be loaded."
            } else null
        )
    }.getOrElse { error ->
        StorageLoadResult(
            records = emptyList(),
            message = "Saved trades could not be loaded: ${error.message ?: "invalid local data."}"
        )
    }

    private fun readLegacy(context: Context): List<TradeRecord> = runCatching {
        val data = context.getSharedPreferences(LEGACY_PREFERENCES, Context.MODE_PRIVATE)
            .getString(LEGACY_KEY, null) ?: return emptyList()
        val array = JSONArray(data)
        val importedAt = System.currentTimeMillis()
        buildList {
            repeat(array.length()) { index ->
                val item = array.optJSONObject(index) ?: return@repeat
                val purchase = item.legacyKamas("purchase") ?: return@repeat
                val investment = item.legacyKamas("investment") ?: return@repeat
                val sale = item.legacyKamas("sale") ?: return@repeat
                val candidate = TradeRecord(
                    id = UUID.randomUUID().toString(),
                    name = item.optString("name").ifBlank { "Imported item" },
                    quantity = 1L,
                    buyPricePerUnit = purchase,
                    targetSalePricePerUnit = sale,
                    actualSalePricePerUnit = sale,
                    feeBasisPoints = DEFAULT_FEE_BASIS_POINTS,
                    otherCosts = investment,
                    notes = "Imported from Trade Profit v2.",
                    status = TradeStatus.SOLD,
                    createdAt = importedAt + index,
                    updatedAt = importedAt + index
                )
                if (TradeMath.calculate(candidate) != null) add(candidate)
            }
        }
    }.getOrDefault(emptyList())

    private fun TradeRecord.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("quantity", quantity)
        put("buyPricePerUnit", buyPricePerUnit)
        put("targetSalePricePerUnit", targetSalePricePerUnit)
        put("actualSalePricePerUnit", actualSalePricePerUnit ?: JSONObject.NULL)
        put("feeBasisPoints", feeBasisPoints)
        put("otherCosts", otherCosts)
        put("notes", notes)
        put("status", status.name)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
        put("ankamaId", ankamaId ?: JSONObject.NULL)
        put("iconUrl", iconUrl ?: JSONObject.NULL)
        put("boughtAt", boughtAt ?: JSONObject.NULL)
        put("listedAt", listedAt ?: JSONObject.NULL)
        put("soldAt", soldAt ?: JSONObject.NULL)
        put("listingPricePerUnit", listingPricePerUnit ?: JSONObject.NULL)
        put("listingEvents", JSONArray().apply {
            listingEvents.forEach { event -> put(event.toJson()) }
        })
    }

    private fun ListingEvent.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("timestamp", timestamp)
        put("pricePerUnit", pricePerUnit)
        put("addedCost", addedCost)
    }

    private fun JSONObject.toTradeRecordOrNull(): TradeRecord? = runCatching {
        val record = TradeRecord(
            id = getString("id").also { require(it.isNotBlank()) },
            name = getString("name").trim().also { require(it.isNotEmpty()) },
            quantity = getLong("quantity"),
            buyPricePerUnit = getLong("buyPricePerUnit"),
            targetSalePricePerUnit = getLong("targetSalePricePerUnit"),
            actualSalePricePerUnit = if (isNull("actualSalePricePerUnit")) {
                null
            } else {
                getLong("actualSalePricePerUnit")
            },
            feeBasisPoints = getInt("feeBasisPoints"),
            otherCosts = getLong("otherCosts"),
            notes = optString("notes"),
            status = TradeStatus.valueOf(getString("status")),
            createdAt = getLong("createdAt"),
            updatedAt = getLong("updatedAt"),
            ankamaId = if (has("ankamaId") && !isNull("ankamaId")) getInt("ankamaId") else null,
            iconUrl = if (has("iconUrl") && !isNull("iconUrl")) {
                optString("iconUrl").takeIf(::isTrustedDofusIconUrl)
            } else null,
            boughtAt = optionalPositiveLong("boughtAt"),
            listedAt = optionalPositiveLong("listedAt"),
            soldAt = optionalPositiveLong("soldAt"),
            listingPricePerUnit = if (
                has("listingPricePerUnit") && !isNull("listingPricePerUnit")
            ) {
                getLong("listingPricePerUnit").also { require(it >= 0L) }
            } else null,
            listingEvents = optJSONArray("listingEvents")?.let { events ->
                buildList {
                    repeat(events.length()) { index ->
                        events.optJSONObject(index)?.toListingEventOrNull()?.let(::add)
                    }
                }
            }.orEmpty()
        )
        require(TradeMath.calculate(record) != null)
        record
    }.getOrNull()

    private fun JSONObject.toListingEventOrNull(): ListingEvent? = runCatching {
        ListingEvent(
            id = getString("id").also { require(it.isNotBlank()) },
            timestamp = getLong("timestamp").also { require(it > 0L) },
            pricePerUnit = getLong("pricePerUnit").also { require(it >= 0L) },
            addedCost = getLong("addedCost").also { require(it >= 0L) }
        )
    }.getOrNull()
}

private object DofusItemCatalog {
    private const val FILE_NAME = "dofus_all_items_fr.json"

    fun loadOptional(context: Context): List<DofusItem> = runCatching {
        val root = context.assets.open(FILE_NAME).bufferedReader().use { JSONObject(it.readText()) }
        val items = root.getJSONArray("items")
        buildList {
            repeat(items.length()) { index ->
                val item = items.optJSONObject(index) ?: return@repeat
                add(
                    DofusItem(
                        name = item.getString("name"),
                        level = item.optInt("level").takeIf { item.has("level") },
                        type = item.optString("type").ifBlank { null },
                        ankamaId = item.optInt("ankamaId").takeIf { item.has("ankamaId") },
                        iconUrl = item.optString("iconUrl").takeIf(::isTrustedDofusIconUrl)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

private object DofusIconCache {
    private const val MAX_ICON_BYTES = 256 * 1024
    private const val MEMORY_CACHE_BYTES = 4 * 1024 * 1024
    private val memory = object : LruCache<String, Bitmap>(MEMORY_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    private val loadSlots = Semaphore(2, true)

    fun load(context: Context, iconUrl: String): Bitmap? {
        if (!isTrustedDofusIconUrl(iconUrl)) return null
        memory.get(iconUrl)?.let { return it }

        loadSlots.acquire()
        return try {
            memory.get(iconUrl)?.let { return it }

            val directory = File(context.cacheDir, "dofus_item_icons").apply { mkdirs() }
            val cachedFile = File(directory, "${iconUrl.sha256()}.png")
            if (cachedFile.exists()) {
                BitmapFactory.decodeFile(cachedFile.absolutePath)?.let { bitmap ->
                    memory.put(iconUrl, bitmap)
                    return bitmap
                }
                cachedFile.delete()
            }

            runCatching {
                val connection = URL(iconUrl).openConnection() as HttpURLConnection
                try {
                    connection.connectTimeout = 3_500
                    connection.readTimeout = 5_000
                    connection.requestMethod = "GET"
                    connection.setRequestProperty("Accept", "image/png")
                    connection.setRequestProperty("User-Agent", "TradeProfit/3.5 Android")
                    require(connection.responseCode in 200..299)
                    require(connection.contentType?.startsWith("image/png") == true)
                    val expectedSize = connection.contentLength
                    require(expectedSize == -1 || expectedSize in 1..MAX_ICON_BYTES)
                    val bytes = connection.inputStream.use { input ->
                        val buffer = ByteArray(8_192)
                        val output = java.io.ByteArrayOutputStream()
                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break
                            require(output.size() + count <= MAX_ICON_BYTES)
                            output.write(buffer, 0, count)
                        }
                        output.toByteArray()
                    }
                    require(
                        bytes.size >= 8 &&
                            bytes[0] == 0x89.toByte() &&
                            bytes[1] == 0x50.toByte() &&
                            bytes[2] == 0x4E.toByte() &&
                            bytes[3] == 0x47.toByte()
                    )
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        ?: return@runCatching null
                    val temporaryFile = File(directory, "${cachedFile.name}.tmp")
                    runCatching {
                        FileOutputStream(temporaryFile).use { output ->
                            output.write(bytes)
                            output.fd.sync()
                        }
                        if (!temporaryFile.renameTo(cachedFile)) {
                            temporaryFile.delete()
                        }
                    }
                    memory.put(iconUrl, bitmap)
                    bitmap
                } finally {
                    connection.disconnect()
                }
            }.getOrNull()
        } finally {
            loadSlots.release()
        }
    }
}

private fun TradeRecord.moveTo(newStatus: TradeStatus, now: Long): TradeRecord {
    val newBoughtAt = when (newStatus) {
        TradeStatus.WATCHLIST -> null
        TradeStatus.BOUGHT -> boughtAt ?: if (status == TradeStatus.WATCHLIST) now else null
        TradeStatus.LISTED, TradeStatus.SOLD -> boughtAt
    }
    val newListedAt = when (newStatus) {
        TradeStatus.WATCHLIST, TradeStatus.BOUGHT -> null
        TradeStatus.LISTED -> listedAt ?: now
        TradeStatus.SOLD -> listedAt
    }
    val newSoldAt = when (newStatus) {
        TradeStatus.SOLD -> if (status == TradeStatus.SOLD) soldAt else now
        else -> null
    }
    return copy(
        status = newStatus,
        updatedAt = now,
        actualSalePricePerUnit = if (newStatus == TradeStatus.SOLD) {
            actualSalePricePerUnit
        } else {
            null
        },
        boughtAt = newBoughtAt,
        listedAt = newListedAt,
        soldAt = newSoldAt,
        listingPricePerUnit = when (newStatus) {
            TradeStatus.WATCHLIST, TradeStatus.BOUGHT -> null
            TradeStatus.LISTED, TradeStatus.SOLD -> listingPricePerUnit
        }
    )
}

private fun TradeRecord.recordListing(
    pricePerUnit: Long,
    addedCost: Long,
    now: Long
): TradeRecord {
    require(pricePerUnit >= 0L)
    require(addedCost >= 0L)
    return moveTo(TradeStatus.LISTED, now).copy(
        listingPricePerUnit = pricePerUnit,
        otherCosts = Math.addExact(otherCosts, addedCost),
        listingEvents = listingEvents + ListingEvent(
            id = UUID.randomUUID().toString(),
            timestamp = now,
            pricePerUnit = pricePerUnit,
            addedCost = addedCost
        )
    )
}

private fun TradeRecord.recordSale(
    soldQuantity: Long,
    actualPricePerUnit: Long,
    now: Long
): List<TradeRecord> {
    require(soldQuantity in 1..quantity)
    val sold = requireNotNull(saleFragment(soldQuantity, actualPricePerUnit, now))
    if (soldQuantity == quantity) return listOf(sold.copy(id = id))

    val soldCosts = allocateCostForUnits(otherCosts, quantity, soldQuantity)
    val remaining = copy(
        quantity = quantity - soldQuantity,
        actualSalePricePerUnit = null,
        otherCosts = otherCosts - soldCosts,
        updatedAt = now,
        soldAt = null
    )
    return listOf(remaining, sold)
}

private fun TradeRecord.saleFragment(
    soldQuantity: Long,
    actualPricePerUnit: Long,
    now: Long
): TradeRecord? = runCatching {
    require(soldQuantity in 1..quantity)
    require(actualPricePerUnit >= 0L)
    copy(
        id = UUID.randomUUID().toString(),
        quantity = soldQuantity,
        actualSalePricePerUnit = actualPricePerUnit,
        otherCosts = allocateCostForUnits(otherCosts, quantity, soldQuantity),
        status = TradeStatus.SOLD,
        updatedAt = now,
        soldAt = now
    )
}.getOrNull()

private fun allocateCostForUnits(totalCost: Long, totalUnits: Long, selectedUnits: Long): Long {
    require(totalCost >= 0L)
    require(totalUnits >= 1L)
    require(selectedUnits in 1..totalUnits)
    val costPerUnit = totalCost / totalUnits
    val remainder = totalCost % totalUnits
    return Math.addExact(
        Math.multiplyExact(costPerUnit, selectedUnits),
        minOf(remainder, selectedUnits)
    )
}

private fun TradeRecord.sameItemAs(other: TradeRecord): Boolean =
    if (ankamaId != null && other.ankamaId != null) {
        ankamaId == other.ankamaId
    } else {
        name.catalogKey() == other.name.catalogKey()
    }

private fun TradeRecord.itemGroupKey(): String =
    ankamaId?.let { "ankama:$it" } ?: "name:${name.catalogKey()}"

private fun TradeRecord.lastListingActivityAt(): Long? =
    listingEvents.maxOfOrNull { it.timestamp } ?: listedAt

private fun TradeRecord.listingAgeDays(now: Long): Long {
    val activity = lastListingActivityAt() ?: return -1L
    return ((now - activity).coerceAtLeast(0L)) / MILLIS_PER_DAY
}

private fun TradeRecord.saleDurationDays(): Long? {
    val start = boughtAt ?: return null
    val end = soldAt ?: return null
    if (end < start) return null
    return maxOf(1L, ceil((end - start).toDouble() / MILLIS_PER_DAY).toLong())
}

private fun TradeRecord.realizedProfitPerDay(calculation: TradeCalculation?): Long? {
    if (status != TradeStatus.SOLD || calculation == null) return null
    val days = saleDurationDays() ?: return null
    return calculation.profit / days
}

private fun TradeRecord.timingSummary(
    calculation: TradeCalculation,
    now: Long
): String? = when (status) {
    TradeStatus.WATCHLIST -> null
    TradeStatus.BOUGHT -> boughtAt?.let { "Held ${it.ageText(now)}" }
    TradeStatus.LISTED -> listedAt?.let { "Listed ${it.ageText(now)}" }
    TradeStatus.SOLD -> {
        val days = saleDurationDays()
        val profitPerDay = realizedProfitPerDay(calculation)
        when {
            days != null && profitPerDay != null ->
                "Sold in ${days}d · ${profitPerDay.kamasText()} K/day"
            soldAt != null -> "Sold ${requireNotNull(soldAt).shortDate()} · hold time unavailable"
            else -> null
        }
    }
}

private fun List<TradeRecord>.replace(updated: TradeRecord): List<TradeRecord> =
    map { if (it.id == updated.id) updated else it }

private fun List<TradeRecord>.replaceWith(
    recordId: String,
    replacements: List<TradeRecord>
): List<TradeRecord> = buildList {
    this@replaceWith.forEach { record ->
        if (record.id == recordId) addAll(replacements) else add(record)
    }
}

private fun safeSum(values: List<Long>): Long? {
    var result = 0L
    for (value in values) {
        result = safeAdd(result, value) ?: return null
    }
    return result
}

private fun safeAdd(first: Long, second: Long): Long? =
    runCatching { Math.addExact(first, second) }.getOrNull()

private fun String.parseLongInput(): Long? =
    replace(" ", "").takeIf { it.isNotEmpty() && it.all(Char::isDigit) }?.toLongOrNull()

private fun String.catalogKey(): String = trim().lowercase(Locale.ROOT)

private fun String.sha256(): String =
    MessageDigest.getInstance("SHA-256")
        .digest(toByteArray(StandardCharsets.UTF_8))
        .joinToString("") { "%02x".format(Locale.ROOT, it) }

private fun String.formatWholeNumberInput(): String {
    val digits = filter(Char::isDigit).trimStart('0').ifEmpty {
        if (any(Char::isDigit)) "0" else ""
    }
    return digits.reversed().chunked(3).joinToString(" ").reversed()
}

private fun String.formatFeeInput(): String {
    val normalized = replace(',', '.')
    val result = StringBuilder()
    var hasSeparator = false
    var decimals = 0
    normalized.forEach { character ->
        when {
            character.isDigit() && (!hasSeparator || decimals < 2) -> {
                result.append(character)
                if (hasSeparator) decimals++
            }
            character == '.' && !hasSeparator -> {
                result.append(character)
                hasSeparator = true
            }
        }
    }
    return result.toString()
}

private fun String.parseFeeBasisPoints(): Int? = runCatching {
    val normalized = replace(',', '.')
    require(normalized.isNotBlank())
    BigDecimal(normalized)
        .movePointRight(2)
        .setScale(0, RoundingMode.UNNECESSARY)
        .intValueExact()
}.getOrNull()

private fun Long.groupedInput(): String = toString().formatWholeNumberInput()

private fun Long.kamasText(): String = KamasFormatter.get()!!.format(this)

private fun Int.feeText(): String {
    val whole = this / 100
    val fraction = this % 100
    return when {
        fraction == 0 -> whole.toString()
        fraction % 10 == 0 -> "$whole.${fraction / 10}"
        else -> "$whole.${fraction.toString().padStart(2, '0')}"
    }
}

private fun statusTextColor(status: TradeStatus): Color = when (status) {
    TradeStatus.WATCHLIST -> Color(0xFFE2DCE7)
    TradeStatus.BOUGHT -> Color(0xFFFFDC79)
    TradeStatus.LISTED -> Color(0xFF9DD9F8)
    TradeStatus.SOLD -> Color(0xFF98E4AF)
}

private fun TradeStatus.statusChoiceTitle(): String = when (this) {
    TradeStatus.WATCHLIST -> "Watchlist · not bought"
    TradeStatus.BOUGHT -> "Bought · not listed"
    TradeStatus.LISTED -> "Listed · on the market"
    TradeStatus.SOLD -> "Sold · completed"
}

private fun TradeStatus.statusChoiceDescription(): String = when (this) {
    TradeStatus.WATCHLIST -> "Still researching this opportunity."
    TradeStatus.BOUGHT -> "You own it, but it is not listed."
    TradeStatus.LISTED -> "It is currently listed for sale."
    TradeStatus.SOLD -> "The sale is finished and profit is realized."
}

private fun Double.roiText(): String =
    "${RoiFormatter.get()!!.format(this)}% ROI"

private fun Double.oneDecimalText(): String =
    RoiFormatter.get()!!.format(this)

private fun Long.profitColor(): Color =
    if (this >= 0L) Color(0xFF74D891) else Color(0xFFFF8F87)

private fun Long.shortDate(): String =
    MediumDateFormatter.get()!!.format(Date(this))

private fun Long.ageText(now: Long): String {
    val elapsed = (now - this).coerceAtLeast(0L)
    val days = elapsed / MILLIS_PER_DAY
    return if (days == 0L) "today" else "for ${days}d"
}

private fun JSONObject.optionalPositiveLong(key: String): Long? =
    if (has(key) && !isNull(key)) optLong(key).takeIf { it > 0L } else null

private fun JSONObject.legacyKamas(key: String): Long? = runCatching {
    val value = getDouble(key)
    require(value.isFinite() && value >= 0.0)
    BigDecimal.valueOf(value).setScale(0, RoundingMode.HALF_UP).longValueExact()
}.getOrNull()

private fun isTrustedDofusIconUrl(value: String): Boolean = runCatching {
    val url = URL(value)
    url.protocol == "https" &&
        url.host.equals("api.dofusdu.de", ignoreCase = true) &&
        url.path.startsWith("/dofus3/v1/img/item/")
}.getOrDefault(false)
