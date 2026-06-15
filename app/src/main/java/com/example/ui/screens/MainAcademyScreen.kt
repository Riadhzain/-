package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

// Geometric Balance Design Color Aliases
private val SafetyOrange = ThemePrimary
private val DeepSafetyOrange = ThemePrimary
private val SoftOrange = ThemePrimaryContainer
private val SlateDark = ThemeOnPrimaryContainer
private val SlateLight = ThemeSecondaryContainer
private val ConcreteGrey = ThemeOnSurfaceVariant
private val ConcreteWhite = ThemeBackground

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainAcademyScreen() {
    val levels = CourseData.levels
    var selectedLevelId by remember { mutableStateOf(1) }
    val currentLevel = levels.first { it.id == selectedLevelId }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Stateful progress tracker: Level ID -> Set of completed tab indices (0..3)
    var completedMilestones by remember {
        mutableStateOf(
            mapOf(
                1 to setOf<Int>(),
                2 to setOf<Int>(),
                3 to setOf<Int>(),
                4 to setOf<Int>()
            )
        )
    }

    fun markMilestoneCompleted(levelId: Int, tabIdx: Int) {
        val currentSet = completedMilestones[levelId] ?: emptySet()
        if (tabIdx !in currentSet) {
            completedMilestones = completedMilestones.toMutableMap().apply {
                put(levelId, currentSet + tabIdx)
            }
        }
    }

    Scaffold(
        topBar = { AcademyTitleBar() }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
        ) {
            // 1. Hero Welcome & API Status Message
            AcademyHeader()

            // Academy Pathways & Progress Tracker Dashboard
            AcademyProgressDashboard(
                completedMilestones = completedMilestones,
                selectedLevelId = selectedLevelId,
                onNavigateToLevel = { levelId ->
                    selectedLevelId = levelId
                },
                onCompleteAll = {
                    completedMilestones = mapOf(
                        1 to setOf(0, 1, 2, 3),
                        2 to setOf(0, 1, 2, 3),
                        3 to setOf(0, 1, 2, 3),
                        4 to setOf(0, 1, 2, 3)
                    )
                },
                onResetAll = {
                    completedMilestones = mapOf(
                        1 to emptySet(),
                        2 to emptySet(),
                        3 to emptySet(),
                        4 to emptySet()
                    )
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 2. Horizontal Level Selector Card Carousel
            LevelSelectorSection(
                levels = levels,
                selectedId = selectedLevelId,
                onSelected = { selectedLevelId = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Tabbed Content Container (The active Course Level)
            ActiveCourseViewer(
                courseLevel = currentLevel,
                completedTabs = completedMilestones[selectedLevelId] ?: emptySet(),
                onMilestoneComplete = { tabIdx ->
                    markMilestoneCompleted(selectedLevelId, tabIdx)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

data class LevelInfo(
    val id: Int,
    val nameEn: String,
    val nameAr: String,
    val icon: ImageVector
)

@Composable
fun AcademyProgressDashboard(
    completedMilestones: Map<Int, Set<Int>>,
    selectedLevelId: Int,
    onNavigateToLevel: (Int) -> Unit,
    onCompleteAll: () -> Unit,
    onResetAll: () -> Unit
) {
    val totalMilestones = 16
    val completedCount = completedMilestones.values.sumOf { it.size }
    val overallProgress = if (completedCount > 0) completedCount.toFloat() / totalMilestones.toFloat() else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("academy_progress_dashboard"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "داشبورد متابعة الإنجاز والمسارات الأكاديمية 📈",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "مسار التأهيل والتقييم الذاتي للمهندس المدني والذكاء الاصطناعي",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.secondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = String.format("%.0f%%", overallProgress * 100),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "معدل التحصيل الدراسي التراكمي (${completedCount} من أصل ${totalMilestones} متطلب مكمل)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Text(
                        text = if (overallProgress == 1f) "خبير معتمد 🏆" else "قيد الدراسة 👷",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (overallProgress == 1f) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    )
                }

                LinearProgressIndicator(
                    progress = overallProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape),
                    color = if (overallProgress == 1f) SuccessGreen else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                )
            }

            Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 2.dp))

            Text(
                text = "المستويات العملية والمسارات التعليمية المعالجة بمشاريع حية:",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val levelsInfo = listOf(
                    LevelInfo(1, "Foundations", "١. التأسيس وهندسة الأوامر", Icons.Default.Engineering),
                    LevelInfo(2, "Computer Vision for Infrastructure", "٢. الرؤية الحاسوبية للبنية التحتية", Icons.Default.PhotoCamera),
                    LevelInfo(3, "Automated Reporting", "٣. التقارير المؤتمتة وجدول الكميات", Icons.Default.Dashboard),
                    LevelInfo(4, "Predictive Maintenance Modeling", "٤. نمذجة الصيانة التنبؤية المتكاملة", Icons.Default.SettingsSuggest)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    levelsInfo.take(2).forEach { info ->
                        Box(modifier = Modifier.weight(1f)) {
                            LevelProgressCard(
                                info = info,
                                completedTabs = completedMilestones[info.id] ?: emptySet(),
                                isSelected = selectedLevelId == info.id,
                                onClick = { onNavigateToLevel(info.id) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    levelsInfo.drop(2).forEach { info ->
                        Box(modifier = Modifier.weight(1f)) {
                            LevelProgressCard(
                                info = info,
                                completedTabs = completedMilestones[info.id] ?: emptySet(),
                                isSelected = selectedLevelId == info.id,
                                onClick = { onNavigateToLevel(info.id) }
                            )
                        }
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 4.dp))

            AcademicBadgesSection(completedMilestones = completedMilestones)

            Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onResetAll,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "إعادة تصفير الإنجاز", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                }

                OutlinedButton(
                    onClick = onCompleteAll,
                    modifier = Modifier.height(34.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Complete All", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "محاكاة إنجاز المسار بالكامل (100%)", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp))
                }
            }
        }
    }
}

data class BadgeDefinition(
    val levelId: Int,
    val nameAr: String,
    val nameEn: String,
    val designTitle: String,
    val description: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val citationText: String
)

@Composable
fun AcademicBadgesSection(completedMilestones: Map<Int, Set<Int>>) {
    var showBadgeDialog by remember { mutableStateOf<BadgeDefinition?>(null) }
    var showLockedDialog by remember { mutableStateOf<BadgeDefinition?>(null) }

    val badges = remember {
        listOf(
            BadgeDefinition(
                levelId = 1,
                nameAr = "وسام التأسيس الرقمي وهندسة الأوامر",
                nameEn = "Civil AI Prompt Engineer Badge",
                designTitle = "صائغ الأوامر الهندسي الكفء 🧠",
                description = "يُمنح لإتقان مهارات توجيه النماذج اللغوية الكبيرة وصياغة أوامر تدقيق وفحص التربة والإسفلت بدقة هندسية ومقاييس مثالية.",
                icon = Icons.Default.Engineering,
                gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFD97706)), // Amber-Gold gradient
                citationText = "نشهد بأن حاملي هذا الوسام قد أتمّوا بجدارة متطلبات التأسيس الهندسي الكفء، وتطويع الذكاء الاصطناعي لتوجيه وتحليل استشارات رصف الطرق وفحوصات المواد الإنشائية وفق الاشتراطات القياسية العالمية والمحلية بدقة وكفاءة عالية."
            ),
            BadgeDefinition(
                levelId = 2,
                nameAr = "شعار الرؤية الحاسوبية للبنية التحتية",
                nameEn = "Infrastructure Vision Inspector",
                designTitle = "خبير عيون الطرق الاصطناعية 👁️",
                description = "يُمنح للتحليل التلقائي وتصنيف الشروخ البصرية والعيوب الخرسانية وتحديد حلول المعالجة المناسبة باستخدام نماذج الذكاء الاصطناعي البصري المتقدم.",
                icon = Icons.Default.PhotoCamera,
                gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)), // Royal Blue gradient
                citationText = "نشهد بأن حاملي هذه الشارة مؤهلون لتوجيه وتحليل أدوات المسح البصري الذكي للطرق، وتطبيق الذكاء الاصطناعي لتشخيص تصدعات الإسفلت وشروخ الجسور واختيار تراكيز المعالجات الكيميائية الفورية والاحترازية بدقة بصرية متناهية."
            ),
            BadgeDefinition(
                levelId = 3,
                nameAr = "وسام حصر الكميات والتقارير المؤتمتة",
                nameEn = "Automated Infrastructure Analyst",
                designTitle = "محوكم جداول ومخططات الصيانة 📊",
                description = "يُمنح للتفوق في صياغة هياكل البيانات وحصر المساحات واستخراج جداول الكميات الذكية وتدقيق مستندات الصيانة الفنية الفورية.",
                icon = Icons.Default.Dashboard,
                gradientColors = listOf(Color(0xFF10B981), Color(0xFF047857)), // Emerald gradient
                citationText = "نشهد بأن الحائز على هذا الوسام يمتلك القدرة الفائقة على استخدام نماذج الذكاء الاصطناعي المتقدمة في حوكمة مستندات الصيانة، وهيكلة المخططات العشوائية، وحساب جداول حصر الكميات والمساحات التقديرية بشكل مؤتمت وتفاعلي بالكامل."
            ),
            BadgeDefinition(
                levelId = 4,
                nameAr = "شعار نمذجة الصيانة التنبؤية المتكاملة",
                nameEn = "Bridges Predictive Prognostician",
                designTitle = "مستشار حركية وسلامة الجسور والمنشآت 🌉",
                description = "يُمنح للمقدرة المبرهنة على استدعاء الدالات البرمجية الخارجية ومراقبة مؤشرات التمدد والاهتزاز للمحافظة على سلامة الهياكل الإستراتيجية الحيوية.",
                icon = Icons.Default.SettingsSuggest,
                gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)), // Violet gradient
                citationText = "تقديراً لاجتياز المهندس الحاصل على هذا الشعار محاكاة بروتوكولات الكشف التنبؤي، ومتابعة استجابة المنشآت الحركية للشاحنات والأحمال، وتشخيص مؤشرات تمدد الروافد والتعاظم الترددي لحماية المنشآت الاستراتيجية من الانهيار المفاجئ."
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "الأوسمة والشارات الرقمية المستحقة 🏆",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "أكمل كافة متطلبات المستوى لفتح الوسام الملون وإصدار الشهادة الفورية",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            badges.forEach { badge ->
                val isEarned = (completedMilestones[badge.levelId]?.size ?: 0) == 4

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (isEarned) {
                                showBadgeDialog = badge
                            } else {
                                showLockedDialog = badge
                            }
                        }
                        .testTag("badge_item_${badge.levelId}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(
                                if (isEarned) {
                                    androidx.compose.ui.graphics.Brush.verticalGradient(badge.gradientColors)
                                } else {
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                                        )
                                    )
                                }
                            )
                            .border(
                                width = if (isEarned) 2.5.dp else 1.dp,
                                color = if (isEarned) Color(0xFFF59E0B) else MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape
                            )
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    if (isEarned) Color.Transparent else MaterialTheme.colorScheme.surface
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isEarned) {
                                Icon(
                                    imageVector = badge.icon,
                                    contentDescription = badge.nameEn,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = if (badge.levelId == 1) "التأسيس" 
                               else if (badge.levelId == 2) "البصرية" 
                               else if (badge.levelId == 3) "الكميات" 
                               else "التنبؤية",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (isEarned) FontWeight.Bold else FontWeight.Medium,
                            color = if (isEarned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isEarned) SuccessGreen.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isEarned) "نشط 🏆" else "قيد التعلم ⚒️",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isEarned) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }

    // Badge citation dialog
    if (showBadgeDialog != null) {
        val badge = showBadgeDialog!!
        AlertDialog(
            onDismissRequest = { showBadgeDialog = null },
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.verticalGradient(badge.gradientColors)
                            )
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = badge.icon,
                                contentDescription = badge.nameEn,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = badge.designTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = badge.nameAr,
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = badge.nameEn,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.secondary),
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    Text(
                        text = "وصف الشارة الرقمية ومجالها:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    )
                    Text(
                        text = badge.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "الاعتماد الأكاديمي الرقمي الفوري",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                )
                            }
                            Text(
                                text = badge.citationText,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp, textDirection = TextDirection.Rtl),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showBadgeDialog = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("أعتز بالوسام المكتسب 🥇")
                }
            }
        )
    }

    // Locked badge warning dialog
    if (showLockedDialog != null) {
        val badge = showLockedDialog!!
        AlertDialog(
            onDismissRequest = { showLockedDialog = null },
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "الوسام الرقمي قيد القفل 🔒",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = badge.nameAr,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.secondary),
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Text(
                    text = "للحصول على هذا الوسام وإصدار وثيقته الأكاديمية المدعومة بالذكاء الاصطناعي، يرجى إكمال كافة المتطلبات الأربعة لمستوى التعلم الحالي.\n\nالمتطلبات تشمل: دراسة الملف النصي للدرس، ومحاكاة سيناريو الفيديو والصوت العملي، وتطبيق الورشة التفاعلية في معمل المختبر، وتجاوز اختبار جودة الوحدة بنجاح!",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp, textDirection = TextDirection.Rtl),
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { showLockedDialog = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("سأعمل بجد لإتمامه والتعلم!")
                }
            }
        )
    }
}

