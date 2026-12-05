package com.jaylizapp.demonidraw

import android.content.Intent
import android.gesture.Gesture
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChangeHistory
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.jaylizapp.demonidraw.data.GestureEntry
import com.jaylizapp.demonidraw.service.FloatingService
import com.jaylizapp.demonidraw.ui.theme.AbyssBlack
import com.jaylizapp.demonidraw.ui.theme.AshGrey
import com.jaylizapp.demonidraw.ui.theme.BrimstoneYellow
import com.jaylizapp.demonidraw.ui.theme.DeepBlood
import com.jaylizapp.demonidraw.ui.theme.DemoniPurple
import com.jaylizapp.demonidraw.ui.theme.DemonidrawTheme
import com.jaylizapp.demonidraw.ui.theme.HellRed
import com.jaylizapp.demonidraw.ui.theme.Obsidian
import com.jaylizapp.demonidraw.ui.theme.SoulWhite
import com.jaylizapp.demonidraw.util.GestureManager
import com.jaylizapp.demonidraw.util.ShapeUtils
import com.jaylizapp.demonidraw.util.ShellUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as lazyItems

class MainActivity : ComponentActivity() {
    private val viewModel: GestureViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            var isDarkMode by rememberSaveable { mutableStateOf(true) }
            var isEnglish by rememberSaveable { mutableStateOf(false) }
            
