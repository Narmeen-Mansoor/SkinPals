package com.example.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.database.DailyTracker
import com.example.database.SkinAnalysisResult
import com.example.viewmodel.AppTab
import com.example.viewmodel.DermisViewModel
import com.example.viewmodel.ScanState
import com.example.viewmodel.ThemeMode
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Custom Skincare Product Representation
data class SkincareProduct(
    val id: Int,
    val name: String,
    val brand: String,
    val subtitle: String,
    val price: String,
    val rate: Float,
    val suitability: String,
    val benefitTags: List<String>,
    val emoji: String,
    val description: String,
    val applicationTip: String
)

// List of high quality simulated products
val SkincareProducts = listOf(
    SkincareProduct(
        id = 1,
        name = "Hydrating Cera-Cream",
        brand = "SkinPals Pharmacy",
        subtitle = "Ceramide Barrier Defense",
        price = "$14.99",
        rate = 4.9f,
        suitability = "Dry",
        benefitTags = listOf("Lipid Barrier", "24H Moist", "Pro-Vit B5"),
        emoji = "🧴",
        description = "Re-establishes the intercellular lipid layers, instantly capturing and holding water molecules deep in the cellular matrix.",
        applicationTip = "Gently massage in circular motions on damp cheeks morning and afternoon."
    ),
    SkincareProduct(
        id = 2,
        name = "Salicylic Acid Cleansing Gel",
        brand = "Clarify Labs",
        subtitle = "Active 2% BHA Pore Solution",
        price = "$12.50",
        rate = 4.8f,
        suitability = "Acne-prone",
        benefitTags = listOf("Unclog Pores", "Zinc PCA", "Daily Gentle"),
        emoji = "🧪",
        description = "Formulated with precise bio-available Salicylic Acid to target clogged pores and clean microbial congestion effectively.",
        applicationTip = "Lather small amount with water, focus on T-zone for 45s, then rinse cold."
    ),
    SkincareProduct(
        id = 3,
        name = "Centella Milky Repair Elixir",
        brand = "Cooling Calm Co.",
        subtitle = "95% Centella Calming Serum",
        price = "$18.20",
        rate = 4.9f,
        suitability = "Sensitive",
        benefitTags = listOf("Redness Relief", "Capillary Cool", "Anti-Irritant"),
        emoji = "🌿",
        description = "Pure organic Centella extract derived from volcanic soil designed to constrict capillary redness and cool stressed tissue.",
        applicationTip = "Pat gently across highly reactive zones. Do not rub with cotton pads."
    ),
    SkincareProduct(
        id = 4,
        name = "Squalane & Peptide Booster",
        brand = "Dermis Essentials",
        subtitle = "Rich Night Regeneration Oil",
        price = "$24.00",
        rate = 5.0f,
        suitability = "All",
        benefitTags = listOf("Pure Squalane", "Firming Peptides", "Plump Glow"),
        emoji = "💧",
        description = "Dermatologist grade plant-derived squalane synchronized with copper-peptides to enhance nocturnal collagen turnover.",
        applicationTip = "Press 3 drops delicately into skin as the final step of your nighttime protocol."
    ),
    SkincareProduct(
        id = 5,
        name = "Niacinamide Zinc Purifier",
        brand = "Minimal Bright",
        subtitle = "10% Niacinamide Oil Clarify",
        price = "$9.99",
        rate = 4.7f,
        suitability = "Acne-prone",
        benefitTags = listOf("Acne Control", "Soothe Spot", "Matte Finish"),
        emoji = "🧬",
        description = "A strong clarifying formulation designed to reduce sebum production levels while fading post-inflammatory dark spots.",
        applicationTip = "Apply a thin layer on active flareups before dry down."
    ),
    SkincareProduct(
        id = 6,
        name = "Prebiotic Chamomile Balm",
        brand = "Cooling Calm Co.",
        subtitle = "Microbiome Calming Barrier",
        price = "$16.50",
        rate = 4.8f,
        suitability = "Sensitive",
        benefitTags = listOf("Flora Balance", "Beta-Glucan", "No Perfume"),
        emoji = "🌱",
        description = "Utilizes a smart prebiotic complex that nourishes your skin's friendly bacteria while blocking inflammatory triggers.",
        applicationTip = "Warm a pea-sized amount between fingers and gently press to irritated skin."
    )
)

// Representing Skincare Companions (Pals!)
data class SkincarePal(
    val name: String,
    val role: String,
    val description: String,
    val emoji: String,
    val adviceForDry: String,
    val adviceForAcne: String,
    val adviceForSensitive: String,
    val adviceForNormal: String
)