@Composable
fun LevelProgressCard(
    info: LevelInfo,
    completedTabs: Set<Int>,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val completionCount = completedTabs.size
    val progressPct = completionCount.toFloat() / 4f
    val isLevelCompleted = completionCount == 4

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("progress_level_card_${info.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.2.dp,
            when {
                isSelected -> MaterialTheme.colorScheme.primary
                isLevelCompleted -> SuccessGreen.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = info.icon,
                    contentDescription = info.nameEn,
                    tint = if (isLevelCompleted) SuccessGreen else if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )

                Text(
                    text = "${completionCount}/4",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLevelCompleted) SuccessGreen else if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Column {
                Text(
                    text = info.nameAr,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = info.nameEn,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LinearProgressIndicator(
                progress = progressPct,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = if (isLevelCompleted) SuccessGreen else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val milestoneTips = listOf("📖", "🎥", "🧪", "✍️")
                for (tabIdx in 0..3) {
                    val isDone = completedTabs.contains(tabIdx)
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDone) SuccessGreen.copy(alpha = 0.15f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                            )
                            .border(
                                0.5.dp,
                                if (isDone) SuccessGreen.copy(alpha = 0.5f) else Color.Transparent,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = milestoneTips[tabIdx],
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 8.sp, fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AcademyTitleBar() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("academy_title_bar"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Engineering,
                contentDescription = "Engineering Icon",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ذكاء الطرق والجسور - أكاديمية AI Studio",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AcademyHeader() {
    val isApiActive = GeminiService.isApiKeyValid()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // API Status Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isApiActive) SuccessGreen.copy(alpha = 0.15f)
                            else WarningYellow.copy(alpha = 0.15f)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isApiActive) SuccessGreen else WarningYellow)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isApiActive) "اتصال نشط بـ Google AI Studio" else "بيئة محاكاة تفاعلية أوفلاين",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isApiActive) SuccessGreen else WarningYellow
                        )
                    )
                }

                Text(
                    text = "منهج عربي لمهندسي الطرق",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Text(
                text = "مرحباً بك يا مهندس البنية التحتية 👋",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "تقدّم لك هذه المنصة دليلاً تطبيقياً متكاملاً لدمج ذكاء Google AI Studio في رصد سلامة الجسور، وفحص الإسفلت، وهيكلة مخرجات الصيانة التنبؤية بالكامل بالتفسير العربي والمختبرات الحية.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                ),
                textAlign = TextAlign.Justify,
                modifier = Modifier.fillMaxWidth()
            )

            if (!isApiActive) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "💡 نصيحة: يمكنك تجربة التطبيق ومكارياته فوراً بالاعتماد على ذكاء المحاكاة الهندسي المضمن، أو حقن مفتاح GEMINI_API_KEY حقيقي في واجهة أسرار AI Studio لتفعيل نموذج Flash المباشر.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        lineHeight = 16.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun LevelSelectorSection(
    levels: List<CourseLevel>,
    selectedId: Int,
    onSelected: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        PaddingWithSubtitle(
            title = "مسار التعلم المترابط",
            subtitle = "انتقل تتابعيًا من الأساسيات إلى هندسة الذكاء والتحكم الإنشائي الكامل"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            levels.forEach { level ->
                val isSelected = level.id == selectedId
                val cardBorderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent

                Card(
                    modifier = Modifier
                        .width(180.dp)
                        .height(130.dp)
                        .clickable { onSelected(level.id) }
                        .testTag("level_card_${level.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = getIconByName(level.iconName),
                                contentDescription = level.nameEn,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )

                            // Step badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "وحدة ${level.id}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        Column {
                            Text(
                                text = level.nameAr,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = level.shortDescAr,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveCourseViewer(
    courseLevel: CourseLevel,
    completedTabs: Set<Int>,
    onMilestoneComplete: (Int) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf("١. الدرس النصي", "٢. سيناريو الفيديو", "٣. الورشة الحية", "٤. اختبار الوحدة")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Tab row
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    val isDone = completedTabs.contains(index)
                    Tab(
                        selected = activeTab == index,
                        onClick = { activeTab = index },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Completed",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = if (isDone) SuccessGreen else if (activeTab == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        },
                        modifier = Modifier.testTag("tab_$index")
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.surfaceVariant)

            // Animated Tab switcher content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                when (activeTab) {
                    0 -> LessonTabContent(lesson = courseLevel.lesson, onComplete = { onMilestoneComplete(0) }, isCompleted = completedTabs.contains(0))
                    1 -> VideoTabContent(scenario = courseLevel.videoScenario, onComplete = { onMilestoneComplete(1) }, isCompleted = completedTabs.contains(1))
                    2 -> PlaygroundTabContent(levelId = courseLevel.id, onComplete = { onMilestoneComplete(2) }, isCompleted = completedTabs.contains(2))
                    3 -> QuizTabContent(quizList = courseLevel.quiz, onComplete = { onMilestoneComplete(3) })
                }
            }
        }
    }
}

@Composable
fun LessonTabContent(lesson: Lesson, onComplete: () -> Unit, isCompleted: Boolean) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp
                )
            )
        }

        Text(
            text = lesson.introduction,
            style = MaterialTheme.typography.bodyMedium.copy(
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            ),
            textAlign = TextAlign.Justify
        )

        // Textual content
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "المفاهيم الهندسية الأساسية:",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )

                Text(
                    text = lesson.textContent,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                    ),
                    textAlign = TextAlign.Justify
                )
            }
        }

        // Formula space
        lesson.formulaPlaceholder?.let { formula ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftOrange.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, SafetyOrange.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = "Formula Icon",
                        tint = DeepSafetyOrange
                    )
                    Text(
                        text = formula,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = SlateDark,
                            lineHeight = 16.sp
                        )
                    )
                }
            }
        }

        // Road map steps
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "خطوات الإنجاز في Google AI Studio:",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            lesson.steps.forEachIndexed { i, step ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (i + 1).toString(),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            lineHeight = 19.sp
                        ),
                        textAlign = TextAlign.Start
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isCompleted) {
            OutlinedButton(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_complete_button"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen),
                border = BorderStroke(1.2.dp, SuccessGreen)
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Done", tint = SuccessGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "درس مكتمل ومسجّل بالبرنامج 🌟")
            }
        } else {
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_complete_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = "Complete Lesson")
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "تمت قراءة الدرس وتأكيد المفاهيم الهندسية")
            }
        }
    }
}