            DemonidrawTheme(darkTheme = isDarkMode) {
                val backgroundColor = if (isDarkMode) AbyssBlack else Color(0xFFD1D5D8)
                Surface(color = backgroundColor) {
                    MainScreen(
                        viewModel, 
                        isDarkMode, 
                        isEnglish,
                        onThemeToggle = { isDarkMode = !isDarkMode },
                        onLanguageToggle = { isEnglish = !isEnglish },
                        onAccessibilityClick = { checkAndOpenAccessibility() }
                    )
                }
            }
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val service = "$packageName/${com.jaylizapp.demonidraw.service.DemoniAccessibilityService::class.java.canonicalName}"
        val enabled = Settings.Secure.getInt(contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 0)
        if (enabled == 1) {
            val settingValue = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            return settingValue?.contains(service) == true
        }
        return false
    }

    private fun checkAndOpenAccessibility() {
        if (!isAccessibilityEnabled()) {
            Toast.makeText(this, "Activa DemoniDraw Accessibility", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
        } else {
            Toast.makeText(this, "¡Accesibilidad ya está activa! 😈", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun FadingSeparator() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFC0C0C0),
                        Color.White,
                        Color(0xFFC0C0C0),
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
fun StyledTitle(
    showEmoji: Boolean = true, 
    fontSize: Int = 28, 
    isCentered: Boolean = false,
    modifier: Modifier = Modifier
) {
    val titleShadow = Shadow(
        color = Color.Black.copy(alpha = 0.8f),
        offset = Offset(6f, 6f),
        blurRadius = 12f
    )

    val styledTitle = buildAnnotatedString {
        withStyle(style = SpanStyle(
            color = HellRed,
            fontWeight = FontWeight.ExtraBold,
            shadow = titleShadow
        )) {
            append("De")
        }
        withStyle(style = SpanStyle(
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.ExtraBold,
            shadow = titleShadow
        )) {
            append("moni")
        }
        withStyle(style = SpanStyle(
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.ExtraBold,
            shadow = titleShadow
        )) {
            append("Draw")
            if (showEmoji) {
                append(" 😈")
            }
        }
    }

    Text(
        text = styledTitle,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontSize = fontSize.sp,
            fontWeight = FontWeight.ExtraBold
        ),
        textAlign = if (isCentered) TextAlign.Center else TextAlign.Start,
        modifier = modifier.then(if (isCentered) Modifier.fillMaxWidth() else Modifier)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: GestureViewModel, 
    isDarkMode: Boolean, 
    isEnglish: Boolean,
    onThemeToggle: () -> Unit,
    onLanguageToggle: () -> Unit,
    onAccessibilityClick: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val gestures by viewModel.gestures.collectAsState()
    val context = LocalContext.current

    var showAddDialog by remember { mutableStateOf(false) }
    var gestureToEdit by remember { mutableStateOf<GestureEntry?>(null) }
    var showStorageDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showPortalScreen by remember { mutableStateOf(false) }
    var gestureToPreview by remember { mutableStateOf<Pair<Gesture, String>?>(null) }

    var titleTapCount by remember { mutableStateOf(0) }
    var lastTapTime by remember { mutableStateOf(0L) }

    val onTitleClick = {
        val now = System.currentTimeMillis()
        if (now - lastTapTime < 1200) {
            titleTapCount++
        } else {
            titleTapCount = 1
        }
        lastTapTime = now

        if (titleTapCount >= 5) {
            titleTapCount = 0
            showPortalScreen = true
            Toast.makeText(
                context,
                if (isEnglish) "DemoniDraw Portal Activated! 😈" else "¡Portal Demoniaco Activado! 😈",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val backgroundColor = if (isDarkMode) AbyssBlack else Color(0xFFD1D5D8)
    val contentColor = if (isDarkMode) Color.White else AbyssBlack

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            val json = viewModel.exportGesturesToJson()
            context.contentResolver.openOutputStream(it)?.use { outputStream ->
                outputStream.write(json.toByteArray())
            }
            Toast.makeText(context, if (isEnglish) "Export successful!" else "¡Exportación exitosa!", Toast.LENGTH_SHORT).show()
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.bufferedReader()?.use { reader ->
                    val json = reader.readText()
                    if (json.isNotEmpty()) {
                        viewModel.importGesturesFromJson(json)
                        Toast.makeText(context, if (isEnglish) "Import successful!" else "¡Importación exitosa!", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = backgroundColor,
                drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
                modifier = Modifier
                    .width(300.dp)
                    .statusBarsPadding()
            ) {
                DrawerContent(
                    isDarkMode = isDarkMode, 
                    isEnglish = isEnglish, 
                    onLanguageToggle = onLanguageToggle,
                    onStorageClick = {
                        showStorageDialog = true
                        scope.launch { drawerState.close() }
                    },
                    onImportClick = {
                        importLauncher.launch("*/*")
                        scope.launch { drawerState.close() }
                    },
                    onExportClick = {
                        val timestamp = System.currentTimeMillis()
                        exportLauncher.launch("DemoniDraw_Backup_$timestamp.json")
                        scope.launch { drawerState.close() }
                    },
                    onHelpClick = {
                        showHelpDialog = true
                        scope.launch { drawerState.close() }
                    },
                    onAccessibilityClick = {
                        onAccessibilityClick()
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        if (showPortalScreen) {
            PortalScreen(isDarkMode = isDarkMode, onDismiss = { showPortalScreen = false }, isEnglish = isEnglish)
        } else {
            Scaffold(
                containerColor = backgroundColor,
                topBar = {
                    Column {
                        TopAppBar(
                            title = { 
                                Box(modifier = Modifier.clickable { onTitleClick() }) {
                                    StyledTitle() 
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = contentColor)
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = backgroundColor,
                                titleContentColor = contentColor,
                                navigationIconContentColor = contentColor,
                                actionIconContentColor = contentColor
                            ),
                            actions = {
                                IconButton(onClick = onThemeToggle) {
                                    Crossfade(targetState = isDarkMode, animationSpec = tween(500)) { dark ->
                                        Icon(
                                            if (dark) Icons.Default.DarkMode else Icons.Default.NightsStay,
                                            contentDescription = "Toggle Theme",
                                            tint = contentColor
                                        )
                                    }
                                }
                            }
                        )
                        FadingSeparator()
                    }
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { showAddDialog = true },
                        containerColor = HellRed,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .shadow(elevation = 12.dp, shape = RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.Add, "Add")
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Direct Canvas Button (Purple like DemoniTalk accessibility button)
                    DemoniButton(
                        text = if (isEnglish) "(Direct Canvas)" else "(Pizarra Directa)",
                        containerColor = DemoniPurple,
                        onClick = {
                            val intent = Intent(context, DrawingActivity::class.java)
                            context.startActivity(intent)
                        }
                    )

                    // Buttons Row: Floating & Root
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            Button(
                                onClick = {
                                    if (!Settings.canDrawOverlays(context)) {
                                        val intent = Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            "package:${context.packageName}".toUri()
                                        )
                                        context.startActivity(intent)
                                    } else {
                                        val intent = Intent(context, FloatingService::class.java)
                                        context.startForegroundService(intent)
                                        Toast.makeText(context, if (isEnglish) "Service started" else "Servicio iniciado", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = HellRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(if (isEnglish) "Start Floating" else "Iniciar Botón", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            Button(
                                onClick = {
                                    scope.launch(Dispatchers.IO) {
                                        val hasRoot = ShellUtils.executeCommand("id")
                                        withContext(Dispatchers.Main) {
                                            if (hasRoot) {
                                                Toast.makeText(context, if (isEnglish) "Root obtained!" else "Root obtenido!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, if (isEnglish) "Root failed" else "Fallo al obtener Root", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepBlood),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text(if (isEnglish) "Request Root" else "Solicitar Root", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }

                    // Quick Actions Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .border(1.dp, HellRed.copy(0.3f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Obsidian else Color.White.copy(0.9f)),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isEnglish) "QUICK ACTIONS" else "ACCIONES RÁPIDAS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                QuickActionButton(
                                    title = if (isEnglish) "Canvas" else "Pizarra",
                                    color = DemoniPurple,
                                    onClick = { context.startActivity(Intent(context, DrawingActivity::class.java)) }
                                )
                                QuickActionButton(
                                    title = "Root",
                                    color = HellRed,
                                    onClick = {
                                        scope.launch(Dispatchers.IO) {
                                            val hasRoot = ShellUtils.executeCommand("id")
                                            withContext(Dispatchers.Main) {
                                                Toast.makeText(context, if (hasRoot) "Root OK ⚡" else "No Root ❌", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                                QuickActionButton(
                                    title = if (isEnglish) "Floating" else "Flotante",
                                    color = BrimstoneYellow,
                                    onClick = {
                                        if (!Settings.canDrawOverlays(context)) {
                                            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}".toUri())
                                            context.startActivity(intent)
                                        } else {
                                            context.startForegroundService(Intent(context, FloatingService::class.java))
                                            Toast.makeText(context, "Servicio iniciado 😈", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                                QuickActionButton(
                                    title = if (isEnglish) "Help" else "Ayuda",
                                    color = Color(0xFF2196F3),
                                    onClick = { showHelpDialog = true }
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isEnglish) "GESTURE COMMANDS" else "GESTOS DE ACCIÓN",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDarkMode) AshGrey else Color.Gray,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(start = 18.dp, top = 8.dp, bottom = 4.dp)
                    )

                    GestureList(
                        gestures = gestures,
                        onDelete = { viewModel.deleteGesture(it) },
                        onLongClick = { gestureToEdit = it },
                        isDarkMode = isDarkMode
                    )
                }
                
                if (showAddDialog) {
                    AddGestureDialog(
                        onDismiss = { showAddDialog = false },
                        onConfirm = { name, action, isShell, predefinedGesture ->
                            viewModel.addGesture(name, action, isShell)
                            showAddDialog = false
                            
                            if (predefinedGesture != null) {
                                val gestureManager = GestureManager(context)
                                gestureManager.addGesture(name, predefinedGesture)
                                Toast.makeText(context, if (isEnglish) "Gesture pre-configured!" else "Gesto pre-configurado!", Toast.LENGTH_SHORT).show()
                                gestureToPreview = predefinedGesture to name
                            } else {
                                val intent = Intent(context, AddGestureActivity::class.java).apply {
                                    putExtra("GESTURE_NAME", name)
                                }
                                context.startActivity(intent)
                            }
                        },
                        isDarkMode = isDarkMode,
                        isEnglish = isEnglish
                    )
                }

                if (gestureToPreview != null) {
                    GesturePreviewDialog(
                        gesture = gestureToPreview!!.first,
                        gestureName = gestureToPreview!!.second,
                        onDismiss = { gestureToPreview = null }
                    )
                }

                if (gestureToEdit != null) {
                    EditGestureDialog(
                        gesture = gestureToEdit!!,
                        onDismiss = { gestureToEdit = null },
                        onConfirm = { updatedGesture ->
                            viewModel.updateGesture(updatedGesture)
                            gestureToEdit = null
                        },
                        isDarkMode = isDarkMode
                    )
                }

                if (showStorageDialog) {
                    StorageDialog(
                        onDismiss = { showStorageDialog = false },
                        isEnglish = isEnglish,
                        viewModel = viewModel
                    )
                }

                if (showHelpDialog) {
                    HelpDialog(
                        onDismiss = { showHelpDialog = false },
                        isEnglish = isEnglish
                    )
                }
            }
        }
    }
}

@Composable
fun DemoniButton(text: String, onClick: () -> Unit, containerColor: Color = HellRed, isSecondary: Boolean = false) {
    val bgCol = if (isSecondary) DeepBlood else containerColor
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .shadow(
                elevation = 16.dp, 
                shape = RoundedCornerShape(12.dp),
                ambientColor = Color.Black, 
                spotColor = Color.Black
            )
            .border(
                width = 1.5.dp, 
                color = Color.White.copy(alpha = if (isDark) 0.4f else 0.6f),
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bgCol),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 10.dp,
            pressedElevation = 2.dp
        )
    ) {
        Text(
            text = text, 
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp, 
                shadow = Shadow(color = Color.Black.copy(alpha = 0.3f), offset = Offset(2f, 2f), blurRadius = 4f)
            ),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1 
        )
    }
}

@Composable
fun QuickActionButton(title: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        modifier = Modifier
            .height(38.dp)
            .shadow(4.dp, RoundedCornerShape(10.dp))
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun DrawerContent(
    isDarkMode: Boolean, 
    isEnglish: Boolean, 
    onLanguageToggle: () -> Unit, 
    onStorageClick: () -> Unit,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onHelpClick: () -> Unit,
    onAccessibilityClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StyledTitle(
            fontSize = 28, 
            isCentered = true, 
            modifier = Modifier.padding(vertical = 32.dp)
        )
        
        HorizontalDivider(
            modifier = Modifier.padding(bottom = 32.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
        )
        
        DrawerItem(label = if (isEnglish) "Accessibility" else "Accesibilidad", icon = Icons.Default.ElectricBolt, onClick = onAccessibilityClick)
        Spacer(modifier = Modifier.height(16.dp))
        DrawerItem(label = if (isEnglish) "Settings" else "Ajustes", icon = Icons.Default.Settings)
        Spacer(modifier = Modifier.height(16.dp))
        DrawerItem(label = if (isEnglish) "Languages" else "Idiomas", icon = Icons.Default.Language, onClick = onLanguageToggle)
        Spacer(modifier = Modifier.height(16.dp))
        DrawerItem(label = if (isEnglish) "Storage" else "Almacenamiento", icon = Icons.Default.Storage, onClick = onStorageClick)
        Spacer(modifier = Modifier.height(16.dp))
        DrawerItem(label = if (isEnglish) "Import" else "Importar", icon = Icons.Default.Upload, onClick = onImportClick)
        Spacer(modifier = Modifier.height(16.dp))
        DrawerItem(label = if (isEnglish) "Export" else "Exportar", icon = Icons.Default.Download, onClick = onExportClick)
        Spacer(modifier = Modifier.height(16.dp))
        DrawerItem(label = if (isEnglish) "Help" else "Ayuda", icon = Icons.AutoMirrored.Filled.Help, onClick = onHelpClick)
        
        Spacer(modifier = Modifier.weight(1f))
        
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp), 
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val footerColor = if (isDarkMode) AshGrey else Color.DarkGray
            Text(
                text = "DemoniDraw v1.0.4",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold, 
                color = footerColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Created by JAYLIZ with ❤️", 
                fontSize = 9.sp, 
                color = footerColor.copy(0.7f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun DrawerItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit = {}) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val containerColor = if (isDark) AbyssBlack else Color.White
    val textColor = if (isDark) SoulWhite else AbyssBlack

    Surface(
        onClick = onClick,
        color = containerColor, 
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = HellRed, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = label, 
                color = textColor,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun GestureList(
    gestures: List<GestureEntry>,
    onDelete: (GestureEntry) -> Unit,
    onLongClick: (GestureEntry) -> Unit,
    isDarkMode: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
    ) {
        lazyItems(gestures) { gesture ->
            GestureItem(gesture, onDelete, onLongClick, isDarkMode)
        }
    }
}

@Composable
fun GestureItem(
    gesture: GestureEntry,
    onDelete: (GestureEntry) -> Unit,
    onLongClick: (GestureEntry) -> Unit,
    isDarkMode: Boolean
) {
    val cardBg = if (isDarkMode) Obsidian else Color.White
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .border(1.dp, HellRed.copy(0.4f), RoundedCornerShape(16.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { onLongClick(gesture) }
                )
            },
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = gesture.name.uppercase(),
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = HellRed
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = gesture.action,
                    style = MaterialTheme.typography.bodySmall,
                    color = AshGrey
                )
                if (gesture.isShellCommand) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ROOT SHELL COMMAND",
                        fontSize = 10.sp,
                        color = BrimstoneYellow,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            IconButton(
                onClick = { onDelete(gesture) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete, 
                    contentDescription = "Delete",
                    tint = HellRed,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun StorageDialog(onDismiss: () -> Unit, isEnglish: Boolean, viewModel: GestureViewModel) {
    val context = LocalContext.current
    val gestures by viewModel.gestures.collectAsState()
    
    fun getBackupFiles(): List<File> {
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        return dir.listFiles { _, name -> 
            name.endsWith(".json") && name.startsWith("DemoniDraw_Backup_") 
        }?.toList() ?: emptyList()
    }

    var files by remember { mutableStateOf(getBackupFiles()) }
    val currentGesturesCount = gestures.size
    val dialogBg = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Obsidian else Color.White
    val textColor = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color.White else AbyssBlack

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogBg,
        title = { Text(if (isEnglish) "Storage Management 📦" else "Gestión de Datos 📦", color = textColor, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(if (isEnglish) "Internal Cache" else "Caché Interna", color = textColor, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEnglish) "Saved gestures: $currentGesturesCount" else "Gestos guardados: $currentGesturesCount",
                        modifier = Modifier.weight(1f),
                        color = textColor,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    IconButton(onClick = { 
                        Toast.makeText(context, if (isEnglish) "Cache feature coming soon!" else "¡Función de caché próximamente!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.DeleteForever, "Clear Cache", tint = Color.Red)
                    }
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                
                Text(if (isEnglish) "Backups (.json)" else "Respaldos en Carpeta (.json)", color = textColor, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                
                if (files.isEmpty()) {
                    Text(if (isEnglish) "No backups found." else "No se encontraron respaldos.", color = AshGrey)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 250.dp)) {
                        lazyItems(files) { file ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Description, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = file.name, fontSize = 10.sp, color = textColor, modifier = Modifier.weight(1f), maxLines = 1)
                                IconButton(onClick = { 
                                    file.delete()
                                    files = getBackupFiles() 
                                }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, "Delete File", modifier = Modifier.size(18.dp), tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (isEnglish) "CLOSE" else "CERRAR", color = HellRed) }
        }
    )
}

@Composable
fun AddGestureDialog(onDismiss: () -> Unit, onConfirm: (String, String, Boolean, Gesture?) -> Unit, isDarkMode: Boolean, isEnglish: Boolean) {
    var name by remember { mutableStateOf("") }
    var action by remember { mutableStateOf("") }
    var isShell by remember { mutableStateOf(false) }
    var selectedPredefinedGesture by remember { mutableStateOf<Gesture?>(null) }
    var selectedShapeName by remember { mutableStateOf<String?>(null) }
    var selectedPresetLabel by remember { mutableStateOf<String?>(null) }
    var showShapeMenu by remember { mutableStateOf(false) }
    var showActionMenu by remember { mutableStateOf(false) }
    
    val dialogBg = if (isDarkMode) Obsidian else Color.White
    val textColor = if (isDarkMode) Color.White else AbyssBlack

    data class ShapeModel(val symbol: String, val name: String, val gesture: Gesture)
    val predefinedShapes = remember { listOf(
        ShapeModel("🔲", "Cuadrado", ShapeUtils.createSquare()),
        ShapeModel("⭕", "Círculo", ShapeUtils.createCircle()),
        ShapeModel("🔺", "Triángulo", ShapeUtils.createTriangle()),
        ShapeModel("📐", "V-Shape", ShapeUtils.createVShape()),
        ShapeModel("⚡", "Z-Shape", ShapeUtils.createZShape()),
        ShapeModel("1️⃣", "Número 1", ShapeUtils.createNum1()),
        ShapeModel("2️⃣", "Número 2", ShapeUtils.createNum2()),
        ShapeModel("3️⃣", "Número 3", ShapeUtils.createNum3()),
        ShapeModel("6️⃣", "Número 6", ShapeUtils.createNum6()),
        ShapeModel("7️⃣", "Número 7", ShapeUtils.createNum7()),
        ShapeModel("🔤", "Letra C", ShapeUtils.createLetterC()),
        ShapeModel("✌️", "Letra V", ShapeUtils.createLetterV()),
        ShapeModel("🔤", "Letra W", ShapeUtils.createLetterW()),
        ShapeModel("🌀", "Espiral", ShapeUtils.createSpiral())
    )
    }

    data class PresetActionItem(val icon: String, val label: String, val cmd: String, val shell: Boolean)
    val presetActions = listOf(
        PresetActionItem("📸", "Abrir Cámara", "android.media.action.STILL_IMAGE_CAMERA", false),
        PresetActionItem("⚙️", "Ajustes del Sistema", "com.android.settings", false),
        PresetActionItem("📱", "Ajustes de Aplicaciones", "android.settings.APPLICATION_SETTINGS", false),
        PresetActionItem("📶", "Ajustes Wi-Fi / Red", "android.settings.WIFI_SETTINGS", false),
        PresetActionItem("🔋", "Ajustes de Batería", "android.settings.BATTERY_SAVER_SETTINGS", false),
        PresetActionItem("🔄", "Reiniciar Sistema (reboot)", "reboot", true),
        PresetActionItem("⚡", "Apagar Dispositivo", "reboot -p", true),
        PresetActionItem("💬", "Abrir WhatsApp", "com.whatsapp", false),
        PresetActionItem("🎵", "Reproductor de Música", "android.intent.category.APP_MUSIC", false),
        PresetActionItem("⚡", "Shell Root (su)", "su", true)
    )

    val shapeInstructions = mapOf(
        "Cuadrado" to "💡 Trazo: Dibuja un rectángulo o cuadrado cerrado de un solo trazo.",
        "Círculo" to "💡 Trazo: Dibuja un círculo completo sin levantar el dedo.",
        "Triángulo" to "💡 Trazo: Dibuja 3 líneas unidas formando una punta superior.",
        "V-Shape" to "💡 Trazo: Dibuja una letra V bajando y subiendo hacia la derecha.",
        "Z-Shape" to "💡 Trazo: Dibuja una letra Z de izquierda a derecha.",
        "Número 1" to "💡 Trazo: Diagonal pequeña arriba y línea vertical recta hacia abajo.",
        "Número 2" to "💡 Trazo: Arco superior, diagonal abajo a la izquierda y línea horizontal.",
        "Número 3" to "💡 Trazo: Dos curvas hacia la derecha unidas en el centro.",
        "Número 6" to "💡 Trazo: Curva hacia abajo y bucle cerrado en la parte inferior.",
        "Número 7" to "💡 Trazo: Línea horizontal arriba y trazo diagonal hacia abajo a la izquierda.",
        "Letra C" to "💡 Trazo: Semicírculo abierto hacia la derecha.",
        "Letra W" to "💡 Trazo: Baja, sube, baja y sube formando una W.",
        "Espiral" to "💡 Trazo: Dibuja un bucle en espiral desde el centro hacia afuera."
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogBg,
        title = { Text(if (isEnglish) "Add Gesture Entry" else "Añadir Entrada de Gesto ✍️", color = textColor) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(if (isEnglish) "1. Select Shape (Optional):" else "1. Selecciona Figura / Gesto:", color = textColor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                
                // Dropdown for Shape Selection
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showShapeMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (isDarkMode) AbyssBlack else Color.White),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HellRed.copy(0.5f))
                    ) {
                        Text(
                            text = selectedShapeName?.let { name -> 
                                val model = predefinedShapes.find { it.name == name }
                                model?.let { "${it.symbol} ${it.name}" } ?: name
                            } ?: "📐 Desplegar figuras y gestos...",
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    DropdownMenu(
                        expanded = showShapeMenu,
                        onDismissRequest = { showShapeMenu = false },
                        modifier = Modifier.fillMaxWidth(0.85f).heightIn(max = 280.dp)
                    ) {
                        predefinedShapes.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("${item.symbol} ${item.name}", color = textColor, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    selectedPredefinedGesture = item.gesture
                                    selectedShapeName = item.name
                                    if (name.isEmpty()) name = item.name
                                    showShapeMenu = false
                                }
                            )
                        }
                    }
                }

                selectedShapeName?.let { sn ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "✓ Gesto seleccionado: $sn",
                        fontSize = 11.sp,
                        color = BrimstoneYellow,
                        fontWeight = FontWeight.Bold
                    )
                    shapeInstructions[sn]?.let { instruction ->
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = instruction,
                            fontSize = 10.sp,
                            color = AshGrey,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(14.dp))

                Text(if (isEnglish) "2. Select Action from Menu:" else "2. Selecciona Acción del Menú Desplegable:", color = textColor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showActionMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (isDarkMode) AbyssBlack else Color.White),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HellRed.copy(0.5f))
                    ) {
                        Text(
                            text = selectedPresetLabel ?: "📂 Desplegar acciones rápidas...",
                            color = textColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    DropdownMenu(
                        expanded = showActionMenu,
                        onDismissRequest = { showActionMenu = false },
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        presetActions.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.label, color = textColor, fontWeight = FontWeight.Bold) },
                                leadingIcon = { Text(item.icon, fontSize = 16.sp) },
                                onClick = {
                                    action = item.cmd
                                    isShell = item.shell
                                    selectedPresetLabel = "${item.icon} ${item.label}"
                                    if (name.isEmpty()) {
                                        name = item.label
                                    }
                                    showActionMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del Gesto / Trigger") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = action,
                    onValueChange = { action = it },
                    label = { Text("Acción (Comando Shell o Paquete)") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isShell,
                        onCheckedChange = { isShell = it },
                        colors = CheckboxDefaults.colors(checkedColor = HellRed)
                    )
                    Text(if (isEnglish) "Is ROOT/Shell command?" else "¿Es comando ROOT/Shell?", color = textColor, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, action, isShell, selectedPredefinedGesture) },
                colors = ButtonDefaults.buttonColors(containerColor = HellRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (isEnglish) "Confirm" else "Confirmar", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEnglish) "Cancel" else "Cancelar", color = textColor)
            }
        }
    )
}

@Composable
fun EditGestureDialog(
    gesture: GestureEntry,
    onDismiss: () -> Unit,
    onConfirm: (GestureEntry) -> Unit,
    isDarkMode: Boolean
) {
    var name by remember { mutableStateOf(gesture.name) }
    var action by remember { mutableStateOf(gesture.action) }
    var isShell by remember { mutableStateOf(gesture.isShellCommand) }
    
    val dialogBg = if (isDarkMode) Obsidian else Color.White
    val textColor = if (isDarkMode) Color.White else AbyssBlack

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogBg,
        title = { Text("Edit Gesture Entry", color = textColor) },
        text = {
            Column {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = action,
                    onValueChange = { action = it },
                    label = { Text("Action (Command/Package)") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isShell,
                        onCheckedChange = { isShell = it },
                        colors = CheckboxDefaults.colors(checkedColor = HellRed)
                    )
                    Text("¿Es comando ROOT/Shell?", color = textColor)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(gesture.copy(name = name, action = action, isShellCommand = isShell)) },
                colors = ButtonDefaults.buttonColors(containerColor = HellRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Update", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = textColor)
            }
        }
    )
}

@Composable
fun PortalScreen(isDarkMode: Boolean, onDismiss: () -> Unit, isEnglish: Boolean) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            StyledTitle(fontSize = 32, isCentered = true)
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, HellRed, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Obsidian else Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isEnglish) "😈 DEMONI PORTAL ACTIVATED 😈" else "😈 PORTAL DEMONÍACO ACTIVADO 😈",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrimstoneYellow,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isEnglish)
                            "You have unlocked the secret demon realm of DemoniDraw! Use Direct Drawing Canvas or Floating Trigger to automate touch gestures and root macros with demonic speed."
                        else
                            "¡Has desbloqueado el reino secreto de DemoniDraw! Usa la Pizarra Directa o el Botón Flotante para automatizar gestos y macros root con velocidad demoníaca.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isDarkMode) SoulWhite else AbyssBlack,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = HellRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isEnglish) "Close Portal" else "Cerrar Portal", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun HelpDialog(onDismiss: () -> Unit, isEnglish: Boolean) {
    val dialogBg = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Obsidian else Color.White
    val textColor = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color.White else AbyssBlack

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogBg,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.Help, null, tint = HellRed, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isEnglish) "Help & Guide 📖" else "Ayuda y Guía 📖",
                    color = HellRed,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (isEnglish) "1. NON-FLOATING MODE (DIRECT CANVAS)" else "1. MODO SIN FLOTANTE (PIZARRA DIRECTA)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrimstoneYellow,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isEnglish)
                        "If your phone restricts floating windows (SYSTEM_ALERT_WINDOW), you can use 'Open Direct Canvas'. It launches the full-screen drawing board instantly without requiring overlay permissions."
                    else
                        "Si tu móvil no permite ventanas flotantes (permiso de superposición), puedes usar 'Abrir Pizarra Directa'. Abre la pizarra de dibujo en pantalla completa al instante sin requerir permisos especiales.",
                    fontSize = 12.sp,
                    color = textColor.copy(0.9f)
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isEnglish) "2. FLOATING BUTTON SERVICE" else "2. SERVICIO DE BOTÓN FLOTANTE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrimstoneYellow,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isEnglish)
                        "Allows you to invoke the gesture canvas as an invisible or floating trigger over any app or game. Double-tap to open app, triple-tap service trigger to stop."
                    else
                        "Permite invocar el lienzo de gestos sobre cualquier app o juego. Doble toque para abrir la app, triple toque en el activador para detener el servicio.",
                    fontSize = 12.sp,
                    color = textColor.copy(0.9f)
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isEnglish) "3. GESTURES & ROOT MACROS" else "3. GESTOS Y MACROS ROOT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrimstoneYellow,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isEnglish)
                        "Draw shapes (Square, Circle, Triangle, etc.) or custom strokes to execute shell scripts with root access ('su') or launch installed packages."
                    else
                        "Dibuja figuras (Cuadrado, Círculo, Triángulo, etc.) o trazos personalizados para ejecutar scripts shell con root ('su') o abrir apps instaladas.",
                    fontSize = 12.sp,
                    color = textColor.copy(0.9f)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEnglish) "GOT IT" else "ENTENDIDO", color = HellRed, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun GesturePreviewDialog(gesture: Gesture, gestureName: String, onDismiss: () -> Unit) {
    val bitmap = remember(gesture) {
        gesture.toBitmap(400, 400, 30, android.graphics.Color.YELLOW)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Obsidian,
        title = {
            Text(
                text = "💡 Así debes dibujar: $gestureName",
                color = BrimstoneYellow,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Memoriza el trazo y sentido del dibujo:",
                    color = SoulWhite,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    modifier = Modifier
                        .size(220.dp)
                        .border(2.dp, HellRed, RoundedCornerShape(16.dp)),
                    color = Color.Black,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        androidx.compose.foundation.Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Gesture Preview",
                            modifier = Modifier.size(200.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Haz este mismo trazo en la Pizarra Directa o Flotante para activar el comando.",
                    color = AshGrey,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = HellRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("¡Entendido! 😈", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}