val SkincarePals = listOf(
    SkincarePal(
        name = "HydraDrop",
        role = "Dermal Hydration Mascot",
        description = "A bubbly water droplet companion tracking your trans-epidermal moisture levels.",
        emoji = "💧",
        adviceForDry = "Drink up! Your skin matrix is desperate for water. Try to drink at least 2.5L and use our Hyaluronic Booster immediately!",
        adviceForAcne = "Even oily skin needs water! Dehydrated cells stack and clog pores. Keep hydrated to flush toxins easily.",
        adviceForSensitive = "Hydrating skin thickens the protective barrier, preventing external microbes from provoking red itch response.",
        adviceForNormal = "Keep up the excellent dynamic flow! Hydrated skin maintains maximum flexibility and standard cell cycles."
    ),
    SkincarePal(
        name = "GlowCera",
        role = "Lipid Repair Guardian",
        description = "A cute ceramide mortar jar dedicated to patching micro-fractures in your skin barrier.",
        emoji = "🧴",
        adviceForDry = "Micro-shredding detected! Lay off physical exfoliants and apply our Hydrating Cera-Cream twice daily.",
        adviceForAcne = "Don't over-wash! Stripping the barrier tells your glands to produce double the oil. Protect the lipid barrier.",
        adviceForSensitive = "Redness means inflammation and a broken seal. Rebuild it with lipid Ceramides and avoid spicy food, buddy!",
        adviceForNormal = "Amazing barrier seal score! Use a gentle cleanser to protect your natural oils from stripping."
    ),
    SkincarePal(
        name = "CalmLeaf",
        role = "Vascular Cool Expert",
        description = "A relaxing, cute green sprout focusing on cooling elevated skin temp and calming vascular flareups.",
        emoji = "🌿",
        adviceForDry = "Dryness can lead to subtle itching. Calm it with a misting spray before loading cream.",
        adviceForAcne = "Acne is an inflammatory fight! Cooling the tissue relieves burning. Avoid hot showers on your face!",
        adviceForSensitive = "Vascular flareups occur from spicy ingredients. Calm it down using Centella Milky repair serum.",
        adviceForNormal = "Balanced and calm! A stress-free skin is a gorgeous skin, keep taking deep meditative breath breaks."
    ),
    SkincarePal(
        name = "ZincyBeaker",
        role = "Pore Congestion Detective",
        description = "An energetic mini science beaker that loves tracking sebum levels and dissolving clogs.",
        emoji = "🧪",
        adviceForDry = "Your oil level is extremely scarce. Add healthy fats like walnuts and avocados to fuel lipid gland health.",
        adviceForAcne = "Time to target active sebum congestion! Cleanse with BHA 2% and feed Zinc Citrate to limit bacterial flareups.",
        adviceForSensitive = "Stick to extremely gentle chemical exfoliators. Pores need care without scratching the epidermis.",
        adviceForNormal = "Your Pores are perfectly clean! Maintain this clarity by double cleansing only after heavy make-up/sunscreen."
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(
    viewModel: DermisViewModel = viewModel()
) {
    val tab by viewModel.currentTab.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val activeAnalysis by viewModel.selectedAnalysis.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Set colors according to active Dynamic Theme
    val bgColor = remember(themeMode) { if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFDE6E0) else Color(0xFF121214) }
    val cardColor = remember(themeMode) { if (themeMode == ThemeMode.CUTE_LIGHT) Color.White else Color(0xFF1A1A1E) }
    val textPrimary = remember(themeMode) { if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF3C2F2F) else Color(0xFFFFFFFF) }
    val textSecondary = remember(themeMode) { if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF7D6C6C) else Color(0xFF9CA3AF) }
    val accentColor = remember(themeMode) { if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFF9BBB3) else Color(0xFF10B981) }
    val accentDark = remember(themeMode) { if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFE58D81) else Color(0xFF047857) }
    val borderGradient = remember(themeMode) {
        if (themeMode == ThemeMode.CUTE_LIGHT) {
            Brush.linearGradient(listOf(Color(0xFFFFF7F5), Color(0xFFFDE1DA)))
        } else {
            Brush.linearGradient(listOf(Color(0xFF232329), Color(0xFF1E1E24)))
        }
    }
    val buttonText = remember(themeMode) { if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF381C17) else Color.Black }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentTab = tab,
                themeMode = themeMode,
                accentColor = accentColor,
                textSecondary = textSecondary,
                cardBg = cardColor,
                onTabSelected = { viewModel.selectTab(it) }
            )
        },
        containerColor = bgColor
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Main App Bar
                TopAppBarComponent(
                    themeMode = themeMode,
                    accentColor = accentColor,
                    cardBg = cardColor,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    onThemeToggle = { viewModel.toggleTheme() }
                )

                // Tab Content Panel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (tab) {
                        AppTab.ANALYSIS -> AnalysisTabContent(
                            viewModel = viewModel,
                            themeMode = themeMode,
                            bgColor = bgColor,
                            cardColor = cardColor,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            accentColor = accentColor,
                            accentDark = accentDark,
                            activeAnalysis = activeAnalysis
                        )
                        AppTab.PALS -> PalsTabContent(
                            viewModel = viewModel,
                            themeMode = themeMode,
                            cardColor = cardColor,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            accentColor = accentColor,
                            activeAnalysis = activeAnalysis
                        )
                        AppTab.HEALTH -> HealthTabContent(
                            viewModel = viewModel,
                            themeMode = themeMode,
                            cardColor = cardColor,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            accentColor = accentColor,
                            accentDark = accentDark
                        )
                        AppTab.SETTINGS -> SettingsTabContent(
                            viewModel = viewModel,
                            themeMode = themeMode,
                            cardColor = cardColor,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            accentColor = accentColor
                        )
                    }
                }
            }
        }
    }
}

// Helpers for Safe Color Parsing
private fun Long.takeOrElseColor(fallback: Color): Color = Color(this)