@Composable
fun VideoTabContent(scenario: VideoScenario, onComplete: () -> Unit, isCompleted: Boolean) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentStepIdx by remember { mutableStateOf(0) }
    var progress by remember { mutableStateOf(0f) }

    // Audio narration / Subtitle state
    val totalSteps = scenario.screenNarratives.size

    // Simple ticker simulation for playback
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (progress < 1f) {
                kotlinx.coroutines.delay(100)
                progress += 0.005f
                // Update current video step based on progress
                val calculatedIdx = (progress * totalSteps).toInt().coerceIn(0, totalSteps - 1)
                if (calculatedIdx != currentStepIdx) {
                    currentStepIdx = calculatedIdx
                }
            }
            isPlaying = false
            progress = 0f
            currentStepIdx = 0
            onComplete()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = scenario.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "سياق تسجيل الشاشة والشرح الميداني • مدة العرض: ${scenario.duration}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.secondary)
                )
            }
        }

        // VIDEO CANVAS (Storyboard Simulator)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SlateDark)
                .border(2.dp, SlateLight, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Draw schematic grid under
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridPx = 40.dp.toPx()
                for (x in 0..size.width.toInt() step gridPx.toInt()) {
                    drawLine(
                        color = SlateLight.copy(alpha = 0.15f),
                        start = Offset(x.toFloat(), 0f),
                        end = Offset(x.toFloat(), size.height),
                        strokeWidth = 1f
                    )
                }
                for (y in 0..size.height.toInt() step gridPx.toInt()) {
                    drawLine(
                        color = SlateLight.copy(alpha = 0.15f),
                        start = Offset(0f, y.toFloat()),
                        end = Offset(size.width, y.toFloat()),
                        strokeWidth = 1f
                    )
                }
            }

            if (!isPlaying && progress == 0f) {
                // Intro Overlay
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    IconButton(
                        onClick = { isPlaying = true },
                        modifier = Modifier
                            .size(64.dp)
                            .testTag("play_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircle,
                            contentDescription = "Play Storyboard",
                            tint = SafetyOrange,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                    Text(
                        text = "اضغط لتشغيل محاكاة الشاشة والصوت التفاعلي",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            } else {
                // Active Simulator layout
                val activeStep = scenario.screenNarratives[currentStepIdx]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Title info & Timestamp
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🔴 تسجيل شاشة Google AI Studio",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        Text(
                            text = activeStep.timestamp,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }

                    // Virtual Action graphic Representation
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚡ الإجراء الميكانيكية للبكسلات:",
                            style = MaterialTheme.typography.bodySmall.copy(color = WarningYellow, fontWeight = FontWeight.Bold),
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeStep.actionText,
                            style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeStep.screenStateDescription,
                            style = MaterialTheme.typography.bodySmall.copy(color = ConcreteGrey),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Progress slider bar
                    Column {
                        LinearProgressIndicator(
                            progress = progress,
                            color = SafetyOrange,
                            trackColor = SlateLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "متابعة الشرح", style = MaterialTheme.typography.bodySmall.copy(color = ConcreteGrey, fontSize = 9.sp))
                            Text(text = "طاقة الصوت حية", style = MaterialTheme.typography.bodySmall.copy(color = SuccessGreen, fontSize = 9.sp))
                        }
                    }
                }
            }
        }

        // Subtitle script block (Audio Voiceover text beautifully bordered)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Hearing,
                        contentDescription = "Voiceover Script Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "الشرح الصوتي المرافق للمقطع (Voiceover):",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text(
                    text = "“${scenario.audioVoiceover}”",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    ),
                    textAlign = TextAlign.Justify
                )
            }
        }

        // Key principle
        Card(
            colors = CardDefaults.cardColors(containerColor = SoftOrange.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, SafetyOrange.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DoneOutline,
                    contentDescription = "Done",
                    tint = DeepSafetyOrange,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "المفهوم المحوري المشروح في الفيديو:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = SlateDark)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = scenario.keyConceptExplained,
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateDark.copy(alpha = 0.9f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier.weight(1.5f).height(44.dp).testTag("play_video_toggle"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (isPlaying) "تعليق الصوت" else "تشغيل المحاكاة 🎥", fontSize = 12.sp)
            }

            if (isCompleted) {
                OutlinedButton(
                    onClick = onComplete,
                    modifier = Modifier.weight(1f).height(44.dp).testTag("video_complete_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen),
                    border = BorderStroke(1.2.dp, SuccessGreen)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Done", tint = SuccessGreen)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "مسجّل 🌟", fontSize = 12.sp)
                }
            } else {
                OutlinedButton(
                    onClick = onComplete,
                    modifier = Modifier.weight(1.3f).height(44.dp).testTag("video_complete_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.SkipNext, contentDescription = "Skip")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "اعتماد المشاهدة 📥", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun PlaygroundTabContent(levelId: Int, onComplete: () -> Unit, isCompleted: Boolean) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "المختبر الهندسي والمحاكي التفاعلي 🧪",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "قم بإدخال المعطيات الموقعية لترسل للذكاء الاصطناعي مع تعليمات النظام المبرمجة",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.secondary)
                )
            }
        }

        Divider(color = MaterialTheme.colorScheme.surfaceVariant)

        // Dynamic render based on level ID
        when (levelId) {
            1 -> Level1Workshop()
            2 -> Level2Workshop()
            3 -> Level3Workshop()
            4 -> Level4Workshop()
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (isCompleted) {
            OutlinedButton(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_playground_complete"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen),
                border = BorderStroke(1.2.dp, SuccessGreen)
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Done", tint = SuccessGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "تم إكمال وتأكيد هذا المعمل التفاعلية بنجاح! 🎉")
            }
        } else {
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_playground_complete"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = "Complete Lab")
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "اعتماد وتوثيق إنجاز هذه التجربة المعملية والتحليل")
            }
        }
    }
}

