package com.example.tradeprofit.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.tradeprofit.core.DEFAULT_FEE_BASIS_POINTS
import com.example.tradeprofit.core.AppUpdate
import com.example.tradeprofit.core.AppUpdateChecker
import com.example.tradeprofit.core.ListingEvent
import com.example.tradeprofit.core.TradeCalculation
import com.example.tradeprofit.core.TradeMath
import com.example.tradeprofit.core.TradePriceHistory
import com.example.tradeprofit.core.TradeRecord
import com.example.tradeprofit.core.TradeStatus
import com.example.tradeprofit.core.UpdatePlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.awt.Dimension
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.text.NumberFormat
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Semaphore
import org.jetbrains.skia.Image as SkiaImage

private object DesktopTokens {
    val Background = Color(0xFF0D1014)
    val BackgroundRaised = Color(0xFF11151A)
    val Chrome = Color(0xFF101318)
    val Surface = Color(0xFF161A20)
    val SurfaceRaised = Color(0xFF1C2128)
    val SurfaceHover = Color(0xFF20262E)
    val Border = Color(0xFF353C46)
    val BorderSoft = Color(0xFF292F37)
    val Text = Color(0xFFF6F2E8)
    val TextMuted = Color(0xFFA9AFB9)
    val TextSubtle = Color(0xFF7C838E)
    val Amber = Color(0xFFF1BD34)
    val AmberBright = Color(0xFFFFD45C)
    val AmberMuted = Color(0xFF342A14)
    val AmberSoft = Color(0xFF584516)
    val Green = Color(0xFF5EDB82)
    val GreenMuted = Color(0xFF173723)
    val Blue = Color(0xFF78B7FF)
    val Red = Color(0xFFFF7474)
}

private fun PathBuilder.cubicTo(
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    x3: Float,
    y3: Float
) {
    curveTo(x1, y1, x2, y2, x3, y3)
}

private fun tradeIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }.build()

private object TradeIcons {
    val Dashboard = tradeIcon("TradeDashboard") {
        moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
        moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
        moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
        moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
    }
    val Watchlist = tradeIcon("TradeWatchlist") {
        moveTo(12f, 3.7f); lineTo(14.6f, 8.8f); lineTo(20.2f, 9.6f)
        lineTo(16.1f, 13.6f); lineTo(17.1f, 19.2f); lineTo(12f, 16.6f)
        lineTo(6.9f, 19.2f); lineTo(7.9f, 13.6f); lineTo(3.8f, 9.6f)
        lineTo(9.4f, 8.8f); close()
    }
    val Trades = tradeIcon("TradeArrows") {
        moveTo(4f, 8f); lineTo(18f, 8f); moveTo(14.5f, 4.5f); lineTo(18f, 8f); lineTo(14.5f, 11.5f)
        moveTo(20f, 16f); lineTo(6f, 16f); moveTo(9.5f, 12.5f); lineTo(6f, 16f); lineTo(9.5f, 19.5f)
    }
    val Insights = tradeIcon("TradeInsights") {
        moveTo(4f, 20f); lineTo(4f, 13f); lineTo(8f, 13f); lineTo(8f, 20f); close()
        moveTo(10f, 20f); lineTo(10f, 7f); lineTo(14f, 7f); lineTo(14f, 20f); close()
        moveTo(16f, 20f); lineTo(16f, 10f); lineTo(20f, 10f); lineTo(20f, 20f); close()
    }
    val Add = tradeIcon("TradeAdd") {
        moveTo(12f, 4.5f); lineTo(12f, 19.5f); moveTo(4.5f, 12f); lineTo(19.5f, 12f)
    }
    val Search = tradeIcon("TradeSearch") {
        moveTo(10.5f, 4f)
        cubicTo(6.9f, 4f, 4f, 6.9f, 4f, 10.5f)
        cubicTo(4f, 14.1f, 6.9f, 17f, 10.5f, 17f)
        cubicTo(14.1f, 17f, 17f, 14.1f, 17f, 10.5f)
        cubicTo(17f, 6.9f, 14.1f, 4f, 10.5f, 4f)
        close()
        moveTo(15.2f, 15.2f); lineTo(20.5f, 20.5f)
    }
    val Sync = tradeIcon("TradeSync") {
        moveTo(19.4f, 8.5f)
        cubicTo(18.1f, 5.8f, 15.3f, 4f, 12f, 4f)
        cubicTo(8.8f, 4f, 6f, 5.7f, 4.6f, 8.3f)
        moveTo(19.4f, 8.5f); lineTo(19.7f, 4.7f); moveTo(19.4f, 8.5f); lineTo(15.7f, 8.2f)
        moveTo(4.6f, 15.5f)
        cubicTo(5.9f, 18.2f, 8.7f, 20f, 12f, 20f)
        cubicTo(15.2f, 20f, 18f, 18.3f, 19.4f, 15.7f)
        moveTo(4.6f, 15.5f); lineTo(4.3f, 19.3f); moveTo(4.6f, 15.5f); lineTo(8.3f, 15.8f)
    }
    val Account = tradeIcon("TradeAccount") {
        moveTo(12f, 4f)
        cubicTo(9.8f, 4f, 8f, 5.8f, 8f, 8f)
        cubicTo(8f, 10.2f, 9.8f, 12f, 12f, 12f)
        cubicTo(14.2f, 12f, 16f, 10.2f, 16f, 8f)
        cubicTo(16f, 5.8f, 14.2f, 4f, 12f, 4f)
        close()
        moveTo(4.8f, 20f); cubicTo(5.5f, 15.9f, 8.1f, 14f, 12f, 14f)
        cubicTo(15.9f, 14f, 18.5f, 15.9f, 19.2f, 20f)
    }
    val Filter = tradeIcon("TradeFilter") {
        moveTo(4f, 6f); lineTo(20f, 6f)
        moveTo(7f, 12f); lineTo(17f, 12f)
        moveTo(10f, 18f); lineTo(14f, 18f)
    }
    val Box = tradeIcon("TradeBox") {
        moveTo(5f, 8f); lineTo(19f, 8f); lineTo(18f, 20f); lineTo(6f, 20f); close()
        moveTo(4f, 4f); lineTo(20f, 4f); lineTo(20f, 8f); lineTo(4f, 8f); close()
        moveTo(9f, 12f); lineTo(15f, 12f)
    }
    val Cloud = tradeIcon("TradeCloud") {
        moveTo(7f, 18f)
        cubicTo(4.8f, 18f, 3f, 16.2f, 3f, 14f)
        cubicTo(3f, 11.9f, 4.6f, 10.2f, 6.7f, 10f)
        cubicTo(7.4f, 6.9f, 9.7f, 5f, 12.7f, 5f)
        cubicTo(16.1f, 5f, 18.8f, 7.5f, 19.1f, 10.8f)
        cubicTo(20.8f, 11.3f, 22f, 12.9f, 22f, 14.7f)
        cubicTo(22f, 16.5f, 20.5f, 18f, 18.7f, 18f)
        close()
    }
    val Offline = tradeIcon("TradeOffline") {
        moveTo(4f, 8f); cubicTo(8.8f, 4.4f, 15.2f, 4.4f, 20f, 8f)
        moveTo(7f, 11.4f); cubicTo(9.9f, 9.3f, 14.1f, 9.3f, 17f, 11.4f)
        moveTo(10f, 15f); cubicTo(11.2f, 14.1f, 12.8f, 14.1f, 14f, 15f)
        moveTo(4f, 4f); lineTo(20f, 20f)
    }
    val Exit = tradeIcon("TradeExit") {
        moveTo(4f, 4f); lineTo(12f, 4f); lineTo(12f, 20f); lineTo(4f, 20f); close()
        moveTo(9f, 12f); lineTo(20f, 12f); moveTo(16.5f, 8.5f); lineTo(20f, 12f); lineTo(16.5f, 15.5f)
    }
    val Lock = tradeIcon("TradeLock") {
        moveTo(6f, 10f); lineTo(18f, 10f); lineTo(18f, 20f); lineTo(6f, 20f); close()
        moveTo(8.5f, 10f); lineTo(8.5f, 7.5f)
        cubicTo(8.5f, 5.6f, 10f, 4f, 12f, 4f)
        cubicTo(14f, 4f, 15.5f, 5.6f, 15.5f, 7.5f); lineTo(15.5f, 10f)
    }
    val Edit = tradeIcon("TradeEdit") {
        moveTo(5f, 19f); lineTo(8.8f, 18.2f); lineTo(19f, 8f)
        cubicTo(19.8f, 7.2f, 19.8f, 5.9f, 19f, 5.1f)
        cubicTo(18.2f, 4.3f, 16.9f, 4.3f, 16.1f, 5.1f)
        lineTo(5.9f, 15.3f); close()
        moveTo(14.7f, 6.5f); lineTo(17.6f, 9.4f)
    }
    val Copy = tradeIcon("TradeCopy") {
        moveTo(8f, 8f); lineTo(20f, 8f); lineTo(20f, 20f); lineTo(8f, 20f); close()
        moveTo(16f, 8f); lineTo(16f, 4f); lineTo(4f, 4f); lineTo(4f, 16f); lineTo(8f, 16f)
    }
    val Delete = tradeIcon("TradeDelete") {
        moveTo(5f, 7f); lineTo(19f, 7f)
        moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
        moveTo(7f, 7f); lineTo(8f, 20f); lineTo(16f, 20f); lineTo(17f, 7f)
        moveTo(10f, 11f); lineTo(10.5f, 17f); moveTo(14f, 11f); lineTo(13.5f, 17f)
    }
    val CheckCircle = tradeIcon("TradeCheckCircle") {
        moveTo(12f, 3.5f)
        cubicTo(7.3f, 3.5f, 3.5f, 7.3f, 3.5f, 12f)
        cubicTo(3.5f, 16.7f, 7.3f, 20.5f, 12f, 20.5f)
        cubicTo(16.7f, 20.5f, 20.5f, 16.7f, 20.5f, 12f)
        cubicTo(20.5f, 7.3f, 16.7f, 3.5f, 12f, 3.5f)
        close()
        moveTo(8f, 12f); lineTo(10.7f, 14.7f); lineTo(16.5f, 9f)
    }
    val Circle = tradeIcon("TradeCircle") {
        moveTo(12f, 4f)
        cubicTo(7.6f, 4f, 4f, 7.6f, 4f, 12f)
        cubicTo(4f, 16.4f, 7.6f, 20f, 12f, 20f)
        cubicTo(16.4f, 20f, 20f, 16.4f, 20f, 12f)
        cubicTo(20f, 7.6f, 16.4f, 4f, 12f, 4f)
        close()
    }
}