@Composable
fun TopAppBarComponent(
    themeMode: ThemeMode,
    accentColor: Color,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    onThemeToggle: () -> Unit
) {
    Surface(
        color = cardBg,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2f
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Clean Cute Heart/Dermal Tech Logo Icon
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                if (themeMode == ThemeMode.CUTE_LIGHT) {
                                    listOf(Color(0xFFFA9E90), Color(0xFFF9BBB3))
                                } else {
                                    listOf(Color(0xFF10B981), Color(0xFF059669))
                                }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "SkinPals Logo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = "SkinPals AI",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.SansSerif,
                        color = textPrimary,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "AI Dermatologist & Beauty care",
                        fontSize = 11.sp,
                        color = textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Quick Theme Switcher
            IconButton(
                onClick = onThemeToggle,
                modifier = Modifier
                    .background(
                        color = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF0EC) else Color(0xFF232329),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = if (themeMode == ThemeMode.CUTE_LIGHT) Icons.Default.DarkMode else Icons.Default.LightMode,
                    contentDescription = "Toggle Theme UI Mode",
                    tint = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFA9E90) else Color(0xFF10B981),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// Bottom Navigation Bar
@Composable
fun BottomNavigationBar(
    currentTab: AppTab,
    themeMode: ThemeMode,
    accentColor: Color,
    textSecondary: Color,
    cardBg: Color,
    onTabSelected: (AppTab) -> Unit
) {
    Surface(
        color = cardBg,
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding() // Safely respect system bottom gesture pill/buttons
            .drawBehind {
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2f
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                Triple(AppTab.ANALYSIS, "Analysis", Icons.Default.Face),
                Triple(AppTab.PALS, "Pals", Icons.Default.Pets),
                Triple(AppTab.HEALTH, "Health", Icons.Default.FavoriteBorder),
                Triple(AppTab.SETTINGS, "Settings", Icons.Default.Settings)
            )

            tabs.forEach { triple ->
                val tab = triple.first
                val label = triple.second
                val icon = triple.third
                val isSelected = currentTab == tab
                val itemColorState by animateColorAsState(
                    targetValue = if (isSelected) accentColor else textSecondary,
                    label = "BottomNavItemColor"
                )

                Column(
                    modifier = Modifier
                        .testTag("nav_tab_${label.lowercase()}")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = LocalIndication.current,
                            onClick = { onTabSelected(tab) }
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = itemColorState,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = itemColorState
                    )
                }
            }
        }
    }
}