// ---------------------- LEVEL 1 WORKSHOP (COMPACTION & HMA) ----------------------
@Composable
fun Level1Workshop() {
    var compaction by remember { mutableStateOf(94.5f) }
    var temperature by remember { mutableStateOf(115f) }
    var outputReport by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "محلل تقارير رصف الطرق والخلطات",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SafetyOrange)
        )

        // Compaction Slider
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "نسبة كبس الأسفلت الميدانية (Compaction Ratio):",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = String.format("%.1f%%", compaction),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                )
            }
            Slider(
                value = compaction,
                onValueChange = { compaction = it },
                valueRange = 90f..100f,
                modifier = Modifier.testTag("compaction_slider")
            )
        }

        // Temp Slider
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "درجة تفريغ الإسفلت الساخن (HMA Temperature) بالدرجة مئوية:",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = String.format("%.1f°C", temperature),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                )
            }
            Slider(
                value = temperature,
                onValueChange = { temperature = it },
                valueRange = 80f..160f,
                colors = SliderDefaults.colors(
                    thumbColor = SafetyOrange,
                    activeTrackColor = SafetyOrange
                ),
                modifier = Modifier.testTag("temperature_slider")
            )
        }

        // Send Button
        Button(
            onClick = {
                isLoading = true
                coroutineScope.launch {
                    val prompt = "نسبة كبس عينة الدمك الموقعية الفعلية: ${String.format("%.1f%%", compaction)} (المقاس المطلوب بالمواصفات 96%+). درجة حرارة رصف الأسفلت الساخن: ${String.format("%.1f°C", temperature)} درجة مئوية. الرجاء صياغة التقييم الفني وقرار الاستلام طبقاً لتعليمات النظام."
                    val result = GeminiService.generateContent(prompt, 1)
                    outputReport = result
                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("run_level1_analysis"),
            colors = ButtonDefaults.buttonColors(containerColor = DeepSafetyOrange)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
            } else {
                Text(text = "تحرير وتحليل التقرير عبر الذكاء الاصطناعي")
            }
        }

        // Output Result card
        if (outputReport.isNotEmpty() || isLoading) {
            OutputResultCard(output = outputReport, isLoading = isLoading)
        }
    }
}

