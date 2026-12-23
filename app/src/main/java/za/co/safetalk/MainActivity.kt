package za.co.safetalk

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricManager.Authenticators
import java.security.SecureRandom
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import android.util.Base64
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
import androidx.compose.material.icons.filled.CheckCircle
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

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        setContent { SafeTalkApp() }
    }
    override fun onPause() { LockerSession.lock(); super.onPause() }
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
    var showPanic by remember { mutableStateOf(false) }
    var reportDetails by remember { mutableStateOf("") }
    var reportType by remember { mutableStateOf("Bullying or harassment") }
    var submitted by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English") }
    val context = LocalContext.current
    BackHandler(enabled = quickExit) { (context as? Activity)?.finishAffinity() }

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
                            onClick = { selected = tab; showReport = false; showPanic = false; showCommunity = false },
                            icon = { TabIcon(tab) },
                            label = { Text(tab.label, fontSize = 10.sp, maxLines = 1, softWrap = false) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFFEFE7FC))
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Header(onQuickExit = { LockerSession.lock(); selected = Tab.Home; showReport = false; reportDetails = ""; submitted = false; reportType = "Bullying or harassment"; showPanic = false; showCommunity = false; quickExit = true })
                when {
                    showPanic -> PanicScreen(onBack = { showPanic = false })
                    showReport -> ReportScreen(
                        type = reportType, onType = { reportType = it },
                        details = reportDetails, onDetails = { reportDetails = it },
                        submitted = submitted, onSubmit = { submitted = true },
                        onBack = { showReport = false; submitted = false }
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
                        Tab.Talk -> if (showCommunity) CommunityScreen() else TalkScreen(onCommunity = { showCommunity = true })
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
        item { HomeActionCard("Safety Plan", "Think through safer options at your own pace.", Icons.Filled.Shield, onSafety) }
        item { HomeActionCard("Support & Resources", "Emergency numbers, shelter referrals and guidance.", Icons.Filled.Favorite, onHelp) }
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
private fun HomeActionCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Purple, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(description, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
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

private object LockerSession {
    var unlocked by mutableStateOf(false)
        private set
    fun unlock() { unlocked = true }
    fun lock() { unlocked = false }
}

private object LockerPinStore {
    private const val PREFS = "safetalk_locker_security"
    private const val SALT = "pin_salt"
    private const val HASH = "pin_hash"
    private const val BIOMETRIC = "biometric_enabled"
    private const val ITERATIONS = 160000
    fun hasPin(context: android.content.Context) = context.getSharedPreferences(PREFS, 0).contains(HASH)
    fun setPin(context: android.content.Context, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = derive(pin, salt)
        context.getSharedPreferences(PREFS, 0).edit().putString(SALT, Base64.encodeToString(salt, Base64.NO_WRAP)).putString(HASH, Base64.encodeToString(hash, Base64.NO_WRAP)).apply()
    }
    fun verify(context: android.content.Context, pin: String): Boolean {
        val p = context.getSharedPreferences(PREFS, 0)
        return runCatching { MessageDigest.isEqual(Base64.decode(p.getString(HASH, "")!!, Base64.NO_WRAP), derive(pin, Base64.decode(p.getString(SALT, "")!!, Base64.NO_WRAP))) }.getOrDefault(false)
    }
    fun biometricEnabled(context: android.content.Context) = context.getSharedPreferences(PREFS, 0).getBoolean(BIOMETRIC, false)
    fun setBiometricEnabled(context: android.content.Context, enabled: Boolean) { context.getSharedPreferences(PREFS, 0).edit().putBoolean(BIOMETRIC, enabled).apply() }
    fun clear(context: android.content.Context) { context.getSharedPreferences(PREFS, 0).edit().clear().apply() }
    private fun derive(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded } finally { spec.clearPassword() }
    }
}

private fun showLockerBiometric(activity: FragmentActivity, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
    if (BiometricManager.from(activity).canAuthenticate(Authenticators.BIOMETRIC_STRONG) != BiometricManager.BIOMETRIC_SUCCESS) {
        onFailure("Biometric unlock is unavailable. Use your Locker PIN."); return
    }
    val prompt = BiometricPrompt(activity, { it.run() }, object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { onSuccess() }
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) { onFailure("Biometric authentication was not completed. Use your Locker PIN.") }
    })
    val info = BiometricPrompt.PromptInfo.Builder().setTitle("Unlock Evidence Locker").setSubtitle("Confirm your identity").setNegativeButtonText("Use PIN").setAllowedAuthenticators(Authenticators.BIOMETRIC_STRONG).build()
    prompt.authenticate(info)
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
    fun deleteAll(filesDir: File) {
        File(filesDir, DIRECTORY).deleteRecursively()
        KeyStore.getInstance("AndroidKeyStore").apply { load(null); if (containsAlias(KEY_ALIAS)) deleteEntry(KEY_ALIAS) }
    }
}

