package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.AppThemeColor
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val context = applicationContext
      val viewModel: AppViewModel = viewModel(factory = AppViewModelFactory(context))
      val uiState by viewModel.uiState.collectAsState()

      MyApplicationTheme(
        darkTheme = when (uiState.themeMode) {
          ThemeMode.LIGHT -> false
          ThemeMode.DARK -> true
          ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        },
        colorSchemeKey = uiState.colorSchemeKey
      ) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          MainAppScreen(viewModel = viewModel)
        }
      }
    }
  }
}

// --- Data Models & ViewModel with Permanent Persistence ---

enum class Language { PERSIAN, ENGLISH }
enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class ChatMessage(val id: String, val sender: String, val text: String, val timestamp: String, val isFromUser: Boolean)
data class ConfigItem(val id: String, val name: String, val protocol: String, val country: String, val ping: String, val configString: String, val isFree: Boolean, val price: String)
data class TutorialItem(val id: String, val title: String, val category: String, val level: String, val description: String, val content: String)
data class AppSettingsData(
  val supportEmail: String = "B4GHUB@gmail.com",
  val welcomeTitle: String = "خوش آمدید، کاربر عزیز!",
  val welcomeSubtitle: String = "خرید و فروش کانفیگ + کانفیگ‌های رایگان"
)

data class AppUiState(
  val currentTab: Int = 0,
  val language: Language = Language.PERSIAN,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val colorSchemeKey: AppThemeColor = AppThemeColor.EMERALD,
  val isOwnerAuthenticated: Boolean = false,
  val settings: AppSettingsData = AppSettingsData(),
  val supportMessages: List<ChatMessage> = listOf(
    ChatMessage("1", "حمید", "سلام! من حمید هستم. چطور می‌توانم در بخش کانفیگ‌ها و آموزش برنامه‌نویسی به شما کمک کنم؟", "10:00", false)
  ),
  val configs: List<ConfigItem> = listOf(
    ConfigItem("1", "آلمان - پرسرعت VIP", "VLESS", "🇩🇪 آلمان", "45ms", "vless://hamid-vip-germany-config-sample-key@server.de:443?encryption=none#Germany-VIP", false, "49,000 تومان"),
    ConfigItem("2", "هلند - گیمینگ", "VMess", "🇳🇱 هلند", "60ms", "vmess://hamid-gaming-netherlands-config-sample-key#Netherlands-Gaming", false, "39,000 تومان"),
    ConfigItem("3", "کانفیگ رایگان ویژه حمید 1", "Trojan", "🇫🇷 فرانسه", "85ms", "trojan://hamid-free-france-config-key@server.fr:443#France-Free", true, "رایگان"),
    ConfigItem("4", "کانفیگ رایگان ویژه حمید 2", "VLESS", "🇺🇸 آمریکا", "110ms", "vless://hamid-free-usa-config-key@server.us:443#USA-Free", true, "رایگان")
  ),
  val tutorials: List<TutorialItem> = listOf(
    TutorialItem("1", "آموزش صفر تا صد اندروید با کاتلین", "موبایل", "مقدماتی", "یادگیری ساخت اپلیکیشن‌های اندرویدی با زبان مدرن کاتلین", "محتوای آموزشی کامل صفر تا صد کاتلین. درست شده از طرف حمید."),
    TutorialItem("2", "آموزش جت‌پک کامپوز", "رابط کاربری", "متوسط", "ساخت رابط‌های کاربری مدرن", "محتوای آموزشی جت‌پک کامپوز برای ساخت UI."),
    TutorialItem("3", "آموزش پایتون کاربردی", "برنامه‌نویسی", "مقدماتی", "پایتون برای هوش مصنوعی", "محتوای آموزشی پایتون.")
  ),
  val searchQuery: String = ""
)

class AppViewModel(context: Context) : ViewModel() {
  private val prefs: SharedPreferences = context.getSharedPreferences("HamidHubPrefs", Context.MODE_PRIVATE)

  private val _uiState = MutableStateFlow(
    AppUiState(
      settings = AppSettingsData(
        supportEmail = prefs.getString("supportEmail", "B4GHUB@gmail.com") ?: "B4GHUB@gmail.com",
        welcomeTitle = prefs.getString("welcomeTitle", "خوش آمدید، کاربر عزیز!") ?: "خوش آمدید، کاربر عزیز!",
        welcomeSubtitle = prefs.getString("welcomeSubtitle", "خرید و فروش کانفیگ + کانفیگ‌های رایگان") ?: "خرید و فروش کانفیگ + کانفیگ‌های رایگان"
      )
    )
  )
  val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