private val DesktopColors = darkColorScheme(
    primary = DesktopTokens.Amber,
    onPrimary = Color(0xFF211A00),
    primaryContainer = DesktopTokens.AmberMuted,
    onPrimaryContainer = Color(0xFFFFE58E),
    secondary = DesktopTokens.TextMuted,
    background = DesktopTokens.Background,
    onBackground = DesktopTokens.Text,
    surface = DesktopTokens.Surface,
    onSurface = DesktopTokens.Text,
    surfaceVariant = DesktopTokens.SurfaceRaised,
    onSurfaceVariant = DesktopTokens.TextMuted,
    outline = DesktopTokens.Border,
    error = DesktopTokens.Red,
    errorContainer = Color(0xFF3D1C20),
    onErrorContainer = Color(0xFFFFDAD6)
)

private enum class DesktopPage(
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD("Dashboard", TradeIcons.Dashboard),
    WATCHLIST("Watchlist", TradeIcons.Watchlist),
    TRADES("Trades", TradeIcons.Trades),
    INSIGHTS("Insights", TradeIcons.Insights)
}

private enum class DesktopSort(val label: String) {
    MOST_PROFIT("Most profitable"),
    HIGHEST_ROI("Highest ROI"),
    NEWEST("Recently updated"),
    NAME("Item name")
}

private enum class InspectorTab(val label: String) {
    DETAILS("Details"),
    HISTORY("History"),
    NOTES("Notes")
}

private enum class InsightPeriod(val label: String, val days: Long?) {
    SEVEN_DAYS("7 days", 7),
    THIRTY_DAYS("30 days", 30),
    ALL_TIME("All time", null)
}

private data class DesktopItemPerformance(
    val record: TradeRecord,
    val item: DesktopCatalogItem?,
    val sales: Int,
    val units: Long,
    val profit: Long,
    val averageRoi: Double,
    val latestSalePrice: Long
)

@Serializable
private data class DesktopCatalogPayload(
    val items: List<DesktopCatalogItem> = emptyList()
)

@Serializable
private data class DesktopCatalogItem(
    val name: String,
    val level: Int? = null,
    val type: String? = null,
    val ankamaId: Int? = null,
    val iconUrl: String? = null
)

private data class DesktopCatalogIndex(
    val byAnkamaId: Map<Int, DesktopCatalogItem>,
    val byUniqueName: Map<String, DesktopCatalogItem>
) {
    fun find(record: TradeRecord): DesktopCatalogItem? =
        record.ankamaId?.let(byAnkamaId::get)
            ?: byUniqueName[record.name.searchKey()]

    companion object {
        fun from(items: List<DesktopCatalogItem>): DesktopCatalogIndex {
            val byId = items.mapNotNull { item ->
                item.ankamaId?.let { it to item }
            }.toMap()
            val byName = items
                .groupBy { it.name.searchKey() }
                .mapNotNull { (key, matches) ->
                    matches.singleOrNull()?.let { key to it }
                }
                .toMap()
            return DesktopCatalogIndex(byId, byName)
        }
    }
}

private object DesktopItemCatalog {
    private const val RESOURCE_NAME = "/dofus_all_items_fr.json"
    private val parser = Json { ignoreUnknownKeys = true }

    fun load(): List<DesktopCatalogItem> = runCatching {
        val payload = requireNotNull(
            DesktopItemCatalog::class.java.getResourceAsStream(RESOURCE_NAME)
        ) { "Bundled Dofus item catalogue is missing." }
        payload.bufferedReader(Charsets.UTF_8).use { reader ->
            parser.decodeFromString<DesktopCatalogPayload>(reader.readText()).items
        }
    }.getOrDefault(emptyList())
}

private object DesktopIconCache {
    private const val MAX_ICON_BYTES = 2 * 1024 * 1024
    private val memory = ConcurrentHashMap<String, ImageBitmap>()
    private val locks = ConcurrentHashMap<String, Any>()
    private val downloadGate = Semaphore(3)
    private val cacheDirectory: Path = Path.of(
        System.getenv("APPDATA") ?: System.getProperty("user.home"),
        "TradeProfit",
        "item-icons"
    )

    fun peek(iconUrl: String?): ImageBitmap? = iconUrl?.let(memory::get)

    fun load(iconUrl: String?): ImageBitmap? {
        if (iconUrl == null || !iconUrl.isTrustedDofusIconUrl()) return null
        memory[iconUrl]?.let { return it }
        val lock = locks.computeIfAbsent(iconUrl) { Any() }
        return try {
            synchronized(lock) {
                memory[iconUrl]?.let { return@synchronized it }
                val cacheFile = cacheDirectory.resolve("${iconUrl.sha256()}.png")
                val cached = runCatching {
                    if (Files.exists(cacheFile)) decodeDesktopIcon(Files.readAllBytes(cacheFile))
                    else null
                }.getOrNull()
                if (cached != null) {
                    memory[iconUrl] = cached
                    return@synchronized cached
                }

                downloadGate.acquire()
                try {
                    val bytes = downloadIconBytes(iconUrl) ?: return@synchronized null
                    val decoded = decodeDesktopIcon(bytes) ?: return@synchronized null
                    Files.createDirectories(cacheDirectory)
                    Files.write(cacheFile, bytes)
                    memory[iconUrl] = decoded
                    decoded
                } finally {
                    downloadGate.release()
                }
            }
        } finally {
            locks.remove(iconUrl, lock)
        }
    }

    private fun downloadIconBytes(iconUrl: String): ByteArray? = runCatching {
        val connection = URI(iconUrl).toURL().openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 4_000
            connection.readTimeout = 5_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("User-Agent", "TradeProfit/0.1")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
            val contentLength = connection.contentLengthLong
            if (contentLength > MAX_ICON_BYTES) return@runCatching null
            connection.inputStream.use { stream ->
                stream.readNBytes(MAX_ICON_BYTES + 1).takeIf { it.size <= MAX_ICON_BYTES }
            }
        } finally {
            connection.disconnect()
        }
    }.getOrNull()

    private fun decodeDesktopIcon(bytes: ByteArray): ImageBitmap? = runCatching {
        SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()
}

fun main() = application {
    val state = rememberWindowState(width = 1380.dp, height = 850.dp)
    val appIcon = remember {
        DesktopItemCatalog::class.java.getResourceAsStream("/trade-profit-icon.png")
            ?.use { stream ->
                BitmapPainter(SkiaImage.makeFromEncoded(stream.readBytes()).toComposeImageBitmap())
            }
    }
    Window(
        title = "Trade Profit",
        state = state,
        icon = appIcon,
        onCloseRequest = ::exitApplication
    ) {
        LaunchedEffect(Unit) {
            window.minimumSize = Dimension(1240, 720)
        }
        MaterialTheme(colorScheme = DesktopColors) {
            Surface(Modifier.fillMaxSize()) {
                TradeProfitDesktop(onExit = ::exitApplication)
            }
        }
    }
}