// TAB 1: Diagnostic & Skin Analysis Workspace
@Composable
fun AnalysisTabContent(
    viewModel: DermisViewModel,
    themeMode: ThemeMode,
    bgColor: Color,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    accentDark: Color,
    activeAnalysis: SkinAnalysisResult?
) {
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val scanProgress by viewModel.scanProgress.collectAsStateWithLifecycle()
    val scanError by viewModel.scanError.collectAsStateWithLifecycle()
    val selectedProfile by viewModel.selectedMockProfileName.collectAsStateWithLifecycle()
    val forceMockEnabled by viewModel.useMockAnalysis.collectAsStateWithLifecycle()

    var showProfilePicker by remember { mutableStateOf(false) }
    var mockImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var mockImageUriStatus by remember { mutableStateOf<String?>(null) }
    var inLiveScanCameraSim by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                mockImageBitmap = bitmap
                mockImageUriStatus = "Loaded Custom Image"
                Toast.makeText(context, "Ready to analyze custom photo!", Toast.LENGTH_SHORT).show()
                // Launch scan immediately upon picking to keep process direct and smooth
                viewModel.startSkinScan(bitmap)
            } catch (e: Exception) {
                Toast.makeText(context, "Error reading image: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Trigger full simulation camera layout
    if (inLiveScanCameraSim) {
        CameraViewfinderSimulationScreen(
            themeMode = themeMode,
            accentColor = accentColor,
            onClose = { inLiveScanCameraSim = false },
            onCaptured = { capturedBitmap ->
                mockImageBitmap = capturedBitmap
                mockImageUriStatus = "Captured Live Photo"
                inLiveScanCameraSim = false
                viewModel.startSkinScan(capturedBitmap)
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // SPEECH BUBBLE & PROFILE INTRODUCTION
        item {
            AreejFatimaGreetingBanner(
                themeMode = themeMode,
                cardColor = cardColor,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                accentColor = accentColor,
                activeAnalysis = activeAnalysis
            )
        }

        // 1. SKIN DIAGNOSTIC INPUT PANEL
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Analyze Your Skin!",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "Choose a preset or capture a live image pattern",
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }

                        // Gemini Model Status Badge
                        val geminiConfigured = viewModel.isGeminiApiKeyConfigured
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (geminiConfigured && !forceMockEnabled) {
                                        Color(0xFFD5F5E3)
                                    } else {
                                        Color(0xFFFFF0E6)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (geminiConfigured && !forceMockEnabled) "GEMINI PRO ACTIVE" else "FALLBACK SIMULATED",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (geminiConfigured && !forceMockEnabled) Color(0xFF196F3D) else Color(0xFFD35400)
                            )
                        }
                    }

                    // Selected Profile Tester Dropdown Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF5F2) else Color(0xFF232329),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { showProfilePicker = !showProfilePicker }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val emoji = when (selectedProfile) {
                                    "Teens & Acne Fighter" -> "🧪"
                                    "Golden Dry Glow-up" -> "🧴"
                                    "Sensitive Rosacea Calming" -> "🌿"
                                    else -> "✨"
                                }
                                Text(text = emoji, fontSize = 18.sp)
                                Column {
                                    Text(
                                        text = selectedProfile,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary
                                    )
                                    Text(
                                        text = "Active testing profile simulator target",
                                        fontSize = 10.sp,
                                        color = textSecondary
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showProfilePicker) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Expand Simulator Profiler",
                                tint = textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Picker dropdown expanded list
                    AnimatedVisibility(visible = showProfilePicker) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED).copy(
                                        alpha = 0.5f
                                    ) else Color(0xFF1E1E24),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val profiles = listOf(
                                "Teens & Acne Fighter" to "Oily Tzone, Acne, Sebum control",
                                "Golden Dry Glow-up" to "Dehydrated matrix, flaky cell flakes",
                                "Sensitive Rosacea Calming" to "Elevated vascular erythema, highly reactive",
                                "Balanced Glow Maintenance" to "Optimized skin health, protective defense"
                            )

                            profiles.forEach { (name, subtitle) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectMockProfile(name)
                                            showProfilePicker = false
                                            Toast
                                                .makeText(context, "Target profile changed!", Toast.LENGTH_SHORT)
                                                .show()
                                        }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textPrimary
                                        )
                                        Text(
                                            text = subtitle,
                                            fontSize = 9.sp,
                                            color = textSecondary
                                        )
                                    }
                                    if (selectedProfile == name) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Button controls: Upload / Live Scan
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Photo Picker
                        Button(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFF9BBB3) else Color(
                                    0xFF2D2D35
                                ),
                                contentColor = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF381C17) else Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("upload_photo_button")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "Upload Photo",
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Upload Photo",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // 2. Camera Simulation Scanner
                        Button(
                            onClick = { inLiveScanCameraSim = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF381C17) else Color.Black
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("live_scan_button")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Live Scan Camera Stencil",
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Live Scan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // File picked indicator status text
                    mockImageUriStatus?.let {
                        Text(
                            text = "✔️ Loaded: $it",
                            fontSize = 11.sp,
                            color = if (themeMode == ThemeMode.CUTE_LIGHT) accentDark else accentColor,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    // Scan States view container
                    when (scanState) {
                        ScanState.SCANNING -> {
                            SkincareCircularScanningLoader(
                                themeMode = themeMode,
                                progress = scanProgress,
                                accentColor = accentColor
                            )
                        }
                        ScanState.ERROR -> {
                            scanError?.let {
                                Text(
                                    text = it,
                                    color = Color.Red,
                                    fontSize = 11.sp,
                                    fontStyle = FontStyle.Italic,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        else -> {
                            /* Idle */
                        }
                    }
                }
            }
        }

        // 2. DYNAMIC ANALYSIS OUTPUT REPORT
        activeAnalysis?.let { analysis ->
            item {
                SkincareReportMetricsCard(
                    themeMode = themeMode,
                    cardColor = cardColor,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    accentColor = accentColor,
                    accentDark = accentDark,
                    analysis = analysis
                )
            }

            // HOLISTIC NUTRITION SPLIT GRID (What to Eat vs Avoid / Supplements)
            item {
                NutritionAndSupplementsSection(
                    themeMode = themeMode,
                    cardColor = cardColor,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    accentColor = accentColor,
                    activeAnalysis = analysis
                )
            }

            // 3. HORIZONTAL recommendation carousel
            item {
                ProductCarouselSection(
                    viewModel = viewModel,
                    themeMode = themeMode,
                    cardColor = cardColor,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    accentColor = accentColor,
                    activeAnalysis = analysis
                )
            }
        }
    }
}

// Interactive Simulated Camera Overlay
@Composable
fun CameraViewfinderSimulationScreen(
    themeMode: ThemeMode,
    accentColor: Color,
    onClose: () -> Unit,
    onCaptured: (Bitmap) -> Unit
) {
    val context = LocalContext.current
    var isTakingSnapshot by remember { mutableStateOf(false) }
    var scaleEffect = remember { Animatable(1.0f) }

    // Floating Stencil / Animation Scanning vertical line
    val infiniteTransition = rememberInfiniteTransition(label = "LaserRadarLine")
    val laserOffsetY by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LaserY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // High fidelity artificial human silhouette mesh as background simulating local face capture
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .clip(RoundedCornerShape(32.dp))
                .border(2.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(32.dp))
                .background(Color(0xFF0D0D11)),
            contentAlignment = Alignment.Center
        ) {
            // Cute animated grid canvas overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridAlpha = 0.12f
                val spacingValue = 40.dp.toPx()

                // Draw standard medical grid mapping lines
                var curX = 0f
                while (curX < size.width) {
                    drawLine(
                        Color.White,
                        Offset(curX, 0f),
                        Offset(curX, size.height),
                        strokeWidth = 1f,
                        alpha = gridAlpha
                    )
                    curX += spacingValue
                }

                var curY = 0f
                while (curY < size.height) {
                    drawLine(
                        Color.White,
                        Offset(0f, curY),
                        Offset(size.width, curY),
                        strokeWidth = 1f,
                        alpha = gridAlpha
                    )
                    curY += spacingValue
                }

                // Draw central visual scanning stencil (Cute face stencil)
                val strokeMeshColor = accentColor.copy(alpha = 0.4f)
                val cX = size.width / 2
                val cY = size.height / 2
                val ovalRadiusW = 160.dp.toPx()
                val ovalRadiusH = 220.dp.toPx()

                drawArc(
                    color = strokeMeshColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(cX - ovalRadiusW / 2, cY - ovalRadiusH / 2),
                    size = Size(ovalRadiusW, ovalRadiusH),
                    style = Stroke(
                        width = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )
                )

                // Stencil camera targeting margins
                val markerLength = 30.dp.toPx()
                val thickness = 5f
                // Top-Left corner tag
                drawLine(
                    accentColor,
                    Offset(cX - ovalRadiusW / 2 - 10f, cY - ovalRadiusH / 2 - 10f),
                    Offset(cX - ovalRadiusW / 2 - 10f + markerLength, cY - ovalRadiusH / 2 - 10f),
                    strokeWidth = thickness
                )
                drawLine(
                    accentColor,
                    Offset(cX - ovalRadiusW / 2 - 10f, cY - ovalRadiusH / 2 - 10f),
                    Offset(cX - ovalRadiusW / 2 - 10f, cY - ovalRadiusH / 2 - 10f + markerLength),
                    strokeWidth = thickness
                )

                // Bottom-Right corner tag
                drawLine(
                    accentColor,
                    Offset(cX + ovalRadiusW / 2 + 10f, cY + ovalRadiusH / 2 + 10f),
                    Offset(cX + ovalRadiusW / 2 + 10f - markerLength, cY + ovalRadiusH / 2 + 10f),
                    strokeWidth = thickness
                )
                drawLine(
                    accentColor,
                    Offset(cX + ovalRadiusW / 2 + 10f, cY + ovalRadiusH / 2 + 10f),
                    Offset(cX + ovalRadiusW / 2 + 10f, cY + ovalRadiusH / 2 + 10f - markerLength),
                    strokeWidth = thickness
                )

                // Draw lasers green horizontal scanner line
                val scanLineY = size.height * laserOffsetY
                drawLine(
                    color = accentColor,
                    start = Offset(cX - ovalRadiusW / 2 - 15f, scanLineY),
                    end = Offset(cX + ovalRadiusW / 2 + 15f, scanLineY),
                    strokeWidth = 8f,
                    cap = StrokeCap.Round,
                    alpha = 0.82f
                )
            }

            // Display a cute animated avatar emoji indicating camera target tracking
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "👩‍🎤",
                    fontSize = 80.sp,
                    modifier = Modifier.scale(scaleEffect.value)
                )
                Box(
                    modifier = Modifier
                        .background(accentColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "FACE DETECTED - ALIGN STEADY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }
        }

        // Close Viewfinder button
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(32.dp)
                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Cancel Camera Flow",
                tint = Color.White
            )
        }

        // Bottom Capture Controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 50.dp, start = 30.dp, end = 30.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pals Stencil Mode",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold
            )

            // Dynamic Capture Button
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable {
                        isTakingSnapshot = true
                        // Spawn a basic profile snapshot bitmap
                        val simulatedBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
                        onCaptured(simulatedBitmap)
                    }
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Snapshot Trigger",
                    tint = Color.Black,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = "Auto-Focus Secure",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Areej Fatima Greeting Banner