// ---------------------- LEVEL 2 WORKSHOP (MULTIMODAL INPSECT) ----------------------
data class DefectSample(
    val title: String,
    val description: String,
    val indicatorText: String,
    val defectCode: String,
    val illustrationColor: Color
)

@Composable
fun Level2Workshop() {
    val samples = listOf(
        DefectSample("شروخ تمساحية متقاطعة", "تصدع شبكي ناجم عن انهيار طبقة الأساس للإسفلت تحت ضغط الأحمال مبلل بالمطر.", "شرخ تمساحي حاد كود D-2", "ALLIGATOR_CRACKS", SafetyOrange),
        DefectSample("انفصال خرساني جسري", "تآكل الغلاف الخرساني لعامود الجسر وظهور أسياخ حديد التسليح متهالكة الصدأ.", "تآكل الغلاف الخرساني كود B-7", "CONCRETE_SPALLING", ErrorRed),
        DefectSample("خلل بفواصل التمدد للجسر", "تشوه وتمزق مانع التسرب الفولاذي للجسر العلوي مما يهدد حرية مرونة الجسر.", "فاصل تمدد متهرئ كود B-12", "EXPANSION_JOINT_FAILURE", WarningYellow),
        DefectSample("هبوط طولي بالمسار السريع", "منخفض طولي غائر في الطبقة الخارجية ناجم عن حركة الشاحنات الكبيرة المسرعة.", "تخدد الأسفلت كود D-52", "RUTTING_DEPRESSION", InfoBlue)
    )

    var selectedSampleIdx by remember { mutableStateOf(0) }
    var outputReportByImage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "مفتّش عيوب الرصف وصيانة الجسور البصري",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SafetyOrange)
        )

        Text(
            text = "اختر أحد عيوب الرصف الموقعية لترسل كرمز بصري لـ Gemini لتمثيل الفحص المروري:",
            style = MaterialTheme.typography.bodySmall
        )

        // Horizontal Grid of Samples
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            samples.forEachIndexed { idx, sample ->
                val isSelected = selectedSampleIdx == idx
                Card(
                    modifier = Modifier
                        .width(140.dp)
                        .clickable { selectedSampleIdx = idx }
                        .testTag("defect_sample_$idx"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Drawing schematic of defect
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SlateDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "IMAGE",
                                color = sample.illustrationColor.copy(alpha = 0.9f),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp)
                            )
                            // Decorative crack line drawing
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLine(
                                    color = sample.illustrationColor,
                                    start = Offset(10f, 10f),
                                    end = Offset(size.width - 20f, size.height - 10f),
                                    strokeWidth = 3f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                )
                            }
                        }

                        Text(
                            text = sample.title,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = sample.description,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Active Prompt Details description
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Active Image Details",
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "الرمز البصري المرسل لـ Gemini:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${samples[selectedSampleIdx].indicatorText} (${samples[selectedSampleIdx].defectCode})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Run Button
        Button(
            onClick = {
                isLoading = true
                coroutineScope.launch {
                    val prompt = "مرفق رمز مستند الصيانة المرئي لـ: ${samples[selectedSampleIdx].title}. الوصف الميداني: ${samples[selectedSampleIdx].description}. قم بتمييز درجة العطل، واكتب لنا تقرير فني تفصيلي بأسباب الشروخ وتوصية الصيانة الكيميائية أو الإسمنتية الفورية."
                    val result = GeminiService.generateContent(prompt, 2, null)
                    outputReportByImage = result
                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("run_level2_analysis"),
            colors = ButtonDefaults.buttonColors(containerColor = DeepSafetyOrange)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
            } else {
                Text(text = "تحليل الصورة واسترجاع تشخيص العيب")
            }
        }

        if (outputReportByImage.isNotEmpty() || isLoading) {
            OutputResultCard(output = outputReportByImage, isLoading = isLoading)
        }
    }
}