@Composable
private fun TradeProfitDesktop(onExit: () -> Unit) {
    var records by remember { mutableStateOf(emptyList<TradeRecord>()) }
    var page by remember { mutableStateOf(DesktopPage.DASHBOARD) }
    var search by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(DesktopSort.MOST_PROFIT) }
    var stageFilter by remember { mutableStateOf<TradeStatus?>(null) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<TradeRecord?>(null) }
    var editorVisible by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<TradeRecord?>(null) }
    var accountEmail by remember { mutableStateOf<String?>(null) }
    var isSyncing by remember { mutableStateOf(false) }
    var isConnecting by remember { mutableStateOf(false) }
    var signInJob by remember { mutableStateOf<Job?>(null) }
    var connectDialogVisible by remember { mutableStateOf(false) }
    var connectionMessage by remember { mutableStateOf<String?>(null) }
    var signOutDialogVisible by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf("Saved locally") }
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var updateDialogVisible by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isInstallingUpdate by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val auth = remember { DesktopCloudAuth() }
    val catalogItems = remember { DesktopItemCatalog.load() }
    val catalogIndex = remember(catalogItems) { DesktopCatalogIndex.from(catalogItems) }

    suspend fun persist(updated: List<TradeRecord>) {
        withContext(Dispatchers.IO) { DesktopStorage.save(updated) }
        records = updated
        syncMessage = "Saved locally"
    }

    suspend fun sync(updated: List<TradeRecord> = records) {
        if (accountEmail == null || isSyncing) return
        isSyncing = true
        syncMessage = "Syncing"
        runCatching {
            auth.sync(updated).also { merged ->
                persist(merged)
                records = merged
            }
        }.onSuccess {
            syncMessage = "Synced"
        }.onFailure {
            syncMessage = "Saved locally"
            snackbar.showSnackbar("Cloud sync failed: ${it.message ?: "unknown error"}")
        }
        isSyncing = false
    }

    fun commit(updated: List<TradeRecord>) {
        scope.launch {
            runCatching {
                persist(updated)
                if (accountEmail != null) sync(updated)
            }.onFailure {
                snackbar.showSnackbar("Could not save: ${it.message ?: "unknown error"}")
            }
        }
    }

    fun checkForUpdates(reportCurrent: Boolean) {
        if (isCheckingUpdate) return
        isCheckingUpdate = true
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    AppUpdateChecker.check(DESKTOP_APP_VERSION, desktopUpdatePlatform)
                }
            }.onSuccess { update ->
                availableUpdate = update
                updateDialogVisible = update != null
                if (update == null && reportCurrent) {
                    snackbar.showSnackbar("Trade Profit is up to date.")
                }
            }.onFailure {
                if (reportCurrent) {
                    snackbar.showSnackbar(
                        "Could not check for updates: ${it.message ?: "network unavailable"}"
                    )
                }
            }
            isCheckingUpdate = false
        }
    }

    LaunchedEffect(Unit) {
        runCatching {
            records = withContext(Dispatchers.IO) { DesktopStorage.load() }
            auth.initialize()
            accountEmail = auth.email()
            if (accountEmail != null) sync(records)
        }.onFailure {
            syncMessage = "Saved locally"
            snackbar.showSnackbar("Cloud unavailable; local journal is ready.")
        }
    }

    LaunchedEffect(Unit) {
        val update = withContext(Dispatchers.IO) {
            runCatching {
                AppUpdateChecker.check(DESKTOP_APP_VERSION, desktopUpdatePlatform)
            }.getOrNull()
        }
        if (update != null) {
            availableUpdate = update
            updateDialogVisible = true
        }
    }

    val selected = records.firstOrNull { it.id == selectedId }
    val visibleRecords = remember(records, page, search, sort, stageFilter) {
        records.asSequence()
            .filter { record ->
                when (page) {
                    DesktopPage.WATCHLIST -> record.status == TradeStatus.WATCHLIST
                    DesktopPage.TRADES -> record.status != TradeStatus.WATCHLIST
                    DesktopPage.DASHBOARD, DesktopPage.INSIGHTS -> true
                }
            }
            .filter { stageFilter == null || it.status == stageFilter }
            .filter { search.isBlank() || it.name.contains(search, ignoreCase = true) }
            .sortedWith(sort.comparator())
            .toList()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = DesktopTokens.Background
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            DesktopSidebar(
                page = page,
                onPage = {
                    page = it
                    stageFilter = null
                },
                onAdd = {
                    editing = null
                    editorVisible = true
                },
                accountEmail = accountEmail,
                syncMessage = when {
                    isConnecting -> "Waiting for Google..."
                    isSyncing -> "Syncing..."
                    else -> syncMessage
                }
            )
            Column(Modifier.fillMaxSize()) {
                DesktopTopBar(
                    page = page,
                    search = search,
                    onSearch = { search = it },
                    accountEmail = accountEmail,
                    isSyncing = isSyncing,
                    isConnecting = isConnecting,
                    syncMessage = syncMessage,
                    availableUpdate = availableUpdate,
                    isCheckingUpdate = isCheckingUpdate,
                    onInstallUpdate = { updateDialogVisible = true },
                    onCheckUpdate = { checkForUpdates(reportCurrent = true) },
                    onSync = { scope.launch { sync() } },
                    onSignIn = {
                        connectionMessage = null
                        connectDialogVisible = true
                    },
                    onSignOut = { signOutDialogVisible = true }
                )
                Column(
                    Modifier.fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(DesktopTokens.BackgroundRaised, DesktopTokens.Background)
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (page == DesktopPage.INSIGHTS) {
                        InsightsWorkspace(
                            records = records,
                            catalogIndex = catalogIndex,
                            onOpenItem = { record ->
                                selectedId = record.id
                                page = DesktopPage.TRADES
                            }
                        )
                    } else {
                        SummaryBand(records)
                        Row(
                            Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            TradesWorkspace(
                                records = visibleRecords,
                                catalogIndex = catalogIndex,
                                selectedId = selectedId,
                                stageFilter = stageFilter,
                                sort = sort,
                                onSelect = { selectedId = it.id },
                                onStageFilter = { stageFilter = it },
                                onSort = { sort = it },
                                onAdd = {
                                    editing = null
                                    editorVisible = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                            TradeInspector(
                                record = selected,
                                item = selected?.let(catalogIndex::find),
                                records = records,
                                onEdit = selected?.let { record ->
                                    {
                                        editing = record
                                        editorVisible = true
                                    }
                                },
                                onDuplicate = selected?.let { record ->
                                    {
                                        editing = record.copy(
                                            id = UUID.randomUUID().toString(),
                                            status = TradeStatus.BOUGHT,
                                            actualSalePricePerUnit = null,
                                            createdAt = 0,
                                            updatedAt = 0,
                                            boughtAt = null,
                                            listedAt = null,
                                            soldAt = null,
                                            listingPricePerUnit = null,
                                            listingEvents = emptyList()
                                        )
                                        editorVisible = true
                                    }
                                },
                                onDelete = selected?.let { record -> { deleteCandidate = record } },
                                modifier = Modifier.width(400.dp)
                            )
                        }
                    }
                }
                DesktopStatusBar(records.size, syncMessage)
            }
        }
    }

    if (connectDialogVisible) {
        ConnectJournalDialog(
            isConnecting = isConnecting,
            message = connectionMessage,
            onDismiss = {
                signInJob?.cancel()
                signInJob = null
                isConnecting = false
                syncMessage = "Saved locally"
                connectDialogVisible = false
            },
            onCancel = {
                signInJob?.cancel()
                signInJob = null
                isConnecting = false
                syncMessage = "Saved locally"
                connectionMessage = "Sign-in cancelled. You can try again."
            },
            onConnect = {
                if (!isConnecting) {
                    connectionMessage = null
                    signInJob = scope.launch {
                        isConnecting = true
                        syncMessage = "Waiting for Google"
                        try {
                            accountEmail = withTimeout(DESKTOP_OAUTH_TIMEOUT_MILLIS) {
                                auth.signInWithGoogle()
                                auth.email()
                                ?: error("Google did not return an account.")
                            }
                            isConnecting = false
                            connectDialogVisible = false
                            sync(records)
                        } catch (_: TimeoutCancellationException) {
                            isConnecting = false
                            syncMessage = "Saved locally"
                            connectionMessage = "Sign-in timed out. Try again when you're ready."
                        } catch (_: CancellationException) {
                            isConnecting = false
                            syncMessage = "Saved locally"
                        } catch (error: Throwable) {
                            isConnecting = false
                            syncMessage = "Saved locally"
                            connectionMessage =
                                "Could not connect: ${error.message ?: "provider unavailable"}"
                        } finally {
                            signInJob = null
                        }
                    }
                }
            }
        )
    }

    if (signOutDialogVisible) {
        AlertDialog(
            onDismissRequest = {
                if (!isSyncing) signOutDialogVisible = false
            },
            icon = {
                Icon(
                    TradeIcons.Exit,
                    contentDescription = null,
                    tint = DesktopTokens.Amber
                )
            },
            title = { Text("Sign out and clear this PC?") },
            text = {
                Text(
                    "Your journal will sync first, then its local copy will be removed from this PC. " +
                        "Your trades stay in your Google-connected cloud journal and return when this account reconnects."
                )
            },
            confirmButton = {
                Button(
                    enabled = !isSyncing,
                    onClick = {
                        scope.launch {
                            isSyncing = true
                            syncMessage = "Syncing"
                            runCatching {
                                val merged = auth.sync(records)
                                withContext(Dispatchers.IO) {
                                    DesktopStorage.save(merged)
                                    DesktopStorage.save(emptyList())
                                }
                                auth.signOut()
                            }.onSuccess {
                                records = emptyList()
                                selectedId = null
                                editing = null
                                editorVisible = false
                                accountEmail = null
                                syncMessage = "Saved locally"
                                signOutDialogVisible = false
                                snackbar.showSnackbar("Signed out. This PC no longer keeps that journal.")
                            }.onFailure {
                                syncMessage = "Synced"
                                snackbar.showSnackbar(
                                    "Could not safely sign out: ${it.message ?: "sync unavailable"}"
                                )
                            }
                            isSyncing = false
                        }
                    }
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Syncing")
                    } else {
                        Text("Sign out & clear PC")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSyncing,
                    onClick = { signOutDialogVisible = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (editorVisible) {
        TradeEditorDialog(
            original = editing,
            catalogItems = catalogItems,
            onDismiss = { editorVisible = false },
            onSave = { record ->
                val now = System.currentTimeMillis()
                val normalized = record.copy(
                    createdAt = record.createdAt.takeIf { it > 0 } ?: now,
                    updatedAt = now
                )
                val updated = if (records.any { it.id == normalized.id }) {
                    records.map { if (it.id == normalized.id) normalized else it }
                } else {
                    records + normalized
                }
                commit(updated)
                selectedId = normalized.id
                editorVisible = false
            }
        )
    }

    deleteCandidate?.let { record ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            icon = {
                Icon(
                    TradeIcons.Delete,
                    contentDescription = null,
                    tint = DesktopTokens.Red
                )
            },
            title = { Text("Remove this trade?") },
            text = {
                Text(
                    if (accountEmail == null) {
                        "${record.name} will be removed from this PC. This cannot be undone."
                    } else {
                        "${record.name} will be removed from this PC and your synced journal. This cannot be undone."
                    }
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    ),
                    onClick = {
                        scope.launch {
                            runCatching {
                                if (accountEmail != null) auth.delete(record.id)
                                persist(records.filterNot { it.id == record.id })
                                selectedId = null
                                deleteCandidate = null
                            }.onFailure {
                                snackbar.showSnackbar(
                                    "Delete was not applied: ${it.message ?: "cloud unavailable"}"
                                )
                            }
                        }
                    }
                ) { Text("Remove trade") }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Cancel") }
            }
        )
    }

    val update = availableUpdate
    if (update != null && updateDialogVisible) {
        val isPortableUpdate = desktopUpdatePlatform == UpdatePlatform.WINDOWS_PORTABLE
        AlertDialog(
            onDismissRequest = { updateDialogVisible = false },
            title = { Text("Version ${update.version} is available") },
            text = {
                Text(
                    if (isPortableUpdate) {
                        "Trade Profit will verify the new portable version, replace this copy, and restart."
                    } else {
                        "Trade Profit will verify the GitHub release, then Windows Installer will ask you to approve the update."
                    }
                )
            },
            confirmButton = {
                Button(
                    enabled = !isInstallingUpdate,
                    onClick = {
                        isInstallingUpdate = true
                        scope.launch {
                            runCatching {
                                val launch = withContext(Dispatchers.IO) {
                                    DesktopAppUpdater.downloadAndLaunch(update)
                                }
                                if (launch == DesktopUpdateLaunch.PORTABLE_RESTART) {
                                    onExit()
                                }
                            }.onSuccess {
                                updateDialogVisible = false
                                if (!isPortableUpdate) {
                                    snackbar.showSnackbar(
                                        "Update downloaded. Complete the Windows Installer prompt."
                                    )
                                }
                            }.onFailure {
                                snackbar.showSnackbar(
                                    "Update failed: ${it.message ?: "download unavailable"}"
                                )
                            }
                            isInstallingUpdate = false
                        }
                    }
                ) {
                    Text(
                        if (isInstallingUpdate) "Downloading..."
                        else if (isPortableUpdate) "Update and restart"
                        else "Install update"
                    )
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
}

@Composable
private fun DesktopSidebar(
    page: DesktopPage,
    onPage: (DesktopPage) -> Unit,
    onAdd: () -> Unit,
    accountEmail: String?,
    syncMessage: String
) {
    Surface(
        color = DesktopTokens.Chrome,
        border = BorderStroke(1.dp, DesktopTokens.BorderSoft),
        modifier = Modifier.width(220.dp).fillMaxHeight()
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DesktopBrandMark(Modifier.size(42.dp))
                Text(
                    "Trade Profit",
                    color = DesktopTokens.Amber,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
            }
            Spacer(Modifier.height(34.dp))
            DesktopPage.entries.forEach { destination ->
                SidebarItem(
                    label = destination.label,
                    icon = destination.icon,
                    selected = page == destination,
                    onClick = { onPage(destination) }
                )
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                border = BorderStroke(1.dp, DesktopTokens.Amber),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DesktopTokens.Amber,
                    containerColor = Color.Transparent
                )
            ) {
                Icon(TradeIcons.Add, null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add trade", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            ConnectionStatusCard(accountEmail, syncMessage)
        }
    }
}

@Composable
private fun DesktopBrandMark(modifier: Modifier = Modifier) {
    val mark = remember {
        DesktopItemCatalog::class.java.getResourceAsStream("/trade-profit-icon.png")
            ?.use { stream ->
                SkiaImage.makeFromEncoded(stream.readBytes()).toComposeImageBitmap()
            }
    }
    if (mark != null) {
        Image(
            bitmap = mark,
            contentDescription = "Trade Profit",
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    } else {
        Surface(
            color = DesktopTokens.Amber,
            shape = CutCornerShape(8.dp),
            border = BorderStroke(1.dp, DesktopTokens.AmberBright),
            modifier = modifier
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("K", color = Color(0xFF171000), fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun ConnectionStatusCard(accountEmail: String?, syncMessage: String) {
    val connected = accountEmail != null
    val busy = syncMessage.startsWith("Syncing") || syncMessage.startsWith("Waiting")
    val accent = when {
        busy -> DesktopTokens.Amber
        connected -> DesktopTokens.Green
        else -> DesktopTokens.TextMuted
    }
    Surface(
        color = DesktopTokens.Surface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            if (connected) DesktopTokens.Green.copy(alpha = 0.24f) else DesktopTokens.BorderSoft
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.size(8.dp).background(accent, CircleShape))
            Column(Modifier.weight(1f)) {
                Text(
                    if (connected) "Connected" else "Local only",
                    color = DesktopTokens.Text,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    if (connected) syncMessage else "Stored on this PC",
                    color = DesktopTokens.TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SidebarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val background = when {
        selected -> DesktopTokens.AmberMuted
        hovered -> DesktopTokens.SurfaceHover
        else -> Color.Transparent
    }
    val foreground = when {
        selected -> DesktopTokens.AmberBright
        hovered -> DesktopTokens.Text
        else -> DesktopTokens.TextMuted
    }
    Box(
        modifier = Modifier.fillMaxWidth()
            .height(48.dp)
            .hoverable(interactionSource)
            .background(background, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
    ) {
        if (selected) {
            Box(
                Modifier.align(Alignment.CenterStart)
                    .width(3.dp)
                    .height(24.dp)
                    .background(DesktopTokens.Amber, RoundedCornerShape(2.dp))
            )
        }
        Row(
            Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, null, tint = foreground, modifier = Modifier.size(20.dp))
            Text(
                label,
                color = foreground,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DesktopTopBar(
    page: DesktopPage,
    search: String,
    onSearch: (String) -> Unit,
    accountEmail: String?,
    isSyncing: Boolean,
    isConnecting: Boolean,
    syncMessage: String,
    availableUpdate: AppUpdate?,
    isCheckingUpdate: Boolean,
    onInstallUpdate: () -> Unit,
    onCheckUpdate: () -> Unit,
    onSync: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit
) {
    var accountMenu by remember { mutableStateOf(false) }
    Surface(
        color = DesktopTokens.Background,
        modifier = Modifier.fillMaxWidth().height(86.dp)
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    if (page == DesktopPage.DASHBOARD) "Your trading journal" else page.label,
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DesktopTokens.Text
                )
                if (page == DesktopPage.DASHBOARD) {
                    Text(
                        "Prices are entered by you",
                        style = MaterialTheme.typography.bodySmall,
                        color = DesktopTokens.TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            OutlinedTextField(
                value = search,
                onValueChange = onSearch,
                placeholder = { Text("Search your trades") },
                leadingIcon = { Icon(TradeIcons.Search, null, Modifier.size(19.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.width(380.dp).height(52.dp)
            )
            OutlinedButton(
                onClick = if (accountEmail == null) onSignIn else onSync,
                enabled = !isSyncing && !isConnecting,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (accountEmail == null || syncMessage != "Synced") {
                        DesktopTokens.AmberSoft
                    } else {
                        DesktopTokens.Green.copy(alpha = 0.45f)
                    }
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (accountEmail != null && syncMessage == "Synced") {
                        DesktopTokens.GreenMuted.copy(alpha = 0.45f)
                    } else {
                        DesktopTokens.Surface
                    }
                ),
                modifier = Modifier.height(52.dp)
            ) {
                Text(
                    when {
                        isConnecting -> "Connecting"
                        isSyncing -> "Syncing"
                        accountEmail == null -> "Connect"
                        syncMessage == "Synced" -> "Synced"
                        else -> "Sync"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (availableUpdate != null) {
                OutlinedButton(
                    onClick = onInstallUpdate,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(52.dp),
                    border = BorderStroke(1.dp, DesktopTokens.Amber)
                ) {
                    Icon(Icons.Outlined.Download, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Update ${availableUpdate.version}")
                }
            }
            Box {
                Surface(
                    color = DesktopTokens.Surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (accountEmail == null) DesktopTokens.Border else DesktopTokens.Green.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.size(52.dp)
                ) {
                    IconButton(onClick = { accountMenu = true }) {
                        Text(
                            accountEmail
                                ?.substringBefore("@")
                                ?.firstOrNull()
                                ?.uppercase()
                                ?: "···",
                            color = if (accountEmail == null) DesktopTokens.TextMuted else DesktopTokens.Text,
                            fontSize = if (accountEmail == null) 16.sp else 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                DropdownMenu(
                    expanded = accountMenu,
                    onDismissRequest = { accountMenu = false }
                ) {
                    if (accountEmail == null) {
                        Column(Modifier.width(250.dp).padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                "Account",
                                color = DesktopTokens.Text,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "Not connected",
                                color = DesktopTokens.TextMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Sign in with Google") },
                            onClick = {
                                accountMenu = false
                                onSignIn()
                            }
                        )
                    } else {
                        Column(Modifier.width(250.dp).padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                "Signed in",
                                color = DesktopTokens.TextMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                accountEmail,
                                color = DesktopTokens.Text,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                syncMessage,
                                color = if (syncMessage == "Synced") DesktopTokens.Green else DesktopTokens.TextMuted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(if (isSyncing) "Syncing..." else "Sync now") },
                            enabled = !isSyncing,
                            onClick = {
                                accountMenu = false
                                onSync()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (isCheckingUpdate) {
                                    "Checking for updates..."
                                } else {
                                    "Check for updates · $DESKTOP_APP_VERSION"
                                }
                            )
                        },
                        enabled = !isCheckingUpdate,
                        onClick = {
                            accountMenu = false
                            onCheckUpdate()
                        }
                    )
                    if (accountEmail != null) {
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Sign out") },
                            onClick = {
                                accountMenu = false
                                onSignOut()
                            }
                        )
                    }
                }
            }
        }
    }
    HorizontalDivider(color = DesktopTokens.BorderSoft)
}

@Composable
private fun ConnectJournalDialog(
    isConnecting: Boolean,
    message: String?,
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onConnect: () -> Unit
) {
    val googleButton = remember {
        DesktopItemCatalog::class.java.getResourceAsStream("/google-signin-dark.png")
            ?.use { stream ->
                SkiaImage.makeFromEncoded(stream.readBytes()).toComposeImageBitmap()
            }
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = DesktopTokens.SurfaceRaised,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, DesktopTokens.Border),
            shadowElevation = 18.dp,
            modifier = Modifier.width(440.dp)
        ) {
            Column(
                Modifier.padding(28.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    "Sync with Google",
                    fontSize = 24.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Bold,
                    color = DesktopTokens.Text
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Use the same Trade Profit journal on this PC and your phone.",
                    color = DesktopTokens.TextMuted,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 21.sp
                )
                Spacer(Modifier.height(22.dp))
                HorizontalDivider(color = DesktopTokens.BorderSoft)
                Spacer(Modifier.height(22.dp))
                if (isConnecting) {
                    Surface(
                        color = Color(0xFF131314),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0xFF8E918F)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(
                            Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFFE3E3E3),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Waiting for Google...",
                                color = Color(0xFFE3E3E3),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else if (googleButton != null) {
                    Image(
                        bitmap = googleButton,
                        contentDescription = "Sign in with Google",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth()
                            .height(48.dp)
                            .clickable(onClick = onConnect)
                    )
                } else {
                    OutlinedButton(
                        onClick = onConnect,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, Color(0xFF8E918F)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFF131314),
                            contentColor = Color(0xFFE3E3E3)
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Sign in with Google", fontWeight = FontWeight.SemiBold)
                    }
                }
                if (message != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = DesktopTokens.AmberMuted,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, DesktopTokens.AmberSoft),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            message,
                            color = DesktopTokens.AmberBright,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = if (isConnecting) onCancel else onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = DesktopTokens.TextMuted),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        if (isConnecting) "Cancel" else "Not now"
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryBand(records: List<TradeRecord>) {
    val active = records.filter { it.status == TradeStatus.BOUGHT || it.status == TradeStatus.LISTED }
    val invested = active.mapNotNull(TradeMath::calculateExpected)
        .sumOf { it.purchaseTotal } + active.sumOf { it.otherCosts }
    val expected = records.filter { it.status != TradeStatus.SOLD }
        .mapNotNull(TradeMath::calculate)
        .sumOf { it.profit }
    val realized = records.filter { it.status == TradeStatus.SOLD }
        .mapNotNull(TradeMath::calculate)
        .sumOf { it.profit }
    val listings = records.count { it.status == TradeStatus.LISTED }

    Row(
        Modifier.fillMaxWidth().height(108.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SummaryMetric(
            "Invested",
            "${invested.kamas()} K",
            DesktopTokens.Text,
            DesktopTokens.TextMuted,
            Modifier.weight(1f)
        )
        SummaryMetric(
            "Expected profit",
            "${expected.kamas()} K",
            if (expected >= 0) DesktopTokens.Green else DesktopTokens.Red,
            DesktopTokens.Green,
            Modifier.weight(1f)
        )
        SummaryMetric(
            "Realized profit",
            "${realized.kamas()} K",
            if (realized >= 0) DesktopTokens.Green else DesktopTokens.Red,
            DesktopTokens.Green,
            Modifier.weight(1f)
        )
        SummaryMetric(
            "Active listings",
            listings.toString(),
            DesktopTokens.Text,
            DesktopTokens.Amber,
            Modifier.weight(1f)
        )
    }
}

@Composable
private fun RowScope.SummaryMetric(
    label: String,
    value: String,
    valueColor: Color,
    accentColor: Color,
    modifier: Modifier
) {
    Surface(
        color = DesktopTokens.Surface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, DesktopTokens.BorderSoft),
        modifier = modifier.fillMaxHeight()
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.align(Alignment.TopStart)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(accentColor.copy(alpha = 0.8f))
            )
            Column(
                Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    label,
                    color = DesktopTokens.TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    value,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TradesWorkspace(
    records: List<TradeRecord>,
    catalogIndex: DesktopCatalogIndex,
    selectedId: String?,
    stageFilter: TradeStatus?,
    sort: DesktopSort,
    onSelect: (TradeRecord) -> Unit,
    onStageFilter: (TradeStatus?) -> Unit,
    onSort: (DesktopSort) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier
) {
    Surface(
        color = DesktopTokens.Surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DesktopTokens.BorderSoft),
        modifier = modifier.fillMaxHeight()
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${records.size} ${if (records.size == 1) "trade" else "trades"}",
                    color = DesktopTokens.Text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                StagePicker(stageFilter, onStageFilter)
                Spacer(Modifier.width(8.dp))
                SortPicker(sort, onSort)
            }
            HorizontalDivider(color = DesktopTokens.BorderSoft)
            TradeTableHeader()
            HorizontalDivider(color = DesktopTokens.BorderSoft)
            if (records.isEmpty()) {
                EmptyTradeState(onAdd)
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(records, key = TradeRecord::id) { record ->
                        TradeTableRow(
                            record = record,
                            item = catalogIndex.find(record),
                            selected = record.id == selectedId,
                            onClick = { onSelect(record) }
                        )
                        HorizontalDivider(color = DesktopTokens.BorderSoft)
                    }
                }
            }
        }
    }
}

@Composable
private fun StagePicker(selected: TradeStatus?, onSelected: (TradeStatus?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier.height(42.dp),
            border = BorderStroke(1.dp, DesktopTokens.Border)
        ) {
            Icon(TradeIcons.Filter, null, Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            Text(selected?.label ?: "All stages")
        }
        DropdownMenu(expanded, { expanded = false }) {
            DropdownMenuItem(
                text = { Text("All stages") },
                onClick = {
                    onSelected(null)
                    expanded = false
                }
            )
            TradeStatus.entries.forEach { status ->
                DropdownMenuItem(
                    text = { Text(status.label) },
                    onClick = {
                        onSelected(status)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SortPicker(selected: DesktopSort, onSelected: (DesktopSort) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier.height(42.dp),
            border = BorderStroke(1.dp, DesktopTokens.Border)
        ) {
            Text(selected.label)
        }
        DropdownMenu(expanded, { expanded = false }) {
            DesktopSort.entries.forEach { option ->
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
private fun TradeTableHeader() {
    Row(
        Modifier.fillMaxWidth()
            .height(46.dp)
            .background(DesktopTokens.BackgroundRaised)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TableCell("Item", 2.2f)
        TableCell("Stage", 1.2f)
        TableCell("Qty", 0.65f)
        TableCell("Buy", 1f)
        TableCell("Listing", 1f)
        TableCell("Profit", 1f)
        TableCell("ROI", 0.8f)
        TableCell("Updated", 1.1f)
    }
}

@Composable
private fun RowScope.TableCell(text: String, weight: Float, color: Color = DesktopTokens.TextMuted) {
    Text(
        text,
        modifier = Modifier.weight(weight),
        color = color,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun TradeTableRow(
    record: TradeRecord,
    item: DesktopCatalogItem?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val calculation = TradeMath.calculate(record)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val background = when {
        selected -> DesktopTokens.AmberMuted.copy(alpha = 0.5f)
        hovered -> DesktopTokens.SurfaceHover
        else -> Color.Transparent
    }
    Surface(
        color = background,
        border = if (selected) {
            BorderStroke(1.dp, DesktopTokens.AmberSoft)
        } else {
            null
        },
        modifier = Modifier.fillMaxWidth()
            .height(64.dp)
            .hoverable(interactionSource)
            .clickable(onClick = onClick)
    ) {
        Box(Modifier.fillMaxSize()) {
            if (selected) {
                Box(
                    Modifier.align(Alignment.CenterStart)
                        .width(3.dp)
                        .height(34.dp)
                        .background(DesktopTokens.Amber, RoundedCornerShape(2.dp))
                )
            }
            Row(
                Modifier.fillMaxSize().padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier.weight(2.2f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    DesktopItemIcon(item?.iconUrl ?: record.iconUrl, record.name, Modifier.size(36.dp))
                    Text(
                        record.name,
                        color = DesktopTokens.Text,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(Modifier.weight(1.2f)) {
                    Surface(
                        color = stageColor(record.status).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, stageColor(record.status).copy(alpha = 0.28f))
                    ) {
                        Text(
                            record.status.label,
                            color = stageColor(record.status),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                TableCell(record.quantity.toString(), 0.65f, DesktopTokens.Text)
                TableCell("${record.buyPricePerUnit.kamas()} K", 1f, DesktopTokens.Text)
                TableCell(
                    "${(record.listingPricePerUnit ?: record.targetSalePricePerUnit).kamas()} K",
                    1f,
                    DesktopTokens.Text
                )
                TableCell(
                    calculation?.profit?.let { "${it.kamas()} K" } ?: "-",
                    1f,
                    if ((calculation?.profit ?: 0) >= 0) DesktopTokens.Green else DesktopTokens.Red
                )
                TableCell(
                    calculation?.let { "${"%.1f".format(Locale.ROOT, it.roi)}%" } ?: "-",
                    0.8f,
                    DesktopTokens.Text
                )
                TableCell(record.updatedAt.shortDate(), 1.1f, DesktopTokens.TextMuted)
            }
        }
    }
}

@Composable
private fun EmptyTradeState(onAdd: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            TradeIcons.Box,
            null,
            tint = DesktopTokens.TextMuted,
            modifier = Modifier.size(54.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("No trades yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Add your first item to compare profit", color = DesktopTokens.TextMuted)
        Spacer(Modifier.height(18.dp))
        Button(onClick = onAdd, shape = RoundedCornerShape(8.dp)) {
            Icon(TradeIcons.Add, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Add trade")
        }
    }
}

@Composable
private fun TradeInspector(
    record: TradeRecord?,
    item: DesktopCatalogItem?,
    records: List<TradeRecord>,
    onEdit: (() -> Unit)?,
    onDuplicate: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    modifier: Modifier
) {
    var tab by remember(record?.id) { mutableStateOf(InspectorTab.DETAILS) }
    Surface(
        color = DesktopTokens.Surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DesktopTokens.BorderSoft),
        modifier = modifier.fillMaxHeight()
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth()
                    .height(56.dp)
                    .background(DesktopTokens.BackgroundRaised)
            ) {
                InspectorTab.entries.forEach { option ->
                    Column(
                        Modifier.weight(1f).fillMaxHeight()
                            .clickable { tab = option },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            option.label,
                            color = if (tab == option) DesktopTokens.Amber else DesktopTokens.TextMuted,
                            fontWeight = if (tab == option) FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(Modifier.height(13.dp))
                        Box(
                            Modifier.fillMaxWidth().height(2.dp)
                                .background(if (tab == option) DesktopTokens.Amber else Color.Transparent)
                        )
                    }
                }
            }
            HorizontalDivider(color = DesktopTokens.BorderSoft)
            if (record == null) {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = DesktopTokens.BackgroundRaised,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, DesktopTokens.BorderSoft),
                        modifier = Modifier.size(74.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                TradeIcons.Box,
                                null,
                                tint = DesktopTokens.TextSubtle,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        "No item selected",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Select a trade to view details",
                        color = DesktopTokens.TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                when (tab) {
                    InspectorTab.DETAILS -> InspectorDetails(record, item, onEdit, onDuplicate, onDelete)
                    InspectorTab.HISTORY -> InspectorHistory(record, item, records)
                    InspectorTab.NOTES -> InspectorNotes(record)
                }
            }
        }
    }
}

@Composable
private fun InspectorDetails(
    record: TradeRecord,
    item: DesktopCatalogItem?,
    onEdit: (() -> Unit)?,
    onDuplicate: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    val calculation = TradeMath.calculate(record)
    Column(
        Modifier.fillMaxSize()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DesktopItemIcon(item?.iconUrl ?: record.iconUrl, record.name, Modifier.size(54.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    record.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(5.dp))
                Surface(
                    color = stageColor(record.status).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        record.status.label,
                        color = stageColor(record.status),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = DesktopTokens.BorderSoft)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InspectorAction(
                label = "Edit",
                icon = TradeIcons.Edit,
                onClick = onEdit,
                modifier = Modifier.weight(1f)
            )
            InspectorAction(
                label = "Copy",
                icon = TradeIcons.Copy,
                onClick = onDuplicate,
                modifier = Modifier.weight(1f)
            )
            InspectorAction(
                label = "Remove",
                icon = TradeIcons.Delete,
                onClick = onDelete,
                tint = DesktopTokens.Red,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(color = DesktopTokens.BorderSoft)
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 18.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InspectorMetric(
                        label = "Expected profit",
                        value = calculation?.profit?.let { "${it.kamas()} K" } ?: "-",
                        valueColor = if ((calculation?.profit ?: 0) >= 0) {
                            DesktopTokens.Green
                        } else {
                            DesktopTokens.Red
                        },
                        modifier = Modifier.weight(1f)
                    )
                    InspectorMetric(
                        label = "ROI",
                        value = calculation?.let {
                            "${"%.1f".format(Locale.ROOT, it.roi)}%"
                        } ?: "-",
                        valueColor = DesktopTokens.AmberBright,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Text(
                    "Trade details",
                    color = DesktopTokens.TextMuted,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            item {
                Surface(
                    color = DesktopTokens.BackgroundRaised,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, DesktopTokens.BorderSoft)
                ) {
                    Column(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailRow("Quantity", record.quantity.toString())
                        DetailRow("Buy / unit", "${record.buyPricePerUnit.kamas()} K")
                        DetailRow(
                            "Listing / unit",
                            "${(record.listingPricePerUnit ?: record.targetSalePricePerUnit).kamas()} K"
                        )
                        DetailRow("Other costs", "${record.otherCosts.kamas()} K")
                    }
                }
            }
            item {
                Text(
                    "Status timeline",
                    color = DesktopTokens.TextMuted,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            items(TradeStatus.entries) { status ->
                val reached = status.ordinal <= record.status.ordinal
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Icon(
                    if (reached) TradeIcons.CheckCircle else TradeIcons.Circle,
                    null,
                    tint = if (reached) stageColor(status) else DesktopTokens.Border,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                    Text(
                        status.label,
                        color = if (reached) DesktopTokens.Text else DesktopTokens.TextMuted,
                        fontWeight = if (status == record.status) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (status == record.status) {
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Current",
                            color = stageColor(status),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorAction(
    label: String,
    icon: ImageVector,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    tint: Color = DesktopTokens.Text
) {
    OutlinedButton(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = tint),
        border = BorderStroke(
            1.dp,
            if (tint == DesktopTokens.Red) DesktopTokens.Red.copy(alpha = 0.65f)
            else DesktopTokens.Border
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
    ) {
        Icon(icon, null, Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}

@Composable
private fun InspectorMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier
) {
    Surface(
        color = DesktopTokens.BackgroundRaised,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, DesktopTokens.BorderSoft),
        modifier = modifier
    ) {
        Column(Modifier.padding(horizontal = 13.dp, vertical = 12.dp)) {
            Text(label, color = DesktopTokens.TextMuted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(5.dp))
            Text(value, color = valueColor, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
    }
}

@Composable
private fun InspectorHistory(
    record: TradeRecord,
    item: DesktopCatalogItem?,
    records: List<TradeRecord>
) {
    val priceHistory = remember(records, record.id) {
        TradePriceHistory.forItem(records, record)
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DesktopItemIcon(item?.iconUrl ?: record.iconUrl, record.name, Modifier.size(40.dp))
                Column {
                    Text(record.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Prices from your trades", color = DesktopTokens.TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Text("Your price history", fontWeight = FontWeight.SemiBold) }
        if (priceHistory.isEmpty()) {
            item {
                Text("Save a non-zero trade price to start the history.", color = DesktopTokens.TextMuted)
            }
        } else {
            items(priceHistory, key = { it.id }) { point ->
                Surface(
                    color = DesktopTokens.SurfaceRaised,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(point.kind.label, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${point.timestamp.shortDate()} · ${point.quantity} unit${if (point.quantity == 1L) "" else "s"}",
                                color = DesktopTokens.TextMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text("${point.pricePerUnit.kamas()} K", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Text("Listing changes", fontWeight = FontWeight.SemiBold) }
        if (record.listingEvents.isEmpty()) {
            item { Text("No listing changes recorded.", color = DesktopTokens.TextMuted) }
        } else {
            items(record.listingEvents.sortedByDescending { it.timestamp }, key = { it.id }) { event ->
                Surface(
                    color = DesktopTokens.SurfaceRaised,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${event.pricePerUnit.kamas()} K / unit", fontWeight = FontWeight.SemiBold)
                        Text(
                            "${event.timestamp.shortDate()} · ${event.addedCost.kamas()} K cost",
                            color = DesktopTokens.TextMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorNotes(record: TradeRecord) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Notes", fontWeight = FontWeight.SemiBold)
        Text(
            record.notes.ifBlank { "No notes for this trade." },
            color = if (record.notes.isBlank()) DesktopTokens.TextMuted else DesktopTokens.Text
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: Color = DesktopTokens.Text) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = DesktopTokens.TextMuted)
        Text(value, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InsightsWorkspace(
    records: List<TradeRecord>,
    catalogIndex: DesktopCatalogIndex,
    onOpenItem: (TradeRecord) -> Unit
) {
    var period by remember { mutableStateOf(InsightPeriod.THIRTY_DAYS) }
    val now = System.currentTimeMillis()
    val sold = remember(records, period, now) {
        val cutoff = period.days?.let { now - it * 86_400_000L }
        records.filter { record ->
            record.status == TradeStatus.SOLD &&
                (cutoff == null || (record.soldAt ?: record.updatedAt) >= cutoff)
        }
    }
    val calculations = remember(sold) {
        sold.mapNotNull { record -> TradeMath.calculate(record)?.let { record to it } }
    }
    val performance = remember(calculations, catalogIndex) {
        calculations
            .groupBy { (record, _) -> record.desktopItemKey() }
            .mapNotNull { (_, entries) ->
                val representative = entries.maxByOrNull { it.first.soldAt ?: it.first.updatedAt }?.first
                    ?: return@mapNotNull null
                DesktopItemPerformance(
                    record = representative,
                    item = catalogIndex.find(representative),
                    sales = entries.size,
                    units = entries.sumOf { it.first.quantity },
                    profit = entries.sumOf { it.second.profit },
                    averageRoi = entries.map { it.second.roi }.average(),
                    latestSalePrice = representative.actualSalePricePerUnit
                        ?: representative.listingPricePerUnit
                        ?: representative.targetSalePricePerUnit
                )
            }
            .sortedByDescending { it.profit }
    }
    val realized = performance.sumOf { it.profit }
    val averageRoi = calculations.map { it.second.roi }.takeIf { it.isNotEmpty() }?.average()
    val best = performance.firstOrNull()

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Performance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Calculated only from your recorded sales.", color = DesktopTokens.TextMuted)
            }
            Spacer(Modifier.weight(1f))
            InsightPeriodPicker(period) { period = it }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InsightPanel("Completed trades", sold.size.toString(), Modifier.weight(1f))
            InsightPanel("Realized profit", "${realized.kamas()} K", Modifier.weight(1f))
            InsightPanel(
                "Average ROI",
                averageRoi?.let { "${"%.1f".format(Locale.ROOT, it)}%" } ?: "—",
                Modifier.weight(1f)
            )
            InsightPanel(
                label = "Best item",
                value = best?.record?.name ?: "No sold trades yet",
                modifier = Modifier.weight(1f),
                iconUrl = best?.item?.iconUrl ?: best?.record?.iconUrl,
                itemName = best?.record?.name
            )
        }
        Surface(
            color = DesktopTokens.Surface,
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, DesktopTokens.BorderSoft),
            modifier = Modifier.fillMaxSize()
        ) {
            if (sold.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No sales in this period", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Choose another period or record a completed sale.", color = DesktopTokens.TextMuted)
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().height(42.dp).padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Item performance", Modifier.weight(1f), color = DesktopTokens.TextMuted)
                        Text("Sales", Modifier.width(70.dp), color = DesktopTokens.TextMuted)
                        Text("Last sale", Modifier.width(110.dp), color = DesktopTokens.TextMuted)
                        Text("Avg ROI", Modifier.width(90.dp), color = DesktopTokens.TextMuted)
                        Text("Profit", Modifier.width(120.dp), color = DesktopTokens.TextMuted)
                    }
                    HorizontalDivider(color = DesktopTokens.BorderSoft)
                    LazyColumn(Modifier.fillMaxSize()) {
                        items(performance, key = { it.record.desktopItemKey() }) { result ->
                            Row(
                                Modifier.fillMaxWidth().height(62.dp)
                                    .clickable { onOpenItem(result.record) }
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                DesktopItemIcon(
                                    result.item?.iconUrl ?: result.record.iconUrl,
                                    result.record.name,
                                    Modifier.size(38.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        result.record.name,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${result.item?.type ?: "Custom item"} · ${result.units} units",
                                        color = DesktopTokens.TextMuted,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(result.sales.toString(), Modifier.width(70.dp))
                                Text("${result.latestSalePrice.kamas()} K", Modifier.width(110.dp))
                                Text(
                                    "${"%.1f".format(Locale.ROOT, result.averageRoi)}%",
                                    Modifier.width(90.dp),
                                    color = if (result.averageRoi >= 0) DesktopTokens.Green else DesktopTokens.Red
                                )
                                Text(
                                    "${result.profit.kamas()} K",
                                    Modifier.width(120.dp),
                                    color = if (result.profit >= 0) DesktopTokens.Green else DesktopTokens.Red,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            HorizontalDivider(color = DesktopTokens.BorderSoft)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightPeriodPicker(selected: InsightPeriod, onSelected: (InsightPeriod) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(40.dp)
        ) {
            Text(selected.label)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Outlined.ArrowDropDown, null, Modifier.size(18.dp))
        }
        DropdownMenu(expanded, { expanded = false }) {
            InsightPeriod.entries.forEach { option ->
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
private fun InsightPanel(
    label: String,
    value: String,
    modifier: Modifier,
    iconUrl: String? = null,
    itemName: String? = null
) {
    Surface(
        color = DesktopTokens.Surface,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DesktopTokens.BorderSoft),
        modifier = modifier.height(100.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, color = DesktopTokens.TextMuted)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (iconUrl != null && itemName != null) {
                    DesktopItemIcon(iconUrl, itemName, Modifier.size(34.dp))
                }
                Text(
                    value,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DesktopStatusBar(recordCount: Int, message: String) {
    Surface(
        color = DesktopTokens.Chrome,
        border = BorderStroke(1.dp, DesktopTokens.BorderSoft),
        modifier = Modifier.fillMaxWidth().height(34.dp)
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$recordCount ${if (recordCount == 1) "trade" else "trades"}",
                color = DesktopTokens.TextSubtle,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(6.dp).background(
                    if (message == "Synced") DesktopTokens.Green else DesktopTokens.TextSubtle,
                    CircleShape
                )
            )
            Spacer(Modifier.width(7.dp))
            Text(message, color = DesktopTokens.TextMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun TradeEditorDialog(
    original: TradeRecord?,
    catalogItems: List<DesktopCatalogItem>,
    onDismiss: () -> Unit,
    onSave: (TradeRecord) -> Unit
) {
    var name by remember(original) { mutableStateOf(original?.name.orEmpty()) }
    var ankamaId by remember(original) { mutableStateOf(original?.ankamaId) }
    var iconUrl by remember(original) { mutableStateOf(original?.iconUrl) }
    var quantity by remember(original) { mutableStateOf((original?.quantity ?: 1).toString()) }
    var buyPrice by remember(original) { mutableStateOf((original?.buyPricePerUnit ?: 0).toString()) }
    var targetPrice by remember(original) { mutableStateOf((original?.targetSalePricePerUnit ?: 0).toString()) }
    var listingPrice by remember(original) {
        mutableStateOf(
            (original?.listingPricePerUnit ?: original?.targetSalePricePerUnit ?: 0).toString()
        )
    }
    var actualPrice by remember(original) { mutableStateOf(original?.actualSalePricePerUnit?.toString().orEmpty()) }
    var otherCosts by remember(original) { mutableStateOf((original?.otherCosts ?: 0).toString()) }
    var feePercent by remember(original) {
        mutableStateOf(((original?.feeBasisPoints ?: DEFAULT_FEE_BASIS_POINTS) / 100.0).toString())
    }
    var notes by remember(original) { mutableStateOf(original?.notes.orEmpty()) }
    var status by remember(original) { mutableStateOf(original?.status ?: TradeStatus.WATCHLIST) }
    var statusMenu by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val preview = TradeMath.calculate(
        TradeRecord(
            id = original?.id.orEmpty(),
            name = name.ifBlank { "Preview" },
            quantity = quantity.toLongOrNull() ?: 0,
            buyPricePerUnit = buyPrice.toLongOrNull() ?: -1,
            targetSalePricePerUnit = targetPrice.toLongOrNull() ?: -1,
            actualSalePricePerUnit = actualPrice.toLongOrNull().takeIf { status == TradeStatus.SOLD },
            feeBasisPoints = feePercent.toDoubleOrNull()?.times(100)?.toInt() ?: -1,
            otherCosts = otherCosts.toLongOrNull() ?: -1,
            notes = "",
            status = status,
            createdAt = 0,
            updatedAt = 0,
            listingPricePerUnit = listingPrice.toLongOrNull()
                .takeIf { status == TradeStatus.LISTED || status == TradeStatus.SOLD }
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (original == null || original.createdAt == 0L) "Add trade" else "Edit trade") },
        text = {
            LazyColumn(
                modifier = Modifier.width(530.dp).heightIn(max = 590.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { EditorSectionLabel("Item and stage") }
                item {
                    DesktopItemNameField(
                        value = name,
                        selectedAnkamaId = ankamaId,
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
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumericField("Quantity", quantity, { quantity = it }, Modifier.weight(1f))
                        Box(Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { statusMenu = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.Start) {
                                        Text(
                                            "Stage",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DesktopTokens.TextMuted
                                        )
                                        Text(status.label)
                                    }
                                    Icon(Icons.Outlined.ArrowDropDown, contentDescription = null)
                                }
                            }
                            DropdownMenu(statusMenu, { statusMenu = false }) {
                                TradeStatus.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        onClick = {
                                            status = option
                                            statusMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Text(
                        when (status) {
                            TradeStatus.WATCHLIST -> "Save an item you are considering. Nothing is counted as purchased yet."
                            TradeStatus.BOUGHT -> "The item is owned and waiting to be listed."
                            TradeStatus.LISTED -> "Enter the price currently shown in the marketplace."
                            TradeStatus.SOLD -> "Enter the final price to record realized profit."
                        },
                        color = DesktopTokens.TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                item { EditorSectionLabel("Prices") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumericField("Buy price / unit", buyPrice, { buyPrice = it }, Modifier.weight(1f))
                        NumericField("Target sale / unit", targetPrice, { targetPrice = it }, Modifier.weight(1f))
                    }
                }
                if (status == TradeStatus.LISTED || status == TradeStatus.SOLD) {
                    item {
                        NumericField(
                            "Listing price / unit",
                            listingPrice,
                            { listingPrice = it },
                            Modifier.fillMaxWidth()
                        )
                    }
                }
                if (status == TradeStatus.SOLD) {
                    item {
                        NumericField(
                            "Actual sale price / unit",
                            actualPrice,
                            { actualPrice = it },
                            Modifier.fillMaxWidth()
                        )
                    }
                }
                item { EditorSectionLabel("Costs and notes") }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumericField("Other costs", otherCosts, { otherCosts = it }, Modifier.weight(1f))
                        DecimalField("Market fee %", feePercent, { feePercent = it }, Modifier.weight(1f))
                    }
                }
                item {
                    OutlinedTextField(
                        notes,
                        { notes = it },
                        label = { Text("Notes") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Surface(
                        color = DesktopTokens.SurfaceRaised,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DesktopTokens.Border)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    if (status == TradeStatus.SOLD) "Realized result" else "Current estimate",
                                    color = DesktopTokens.TextMuted,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    preview?.let { "${it.profit.kamas()} K" } ?: "Complete the price fields",
                                    color = when {
                                        preview == null -> DesktopTokens.TextMuted
                                        preview.profit >= 0 -> DesktopTokens.Green
                                        else -> DesktopTokens.Red
                                    },
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                preview?.let { "${"%.1f".format(Locale.ROOT, it.roi)}% ROI" } ?: "—",
                                color = preview?.let {
                                    if (it.profit >= 0) DesktopTokens.Green else DesktopTokens.Red
                                } ?: DesktopTokens.TextMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                error?.let { item { Text(it, color = DesktopTokens.Red) } }
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(8.dp),
                onClick = {
                    val parsedQuantity = quantity.toLongOrNull()
                    val parsedBuy = buyPrice.toLongOrNull()
                    val parsedTarget = targetPrice.toLongOrNull()
                    val parsedListing = listingPrice.toLongOrNull()
                    val parsedActual = actualPrice.toLongOrNull()
                    val parsedCosts = otherCosts.toLongOrNull()
                    val parsedFee = feePercent.toDoubleOrNull()?.times(100)?.toInt()
                    val candidate = if (
                        name.isBlank() ||
                        parsedQuantity == null || parsedQuantity < 1 ||
                        parsedBuy == null || parsedBuy < 0 ||
                        parsedTarget == null || parsedTarget < 0 ||
                        parsedCosts == null || parsedCosts < 0 ||
                        parsedFee == null || parsedFee !in 0..10_000 ||
                        ((status == TradeStatus.LISTED || status == TradeStatus.SOLD) &&
                            (parsedListing == null || parsedListing < 0)) ||
                        (status == TradeStatus.SOLD && (parsedActual == null || parsedActual < 0))
                    ) {
                        null
                    } else {
                        val now = System.currentTimeMillis()
                        val priorListingEvents = original?.listingEvents.orEmpty()
                        val listingEvents = if (
                            (status == TradeStatus.LISTED || status == TradeStatus.SOLD) &&
                            parsedListing != null &&
                            (priorListingEvents.isEmpty() || original?.listingPricePerUnit != parsedListing)
                        ) {
                            priorListingEvents + ListingEvent(
                                id = UUID.randomUUID().toString(),
                                timestamp = now,
                                pricePerUnit = parsedListing,
                                addedCost = 0
                            )
                        } else {
                            priorListingEvents
                        }
                        TradeRecord(
                            id = original?.id ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            quantity = parsedQuantity,
                            buyPricePerUnit = parsedBuy,
                            targetSalePricePerUnit = parsedTarget,
                            actualSalePricePerUnit = parsedActual.takeIf { status == TradeStatus.SOLD },
                            feeBasisPoints = parsedFee,
                            otherCosts = parsedCosts,
                            notes = notes.trim(),
                            status = status,
                            createdAt = original?.createdAt ?: now,
                            updatedAt = now,
                            ankamaId = ankamaId,
                            iconUrl = iconUrl,
                            boughtAt = original?.boughtAt ?: now.takeIf { status != TradeStatus.WATCHLIST },
                            listedAt = original?.listedAt
                                ?: now.takeIf { status == TradeStatus.LISTED || status == TradeStatus.SOLD },
                            soldAt = if (status == TradeStatus.SOLD) original?.soldAt ?: now else null,
                            listingPricePerUnit = parsedListing
                                .takeIf { status == TradeStatus.LISTED || status == TradeStatus.SOLD },
                            listingEvents = listingEvents
                        )
                    }
                    if (candidate == null || TradeMath.calculate(candidate) == null) {
                        error = "Check the name and prices. Listed items need a listing price; sold items also need the final sale price."
                    } else {
                        onSave(candidate)
                    }
                }
            ) { Text("Save trade") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditorSectionLabel(label: String) {
    Text(
        label.uppercase(Locale.ROOT),
        color = DesktopTokens.TextMuted,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp
    )
}

@Composable
private fun DesktopItemNameField(
    value: String,
    selectedAnkamaId: Int?,
    selectedIconUrl: String?,
    catalogItems: List<DesktopCatalogItem>,
    onValueChange: (String) -> Unit,
    onItemSelected: (DesktopCatalogItem) -> Unit
) {
    var showSuggestions by remember { mutableStateOf(false) }
    val query = value.trim()
    val queryKey = query.searchKey()
    val matches = remember(catalogItems, queryKey) {
        if (queryKey.length < 2) {
            emptyList()
        } else {
            catalogItems
                .asSequence()
                .filter { it.name.searchKey().contains(queryKey) }
                .sortedWith(
                    compareBy<DesktopCatalogItem> {
                        !it.name.searchKey().startsWith(queryKey)
                    }.thenBy { it.name.length }.thenBy { it.name }
                )
                .take(6)
                .toList()
        }
    }

    Box {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                showSuggestions = true
            },
            label = { Text("Item name") },
            placeholder = { Text("Type at least 2 letters") },
            leadingIcon = {
                if (selectedIconUrl != null) {
                    DesktopItemIcon(
                        iconUrl = selectedIconUrl,
                        itemName = value,
                        modifier = Modifier.size(38.dp)
                    )
                } else {
                    Icon(
                        TradeIcons.Search,
                        contentDescription = null,
                        tint = if (selectedAnkamaId != null) {
                            DesktopTokens.Amber
                        } else {
                            DesktopTokens.TextMuted
                        }
                    )
                }
            },
            supportingText = {
                Text(
                    when {
                        catalogItems.isEmpty() -> "Item catalogue unavailable. Manual names still work."
                        selectedAnkamaId != null -> "Catalog item selected."
                        queryKey.length >= 2 && matches.isEmpty() -> "No catalog match. Manual names still work."
                        else -> "Choose a result to link the correct Dofus item and icon."
                    }
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(
            expanded = showSuggestions && matches.isNotEmpty(),
            onDismissRequest = { showSuggestions = false },
            properties = PopupProperties(focusable = false),
            modifier = Modifier.width(510.dp).heightIn(max = 372.dp),
            containerColor = DesktopTokens.SurfaceRaised,
            shape = RoundedCornerShape(9.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, DesktopTokens.Border)
        ) {
            matches.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                item.name,
                                color = DesktopTokens.Text,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                listOfNotNull(
                                    item.type,
                                    item.level?.let { "Level $it" }
                                ).joinToString(" • ").ifBlank { "Dofus item" },
                                color = DesktopTokens.TextMuted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    onClick = {
                        onItemSelected(item)
                        showSuggestions = false
                    },
                    leadingIcon = {
                        DesktopItemIcon(
                            iconUrl = item.iconUrl,
                            itemName = item.name,
                            modifier = Modifier.size(40.dp)
                        )
                    },
                    trailingIcon = {
                        Icon(
                            Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = null,
                            tint = DesktopTokens.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun DesktopItemIcon(
    iconUrl: String?,
    itemName: String,
    modifier: Modifier = Modifier
) {
    var bitmap by remember(iconUrl) { mutableStateOf(DesktopIconCache.peek(iconUrl)) }
    LaunchedEffect(iconUrl) {
        if (bitmap == null && iconUrl != null) {
            bitmap = withContext(Dispatchers.IO) { DesktopIconCache.load(iconUrl) }
        }
    }
    Surface(
        color = DesktopTokens.Surface,
        shape = RoundedCornerShape(7.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DesktopTokens.BorderSoft),
        modifier = modifier
    ) {
        if (bitmap != null) {
            Image(
                bitmap = requireNotNull(bitmap),
                contentDescription = itemName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(3.dp)
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    TradeIcons.Box,
                    contentDescription = null,
                    tint = DesktopTokens.TextMuted,
                    modifier = Modifier.fillMaxSize(0.55f)
                )
            }
        }
    }
}

private fun String.searchKey(): String =
    Normalizer.normalize(trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace("\\p{M}+".toRegex(), "")

private fun TradeRecord.desktopItemKey(): String =
    ankamaId?.let { "ankama:$it" } ?: "name:${name.searchKey()}"

private fun String.isTrustedDofusIconUrl(): Boolean = runCatching {
    val uri = URI(this)
    uri.scheme.equals("https", ignoreCase = true) &&
        uri.host.equals("api.dofusdu.de", ignoreCase = true) &&
        uri.path.startsWith("/dofus3/v1/img/item/")
}.getOrDefault(false)

private fun String.sha256(): String =
    MessageDigest.getInstance("SHA-256")
        .digest(toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }

@Composable
private fun NumericField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit)) },
        label = { Text(label) },
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun DecimalField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = {
            onChange(it.filter { character -> character.isDigit() || character == '.' || character == ',' }.replace(',', '.'))
        },
        label = { Text(label) },
        singleLine = true,
        modifier = modifier
    )
}

private fun DesktopSort.comparator(): Comparator<TradeRecord> = when (this) {
    DesktopSort.MOST_PROFIT -> compareByDescending { TradeMath.calculate(it)?.profit ?: Long.MIN_VALUE }
    DesktopSort.HIGHEST_ROI -> compareByDescending { TradeMath.calculate(it)?.roi ?: Double.NEGATIVE_INFINITY }
    DesktopSort.NEWEST -> compareByDescending(TradeRecord::updatedAt)
    DesktopSort.NAME -> compareBy { it.name.lowercase(Locale.ROOT) }
}

private fun stageColor(status: TradeStatus): Color = when (status) {
    TradeStatus.WATCHLIST -> Color(0xFFB7BAC2)
    TradeStatus.BOUGHT -> Color(0xFF7EB6FF)
    TradeStatus.LISTED -> DesktopTokens.Amber
    TradeStatus.SOLD -> DesktopTokens.Green
}

private fun Long.kamas(): String = NumberFormat.getIntegerInstance().format(this)

private fun Long.shortDate(): String =
    java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(java.util.Date(this))

@Serializable
private data class DesktopDocument(
    val version: Int = 1,
    val records: List<TradeRecord>
)

private object DesktopStorage {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    private val baseDirectory: Path = Path.of(
        System.getenv("APPDATA") ?: System.getProperty("user.home"),
        "TradeProfit"
    )
    private val file = baseDirectory.resolve("trade_records.json")

    fun load(): List<TradeRecord> {
        if (!Files.exists(file)) return emptyList()
        return json.decodeFromString<DesktopDocument>(Files.readString(file)).records
    }

    fun save(records: List<TradeRecord>) {
        Files.createDirectories(baseDirectory)
        val temporary = baseDirectory.resolve("trade_records.json.tmp")
        Files.writeString(temporary, json.encodeToString(DesktopDocument(records = records)))
        runCatching {
            Files.move(
                temporary,
                file,
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        }.getOrElse {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