  fun setTab(index: Int) { _uiState.update { it.copy(currentTab = index) } }
  fun setLanguage(lang: Language) { _uiState.update { it.copy(language = lang) } }
  fun setThemeMode(mode: ThemeMode) { _uiState.update { it.copy(themeMode = mode) } }
  fun setColorScheme(color: AppThemeColor) { _uiState.update { it.copy(colorSchemeKey = color) } }

  fun authenticateOwner(id: String, pass: String): Boolean {
    if ((id.lowercase() == "hamid" || id == "admin") && (pass == "1369" || pass == "hamid1369")) {
      _uiState.update { it.copy(isOwnerAuthenticated = true) }
      return true
    }
    return false
  }

  fun logoutOwner() {
    _uiState.update { it.copy(isOwnerAuthenticated = false) }
  }

  fun updateSettings(newSettings: AppSettingsData) {
    prefs.edit().apply {
      putString("supportEmail", newSettings.supportEmail)
      putString("welcomeTitle", newSettings.welcomeTitle)
      putString("welcomeSubtitle", newSettings.welcomeSubtitle)
      commit()
    }
    _uiState.update { it.copy(settings = newSettings) }
  }

  fun addConfig(name: String, protocol: String, country: String, price: String, configStr: String, isFree: Boolean) {
    val newCfg = ConfigItem(System.currentTimeMillis().toString(), name, protocol, country, "40ms", configStr, isFree, price)
    _uiState.update { it.copy(configs = listOf(newCfg) + it.configs) }
  }

  fun deleteConfig(id: String) {
    _uiState.update { state ->
      state.copy(configs = state.configs.filter { it.id != id })
    }
  }

  fun sendSupportMessage(text: String) {
    if (text.isBlank()) return
    val userMsg = ChatMessage(System.currentTimeMillis().toString(), "شما", text, getCurrentTime(), true)
    val botReply = ChatMessage((System.currentTimeMillis() + 1).toString(), "حمید", "پیام شما دریافت شد. بررسی می‌کنم.", getCurrentTime(), false)
    _uiState.update { it.copy(supportMessages = it.supportMessages + userMsg + botReply) }
  }

  fun setSearchQuery(query: String) { _uiState.update { it.copy(searchQuery = query) } }

  private fun getCurrentTime(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
  }
}

class AppViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
      @Suppress("UNCHECKED_CAST")
      return AppViewModel(context) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class")
  }
}

// --- Main App Scaffold & Tabs ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: AppViewModel) {
  val state by viewModel.uiState.collectAsState()
  val isFa = state.language == Language.PERSIAN

  val titlesFa = listOf("خانه", "پشتیبانی", "کانفیگ‌ها", "آموزش", "مدیریت")
  val titlesEn = listOf("Home", "Support", "Configs", "Tutorials", "Control")
  val titles = if (isFa) titlesFa else titlesEn

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(text = titles.getOrElse(state.currentTab) { "Hamid Hub" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(text = if (isFa) "مرکز تخصصی کانفیگ و آموزش • حمید" else "Configs & Tutorials Hub", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
          }
        },
        actions = {
          IconButton(onClick = { viewModel.setLanguage(if (isFa) Language.ENGLISH else Language.PERSIAN) }) {
            Text(text = if (isFa) "EN" else "FA", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    },
    bottomBar = {
      NavigationBar {
        NavigationBarItem(
          icon = { Icon(Icons.Default.Home, contentDescription = null) },
          label = { Text(if (isFa) "خانه" else "Home") },
          selected = state.currentTab == 0,
          onClick = { viewModel.setTab(0) }
        )
        NavigationBarItem(
          icon = { Icon(Icons.Default.SupportAgent, contentDescription = null) },
          label = { Text(if (isFa) "پشتیبانی" else "Support") },
          selected = state.currentTab == 1,
          onClick = { viewModel.setTab(1) }
        )
        NavigationBarItem(
          icon = { Icon(Icons.Default.VpnKey, contentDescription = null) },
          label = { Text(if (isFa) "کانفیگ‌ها" else "Configs") },
          selected = state.currentTab == 2,
          onClick = { viewModel.setTab(2) }
        )
        NavigationBarItem(
          icon = { Icon(Icons.Default.School, contentDescription = null) },
          label = { Text(if (isFa) "آموزش" else "Tutorials") },
          selected = state.currentTab == 3,
          onClick = { viewModel.setTab(3) }
        )
        NavigationBarItem(
          icon = { Icon(Icons.Default.LockPerson, contentDescription = null) },
          label = { Text(if (isFa) "کنترل مدیر" else "Owner") },
          selected = state.currentTab == 4,
          onClick = { viewModel.setTab(4) }
        )
      }
    }
  ) { paddingValues ->
    Box(modifier = Modifier.padding(paddingValues)) {
      when (state.currentTab) {
        0 -> HomeScreen(viewModel = viewModel)
        1 -> SupportScreen(viewModel = viewModel)
        2 -> ConfigsMarketScreen(viewModel = viewModel)
        3 -> TutorialsScreen(viewModel = viewModel)
        4 -> OwnerControlScreen(viewModel = viewModel)
      }
    }
  }
}

// --- Screen 1: HomeScreen ---

@Composable
fun HomeScreen(viewModel: AppViewModel) {
  val state by viewModel.uiState.collectAsState()
  val isFa = state.language == Language.PERSIAN

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(20.dp)
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text(text = state.settings.welcomeTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = "${state.settings.welcomeSubtitle}\nدرست شده از طرف حمید", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
          Spacer(modifier = Modifier.height(16.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.setTab(2) }) {
              Icon(Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = if (isFa) "کانفیگ رایگان" else "Free Configs")
            }
            OutlinedButton(onClick = { viewModel.setTab(3) }) {
              Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = if (isFa) "آموزش برنامه‌نویسی" else "Programming Tutorials")
            }
          }
        }
      }
    }

    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(modifier = Modifier.weight(1f).clickable { viewModel.setTab(2) }, shape = RoundedCornerShape(16.dp)) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.VpnKey, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(text = if (isFa) "بازار کانفیگ" else "Configs Market", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text = if (isFa) "${state.configs.size} کانفیگ فعال" else "${state.configs.size} configs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
          }
        }
        Card(modifier = Modifier.weight(1f).clickable { viewModel.setTab(4) }, shape = RoundedCornerShape(16.dp)) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(text = if (isFa) "پنل مدیریت حمید" else "Owner Panel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text = if (isFa) "کنترل کامل برنامه" else "Full Control", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
          }
        }
      }
    }
  }
}

