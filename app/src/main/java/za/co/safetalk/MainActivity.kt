package za.co.safetalk

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ExitToApp
import kotlinx.coroutines.delay
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF6534C8)
private val Violet = Color(0xFF9258D7)
private val Ink = Color(0xFF211B2D)
private val Muted = Color(0xFF777181)
private val SurfaceSoft = Color(0xFFF7F4FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SafeTalkApp() }
    }
}

private enum class Tab(val label: String) { Home("Home"), Talk("Talk"), Safety("Safety"), Locker("Locker"), Help("Help") }

@Composable
private fun TabIcon(tab: Tab) {
    val image = when (tab) {
        Tab.Home -> Icons.Filled.Home
        Tab.Talk -> Icons.Filled.Chat
        Tab.Safety -> Icons.Filled.Shield
        Tab.Locker -> Icons.Filled.Lock
        Tab.Help -> Icons.Filled.Help
    }
    Icon(image, contentDescription = tab.label)
}

@Composable
private fun SafeTalkApp() {
    var selected by remember { mutableStateOf(Tab.Home) }
    var quickExit by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }
    var showCommunity by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(1100); showSplash = false }
    var showReport by remember { mutableStateOf(false) }
    var showCompose by remember { mutableStateOf(false) }
    var showPanic by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var reportDetails by remember { mutableStateOf("") }
    var reportType by remember { mutableStateOf("Bullying or harassment") }
    var submitted by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English") }
    val context = LocalContext.current

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Purple, secondary = Violet, background = SurfaceSoft, surface = Color.White)
    ) {
        if (showSplash) {
            Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Image(painter = painterResource(R.drawable.safetalk_symbol), contentDescription = "SafeTalk ZA purple shield, chat bubble and rainbow heart", modifier = Modifier.size(250.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                    Text("SafeTalk ZA", fontSize = 38.sp, fontWeight = FontWeight.Bold, style = androidx.compose.ui.text.TextStyle(brush = Brush.linearGradient(listOf(Purple, Violet, Color(0xFFE83D8D), Color(0xFF13A7D8)))))
                }
            }
        } else if (quickExit) {
            WeatherExitScreen()
        } else Scaffold(
            containerColor = SurfaceSoft,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab; showReport = false; showCompose = false; showPanic = false; showCommunity = false },
                            icon = { TabIcon(tab) },
                            label = { Text(tab.label, fontSize = 10.sp, maxLines = 1, softWrap = false) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFFEFE7FC))
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Header(onQuickExit = { quickExit = true })
                when {
                    showPanic -> PanicScreen(onBack = { showPanic = false })
                    showReport -> ReportScreen(
                        type = reportType, onType = { reportType = it },
                        details = reportDetails, onDetails = { reportDetails = it },
                        submitted = submitted, onSubmit = { submitted = true },
                        onBack = { showReport = false; submitted = false }
                    )
                    showCompose -> ComposeTalkScreen(
                        text = message, onText = { message = it },
                        onPost = { message = ""; showCompose = false }
                    )
                    else -> when (selected) {
                        Tab.Home -> HomeScreen(
                            onTalk = { selected = Tab.Talk },
                            onReport = { showReport = true },
                            onSafety = { showPanic = true },
                            onHelp = { selected = Tab.Help },
                            onDonate = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.backabuddy.co.za/campaign/safetalk-za")))
                            }
                        )
                        Tab.Talk -> if (showCommunity) CommunityScreen(onCompose = { showCompose = true }) else TalkScreen(onCompose = { showCompose = true }, onCommunity = { showCommunity = true })
                        Tab.Safety -> SafetyScreen()
                        Tab.Locker -> EvidenceLockerScreen()
                        Tab.Help -> HelpScreen(language = selectedLanguage, onLanguageChange = { selectedLanguage = it })
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(onQuickExit: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).background(Brush.linearGradient(listOf(Purple, Violet)), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.safetalk_symbol),
                contentDescription = "SafeTalk ZA shield and heart logo",
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("SafeTalk ZA", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("GBV support • South Africa • Private & Free", color = Muted, fontSize = 10.sp, maxLines = 1)
        }
        TextButton(onClick = onQuickExit, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 4.dp)) {
            Icon(Icons.Filled.ExitToApp, contentDescription = "Quick Exit", tint = Purple)
            Text("Exit", color = Purple, fontSize = 11.sp)
        }
    }
}