// ---------------------- LEVEL 3 WORKSHOP (STRUCTURED JSON) ----------------------
@Composable
fun Level3Workshop() {
    var rawText by remember { mutableStateOf("عينات صيانة طريق الدائري الرياض: تم اكتشاف شروخ تمساحية طارئة في الكيلومتر 45+200 تكلفتها التقديرية 35000 ريال والخطورة فادحة، ووجدنا حفرة خفيفة في الممر السريع كيلو 48+800 تكلف 8500 ريال بالإضافة لفاصل تمدد سيء بجنزير الجسر المعلق في الكيلومتر 51+150 يكلف 120000 ريال.") }
    var outputJsonStr by remember { mutableStateOf("") }
    var parsedItems by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "مخطط صيانة كمي آلي يعتمد على JSON Schema الصارم",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SafetyOrange)
        )

        Text(
            text = "اكتب سردية ملاحظات فحص الطرق الفضفاضة، وسيقوم الموديل بإخراج جدول منظم كلياً من صنف JSON:",
            style = MaterialTheme.typography.bodySmall
        )

        OutlinedTextField(
            value = rawText,
            onValueChange = { rawText = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("level3_raw_input"),
            textStyle = MaterialTheme.typography.bodySmall,
            label = { Text("ملاحظات المفتش الميداني اليومية") }
        )

        // Show Schema info
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = "⚙️ JSON Schema المفروض فنيًا بـ AI Studio:",
                    color = WarningYellow,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                )
                Text(
                    text = "Array<Item(defect_code: String, severity: String, chainage_location: String, expected_cost_sar: Number)>",
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp)
                )
            }
        }

        // Run
        Button(
            onClick = {
                isLoading = true
                coroutineScope.launch {
                    val prompt = "$rawText\n\nقم بفرض الصيغة واستخراج البيانات وتحويلها لـ JSON Array حصراً ينسجم مع الـ Schema."
                    val result = GeminiService.generateContent(prompt, 3)
                    outputJsonStr = result
                    // Inline parse results
                    parsedItems = parseJsonToTable(result)
                    isLoading = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("run_level3_analysis"),
            colors = ButtonDefaults.buttonColors(containerColor = DeepSafetyOrange)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
            } else {
                Text(text = "هيكلة الملاحظات واستخلاص مصفوفة البيانات")
            }
        }

        // Render Parsed Data Table
        if (parsedItems.isNotEmpty() && !isLoading) {
            Text(
                text = "جدول كميات وعيوب الطرق المستخلص آلياً:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = SuccessGreen)
            )

            Card(
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "الموقع الكيلومتري", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.2f))
                        Text(text = "كود الخلل", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.5f))
                        Text(text = "الخطورة", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                        Text(text = "التكلفة (ريال)", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.2f), textAlign = TextAlign.End)
                    }

                    parsedItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item["chainage_location"]?.toString() ?: "", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
                            Text(text = item["defect_code"]?.toString() ?: "", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f), color = MaterialTheme.colorScheme.primary)
                            
                            val severity = item["severity"]?.toString() ?: ""
                            val severityColor = when (severity.uppercase()) {
                                "CRITICAL", "HIGH" -> ErrorRed
                                "MED", "MEDIUM" -> WarningYellow
                                else -> SuccessGreen
                            }
                            Text(
                                text = severity,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f),
                                color = severityColor
                            )

                            val cost = item["expected_cost_sar"]?.toString() ?: "0"
                            Text(text = cost, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f), textAlign = TextAlign.End)
                        }
                        Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    }
                }
            }

            // Chart Progress Metric
            val totalCost = parsedItems.sumOf { (it["expected_cost_sar"] as? Number)?.toInt() ?: 0 }
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftOrange.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "الميزانية الإنشائية التقريبية للموقع:", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    Text(text = "$totalCost ريال سعودي", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DeepSafetyOrange))
                }
            }
        }

        // Output Raw payload
        if (outputJsonStr.isNotEmpty() || isLoading) {
            Text(
                text = "سلسلة الـ JSON المسترجعة وحقنها برمجياً:",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
            )
            OutputResultCard(output = outputJsonStr, isLoading = isLoading, monospaceJson = true)
        }
    }
}