@Composable
private fun EvidenceLockerScreen() {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmNewPin by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var entries by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
    var status by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var biometric by remember { mutableStateOf(LockerPinStore.biometricEnabled(context)) }
    var changePin by remember { mutableStateOf(false) }
    LaunchedEffect(refresh, LockerSession.unlocked) {
        entries = if (LockerSession.unlocked) runCatching { EvidenceNoteVault.readAll(context.filesDir) }.getOrElse { status = "Locker read failed."; emptyList() } else emptyList()
    }
    if (!LockerPinStore.hasPin(context)) {
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("Set your Locker PIN", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            item { Text("Choose 6–12 digits. The PIN is never stored in plain text; only a salted PBKDF2 hash is stored locally.", color = Muted, fontSize = 13.sp) }
            item { OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(12) }, modifier = Modifier.fillMaxWidth(), label = { Text("New PIN") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.NumberPassword), visualTransformation = PasswordVisualTransformation()) }
            item { OutlinedTextField(confirmPin, { confirmPin = it.filter(Char::isDigit).take(12) }, modifier = Modifier.fillMaxWidth(), label = { Text("Confirm PIN") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.NumberPassword), visualTransformation = PasswordVisualTransformation()) }
            item { Button(onClick = { if (pin.length < 6) status = "PIN must be at least 6 digits." else if (pin != confirmPin) status = "PINs do not match." else { LockerPinStore.setPin(context, pin); LockerSession.unlock(); status = "PIN created. There is no recovery." } }, modifier = Modifier.fillMaxWidth()) { Text("Set Locker PIN") } }
            item { Text("NO PIN RECOVERY: If you forget your PIN, you cannot open your notes. Uninstalling the app or clearing its data permanently deletes notes and the encryption key.", color = Color(0xFF9E1B2F), fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            if (status.isNotBlank()) item { Text(status, color = Purple) }
        }
    } else if (!LockerSession.unlocked) {
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("Evidence Locker locked", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
            item { OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(12) }, modifier = Modifier.fillMaxWidth(), label = { Text("Locker PIN") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.NumberPassword), visualTransformation = PasswordVisualTransformation()) }
            item { Button(onClick = { if (LockerPinStore.verify(context, pin)) { LockerSession.unlock(); pin = ""; status = "" } else { pin = ""; status = "Incorrect PIN. Try again." } }, modifier = Modifier.fillMaxWidth()) { Text("Unlock Locker") } }
            if (biometric && activity != null) item { OutlinedButton(onClick = { showLockerBiometric(activity, { LockerSession.unlock(); status = "" }, { status = it }) }, modifier = Modifier.fillMaxWidth()) { Text("Unlock with biometrics") } }
            if (status.isNotBlank()) item { Text(status, color = Color(0xFF9E1B2F), fontSize = 12.sp) }
            item { Text("There is no PIN reset or recovery. If you forget it, notes cannot be opened. Uninstalling the app or clearing data permanently deletes notes and the encryption key.", color = Color(0xFF9E1B2F), fontSize = 12.sp, lineHeight = 18.sp) }
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("My Evidence Locker", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); TextButton(onClick = { LockerSession.lock(); entries = emptyList(); note = "" }) { Text("Lock now") } } }
            item { Text("Local-only encrypted text notes. No cloud backup or recovery. The Locker locks when the app is backgrounded.", color = Muted, fontSize = 13.sp) }
            item { Surface(color = Color(0xFFEDE7FA), shape = RoundedCornerShape(15.dp)) { Text("AES-256-GCM encryption with an Android Keystore key. PIN protection uses a salted PBKDF2 hash; the plain PIN is never stored.", color = Ink, fontSize = 12.sp, modifier = Modifier.padding(14.dp)) } }
            item { Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = biometric, onCheckedChange = { biometric = it; LockerPinStore.setBiometricEnabled(context, it) }); Text("Allow optional biometric unlock", color = Ink, fontSize = 12.sp) } }
            item { Text("Biometrics are optional and require enrolled strong biometrics on this device. PIN remains available.", color = Muted, fontSize = 11.sp) }
            item { OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(), minLines = 4, label = { Text("Write an evidence note") }) }
            item { Button(onClick = { runCatching { EvidenceNoteVault.save(context.filesDir, System.currentTimeMillis().toString() + "\n" + note.trim()) }.onSuccess { note = ""; status = "Encrypted note saved on this device."; refresh++ }.onFailure { status = "Could not save note." } }, enabled = note.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Encrypt and save note") } }
            if (status.isNotBlank()) item { Text(status, color = Purple) }
            item { Text("SAVED NOTES (${entries.size})", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            if (entries.isEmpty()) item { Text("No saved notes yet.", color = Muted, fontSize = 13.sp) }
            items(entries, key = { it.first }) { entry ->
                val parts = entry.second.split('\n', limit = 2)
                Surface(color = Color.White, shape = RoundedCornerShape(15.dp)) {
                    var showShareWarning by remember(entry.first) { mutableStateOf(false) }
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(parts.getOrElse(1) { "" }, color = Ink, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { showShareWarning = true }) { Text("Share / export") }
                            TextButton(onClick = { EvidenceNoteVault.delete(context.filesDir, entry.first); status = "Note deleted."; refresh++ }) { Text("Delete note") }
                        }
                    }
                    if (showShareWarning) AlertDialog(
                        onDismissRequest = { showShareWarning = false },
                        title = { Text("Share sensitive evidence?") },
                        text = { Text("This note will leave SafeTalk and be handed to another app. The receiving app or person may copy, store or forward it. Continue only if the destination is trusted and sharing is safe.") },
                        confirmButton = { TextButton(onClick = {
                            val share = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, parts.getOrElse(1) { "" })
                            context.startActivity(Intent.createChooser(share, "Share evidence note"))
                            showShareWarning = false
                        }) { Text("Continue to share") } },
                        dismissButton = { TextButton(onClick = { showShareWarning = false }) { Text("Cancel") } }
                    )
                }
            }
            item { OutlinedButton(onClick = { changePin = !changePin }, modifier = Modifier.fillMaxWidth()) { Text(if (changePin) "Cancel PIN change" else "Change Locker PIN") } }
            if (changePin) {
                item { OutlinedTextField(oldPin, { oldPin = it.filter(Char::isDigit).take(12) }, modifier = Modifier.fillMaxWidth(), label = { Text("Current PIN") }, visualTransformation = PasswordVisualTransformation()) }
                item { OutlinedTextField(newPin, { newPin = it.filter(Char::isDigit).take(12) }, modifier = Modifier.fillMaxWidth(), label = { Text("New PIN") }, visualTransformation = PasswordVisualTransformation()) }
                item { OutlinedTextField(confirmNewPin, { confirmNewPin = it.filter(Char::isDigit).take(12) }, modifier = Modifier.fillMaxWidth(), label = { Text("Confirm new PIN") }, visualTransformation = PasswordVisualTransformation()) }
                item { Button(onClick = { if (!LockerPinStore.verify(context, oldPin)) status = "Current PIN is incorrect." else if (newPin.length < 6 || newPin != confirmNewPin) status = "New PIN must be at least 6 digits and match." else { LockerPinStore.setPin(context, newPin); oldPin = ""; newPin = ""; confirmNewPin = ""; changePin = false; status = "PIN changed. There is no recovery." } }, modifier = Modifier.fillMaxWidth()) { Text("Save new PIN") } }
            }
            item { Text("Uninstalling SafeTalk ZA or clearing app data permanently deletes all Locker notes and the encryption key. There is no recovery.", color = Color(0xFF9E1B2F), fontSize = 11.sp) }
            item { Text("Exported notes leave SafeTalk. The receiving app or person may copy or forward them; share only when safe.", color = Muted, fontSize = 11.sp) }
        }
    }
}