@Composable
private fun HomeScreen(onTalk: () -> Unit, onReport: () -> Unit, onSafety: () -> Unit, onHelp: () -> Unit, onDonate: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF35117F)),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.safetalk_symbol), contentDescription = "SafeTalk ZA shield and rainbow heart", modifier = Modifier.size(76.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
            }
            Text("SafeTalk ZA", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Text("GBV support • South Africa • Private & Free", color = Color.White.copy(alpha = .95f), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        item {
            Button(onClick = onSafety, modifier = Modifier.fillMaxWidth().height(84.dp), shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE51F43), contentColor = Color.White)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Emergency, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("PANIC  •  I NEED HELP", fontSize = 19.sp, fontWeight = FontWeight.Bold) }
                    Text("Tap for emergency options", fontSize = 12.sp)
                }
            }
        }
        item {
            Button(onClick = onTalk, modifier = Modifier.fillMaxWidth().height(68.dp), shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7544D2), contentColor = Color.White)) {
                Icon(Icons.Filled.Chat, contentDescription = null); Spacer(Modifier.width(9.dp)); Text("Talk to Someone", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
        }
        item { ActionCard("Safety Plan", "Think through safer options at your own pace.", "🛡", onSafety) }
        item { ActionCard("Support & Resources", "Emergency numbers, shelter referrals and guidance.", "♡", onHelp) }
        item {
            Surface(color = Color(0xFFBDA4E7), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF24133F))
                    Spacer(Modifier.width(10.dp))
                    Text("Your safety matters. Emergency actions open your phone dialler. No alert is sent automatically.", color = Color(0xFF24133F), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 17.sp)
                }
            }
        }
        item { TextButton(onClick = onReport) { Text("Save a report draft", color = Color.White) } }
        item { TextButton(onClick = onDonate) { Text("Support SafeTalk ZA — Donate", color = Color.White, fontWeight = FontWeight.Bold) } }
    }
}

@Composable
private fun WeatherExitScreen() {
    Box(Modifier.fillMaxSize().background(Color(0xFFF7F8FA)).padding(24.dp), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.fillMaxWidth().padding(top = 42.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.WbSunny, contentDescription = null, tint = Color(0xFF65758B), modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Text("Weather", color = Color(0xFF263445), fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("Local weather", color = Color(0xFF536273), fontSize = 16.sp)
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Text("Weather information is available in your device's weather app.", color = Color(0xFF536273), fontSize = 14.sp, modifier = Modifier.fillMaxWidth().padding(18.dp))
            }
        }
    }
}

/**
 * Stores short evidence notes as AES-256-GCM ciphertext in app-private storage.
 * The AES key is non-exportable and held by Android Keystore.
 */
private object EvidenceNoteVault {
    private const val KEY_ALIAS = "safetalk_evidence_notes_v1"
    private const val DIRECTORY = "safetalk_evidence_notes"

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = store.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    fun save(filesDir: File, note: String) {
        val directory = File(filesDir, DIRECTORY).apply { mkdirs() }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(note.toByteArray(Charsets.UTF_8))
        val output = cipher.iv + encrypted
        File(directory, "${UUID.randomUUID()}.enc").writeBytes(output)
    }

    fun readAll(filesDir: File): List<Pair<String, String>> {
        val directory = File(filesDir, DIRECTORY)
        if (!directory.exists()) return emptyList()
        return directory.listFiles { file -> file.isFile && file.extension == "enc" }
            .orEmpty()
            .sortedByDescending { it.lastModified() }
            .mapNotNull { file ->
                runCatching {
                    val bytes = file.readBytes()
                    require(bytes.size > 12) { "Invalid encrypted note" }
                    val iv = bytes.copyOfRange(0, 12)
                    val ciphertext = bytes.copyOfRange(12, bytes.size)
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
                    val decoded = String(cipher.doFinal(ciphertext), Charsets.UTF_8)
                    val split = decoded.indexOf('\n')
                    val timestamp = if (split >= 0) decoded.substring(0, split) else ""
                    val body = if (split >= 0) decoded.substring(split + 1) else decoded
                    file.name to timestamp + "\n" + body
                }.getOrNull()
            }
    }

    fun delete(filesDir: File, fileName: String) {
        require(fileName.matches(Regex("[a-fA-F0-9-]+\\.enc"))) { "Invalid note identifier" }
        File(File(filesDir, DIRECTORY), fileName).delete()
    }
}