@Composable
fun AreejFatimaGreetingBanner(
    themeMode: ThemeMode,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    activeAnalysis: SkinAnalysisResult?
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            1.dp,
            if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cute Profile Avatar
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF0EC) else Color(0xFF232329)
                    )
                    .border(2.dp, accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🌸", fontSize = 34.sp)
            }

            // Introduction Speech Bubble dialogue
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Assalamu Alaikum, Areej Fatima!",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Custom dialogue bubble simulating natural intelligence
                Box(
                    modifier = Modifier
                        .background(
                            Color(0xFFA5D6A7).copy(alpha = 0.25f),
                            RoundedCornerShape(topStart = 0.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 14.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    val dialogueText = when (activeAnalysis?.skinType) {
                        "Oily & Acne-Prone", "Oily & Sensitive" -> "I spotted a tiny excess sebum flareup in the T-zone today. Let's optimize with our green anti-inflammatory protocol, dear!"
                        "Severely Dry & Flaky" -> "Dermal hydration is extremely low. Please grab a nice glass of mineral water and apply Squalane oil immediately!"
                        "Extremely Sensitive & Red", "Sensitive" -> "Vascular levels point towards high reactivity. Protect your cheeks with Calm Centella milky formula. Avoid spicy foods!"
                        else -> "Your dermal lipid barriers look balanced and strong! Continue tracking daily water water and healthy greens."
                    }

                    Text(
                        text = "\"$dialogueText\"",
                        fontSize = 11.sp,
                        color = textPrimary,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

// Circular CV Analytic Laser Loader
@Composable
fun SkincareCircularScanningLoader(
    themeMode: ThemeMode,
    progress: Float,
    accentColor: Color
) {
    val infiniteTransition = rememberInfiniteTransition(label = "SpinnerRad")
    val angleVal by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "AngleSpin"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(100.dp),
            contentAlignment = Alignment.Center
        ) {
            // Rotating Dashed Border representation of Skin Scanner
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.width / 2,
                    style = Stroke(width = 4f)
                )
                drawArc(
                    color = accentColor,
                    startAngle = angleVal,
                    sweepAngle = 100f,
                    useCenter = false,
                    style = Stroke(
                        width = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
                        cap = StrokeCap.Round
                    )
                )
            }

            // Cute Scanner Hologram Logo inside
            Text(text = "🔎", fontSize = 36.sp)
        }

        Text(
            text = "AI LIDAR SCANNING MICROBIOME... ${progress.toInt()}%",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
            fontFamily = FontFamily.Monospace
        )
    }
}