// --- Screen 2: SupportScreen ---

@Composable
fun SupportScreen(viewModel: AppViewModel) {
  val state by viewModel.uiState.collectAsState()
  val isFa = state.language == Language.PERSIAN
  var textInput by remember { mutableStateOf("") }

  Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer), shape = RoundedCornerShape(16.dp)) {
      Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onTertiaryContainer)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = if (isFa) "ایمیل پشتیبانی: ${state.settings.supportEmail}" else "Support Email: ${state.settings.supportEmail}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "درست شده از طرف حمید", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      items(state.supportMessages) { msg ->
        ChatBubble(message = msg)
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      OutlinedTextField(
        value = textInput,
        onValueChange = { textInput = it },
        modifier = Modifier.weight(1f),
        placeholder = { Text(if (isFa) "پیام خود را بنویسید..." else "Type message...") },
        shape = RoundedCornerShape(24.dp),
        singleLine = true
      )
      Spacer(modifier = Modifier.width(8.dp))
      IconButton(
        onClick = {
          if (textInput.isNotBlank()) {
            viewModel.sendSupportMessage(textInput)
            textInput = ""
          }
        },
        modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
      ) {
        Icon(Icons.Default.Send, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
      }
    }
  }
}

@Composable
fun ChatBubble(message: ChatMessage) {
  val isUser = message.isFromUser
  val alignment = if (isUser) Alignment.End else Alignment.Start
  val bubbleColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
  val textColor = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

  Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
    Text(text = message.sender, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
    Spacer(modifier = Modifier.height(2.dp))
    Surface(shape = RoundedCornerShape(16.dp), color = bubbleColor, modifier = Modifier.widthIn(max = 280.dp)) {
      Column(modifier = Modifier.padding(12.dp)) {
        Text(text = message.text, style = MaterialTheme.typography.bodyMedium, color = textColor)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = message.timestamp, style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.6f), textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
      }
    }
  }
}

// --- Screen 3: ConfigsMarketScreen ---