@Composable
private fun TalkScreen(onCommunity: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Talk", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { ComingSoonCard("Talk support", "Live anonymous chat and counselling are not connected yet.") }
        item { Text("Community", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        item { OutlinedButton(onClick = onCommunity, modifier = Modifier.fillMaxWidth()) { Text("Community — Coming soon") } }
        item { Text("No messages are sent or stored. Do not enter sensitive information here.", color = Muted, fontSize = 12.sp) }
    }
}
@Composable
private fun CommunityScreen() {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Community", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { ComingSoonCard("Community", "Groups, posts, comments and moderation are not live yet.") }
        item { Text("There is no community feed or posting service in this version.", color = Muted, fontSize = 12.sp) }
    }
}
@Composable
private fun ComingSoonCard(title: String, description: String) {
    Surface(color = Color(0xFFF0ECF6), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.Bold)
            Text(description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            Text("COMING SOON • NOT LIVE YET", color = Purple, fontWeight = FontWeight.Bold, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PanicScreen(onBack: () -> Unit) {
    var trustedPhone by remember { mutableStateOf("") }
    val context = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("I need help now", color = Color(0xFFB51F36), fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Surface(color = Color(0xFFFFEEEE), shape = RoundedCornerShape(14.dp)) {
                Text("WARNING: This does NOT alert anyone automatically. Tap a number to call. Calls open your phone dialler; you must place the call yourself.", color = Color(0xFF8F172A), fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.fillMaxWidth().padding(14.dp))
            }
        }
        item { EmergencyAction("South African Police Service", "10111", "Call 10111") }
        item { EmergencyAction("Cellphone emergency", "112", "Call 112") }
        item { EmergencyAction("Ambulance / Fire", "10177", "Call 10177") }
        item { EmergencyAction("GBV Command Centre", "0800428428", "Call 0800 428 428") }
        item { EmergencyAction("Childline", "116", "Call 116") }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("MANUAL SMS DRAFT — YOU MUST REVIEW AND SEND", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("SafeTalk does not send an SOS. This button only opens your SMS app with a draft. Nothing is sent automatically.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    OutlinedTextField(value = trustedPhone, onValueChange = { trustedPhone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Trusted contact mobile number") }, singleLine = true)
                    OutlinedButton(onClick = {
                        val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$trustedPhone")).putExtra("sms_body", "I need help. Please contact me as soon as you can.")
                        context.startActivity(sms)
                    }, enabled = trustedPhone.trim().length >= 7, modifier = Modifier.fillMaxWidth()) { Text("Open manual SMS draft") }
                }
            }
        }
        item { ComingSoonCard("SafeWord", "SafeWord alerts and notifications are not implemented. Agree on a code word directly with someone you trust; this app will not notify them.") }
    }
}