// Reports & Dermal Scores Card
@Composable
fun SkincareReportMetricsCard(
    themeMode: ThemeMode,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    accentDark: Color,
    analysis: SkinAnalysisResult
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            1.dp,
            if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🔬 Skin Integrity Scan Results",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = "Last updated: " + SimpleDateFormat(
                            "MMMM d, h:mm a",
                            Locale.getDefault()
                        ).format(Date(analysis.timestamp)),
                        fontSize = 10.sp,
                        color = textSecondary
                    )
                }

                // Dynamic Cute Expression Badge tailored for results
                val emojiSkin = when (analysis.skinType) {
                    "Oily & Acne-Prone", "Oily & Sensitive" -> "🤨" // Troubled sebum
                    "Severely Dry & Flaky" -> "🥺" // Lacking moisture
                    "Extremely Sensitive & Red", "Sensitive" -> "🥵" // Red irritated
                    else -> "🥰" // Radiant glow optimal
                }
                Box(
                    modifier = Modifier
                        .background(accentColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = "Clinical Status $emojiSkin", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                }
            }

            // Badges Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Detected Skin Type Badge
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF7F5) else Color(0xFF232329),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Detected Skin Type", fontSize = 9.sp, color = textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = analysis.skinType,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary,
                        textAlign = TextAlign.Center
                    )
                }

                // Detected Tone
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF7F5) else Color(0xFF232329),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Tone Classification", fontSize = 9.sp, color = textSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = analysis.skinTone,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Three core sliders of absolute physiological health (Hydration, Texture, Barrier)
            Divider(color = Color.White.copy(alpha = 0.05f))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // A. Hydration Score
                SkincareMetricProgressRow(
                    label = "Dermal Hydration Level",
                    score = analysis.hydrationScore,
                    scoreText = "${analysis.hydrationScore}%",
                    color = Color(0xFF42A5F5), // Water blue
                    themeMode = themeMode,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )

                // B. Barrier Level
                SkincareMetricProgressRow(
                    label = "Epidermal Barrier Score",
                    score = analysis.barrierScore,
                    scoreText = "${analysis.barrierScore}%",
                    color = Color(0xFF66BB6A), // Leaf green
                    themeMode = themeMode,
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )

                // C. Texture Grade
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "✨", fontSize = 14.sp)
                        Text(text = "Texture Integrity", fontSize = 12.sp, color = textSecondary, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFCA28).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = analysis.textureGrade,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textPrimary
                        )
                    }
                }
            }

            Divider(color = Color.White.copy(alpha = 0.05f))

            // Clinical summary note from AI
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Clinical Diagnostic Summary",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary
                )
                Text(
                    text = analysis.scannedNotes,
                    fontSize = 12.sp,
                    color = textPrimary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun SkincareMetricProgressRow(
    label: String,
    score: Int,
    scoreText: String,
    color: Color,
    themeMode: ThemeMode,
    textPrimary: Color,
    textSecondary: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(color, CircleShape)
                )
                Text(text = label, fontSize = 12.sp, color = textSecondary, fontWeight = FontWeight.Bold)
            }
            Text(text = scoreText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textPrimary)
        }

        // Custom stylized bar indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF0EC) else Color(0xFF232329),
                    RoundedCornerShape(4.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = score / 100f)
                    .background(color, RoundedCornerShape(4.dp))
            )
        }
    }
}