@Composable
fun ConfigsMarketScreen(viewModel: AppViewModel) {
  val state by viewModel.uiState.collectAsState()
  val isFa = state.language == Language.PERSIAN
  val context = LocalContext.current
  var selectedTab by remember { mutableStateOf(0) }

  val filteredConfigs = state.configs.filter { cfg ->
    if (selectedTab == 1) cfg.isFree else true
  }

  Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
    Text(text = if (isFa) "بازار کانفیگ و کانفیگ‌های رایگان" else "Configs Market", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(8.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(selected = selectedTab == 0, onClick = { selectedTab = 0 }, label = { Text(if (isFa) "همه کانفیگ‌ها" else "All Configs") })
      FilterChip(selected = selectedTab == 1, onClick = { selectedTab = 1 }, label = { Text(if (isFa) "کانفیگ رایگان 🔥" else "Free Configs 🔥") })
    }

    Spacer(modifier = Modifier.height(12.dp))

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      items(filteredConfigs) { config ->
        val priceLabel = if (config.isFree) "رایگان 🔥" else config.price
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(text = config.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Badge(containerColor = if (config.isFree) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer) {
                Text(text = priceLabel)
              }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "${config.country} • پروتکل: ${config.protocol}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
              Text(text = "پینگ: ${config.ping}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF43A047), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = {
                  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  val clip = ClipData.newPlainText("Config", config.configString)
                  clipboard.setPrimaryClip(clip)
                  Toast.makeText(context, if (isFa) "کانفیگ کپی شد!" else "Config copied!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f)
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (isFa) "کپی کانفیگ" else "Copy")
              }
              if (!config.isFree) {
                Button(
                  onClick = {
                    Toast.makeText(context, if (isFa) "خرید موفقیت‌آمیز!" else "Purchase successful!", Toast.LENGTH_SHORT).show()
                  },
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(text = if (isFa) "خرید آنی" else "Buy")
                }
              }
            }
          }
        }
      }
    }
  }
}

// --- Screen 4: TutorialsScreen ---