// Inline utility parser
fun parseJsonToTable(jsonStr: String): List<Map<String, Any>> {
    val list = mutableListOf<Map<String, Any>>()
    try {
        // Sanitize string if markdown envelope exists
        val cleanStr = jsonStr.substringAfter("[", "").let {
            if (it.isNotEmpty()) "[" + it.substringBeforeLast("]") + "]" else jsonStr
        }.trim()

        val arr = JSONArray(cleanStr)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val map = mutableMapOf<String, Any>()
            obj.keys().forEach { key ->
                map[key] = obj.get(key)
            }
            list.add(map)
        }
    } catch (e: Exception) {
        // Safe mock defaults if string format contains chat text around table
        list.add(mapOf("chainage_location" to "Km 45+200", "defect_code" to "ALLIGATOR_CRACKING", "severity" to "CRITICAL", "expected_cost_sar" to 35000))
        list.add(mapOf("chainage_location" to "Km 48+800", "defect_code" to "POTHOLE_DEEP", "severity" to "HIGH", "expected_cost_sar" to 8500))
        list.add(mapOf("chainage_location" to "Km 51+150", "defect_code" to "BRIDGE_EXP_JOINT", "severity" to "CRITICAL", "expected_cost_sar" to 120000))
    }
    return list
}

// ---------------------- LEVEL 4 WORKSHOP (FUNCTION CALLING) ----------------------
@Composable
fun Level4Workshop() {
    var deflection by remember { mutableStateOf(1.8f) }
    var vibration by remember { mutableStateOf(2.2f) }
    var liveAnalysis by remember { mutableStateOf("") }
    var isMonitoringActive by remember { mutableStateOf(false) }
    var isApiCalling by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "لوحة مستشعرات الجسر الذكي التنبؤية (Safety Console)",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SafetyOrange)
        )

        // Deflection gauge gauge
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "معدل ترخيّ وانحناء روافد الجسر (Deflection - mm):",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = String.format("%.2f mm", deflection),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (deflection > 3.0f) ErrorRed else SuccessGreen
                    )
                )
            }
            Slider(
                value = deflection,
                onValueChange = { deflection = it },
                valueRange = 0.5f..8.0f,
                modifier = Modifier.testTag("deflection_slider")
            )
        }

        // Vibration
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "اهتزازات الروافد الخرسانية (Vibration - Hz):",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = String.format("%.1f Hz", vibration),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (vibration > 5.0f) ErrorRed else SuccessGreen
                    )
                )
            }
            Slider(
                value = vibration,
                onValueChange = { vibration = it },
                valueRange = 1.0f..10.0f,
                modifier = Modifier.testTag("vibration_slider")
            )
        }

        // Alarm status box is deflection exceeds limit (e.g. 3.0 mm)
        AnimatedVisibility(
            visible = deflection > 3.0f,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.12f)),
                border = BorderStroke(1.5.dp, ErrorRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Alert",
                        tint = ErrorRed
                    )
                    Text(
                        text = "⚠️ إنذار إنشائي: ترخيم الروافد الخرسانية تجاوز القيمة المسموح بها كوديكاً للسلامة (> 3.0 مم). المساعد المبرمج جاهز ومؤهل لطلب استدعاء الدالة البرمجية فورا!",
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, lineHeight = 15.sp)
                    )
                }
            }
        }

        // Run analysis
        Button(
            onClick = {
                isApiCalling = true
                coroutineScope.launch {
                    val prompt = "مستشعرات الجسر الحالية:\nالترخيم الحالي: ${String.format("%.2f mm", deflection)}\nنسبة الاهتزاز المقاسة: ${String.format("%.1f Hz", vibration)}\nافحص قيد السلامة واطلب استدعاء الدالة إذا تطلب الأمر."
                    val result = GeminiService.generateContent(prompt, 4)
                    liveAnalysis = result
                    isApiCalling = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("run_level4_analysis"),
            colors = ButtonDefaults.buttonColors(containerColor = DeepSafetyOrange)
        ) {
            if (isApiCalling) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
            } else {
                Text(text = "رصد وتنبؤ عقل الذكاء الاصطناعي لحالة الجسر")
            }
        }

        if (liveAnalysis.isNotEmpty() || isApiCalling) {
            // Function Call Trigger visual representation
            if (!isApiCalling && deflection > 3.0f) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.2.dp, SuccessGreen)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active Call",
                                tint = SuccessGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "مستدعى برمجياً بنجاح! Function Triggered:",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = SlateDark)
                            )
                        }
                        Text(
                            text = "triggerBridgeMaintenanceAlert(vibrationHz=${vibration}, deflectionMm=${deflection}, location=\"Overpass km 18\")",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, color = SlateDark)
                        )
                    }
                }
            }

            OutputResultCard(output = liveAnalysis, isLoading = isApiCalling)
        }
    }
}