// Nutrition comparison and supplement suggestions card
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NutritionAndSupplementsSection(
    themeMode: ThemeMode,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    activeAnalysis: SkinAnalysisResult
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "🥗 Holistic Nutrition & Supplement Mapping",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textPrimary,
            modifier = Modifier.padding(start = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // A. Optimizing Foods
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                ),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🟢 Foods to Optimize",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF196F3D) else Color(0xFFD5F5E3)
                    )

                    val foods = activeAnalysis.foodsToOptimize.split(", ")
                    foods.forEach { food ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "✨", fontSize = 10.sp)
                            Text(text = food, fontSize = 11.sp, color = textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // B. Avoid Inflammatory Foods
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                ),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🛑 Foods to Avoid",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFC0392B)
                    )

                    val foods = activeAnalysis.foodsToAvoid.split(", ")
                    foods.forEach { food ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "❌", fontSize = 8.sp)
                            Text(text = food, fontSize = 11.sp, color = textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Supplements mapping card
        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(
                1.dp,
                if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🧬 Recommended Supplement Mapping",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary
                )

                // Render customized supplement tiles
                val supps = activeAnalysis.supplements.split(";")
                supps.forEach { supp ->
                    if (supp.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF7F5) else Color(0xFF1E1E24),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(accentColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "💊", fontSize = 12.sp)
                            }
                            Text(
                                text = supp.trim(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// Product deck recommendation carousel horizontal row
@Composable
fun ProductCarouselSection(
    viewModel: DermisViewModel,
    themeMode: ThemeMode,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    activeAnalysis: SkinAnalysisResult
) {
    val carouselIndex by viewModel.carouselIndex.collectAsStateWithLifecycle()

    // Filter relevant products for suitability
    val filteredProducts = remember(activeAnalysis.skinType) {
        val typeNorm = activeAnalysis.skinType.lowercase()
        SkincareProducts.filter {
            it.suitability.lowercase() == "all" || 
            typeNorm.contains(it.suitability.lowercase()) ||
            (it.suitability == "Acne-prone" && typeNorm.contains("acne")) ||
            (it.suitability == "Dry" && typeNorm.contains("dry")) ||
            (it.suitability == "Sensitive" && typeNorm.contains("sensitive"))
        }.ifEmpty { SkincareProducts }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "🛍️", fontSize = 16.sp)
                Text(
                    text = "Curation Carousel",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary
                )
            }

            // Arrow controls & pagination indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val prevIndex = (carouselIndex - 1 + filteredProducts.size) % filteredProducts.size
                        viewModel.setCarouselIndex(prevIndex)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIos,
                        contentDescription = "Previous slide",
                        tint = textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Bullet dots
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    filteredProducts.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .size(if (idx == carouselIndex) 8.dp else 4.dp)
                                .background(
                                    color = if (idx == carouselIndex) accentColor else textSecondary.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                        )
                    }
                }

                IconButton(
                    onClick = {
                        val nextIndex = (carouselIndex + 1) % filteredProducts.size
                        viewModel.setCarouselIndex(nextIndex)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForwardIos,
                        contentDescription = "Next slide",
                        tint = textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (filteredProducts.isNotEmpty()) {
            val activeProduct = filteredProducts.getOrNull(carouselIndex) ?: filteredProducts.first()

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF9F7) else Color(0xFF232329)
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Asset Thumbnail Container
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFDE6E0) else Color(0xFF1E1E24)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = activeProduct.emoji, fontSize = 48.sp)
                    }

                    // Right Description & Action
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = activeProduct.brand,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textSecondary
                                )
                                Text(
                                    text = activeProduct.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary
                                )
                            }
                            Text(
                                text = activeProduct.price,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }

                        Text(
                            text = activeProduct.description,
                            fontSize = 11.sp,
                            color = textSecondary,
                            lineHeight = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Highlight Tags
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            activeProduct.benefitTags.take(2).forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary
                                    )
                                }
                            }
                        }

                        // Action App Store Deep Link Button imitation
                        Button(
                            onClick = {
                                Toast.makeText(viewModel.getApplication(), "Successfully matched with active Pal product!", Toast.LENGTH_SHORT).show()
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF381C17) else Color.Black
                            ),
                            modifier = Modifier
                                .align(Alignment.End)
                                .height(26.dp)
                        ) {
                            Text(text = "View Product", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

// TAB 2: Companion Pals
@Composable
fun PalsTabContent(
    viewModel: DermisViewModel,
    themeMode: ThemeMode,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    activeAnalysis: SkinAnalysisResult?
) {
    val activeType = activeAnalysis?.skinType?.lowercase() ?: "normal"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "🙋 Meet Your Skincare Pals",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textPrimary
            )
            Text(
                text = "Interactive guides addressing specialized dermatological conditions",
                fontSize = 11.sp,
                color = textSecondary
            )
        }

        items(SkincarePals) { pal ->
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(accentColor.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = pal.emoji, fontSize = 24.sp)
                            }
                            Column {
                                Text(
                                    text = pal.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary
                                )
                                Text(
                                    text = pal.role,
                                    fontSize = 10.sp,
                                    color = textSecondary
                                )
                            }
                        }

                        // Tiny customized category identifier
                        Box(
                            modifier = Modifier
                                .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ACTIVE ADVISOR",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                    }

                    Text(
                        text = pal.description,
                        fontSize = 11.sp,
                        color = textSecondary,
                        fontStyle = FontStyle.Italic
                    )

                    // Target Advisory bubble based on diagnostic
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF7F5) else Color(0xFF1E1E24),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        val matchingAdvice = when {
                            activeType.contains("dry") -> pal.adviceForDry
                            activeType.contains("acne") || activeType.contains("oily") -> pal.adviceForAcne
                            activeType.contains("sensitive") || activeType.contains("red") -> pal.adviceForSensitive
                            else -> pal.adviceForNormal
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "📣 Chat with ${pal.name}:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Text(
                                text = matchingAdvice,
                                fontSize = 11.sp,
                                color = textPrimary,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Button(
                        onClick = {
                            Toast.makeText(viewModel.getApplication(), "Successfully enabled tracking with ${pal.name}!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF381C17) else Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        modifier = Modifier
                            .align(Alignment.End)
                            .height(28.dp)
                    ) {
                        Text(text = "Choose Pal", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// TAB 3: HEALTH DATA & MOCK PERFORMANCE GRAPH
@Composable
fun HealthTabContent(
    viewModel: DermisViewModel,
    themeMode: ThemeMode,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color,
    accentDark: Color
) {
    val trackerState by viewModel.todayTracker.collectAsStateWithLifecycle()
    val historyState by viewModel.analysisHistory.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "🥗 Daily Habits & Dermal Health Logs",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textPrimary
            )
            Text(
                text = "Track daily optimizations for complete biological wellness",
                fontSize = 11.sp,
                color = textSecondary
            )
        }

        // Daily Checklist Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📌 My Today's Wellness Checklist",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )

                    val checkItems = listOf(
                        Triple("sunscreen", "Applied Sunscreen SPF 50+ 🧴", trackerState.sunscreenTicked),
                        Triple("sleep", "Achieved 8 Hours Sound Sleep 🛌", trackerState.sleepTicked),
                        Triple("diet", "Optimized Dietary Pattern 🥦", trackerState.dietOptimized),
                        Triple("supplements", "Daily Supps/Vit D3 Zinc Ticked 💊", trackerState.supplementsTicked),
                        Triple("stress", "Deep Mindful Breathing 🧘", trackerState.stressManaged)
                    )

                    checkItems.forEach { (key, label, ticked) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (ticked) accentColor.copy(alpha = 0.1f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.toggleHabit(key) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .border(
                                        2.dp,
                                        if (ticked) accentColor else textSecondary,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .background(
                                        if (ticked) accentColor else Color.Transparent,
                                        RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (ticked) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Completed",
                                        tint = if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFF381C17) else Color.Black,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }

                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (ticked) FontWeight.Bold else FontWeight.Medium,
                                color = textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Dedicated Water Logging Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "💧 Cell Hydration Monitor",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )

                        Text(
                            text = "Logged Water Today: ${trackerState.waterMilliliters} ml / 2000 ml",
                            fontSize = 11.sp,
                            color = textSecondary,
                            fontWeight = FontWeight.Bold
                        )

                        // Progress indicator bar for cellular water levels
                        val ratio = (trackerState.waterMilliliters / 2000f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(10.dp)
                                .background(
                                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFFF0EC) else Color(0xFF232329),
                                    RoundedCornerShape(5.dp)
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(ratio)
                                    .background(Color(0xFF2196F3), RoundedCornerShape(5.dp))
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Incremental Adding Button
                        Button(
                            onClick = { viewModel.addWater() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2196F3),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text(text = "+250ml 🥛", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Reset
                        Text(
                            text = "Reset",
                            fontSize = 10.sp,
                            color = textSecondary,
                            modifier = Modifier
                                .clickable { viewModel.resetWater() }
                                .padding(4.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Dermal Health Performance tracking canvas chart
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "📈 Dermal Vitality Performance Log",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "Weekly tracking of Hydration & Barrier values",
                                fontSize = 10.sp,
                                color = textSecondary
                            )
                        }

                        // Legenda
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFF42A5F5), CircleShape)
                                )
                                Text(text = "Water", fontSize = 8.sp, color = textSecondary)
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFF66BB6A), CircleShape)
                                )
                                Text(text = "Barrier", fontSize = 8.sp, color = textSecondary)
                            }
                        }
                    }

                    // Draw Custom SVG Canvas Lines
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .padding(vertical = 10.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw basic grid lines & margins
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(0f, 0f),
                                end = Offset(w, 0f)
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(0f, h * 0.5f),
                                end = Offset(w, h * 0.5f)
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(0f, h),
                                end = Offset(w, h)
                            )

                            // Load records (or default list if empty history)
                            val records = historyState.take(5).reversed().ifEmpty {
                                listOf(
                                    SkinAnalysisResult(
                                        skinType = "Dry",
                                        skinTone = "Tone II",
                                        hydrationScore = 32,
                                        textureGrade = "C",
                                        barrierScore = 40,
                                        scannedNotes = "",
                                        foodsToOptimize = "",
                                        foodsToAvoid = "",
                                        supplements = ""
                                    ),
                                    SkinAnalysisResult(
                                        skinType = "Dry",
                                        skinTone = "Tone II",
                                        hydrationScore = 48,
                                        textureGrade = "B",
                                        barrierScore = 55,
                                        scannedNotes = "",
                                        foodsToOptimize = "",
                                        foodsToAvoid = "",
                                        supplements = ""
                                    ),
                                    SkinAnalysisResult(
                                        skinType = "Dry",
                                        skinTone = "Tone II",
                                        hydrationScore = 65,
                                        textureGrade = "A",
                                        barrierScore = 72,
                                        scannedNotes = "",
                                        foodsToOptimize = "",
                                        foodsToAvoid = "",
                                        supplements = ""
                                    )
                                )
                            }

                            if (records.size >= 2) {
                                val dx = w / (records.size - 1)

                                val hydPath = Path()
                                val barPath = Path()

                                records.forEachIndexed { index, rec ->
                                    val rx = index * dx
                                    val ryHyd = h - (rec.hydrationScore / 100f * h)
                                    val ryBar = h - (rec.barrierScore / 100f * h)

                                    if (index == 0) {
                                        hydPath.moveTo(rx, ryHyd)
                                        barPath.moveTo(rx, ryBar)
                                    } else {
                                        hydPath.lineTo(rx, ryHyd)
                                        barPath.lineTo(rx, ryBar)
                                    }

                                    // Draw node dots
                                    drawCircle(
                                        Color(0xFF42A5F5),
                                        radius = 6f,
                                        center = Offset(rx, ryHyd)
                                    )
                                    drawCircle(
                                        Color(0xFF66BB6A),
                                        radius = 6f,
                                        center = Offset(rx, ryBar)
                                    )
                                }

                                drawPath(
                                    path = hydPath,
                                    color = Color(0xFF42A5F5),
                                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                                )
                                drawPath(
                                    path = barPath,
                                    color = Color(0xFF66BB6A),
                                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }

                    Text(
                        text = "🏆 Daily hydration habits and balanced dietary compliance improve barrier layers in only 4 days of consistent tracking.",
                        fontSize = 10.sp,
                        color = accentColor,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// TAB 4: CONFIGURATION SETTINGS
@Composable
fun SettingsTabContent(
    viewModel: DermisViewModel,
    themeMode: ThemeMode,
    cardColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    accentColor: Color
) {
    val forceMock by viewModel.useMockAnalysis.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "⚙️ Central Configuration Hub",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textPrimary
            )
            Text(
                text = "Manage server connections, mock states, and local storage safety.",
                fontSize = 11.sp,
                color = textSecondary
            )
        }

        // Theme Toggle Row
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Dynamic Interface Theme",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = if (themeMode == ThemeMode.CUTE_LIGHT) "Minimal Cream mode active" else "Sleek Dark clinic mode active",
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }

                        Button(
                            onClick = { viewModel.toggleTheme() },
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text(text = "Toggle Theme", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.05f))

                    // Gemini Hardware API Connection verification
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gemini AI API Status",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Verified endpoint: generativelanguage.googleapis.com",
                                fontSize = 10.sp,
                                color = textSecondary
                            )
                            val loadedStateText = if (viewModel.isGeminiApiKeyConfigured) {
                                "Credential status: SECURED VIA CLOUD SECRETS"
                            } else {
                                "Credential status: NO KEY DETECTED - FALLBACK ACTIVE"
                            }
                            Text(
                                text = loadedStateText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (viewModel.isGeminiApiKeyConfigured) Color(0xFF1B5E20) else Color(0xFFD35400)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (viewModel.isGeminiApiKeyConfigured) Color(0xFFD5F5E3) else Color(
                                        0xFFFADBD8
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (viewModel.isGeminiApiKeyConfigured) "ONLINE" else "OFFLINE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (viewModel.isGeminiApiKeyConfigured) Color(0xFF196F3D) else Color(0xFF900C3F)
                            )
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.05f))

                    // Simulated Fallback bypass toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bypass Live API (Force Mock)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "Force immediate local mock engine for testing speed.",
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }

                        Switch(
                            checked = forceMock,
                            onCheckedChange = { viewModel.toggleForceMock() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accentColor
                            )
                        )
                    }
                }
            }
        }

        // Database action row
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (themeMode == ThemeMode.CUTE_LIGHT) Color(0xFFFAECED) else Color(0xFF2C2C35)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "💾 SQLite Database & Clear Records",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = "Permanently clear internal SQLite memory for skin diagnosis scans and daily tracking logs. Action is irreversible.",
                        fontSize = 11.sp,
                        color = textSecondary,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            viewModel.clearAllHistory()
                            Toast.makeText(context, "All historical database records cleared successfully!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350), contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "WIPE APPLICATION RECORDS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