@Composable
fun TutorialsScreen(viewModel: AppViewModel) {
  val state by viewModel.uiState.collectAsState()
  val isFa = state.language == Language.PERSIAN
  var selectedTutorial by remember { mutableStateOf<TutorialItem?>(null) }

  Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
    Text(text = if (isFa) "آموزش برنامه‌نویسی • حمید" else "Programming Tutorials by Hamid", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(12.dp))

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      items(state.tutorials) { tutorial ->
        Card(
          modifier = Modifier.fillMaxWidth().clickable { selectedTutorial = tutorial },
          shape = RoundedCornerShape(16.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(text = tutorial.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Badge { Text(tutorial.level) }
            }
            Text(text = tutorial.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }
  }

  selectedTutorial?.let { tutorial ->
    AlertDialog(
      onDismissRequest = { selectedTutorial = null },
      title = { Text(tutorial.title) },
      text = { Text(tutorial.content) },
      confirmButton = {
        Button(onClick = { selectedTutorial = null }) { Text(if (isFa) "بستن" else "Close") }
      }
    )
  }
}

// --- Screen 5: OwnerControlScreen ---

@Composable
fun OwnerControlScreen(viewModel: AppViewModel) {
  val state by viewModel.uiState.collectAsState()
  val isFa = state.language == Language.PERSIAN
  val context = LocalContext.current

  var ownerIdInput by remember { mutableStateOf("") }
  var ownerPassInput by remember { mutableStateOf("") }
  var loginError by remember { mutableStateOf(false) }

  // Editable settings fields (Support Email without phone)
  var emailInput by remember { mutableStateOf(state.settings.supportEmail) }
  var welcomeTitleInput by remember { mutableStateOf(state.settings.welcomeTitle) }
  var welcomeSubInput by remember { mutableStateOf(state.settings.welcomeSubtitle) }

  var showAddConfigDialog by remember { mutableStateOf(false) }
  var cfgName by remember { mutableStateOf("") }
  var cfgCountry by remember { mutableStateOf("🇩🇪 آلمان") }
  var cfgProtocol by remember { mutableStateOf("VLESS") }
  var cfgPriceInput by remember { mutableStateOf("رایگان") }
  var cfgString by remember { mutableStateOf("vless://...") }

  if (!state.isOwnerAuthenticated) {
    Column(
      modifier = Modifier.fillMaxSize().padding(24.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Icon(Icons.Default.LockPerson, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
      Spacer(modifier = Modifier.height(16.dp))
      Text(text = if (isFa) "ورود به بخش مدیریت انحصاری" else "Owner Access Login", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.height(8.dp))
      Text(text = if (isFa) "برای کنترل کامل برنامه و ویرایش متن‌ها و کانفیگ‌ها، آیدی و رمز عبور خود را وارد کنید." else "Enter ID and password for full control.", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.outline)

      Spacer(modifier = Modifier.height(24.dp))

      OutlinedTextField(
        value = ownerIdInput,
        onValueChange = { ownerIdInput = it; loginError = false },
        label = { Text(if (isFa) "آیدی مدیر (hamid)" else "Owner ID") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = ownerPassInput,
        onValueChange = { ownerPassInput = it; loginError = false },
        label = { Text(if (isFa) "رمز عبور" else "Password") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true
      )

      if (loginError) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = if (isFa) "آیدی یا رمز عبور اشتباه است!" else "Invalid ID or password!", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = {
          val success = viewModel.authenticateOwner(ownerIdInput, ownerPassInput)
          if (!success) {
            loginError = true
          }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      ) {
        Icon(Icons.Default.Login, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = if (isFa) "ورود به پنل مدیریت" else "Login to Panel")
      }
    }
  } else {
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
          shape = RoundedCornerShape(16.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(text = if (isFa) "خوش آمدید، مدیر گرامی (حمید)" else "Welcome, Hamid!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
              IconButton(onClick = { viewModel.logoutOwner() }) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = if (isFa) "کنترل دائمی ایمیل پشتیبانی و متن‌ها" else "Permanent settings control.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
          }
        }
      }

      // Edit App Texts & Email (Permanent SharedPreferences persistence)
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = if (isFa) "ویرایش پایدار ایمیل و متن‌ها" else "Edit Persistent Settings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            OutlinedTextField(
              value = emailInput,
              onValueChange = { emailInput = it },
              label = { Text(if (isFa) "ایمیل پشتیبانی" else "Support Email") },
              modifier = Modifier.fillMaxWidth(),
              singleLine = true
            )

            OutlinedTextField(
              value = welcomeTitleInput,
              onValueChange = { welcomeTitleInput = it },
              label = { Text(if (isFa) "عنوان خوش‌آمدگویی" else "Welcome Title") },
              modifier = Modifier.fillMaxWidth(),
              singleLine = true
            )

            OutlinedTextField(
              value = welcomeSubInput,
              onValueChange = { welcomeSubInput = it },
              label = { Text(if (isFa) "زیرعنوان صفحه اصلی" else "Welcome Subtitle") },
              modifier = Modifier.fillMaxWidth(),
              singleLine = true
            )

            Button(
              onClick = {
                viewModel.updateSettings(
                  state.settings.copy(
                    supportEmail = emailInput,
                    welcomeTitle = welcomeTitleInput,
                    welcomeSubtitle = welcomeSubInput
                  )
                )
                Toast.makeText(context, if (isFa) "تغییرات به صورت دائمی ذخیره شد!" else "Changes saved permanently!", Toast.LENGTH_SHORT).show()
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Default.Save, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = if (isFa) "ذخیره دائمی تغییرات" else "Save Permanently")
            }
          }
        }
      }

      item {
        Button(
          onClick = { showAddConfigDialog = true },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Default.Add, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = if (isFa) "افزودن کانفیگ جدید (رایگان / VIP)" else "Add New Config")
        }
      }

      item {
        val manageTitle = if (isFa) "مدیریت کانفیگ‌های موجود:" else "Manage Existing Configs:"
        Text(text = manageTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      }

      items(state.configs) { config ->
        val priceText = if (config.isFree) "رایگان 🔥" else config.price
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(text = config.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text(text = "${config.country} • $priceText", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
            IconButton(onClick = { viewModel.deleteConfig(config.id) }) {
              Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }
          }
        }
      }
    }

    if (showAddConfigDialog) {
      AlertDialog(
        onDismissRequest = { showAddConfigDialog = false },
        title = { Text(if (isFa) "افزودن کانفیگ" else "Add Config") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = cfgName, onValueChange = { cfgName = it }, label = { Text(if (isFa) "نام کانفیگ" else "Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = cfgCountry, onValueChange = { cfgCountry = it }, label = { Text(if (isFa) "کشور" else "Country") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = cfgPriceInput, onValueChange = { cfgPriceInput = it }, label = { Text(if (isFa) "قیمت (یا کلمه رایگان)" else "Price or Free") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = cfgString, onValueChange = { cfgString = it }, label = { Text(if (isFa) "لینک کانفیگ" else "Config String") }, modifier = Modifier.fillMaxWidth())
          }
        },
        confirmButton = {
          Button(onClick = {
            if (cfgName.isNotBlank()) {
              val isFree = cfgPriceInput.contains("رایگان") || cfgPriceInput.contains("0") || cfgPriceInput.isBlank()
              viewModel.addConfig(cfgName, cfgProtocol, cfgCountry, cfgPriceInput, cfgString, isFree)
              showAddConfigDialog = false
              cfgName = ""
            }
          }) {
            Text(if (isFa) "ثبت و انتشار" else "Publish")
          }
        },
        dismissButton = {
          TextButton(onClick = { showAddConfigDialog = false }) {
            Text(if (isFa) "انصراف" else "Cancel")
          }
        }
      )
    }
  }
}