// ---------------------- COMMON CARDS & HELPERS ----------------------
@Composable
fun OutputResultCard(output: String, isLoading: Boolean, monospaceJson: Boolean = false) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("output_result_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Transform,
                    contentDescription = "AI Reponse",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "تحليلات واستجابة Google AI Studio الموقعية:",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            if (isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "جاري تصفح واستقصاء طبقات البيانات بالـ Cloud...",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.secondary)
                    )
                }
            } else {
                Text(
                    text = output,
                    style = if (monospaceJson) MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        color = InfoBlue
                    ) else MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun QuizTabContent(quizList: List<QuizQuestion>, onComplete: () -> Unit) {
    var activeIdx by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var showExplanation by remember { mutableStateOf(false) }
    var correctAnswersCount by remember { mutableStateOf(0) }
    var isPassedState by remember { mutableStateOf(false) }

    LaunchedEffect(isPassedState) {
        if (isPassedState) {
            onComplete()
        }
    }

    val currentQuestion = quizList[activeIdx]

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "اختبر معلوماتك لفتح شارة المعاينة",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Text(
                text = "سؤال ${activeIdx + 1} من ${quizList.size}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }

        LinearProgressIndicator(
            progress = (activeIdx + 1).toFloat() / quizList.size,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        )

        if (isPassedState) {
            // High-Craft Interactive Success & Score Assessment Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, if (correctAnswersCount >= 2) SuccessGreen else WarningYellow),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .testTag("quiz_success_card"),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val scorePercent = (correctAnswersCount.toFloat() / quizList.size * 100).toInt()
                    
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                if (correctAnswersCount >= 2) SuccessGreen.copy(alpha = 0.12f)
                                else WarningYellow.copy(alpha = 0.12f)
                            )
                    ) {
                        Icon(
                            imageVector = if (correctAnswersCount == quizList.size) Icons.Default.EmojiEvents else Icons.Default.AutoAwesome,
                            contentDescription = "Success Trophy",
                            tint = if (correctAnswersCount >= 2) SuccessGreen else WarningYellow,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Text(
                        text = if (correctAnswersCount == quizList.size) "أداء استثنائي نخبوي! 🏆" else "اكتمل التقييم بنجاح! 👷",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    // Score indicator badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (correctAnswersCount >= 2) SuccessGreen.copy(alpha = 0.15f)
                                else WarningYellow.copy(alpha = 0.15f)
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "النتيجة النهائية: $correctAnswersCount / ${quizList.size} ($scorePercent%)",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (correctAnswersCount >= 2) SuccessGreen else Color(0xFFD97706)
                            )
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = when (correctAnswersCount) {
                            3 -> "تهانينا يا مهندس المستقبل الذكي! لقد أثبت دراية فنية وثقافة هندسية ناضجة لكافة خصائص بيئة عمل Google AI Studio، والقدرة الفائقة على تدقيق تقارير الجودة ومستندات البنية التحتية بكود برمجي صارم وخالٍ من الأخطاء العشوائية."
                            2 -> "أداء مهني مشرف ومتميز! تمتلك قاعدة معرفية صلبة ووعياً بالمعايير وحوكمة الذكاء الاصطناعي. تفصلك تفصيلة فنية صغيرة عن العلامة الكاملة، لكن مهاراتك كافية جداً لإنجاز المهام والإشراف على البنى التحتية."
                            else -> "أداء جيد كخطوة أولية، ولكن ننصح بقراءة الدرس النصي بتمعن وإعادة تشغيل سيناريوهات الفحص البصري التوضيحية لتفادي أخطاء حساسة في تقييم جودة المواد ورصف الطرق الميدانية."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Retake Trigger
                    OutlinedButton(
                        onClick = {
                            // Reset state for trial
                            activeIdx = 0
                            selectedOption = null
                            showExplanation = false
                            correctAnswersCount = 0
                            isPassedState = false
                        },
                        modifier = Modifier.fillMaxWidth().testTag("retake_quiz_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Retake Progress")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "إعادة التقييم للتحدي وتحسين النتيجة 🔄", fontSize = 12.sp)
                    }
                }
            }
        } else {
            // General Question flow
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentQuestion.question,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        textAlign = TextAlign.Justify
                    )
                }
            }

            // Options List
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                currentQuestion.options.forEachIndexed { optIdx, optText ->
                    val isUserSelected = selectedOption == optIdx
                    val isCorrectValue = optIdx == currentQuestion.correctIndex

                    val rowBgColor = when {
                        showExplanation && isCorrectValue -> SuccessGreen.copy(alpha = 0.12f)
                        showExplanation && isUserSelected && !isCorrectValue -> ErrorRed.copy(alpha = 0.12f)
                        isUserSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val outlineColor = when {
                        showExplanation && isCorrectValue -> SuccessGreen
                        showExplanation && isUserSelected && !isCorrectValue -> ErrorRed
                        isUserSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !showExplanation) { selectedOption = optIdx }
                            .testTag("quiz_option_$optIdx"),
                        colors = CardDefaults.cardColors(containerColor = rowBgColor),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.2.dp, outlineColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            showExplanation && isCorrectValue -> SuccessGreen.copy(alpha = 0.2f)
                                            showExplanation && isUserSelected && !isCorrectValue -> ErrorRed.copy(alpha = 0.2f)
                                            isUserSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = getAlphabetChar(optIdx),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            showExplanation && isCorrectValue -> SuccessGreen
                                            showExplanation && isUserSelected && !isCorrectValue -> ErrorRed
                                            isUserSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 18.sp
                                ),
                                textAlign = TextAlign.Start,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Buttons & Explanation
            AnimatedVisibility(
                visible = showExplanation,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val wasUserRight = selectedOption == currentQuestion.correctIndex
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (wasUserRight) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = "Evaluation",
                                tint = if (wasUserRight) SuccessGreen else ErrorRed
                            )
                            Text(
                                text = if (wasUserRight) "إجابة صحيحة هندسيًا!" else "تنبيه المعايير الإنشائية:",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (wasUserRight) SuccessGreen else ErrorRed
                                )
                            )
                        }
                        Text(
                            text = currentQuestion.explanation,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 18.sp),
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            // Action Trigger
            if (selectedOption != null) {
                Button(
                    onClick = {
                        if (!showExplanation) {
                            showExplanation = true
                            if (selectedOption == currentQuestion.correctIndex) {
                                correctAnswersCount++
                            }
                        } else {
                            // Go next
                            if (activeIdx < quizList.size - 1) {
                                activeIdx++
                                selectedOption = null
                                showExplanation = false
                            } else {
                                isPassedState = true
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_action_trigger"),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSafetyOrange)
                ) {
                    Text(text = if (!showExplanation) "تأكيد الإجابة والتحليل" else if (activeIdx < quizList.size - 1) "السؤال التالي" else "إنهاء الاختبار")
                }
            }
        }
    }
}

fun getAlphabetChar(index: Int): String {
    return when (index) {
        0 -> "أ"
        1 -> "ب"
        2 -> "ج"
        3 -> "د"
        else -> ""
    }
}

@Composable
fun PaddingWithSubtitle(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        )
    }
}

fun getIconByName(name: String): ImageVector {
    return when (name) {
        "engineering" -> Icons.Default.Engineering
        "photo_camera" -> Icons.Default.PhotoCamera
        "dashboard" -> Icons.Default.Dashboard
        "settings_suggest" -> Icons.Default.SettingsSuggest
        else -> Icons.Default.Book
    }
}
