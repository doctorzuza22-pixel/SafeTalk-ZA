package za.co.safetalk

import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

private enum class Tab(val label: String, val symbol: String) {
    Home("Home", "⌂"), Talk("Talk", "♡"), Community("Community", "◎"), Safety("Safety", "✚"), Help("Help", "?")
}

@Composable
private fun SafeTalkApp() {
    var selected by remember { mutableStateOf(Tab.Home) }
    var showReport by remember { mutableStateOf(false) }
    var showCompose by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var reportDetails by remember { mutableStateOf("") }
    var reportType by remember { mutableStateOf("Bullying or harassment") }
    var submitted by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Purple, secondary = Violet, background = SurfaceSoft, surface = Color.White)
    ) {
        Scaffold(
            containerColor = SurfaceSoft,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab; showReport = false; showCompose = false },
                            icon = { Text(tab.symbol, fontSize = 21.sp, fontWeight = FontWeight.SemiBold) },
                            label = { Text(tab.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Purple, selectedTextColor = Purple, indicatorColor = Color(0xFFEFE7FC))
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Header()
                when {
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
                            onSafety = { selected = Tab.Safety },
                            onHelp = { selected = Tab.Help }
                        )
                        Tab.Talk -> TalkScreen(onCompose = { showCompose = true })
                        Tab.Community -> CommunityScreen(onCompose = { showCompose = true })
                        Tab.Safety -> SafetyScreen()
                        Tab.Help -> HelpScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).background(Brush.linearGradient(listOf(Purple, Violet)), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) { Text("♥", color = Color.White, fontSize = 22.sp) }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("SafeTalk ZA", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("GBV For Everyone", color = Muted, fontSize = 11.sp)
        }
        Surface(color = Color(0xFFF2ECFB), shape = CircleShape) {
            Text("DEMO", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
        }
    }
}

@Composable
private fun HomeScreen(onTalk: () -> Unit, onReport: () -> Unit, onSafety: () -> Unit, onHelp: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        item {
            Column(
                Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF4F26B7), Color(0xFF9A58D7))), RoundedCornerShape(24.dp)).padding(22.dp)
            ) {
                Text("YOU ARE NOT ALONE", color = Color.White.copy(alpha = .8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Spacer(Modifier.height(8.dp))
                Text("A safer space to be heard.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                Spacer(Modifier.height(8.dp))
                Text("Talk anonymously, find support and take your next step at your own pace.", color = Color.White.copy(alpha = .92f), fontSize = 14.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(18.dp))
                Button(onClick = onTalk, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Purple), shape = RoundedCornerShape(13.dp)) {
                    Text("Start a safe conversation", fontWeight = FontWeight.Bold)
                }
            }
        }
        item { SectionTitle("HOW CAN WE SUPPORT YOU?") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionCard("Talk anonymously", "Share what is on your mind in a supportive space", "♡", onTalk)
                ActionCard("Report a concern", "Record bullying, harassment, abuse or threats", "⚑", onReport)
                ActionCard("Personal safety", "Trusted contacts and emergency guidance", "✚", onSafety)
                ActionCard("Find help", "South African support lines and resources", "?", onHelp)
            }
        }
        item {
            Surface(color = Color(0xFFFFF5E8), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("NEED HELP RIGHT NOW?", color = Color(0xFF8A4B10), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("If you are in immediate danger, contact emergency services directly. SafeTalk is not an emergency response service.", color = Color(0xFF69451F), fontSize = 13.sp, lineHeight = 19.sp)
                }
            }
        }
        item { Text("Your privacy matters. Do not share identifying details in public posts.", color = Muted, fontSize = 11.sp) }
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
private fun TalkScreen(onCompose: () -> Unit) {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("A space to talk", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { Text("You can share without using your real name. This preview does not send or store messages.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp) }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Start a conversation", color = Ink, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Ask for support, share an experience or simply let it out.", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onCompose, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Write anonymously") }
                }
            }
        }
        item { SectionTitle("COMMUNITY GUIDELINES") }
        item { Guideline("Respect every person. No hate speech, threats or victim-blaming.") }
        item { Guideline("Never post someone's address, phone number or private information.") }
        item { Guideline("Do not share graphic details or content that could identify a survivor.") }
        item { Guideline("Use Report if a post or message makes you feel unsafe.") }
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
private fun SafetyScreen() {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Your safety", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { Text("Make a simple plan before you need it. SafeTalk cannot dispatch emergency services or monitor your location.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp) }
        item {
            Surface(color = Color(0xFFFFF0F0), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("IN IMMEDIATE DANGER?", color = Color(0xFF9D2020), fontWeight = FontWeight.Bold)
                    Text("Call SAPS emergency services on 10111. For GBV support, call 0800 428 428.", color = Ink, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 7.dp))
                    Spacer(Modifier.height(12.dp))
                    DialButton("Call SAPS 10111", "10111")
                    Spacer(Modifier.height(8.dp))
                    DialButton("Call GBV Command Centre", "0800428428")
                }
            }
        }
        item { SectionTitle("PERSONAL SAFETY CHECKLIST") }
        item { Guideline("Choose one or two trusted people you can contact.") }
        item { Guideline("Agree on a code word that means you need help.") }
        item { Guideline("Keep important documents and essential medication accessible if safe to do so.") }
        item { Guideline("If your device may be monitored, use a safer device when seeking help.") }
        item { Text("Trusted-contact alerts, live location sharing and automated SOS are not active in this preview.", color = Muted, fontSize = 11.sp) }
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
private fun HelpScreen() {
    LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item { Text("Find support", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { Text("South African support contacts. If a line does not connect, try again or contact local emergency services.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp) }
        item { HelpCard("Gender-Based Violence Command Centre", "24-hour support and counselling", "0800 428 428") }
        item { HelpCard("South African Police Service", "Emergency police response", "10111") }
        item { HelpCard("Childline South Africa", "Support for children and young people", "0800 055 555") }
        item { HelpCard("Lifeline South Africa", "Crisis counselling and referrals", "0861 322 322") }
        item { Text("Contacts are shown for information. SafeTalk is independent and does not represent or operate these services.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp) }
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