@Composable
private fun EvidenceLockerScreen() {
    val context = LocalContext.current
    var note by remember { mutableStateOf("") }
    var entries by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
    var status by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(refresh) {
        entries = runCatching { EvidenceNoteVault.readAll(context.filesDir) }
            .getOrElse {
                status = "The locker could not be opened on this device. Your saved notes have not been changed."
                emptyList()
            }
    }

    LazyColumn(
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text("My Evidence Locker", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Keep a private written record of an incident. This first version supports encrypted text notes only; photo and file evidence are not supported yet.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = Color(0xFFEDE7FA), shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("ON-DEVICE ENCRYPTION", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Notes are encrypted with AES-GCM before being written to this app's private storage. The encryption key is held by Android Keystore. Nothing is uploaded or shared.", color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        item {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                label = { Text("Write an evidence note") },
                placeholder = { Text("What happened? Add dates or details you may need later. Avoid unnecessary names or addresses.") }
            )
            Spacer(Modifier.height(9.dp))
            Button(
                onClick = {
                    runCatching {
                        EvidenceNoteVault.save(context.filesDir, System.currentTimeMillis().toString() + "\n" + note.trim())
                    }.onSuccess {
                        note = ""
                        status = "Your note was encrypted and saved on this device."
                        refresh++
                    }.onFailure {
                        status = "Could not save this note. It has not been confirmed as stored."
                    }
                },
                enabled = note.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Encrypt and save note") }
        }
        if (status.isNotBlank()) {
            item { Text(status, color = Purple, fontSize = 12.sp) }
        }
        item { Text("SAVED NOTES (${entries.size})", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
        if (entries.isEmpty()) {
            item { Text("No saved notes yet.", color = Muted, fontSize = 13.sp) }
        }
        items(entries, key = { it.first }) { entry ->
            val parts = entry.second.split('\n', limit = 2)
            Surface(color = Color.White, shape = RoundedCornerShape(15.dp), shadowElevation = 1.dp) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(parts.getOrElse(1) { "" }, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
                    Text("Saved on this device", color = Muted, fontSize = 10.sp)
                    TextButton(onClick = {
                        runCatching { EvidenceNoteVault.delete(context.filesDir, entry.first) }
                            .onSuccess { status = "Note deleted."; refresh++ }
                            .onFailure { status = "Could not delete this note." }
                    }) { Text("Delete note", color = Color(0xFFB51F36)) }
                }
            }
        }
        item {
            Text(
                "Important safety limits: this is not a substitute for a forensic evidence service. The app does not add a password or biometric lock in this version. Someone with access to an already-unlocked or compromised phone may still access app content. Uninstalling or clearing app data can permanently remove these notes. If your phone may be monitored, consider whether saving evidence on it is safe.",
                color = Muted, fontSize = 11.sp, lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
}

@Composable
private fun ActionCard(title: String, subtitle: String, symbol: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.White, shape = RoundedCornerShape(17.dp), shadowElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Color(0xFFF1EAFE), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text(symbol, color = Purple, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Text("›", color = Violet, fontSize = 26.sp)
        }
    }
}

@Composable
private fun TalkScreen(onCompose: () -> Unit, onCommunity: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Talk & Community", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = onCommunity, modifier = Modifier.fillMaxWidth()) { Text("Open Community") }
            Text("Anonymous Chat", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Private support options", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }
        item {
            Surface(color = Color(0xFFF0ECF6), shape = RoundedCornerShape(16.dp)) {
                Text("This preview is not connected to a live counsellor. Messages are not sent or stored. If you need help now, use Support & Resources.", color = Ink, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(13.dp))
            }
        }
        item {
            Surface(color = Color(0xFFEFEAF4), shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp)) {
                Column(Modifier.padding(15.dp)) {
                    Text("SafeTalk support information", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Hi. I'm here to listen. You deserve to be heard without judgement. What would you like support with today?", color = Ink, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
        item {
            Surface(color = Purple, shape = RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomEnd = 18.dp, bottomStart = 18.dp), modifier = Modifier.fillMaxWidth()) {
                Text("I feel unsafe right now", color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(15.dp))
            }
        }
        item {
            Surface(color = Color(0xFFEFEAF4), shape = RoundedCornerShape(16.dp)) {
                Text("Thank you for telling me. Your safety comes first. Are you in immediate danger? If yes, call emergency services now.", color = Ink, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(15.dp))
            }
        }
        item { Text("QUICK REPLIES", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("I feel unsafe", "Need shelter", "Need support").forEach { label ->
                    Surface(color = Color(0xFFF0E8FC), shape = RoundedCornerShape(12.dp)) {
                        Text(label, color = Purple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 10.dp))
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = onCompose, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Text("Write a private message draft")
            }
        }
    }
}
@Composable
private fun ComposeTalkScreen(text: String, onText: (String) -> Unit, onPost: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Write anonymously", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("This is a local preview. Your message will not be published or sent.", color = Muted, fontSize = 13.sp)
        OutlinedTextField(value = text, onValueChange = onText, modifier = Modifier.fillMaxWidth().weight(1f), placeholder = { Text("What would you like to share?") }, shape = RoundedCornerShape(16.dp))
        Button(onClick = onPost, enabled = text.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Save draft") }
    }
}

@Composable
private fun CommunityScreen(onCompose: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Community", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { Text("A respectful space for encouragement and connection.", color = Muted, fontSize = 13.sp) }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(17.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("A reminder for today", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(7.dp))
                    Text("You deserve to be treated with dignity. Asking for help is a brave step.", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp)
                }
            }
        }
        item { ActionCard("Share encouragement", "Create a supportive community post", "+", onCompose) }
        item { Text("Community feed is a preview. Posts, comments and moderation require a secure backend before public launch.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp) }
    }
}

@Composable
private fun PanicScreen(onBack: () -> Unit) {
    var trustedPhone by remember { mutableStateOf("") }
    var safeWord by remember { mutableStateOf("") }
    val context = LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("I need help now", color = Color(0xFFB51F36), fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(
                "Choose the safest way to reach help. These buttons open your phone dialler; they do not automatically place a call or send your location.",
                color = Muted, fontSize = 13.sp, lineHeight = 19.sp
            )
        }
        item {
            Surface(color = Color(0xFFFFEEEE), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("IF YOU ARE IN IMMEDIATE DANGER", color = Color(0xFF9E1B2F), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Move to a safer public place if you can do so safely. If speaking is unsafe, consider whether texting a trusted person is safer.", color = Ink, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 7.dp))
                }
            }
        }
        item { EmergencyAction("Emergency from a cellphone", "112", "Call 112") }
        item { EmergencyAction("South African Police Service", "10111", "Call SAPS 10111") }
        item { EmergencyAction("GBV Command Centre", "0800428428", "Call GBV support") }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("TRUSTED CONTACT — MANUAL SOS", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Add a trusted person's mobile number. SafeTalk will open your SMS app with a draft; you review and send it yourself. No message or location is sent automatically.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    OutlinedTextField(value = trustedPhone, onValueChange = { trustedPhone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Trusted contact mobile number") }, singleLine = true)
                    OutlinedButton(onClick = {
                        val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$trustedPhone")).putExtra("sms_body", "I need help. Please contact me as soon as you can.")
                        context.startActivity(sms)
                    }, enabled = trustedPhone.trim().length >= 7, modifier = Modifier.fillMaxWidth()) { Text("Prepare help message") }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("SAFEWORD — AGREE ON A CODE", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Choose a private code word with someone you trust. If you send or say it, they should know what action you agreed on. Do not use an obvious word or share it publicly.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    OutlinedTextField(value = safeWord, onValueChange = { safeWord = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Your agreed code word (this session only)") }, singleLine = true)
                    Text("For your safety, this preview does not save the code word or notify anyone.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        item {
            Surface(color = Color(0xFFF2ECFB), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("OFFLINE SAFETY GUIDE", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("This guidance is included in the app and remains available without mobile data. Calls and SMS still depend on your phone network. If your device may be monitored, use a safer device when possible.", color = Ink, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("A note about your safety", color = Purple, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("SafeTalk ZA is not an emergency dispatch service. No alert, location or message is sent when you open these dialler links. A trusted-contact SOS feature will only be introduced after secure setup and testing.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        item { OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to SafeTalk") } }
    }
}

@Composable
private fun EmergencyAction(title: String, number: String, buttonLabel: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(number, color = Purple, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp))
            Spacer(Modifier.height(9.dp))
            DialButton(buttonLabel, number)
        }
    }
}

@Composable
private fun SafetyScreen() {
    val planItems = listOf(
        "Choose one or two trusted people I can contact.",
        "Agree on a private code word and what action it means.",
        "Identify a safer place I could go if I need to leave.",
        "Know how I could get there safely.",
        "Keep essential documents and medication accessible if safe.",
        "Consider whether my phone or accounts may be monitored.",
        "Know which emergency number or support service I can call."
    )
    val checked = remember { mutableStateListOf<Boolean>().apply { repeat(planItems.size) { add(false) } } }
    val completed = checked.count { it }
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Your safety", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { Text("A simple safety plan can help you think through options before you need them. Only do what feels safe. SafeTalk cannot dispatch emergency services or monitor your location.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp) }
        item {
            Surface(color = Color(0xFFFFF0F0), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("IN IMMEDIATE DANGER?", color = Color(0xFF9D2020), fontWeight = FontWeight.Bold)
                    Text("Call SAPS emergency services on 10111. From a cellphone, 112 may be available. For GBV support, call 0800 428 428.", color = Ink, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 7.dp))
                    Spacer(Modifier.height(12.dp))
                    DialButton("Call SAPS 10111", "10111")
                    Spacer(Modifier.height(8.dp))
                    DialButton("Call GBV Command Centre", "0800428428")
                    Spacer(Modifier.height(8.dp))
                    DialButton("Call emergency from cellphone — 112", "112")
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("MY SAFETY PLAN", color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("$completed of ${planItems.size} steps considered", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 7.dp))
                    LinearProgressIndicator(progress = { completed.toFloat() / planItems.size.toFloat() }, modifier = Modifier.fillMaxWidth(), color = Purple)
                    Spacer(Modifier.height(8.dp))
                    planItems.forEachIndexed { index, label ->
                        Row(Modifier.fillMaxWidth().clickable { checked[index] = !checked[index] }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checked[index], onCheckedChange = { checked[index] = it })
                            Text(label, color = Ink, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                        }
                    }
                    Text("This checklist is session-only in this preview. It is not saved or sent anywhere. Clear it by leaving and reopening this screen.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 5.dp))
                }
            }
        }
        item { Text("If your device may be monitored, using a safer device may reduce risk. Be aware that calls, messages and app use can leave traces on your device or account.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp) }
    }
}

@Composable
private fun DialButton(label: String, number: String) {
    val context = LocalContext.current
    OutlinedButton(onClick = {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text(label) }
}

@Composable
private fun HelpScreen(language: String, onLanguageChange: (String) -> Unit) {
    var languageMenuOpen by remember { mutableStateOf(false) }
    val languages = listOf("English", "isiZulu", "isiXhosa", "Sesotho", "Setswana", "Sepedi", "isiNdebele", "Afrikaans", "siSwati", "Tshivenda", "Xitsonga")
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("APP LANGUAGE", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(5.dp))
                    Box {
                        OutlinedButton(onClick = { languageMenuOpen = true }, modifier = Modifier.fillMaxWidth()) { Text("Language: $language") }
                        DropdownMenu(expanded = languageMenuOpen, onDismissRequest = { languageMenuOpen = false }) {
                            languages.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { onLanguageChange(option); languageMenuOpen = false }) }
                        }
                    }
                    Text("Language selection is being added in reviewed translation batches. The current preview's main content remains in English.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        item {
            Text("Support & Resources", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Help is available. If you are in immediate danger, call emergency services.", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
        }
        item {
            Text("EMERGENCY NUMBERS", color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Choose the service that matches the emergency. These buttons open your phone dialler; you decide whether to call.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
        }
        item { HelpCard("SAPS Police Emergency", "Police assistance for an emergency", "10111") }
        item { HelpCard("Cellphone Emergency", "General emergency number from a mobile phone", "112") }
        item { HelpCard("Ambulance / Fire Emergency", "Emergency medical or fire assistance", "10177") }
        item { HelpCard("GBV Command Centre", "24-hour support • Free and confidential", "0800428428") }
        item { HelpCard("Childline", "24-hour child protection and support helpline", "116") }
        item { HelpCard("Crime Stop", "Anonymous crime tip-offs • Not for emergencies", "0860010111") }
        item { HelpCard("ER24", "Private emergency medical response", "084124") }
        item { HelpCard("Netcare 911", "Private emergency medical response", "082911") }
        item { DonationCard() }
        item { ShelterFinderCard() }
        item { ResourceInfoCard("PROFESSIONAL COUNSELLING", "A directory of credential-checked counsellors and safe appointment requests is planned. No counsellor is connected to this preview, and no live counselling is available yet.") }
        item { ResourceInfoCard("LEGAL HELP", "We are preparing reviewed South African information about protection orders, legal support and referral options. This preview does not provide legal advice or submit legal applications.") }
        item { ResourceInfoCard("NGO PARTNERS", "Approved organisations will be able to maintain verified service details and referral pathways through a future NGO Portal. Partner onboarding is not active yet.") }
        item { ResourceInfoCard("SCHOOL SAFETY & SAFETALK KIDS", "Age-appropriate reporting and support pathways are planned. These features will only launch after child-safeguarding, privacy and specialist legal reviews.") }
        item {
            Text("SafeTalk ZA is not an emergency response service and is not yet connected to counsellors or shelters. Calling a listed number opens your phone dialler; you choose whether to place the call.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
@Composable
private fun DonationCard() {
    val context = LocalContext.current
    Surface(color = Color(0xFFF2ECFB), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("SUPPORT OUR MISSION", color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Your contribution supports community meal outreach for people experiencing homelessness, SafeTalk ZA development and operating costs, and reasonable support for the founder's time and project expenses.", color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
            Text("Please read the campaign details to understand how funds may be used. Donations are voluntary and are not emergency assistance.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
            Button(onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.backabuddy.co.za/campaign/safetalk-za")))
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Donate via BackaBuddy")
            }
        }
    }
}

@Composable
private fun ShelterFinderCard() {
    val context = LocalContext.current
    var province by remember { mutableStateOf("Select province") }
    var provinceMenu by remember { mutableStateOf(false) }
    var town by remember { mutableStateOf("") }
    val provinces = listOf("Eastern Cape", "Free State", "Gauteng", "KwaZulu-Natal", "Limpopo", "Mpumalanga", "Northern Cape", "North West", "Western Cape")
    Surface(color = Color.White, shape = RoundedCornerShape(17.dp), shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("SAFE SHELTER FINDER", color = Purple, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Find a safe referral route without exposing shelter addresses. Shelter intake and availability must be confirmed directly by the service.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            Box {
                OutlinedButton(onClick = { provinceMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(province) }
                DropdownMenu(expanded = provinceMenu, onDismissRequest = { provinceMenu = false }) {
                    provinces.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { province = item; provinceMenu = false }) }
                }
            }
            OutlinedTextField(value = town, onValueChange = { town = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Town or city (optional)") }, singleLine = true)
            Text("NATIONAL 24-HOUR SHELTER HELPLINE", color = Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("0800 001 005", color = Purple, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("National Shelter Movement of South Africa — call to request a referral and confirm current availability. You can also use the official shelter list online.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            Button(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:0800001005"))) }, modifier = Modifier.fillMaxWidth()) { Text("Call shelter helpline") }
            OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.nsmsa.org.za/shelter-list/"))) }, modifier = Modifier.fillMaxWidth()) { Text("Open official shelter list") }
            Text("Your selected province and town are not sent anywhere in this preview. No shelter address, bed availability or booking is shown. Ask the helpline about safe contact methods before sharing your details.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ResourceInfoCard(title: String, description: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Text(title, color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
            Text("PLANNED — NOT LIVE", color = Color(0xFF8A5A12), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun HelpCard(title: String, description: String, number: String) {
    val context = LocalContext.current
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(description, color = Muted, fontSize = 12.sp)
                Text(number, color = Purple, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
            }
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))) }) { Text("Call") }
        }
    }
}

@Composable
private fun ReportScreen(type: String, onType: (String) -> Unit, details: String, onDetails: (String) -> Unit, submitted: Boolean, onSubmit: () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Report a concern", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        if (submitted) {
            Text("Your report draft has been recorded on this screen only.", color = Purple, fontWeight = FontWeight.Bold)
            Text("No report has been sent to SafeTalk or any authority. A secure reporting service must be connected before launch.", color = Muted, fontSize = 13.sp)
            OutlinedButton(onClick = onBack) { Text("Back") }
        } else {
            Text("Choose the type of concern. Avoid including names, addresses or other identifying details in this preview.", color = Muted, fontSize = 13.sp)
            listOf("Bullying or harassment", "Gender-based violence", "Threats or intimidation", "Hate speech or discrimination", "Other safety concern").forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = type == option, onClick = { onType(option) })
                    Text(option, color = Ink, fontSize = 13.sp)
                }
            }
            OutlinedTextField(value = details, onValueChange = onDetails, modifier = Modifier.fillMaxWidth().weight(1f), placeholder = { Text("Describe what happened (optional)") }, shape = RoundedCornerShape(14.dp))
            Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) { Text("Save report draft") }
        }
    }
}

@Composable
private fun Guideline(text: String) {
    Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.Top) {
        Text("✓", color = Purple, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Spacer(Modifier.width(10.dp))
        Text(text, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
    }
}
