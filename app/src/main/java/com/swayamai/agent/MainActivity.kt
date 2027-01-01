package com.swayamai.agent

import android.os.Bundle
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.swayamai.agent.ai.ApiKeyVault
import com.swayamai.agent.ai.GeminiAgent
import com.swayamai.agent.graphics.PhotoCraftBridge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090A18)
private val Panel = Color(0xFF17182B)
private val Panel2 = Color(0xFF20213A)
private val Purple = Color(0xFF8B45F6)
private val Violet = Color(0xFFB36BFF)
private val Gold = Color(0xFFFFB52E)
private val Muted = Color(0xFFAAA9C0)
private val White = Color(0xFFF7F5FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 10, 24)
        window.navigationBarColor = android.graphics.Color.rgb(9, 10, 24)
        setContent { SwayamTheme { SwayamApp() } }
    }
}

@Composable
private fun SwayamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple,
            secondary = Gold,
            background = Ink,
            surface = Panel,
            onPrimary = White,
            onBackground = White,
            onSurface = White
        ),
        content = content
    )
}

private enum class AppTab(val title: String) {
    HOME("Home"), AGENT("Agent"), PROJECTS("Projects"), MORE("More")
}

@Composable
private fun SwayamApp() {
    var selected by remember { mutableStateOf(AppTab.HOME) }
    var prompt by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf(false) }
    var noticeTitle by remember { mutableStateOf("SwayamAI") }
    var noticeText by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("मराठी") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF111225), contentColor = White) {
                val tabs = listOf(
                    Triple(AppTab.HOME, Icons.Filled.Home, "Home"),
                    Triple(AppTab.AGENT, Icons.Filled.AutoAwesome, "Agent"),
                    Triple(AppTab.PROJECTS, Icons.Filled.FolderOpen, "Projects"),
                    Triple(AppTab.MORE, Icons.Filled.Settings, "More")
                )
                tabs.forEach { (tab, icon, label) ->
                    NavigationBarItem(
                        selected = selected == tab,
                        onClick = { selected = tab },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Violet,
                            selectedTextColor = Violet,
                            indicatorColor = Color(0xFF30204D),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (selected) {
                AppTab.HOME -> HomeScreen(
                    onNewTask = { selected = AppTab.AGENT },
                    onProjects = { selected = AppTab.PROJECTS },
                    onAgent = { selected = AppTab.AGENT }
                )
                AppTab.AGENT -> AgentScreen(
                    prompt = prompt,
                    onPromptChange = { prompt = it },
                    language = selectedLanguage,
                    onLanguageChange = { selectedLanguage = it },
                    isBusy = isBusy,
                    onSubmit = {
                        val key = ApiKeyVault.read(context)
                        if (key.isNullOrBlank()) {
                            noticeTitle = "Gemini API Key आवश्यक"
                            noticeText = "More → AI Providers मध्ये तुमची Gemini API key सुरक्षितपणे सेव्ह करा. Key या Chat मध्ये पाठवू नका."
                            selected = AppTab.MORE
                            notice = true
                        } else {
                            scope.launch {
                                isBusy = true
                                try {
                                    noticeTitle = "AI योजना तयार झाली"
                                    noticeText = GeminiAgent().createPlan(prompt, selectedLanguage, key)
                                } catch (failure: Exception) {
                                    noticeTitle = "काम पूर्ण झाले नाही"
                                    noticeText = failure.message ?: "AI request अयशस्वी झाली."
                                } finally {
                                    isBusy = false
                                    notice = true
                                }
                            }
                        }
                    }
                )
                AppTab.PROJECTS -> ProjectsScreen()
                AppTab.MORE -> MoreScreen()
            }
            if (notice) {
                AlertDialog(
                    onDismissRequest = { notice = false },
                    containerColor = Panel2,
                    title = { Text(noticeTitle, color = White) },
                    text = {
                        Text(
                            noticeText,
                            color = Muted
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { notice = false }) {
                            Text("समजलं", color = Violet)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF11112A), Ink, Ink))
        ).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        content = content
    )
}

@Composable
private fun BrandHeader(subtitle: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Purple, Color(0xFF30145C))))
                .border(1.dp, Violet.copy(alpha = .7f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("S", color = White, fontSize = 31.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("SwayamAI Agent", color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Icon(Icons.Filled.AccountCircle, contentDescription = "Profile", tint = Muted, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun HomeScreen(onNewTask: () -> Unit, onProjects: () -> Unit, onAgent: () -> Unit) {
    ScreenColumn {
        BrandHeader("तुमचा Autonomous AI साथी")
        Text("नमस्कार!", color = White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
        Text("तुमची कल्पना सांगा. पुढचं काम Agent करेल.", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(22.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF452080), Color(0xFF17152F), Color(0xFF252044))))
                .border(1.dp, Purple.copy(alpha = .7f), RoundedCornerShape(24.dp))
                .clickable { onAgent() }.padding(20.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Gold)
                    Spacer(Modifier.width(8.dp))
                    Text("SWAYAM AI", color = Violet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(13.dp))
                Text("AI Agent ला\nकाम सांगा", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("तुमच्या भाषेत सूचना द्या", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Agent उघडा", color = White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = Gold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile("नवीन काम", "Agent ला सूचना द्या", Icons.Filled.Add, Modifier.weight(1f), onNewTask)
            ActionTile("Projects", "जुनी कामं पहा", Icons.Filled.FolderOpen, Modifier.weight(1f), onProjects)
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Agent काय करू शकतो", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("OVERVIEW", color = Violet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        FeatureRow(Icons.Filled.Chat, "तुमची भाषा समजतो", "मराठी, हिंदी आणि English मधील सूचना")
        FeatureRow(Icons.Filled.AutoFixHigh, "कामाची योजना बनवतो", "टप्पे ठरवून काम पुढे नेतो")
        FeatureRow(Icons.Filled.Image, "Graphics workflow", "PhotoCraft जोडल्यावर डिझाइन एडिट करतो")
        Spacer(Modifier.height(12.dp))
        Text("टीप: AI आणि PhotoCraft engine अजून जोडणीच्या टप्प्यात आहेत.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ActionTile(title: String, caption: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(Panel)
            .border(1.dp, Color(0xFF34304D), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(15.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = White, fontWeight = FontWeight.Bold)
        Text(caption, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun FeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(14.dp))
            .background(Panel).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF30204D)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Violet, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AgentScreen(
    prompt: String,
    onPromptChange: (String) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit,
    isBusy: Boolean,
    onSubmit: () -> Unit
) {
    val context = LocalContext.current
    var referenceUri by remember { mutableStateOf<Uri?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        referenceUri = uri
    }
    ScreenColumn {
        BrandHeader("तुमचा AI command centre")
        Text("AI Agent", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("काम सांगा. Agent साठी brief तयार करा.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel2).padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF3A205C)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Gold)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("SwayamAI", color = White, fontWeight = FontWeight.Bold)
                Text("तुमचं काम समजून घेण्यासाठी तयार", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(8.dp).clip(CircleShape).background(Gold))
        }
        Spacer(Modifier.height(16.dp))
        Text("तुमची सूचना", color = White, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = prompt,
            onValueChange = onPromptChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = 145.dp),
            placeholder = { Text("उदा. माझ्या संस्थेसाठी मराठीत प्रोफेशनल कार्यक्रम बॅनर तयार कर...", color = Muted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Violet,
                unfocusedBorderColor = Color(0xFF49415E),
                focusedTextColor = White,
                unfocusedTextColor = White,
                cursorColor = Violet
            ),
            shape = RoundedCornerShape(18.dp)
        )
        Spacer(Modifier.height(14.dp))
        OutlinedButton(
            onClick = { imagePicker.launch("image/*") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Violet)
        ) {
            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (referenceUri == null) "Reference फोटो निवडा" else "Reference फोटो बदलायचा")
        }
        if (referenceUri != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Image, contentDescription = null, tint = Gold)
                Spacer(Modifier.width(8.dp))
                Text("Reference फोटो जोडला", color = White, modifier = Modifier.weight(1f), fontSize = 12.sp)
                TextButton(onClick = { PhotoCraftBridge.openImage(context, referenceUri!!) }) {
                    Text("PhotoCraft मध्ये उघडा", color = Violet, fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("भाषा", color = White, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            listOf("मराठी", "हिंदी", "English").forEach { item ->
                FilterChip(
                    selected = language == item,
                    onClick = { onLanguageChange(item) },
                    label = { Text(item) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF492478),
                        selectedLabelColor = White,
                        labelColor = Muted
                    )
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("कामाचा प्रकार", color = White, fontWeight = FontWeight.SemiBold)
        Text("बॅनर, सोशल पोस्ट, निमंत्रण, फोटो एडिट किंवा इतर graphics काम सूचना लिहून सांगा.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onSubmit,
            enabled = prompt.isNotBlank() && !isBusy,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple, disabledContainerColor = Color(0xFF373044))
        ) {
            if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = White, strokeWidth = 2.dp)
            else Icon(Icons.Filled.AutoAwesome, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text(if (isBusy) "AI योजना तयार करत आहे..." else "Agent ला काम द्या", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Text("Gemini जोडल्यावर Agent तुमच्या सूचनेची योजना तयार करतो. प्रत्यक्ष image rendering पुढील integration मध्ये येईल.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ProjectsScreen() {
    ScreenColumn {
        BrandHeader("तुमची कामं एका ठिकाणी")
        Text("माझे Projects", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("तुमचे saved आणि चालू projects", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Panel)
                .border(1.dp, Color(0xFF39304E), RoundedCornerShape(20.dp)).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = Violet, modifier = Modifier.size(42.dp))
                Spacer(Modifier.height(12.dp))
                Text("अजून Projects नाहीत", color = White, fontWeight = FontWeight.Bold)
                Text("Agent द्वारे तयार केलेली कामं इथे दिसतील.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MoreScreen() {
    val context = LocalContext.current
    var keyInput by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(ApiKeyVault.read(context) != null) }
    var feedback by remember { mutableStateOf("") }
    ScreenColumn {
        BrandHeader("अॅपची माहिती आणि सेटिंग्ज")
        Text("Settings", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("AI provider configuration", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        FeatureRow(Icons.Filled.Key, "Gemini AI Provider", "SwayamAI चा पहिला live AI provider")
        Spacer(Modifier.height(12.dp))
        Text("Gemini API Key", color = White, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = keyInput,
            onValueChange = { keyInput = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("AIza...", color = Muted) },
            label = { Text("API key") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Violet,
                unfocusedBorderColor = Color(0xFF49415E),
                focusedTextColor = White,
                unfocusedTextColor = White,
                cursorColor = Violet
            ),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                try {
                    ApiKeyVault.save(context, keyInput)
                    keyInput = ""
                    saved = true
                    feedback = "API key या फोनमध्ये encrypted स्वरूपात सेव्ह झाली."
                } catch (e: Exception) {
                    feedback = e.message ?: "Key सेव्ह करता आली नाही."
                }
            },
            enabled = keyInput.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)
        ) { Text("Key सुरक्षित सेव्ह करा") }
        if (saved) {
            Text("Gemini key सेव्ह आहे.", color = Color(0xFF75D6A0), fontSize = 12.sp)
            TextButton(onClick = {
                ApiKeyVault.clear(context)
                saved = false
                feedback = "सेव्ह केलेली key काढली."
            }) { Text("Saved key काढा", color = Violet) }
        } else {
            Text("अजून API key सेव्ह नाही.", color = Gold, fontSize = 12.sp)
        }
        if (feedback.isNotBlank()) Text(feedback, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        FeatureRow(Icons.Filled.Security, "Privacy & Security", "API key Android Keystore ने encrypt केली जाते")
        OutlinedButton(
            onClick = {
                context.startActivity(
                    android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://aistudio.google.com/app/apikey")
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Violet)
        ) { Text("Google AI Studio मधून API key घ्या") }
        OutlinedButton(
            onClick = { PhotoCraftBridge.launchEditor(context) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Violet)
        ) {
            Icon(Icons.Filled.Launch, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("PhotoCraft Editor उघडा / Install करा")
        }
        FeatureRow(Icons.Filled.Info, "About SwayamAI", "Native Android AI Agent")
        Spacer(Modifier.height(14.dp))
        Text("API key फक्त अधिकृत Google AI Studio मधून घ्या. ती कुणालाही किंवा Chat मध्ये पाठवू नका. API वापरावर Google चे quota आणि billing नियम लागू होतात.", color = Muted, fontSize = 11.sp)
    }
}