@Composable
private fun EmergencyAction(title: String, number: String, buttonLabel: String) {
    val context = LocalContext.current
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(number, color = Purple, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))) }, modifier = Modifier.fillMaxWidth()) { Text(buttonLabel) }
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
        item { ShelterDirectoryCard() }
        item { PrivacyCard() }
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
private fun ShelterDirectoryCard() {
    val context = LocalContext.current
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("SHELTER DIRECTORY", color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("SafeTalk does not list shelter addresses, confirm bed availability or make bookings. Use the National Shelter Movement's official directory and contact the service directly to check safe referral options.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.nsmsa.org.za/shelter-list/"))) }, modifier = Modifier.fillMaxWidth()) { Text("Open official shelter directory") }
            Text("This link opens an external website. SafeTalk is not connected to shelter intake or booking.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PrivacyCard() {
    val context = LocalContext.current
    var confirm by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PRIVACY", color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Phase 1 has no SafeTalk account, app cloud sync or location collection. Locker notes and PIN settings stay in app-private storage on this device. External links open third-party services with their own privacy policies.", color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
            Text("Deleting local data permanently removes Locker notes, the PIN and encryption key. This cannot be undone.", color = Color(0xFF9E1B2F), fontSize = 11.sp)
            Button(onClick = { confirm = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB51F36)), modifier = Modifier.fillMaxWidth()) { Text("Delete all local data") }
            if (status.isNotBlank()) Text(status, color = Purple, fontSize = 12.sp)
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Delete all local data?") },
        text = { Text("This permanently deletes all Evidence Locker notes, the PIN and encryption key. There is no recovery.") },
        confirmButton = { TextButton(onClick = {
            runCatching { EvidenceNoteVault.deleteAll(context.filesDir); LockerPinStore.clear(context); LockerSession.lock() }
                .onSuccess { status = "All local SafeTalk data was deleted."; confirm = false }
                .onFailure { status = "Deletion could not be confirmed. Check the device." }
        }) { Text("Delete permanently") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } }
    )
}

@Composable
private fun ResourceInfoCard(title: String, description: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Text(title, color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
            Text("COMING SOON • NOT LIVE YET", color = Purple, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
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
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Purple, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
    }
}
