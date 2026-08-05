package com.android.finance.vault

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.android.finance.ui.theme.FinanceTheme
import com.android.finance.vault.model.DocumentCategory
import com.android.finance.vault.model.VaultDocument
import com.android.finance.vault.model.VaultFileType
import com.android.finance.vault.model.VaultSortOption
import com.android.finance.vault.viewmodel.VaultUiState
import com.android.finance.vault.viewmodel.VaultViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

import androidx.compose.runtime.SideEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

@AndroidEntryPoint
class VaultActivity : AppCompatActivity() {
    private var isAuthRequested = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FinanceTheme {
                var showContent by remember { mutableStateOf(false) }

                fun requestAuth() {
                    if (isAuthRequested) return
                    isAuthRequested = true
                    authenticateWithBiometrics(
                        onSuccess = { 
                            showContent = true
                            isAuthRequested = false
                        },
                        onError = {
                            Toast.makeText(this@VaultActivity, "Authentication failed", Toast.LENGTH_SHORT).show()
                            isAuthRequested = false
                            finish()
                        },
                    )
                }

                // Initial auth
                LaunchedEffect(Unit) {
                    requestAuth()
                }

                // Re-auth when app returns from background
                val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            if (!showContent && !isAuthRequested) {
                                requestAuth()
                            }
                        } else if (event == Lifecycle.Event.ON_STOP) {
                            // Lock when app goes to background
                            showContent = false
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    if (showContent) {
                        VaultDashboard()
                    } else {
                        // Show a placeholder or blurred screen while locked
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }

    private fun authenticateWithBiometrics(onSuccess: () -> Unit, onError: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError()
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Safe Vault Access")
            .setSubtitle("Verify your identity to open the vault")
            .setAllowedAuthenticators(
                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun VaultDashboard(viewModel: VaultViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    var uploadCategory by remember { mutableStateOf(DocumentCategory.OTHER) }
    var previewDocument by remember { mutableStateOf<VaultDocument?>(null) }
    var cachedPreviewUri by remember { mutableStateOf<Uri?>(null) }

    val signInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        viewModel.onSignedIn(result.data)
    }
    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        uri?.let { selected ->
            viewModel.upload(selected, uploadCategory)
        }
    }
    val pullRefreshState = rememberPullRefreshState(uiState.isRefreshing, { viewModel.refresh() })

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }
    LaunchedEffect(previewDocument?.id) {
        cachedPreviewUri = null
        val document = previewDocument
        if (document?.fileType == VaultFileType.VIDEO) {
            runCatching { viewModel.cacheForPreview(document) }
                .onSuccess { cachedPreviewUri = it }
                .onFailure { Toast.makeText(context, it.message ?: "Video preview failed", Toast.LENGTH_LONG).show() }
        }
    }

    if (!uiState.isSignedIn) {
        DriveSignInScreen(onSignIn = { signInLauncher.launch(viewModel.signInIntent()) })
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Safe Vault", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Personal Google Drive storage", style = MaterialTheme.typography.labelMedium)
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::migrateLegacyFirebaseStorage) {
                        Icon(Icons.Rounded.CloudSync, contentDescription = "Migrate Firebase files")
                    }
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = viewModel::toggleLayout) {
                        Icon(
                            if (uiState.isGrid) Icons.Rounded.List else Icons.Rounded.GridView,
                            contentDescription = "Toggle layout",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets.statusBars,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { fileLauncher.launch(arrayOf("*/*")) },
                icon = {
                    if (uiState.uploadProgress != null) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                    }
                },
                text = { Text("Upload") },
                shape = CircleShape,
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .pullRefresh(pullRefreshState),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                VaultControls(
                    uiState = uiState,
                    onSearch = viewModel::setSearch,
                    onType = viewModel::setType,
                    onCategory = { 
                        viewModel.setCategory(it)
                        it?.let { cat -> uploadCategory = cat }
                    },
                    onSort = viewModel::setSort,
                )

                uiState.uploadProgress?.let { progress ->
                    LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
                }

                if (uiState.files.isEmpty()) {
                    EmptyVault()
                } else if (uiState.isGrid) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(156.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(uiState.files, key = { it.id }) { doc ->
                            VaultGridItem(
                                document = doc,
                                onOpen = { previewDocument = doc },
                                onDelete = { viewModel.delete(doc) },
                                onDrive = { context.startActivity(viewModel.openDriveLink(doc)) },
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(uiState.files, key = { it.id }) { doc ->
                            VaultListItem(
                                document = doc,
                                onOpen = { previewDocument = doc },
                                onDelete = { viewModel.delete(doc) },
                                onDrive = { context.startActivity(viewModel.openDriveLink(doc)) },
                            )
                        }
                    }
                }
            }
            PullRefreshIndicator(uiState.isRefreshing, pullRefreshState, Modifier.align(Alignment.TopCenter))
        }
    }

    previewDocument?.let { document ->
        FilePreviewDialog(
            document = document,
            cachedPreviewUri = cachedPreviewUri,
            onDismiss = { previewDocument = null },
            onOpenDrive = { context.startActivity(viewModel.openDriveLink(document)) },
            onOpenCached = {
                scope.launch {
                    runCatching {
                        val uri = viewModel.cacheForPreview(document)
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW)
                                .setDataAndType(uri, document.mimeType)
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
                        )
                    }.onFailure {
                        Toast.makeText(context, it.message ?: "Preview failed", Toast.LENGTH_LONG).show()
                    }
                }
            },
        )
    }
}

@Composable
private fun DriveSignInScreen(onSignIn: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text("Connect Google Drive", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Safe Vault uses only the Drive file scope, so it can access files it creates or you choose.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
            TextButton(onClick = onSignIn) {
                Text("Sign in with Google")
            }
        }
    }
}

@Composable
private fun VaultControls(
    uiState: VaultUiState,
    onSearch: (String) -> Unit,
    onType: (VaultFileType) -> Unit,
    onCategory: (DocumentCategory?) -> Unit,
    onSort: (VaultSortOption) -> Unit,
) {
    var sortMenu by remember { mutableStateOf(false) }
    var filterMenu by remember { mutableStateOf(false) }
    
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                Row {
                    IconButton(onClick = { filterMenu = true }) {
                        Icon(Icons.Rounded.List, contentDescription = "Filter")
                    }
                    IconButton(onClick = { sortMenu = true }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Sort")
                    }
                }
            },
            placeholder = { Text("Search vault...") },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
        )

        // Dropdown for Filters
        DropdownMenu(expanded = filterMenu, onDismissRequest = { filterMenu = false }) {
            Text("File Type", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            VaultFileType.entries.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.label) },
                    onClick = { onType(type); filterMenu = false },
                    leadingIcon = { if (uiState.selectedType == type) Icon(Icons.Rounded.Star, null, modifier = Modifier.size(16.dp)) }
                )
            }
            androidx.compose.material3.HorizontalDivider()
            Text("Category", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            DropdownMenuItem(
                text = { Text("All Categories") },
                onClick = { onCategory(null); filterMenu = false },
                leadingIcon = { if (uiState.selectedCategory == null) Icon(Icons.Rounded.Star, null, modifier = Modifier.size(16.dp)) }
            )
            DocumentCategory.entries.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.label) },
                    onClick = { onCategory(category); filterMenu = false },
                    leadingIcon = { if (uiState.selectedCategory == category) Icon(Icons.Rounded.Star, null, modifier = Modifier.size(16.dp)) }
                )
            }
        }

        // Dropdown for Sort
        DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
            VaultSortOption.entries.forEach { sort ->
                DropdownMenuItem(
                    text = { Text(sort.label) },
                    onClick = { onSort(sort); sortMenu = false },
                    leadingIcon = { if (uiState.sortOption == sort) Icon(Icons.Rounded.Star, null, modifier = Modifier.size(16.dp)) }
                )
            }
        }
    }
}

@Composable
private fun EmptyVault() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f))
            Spacer(Modifier.height(16.dp))
            Text("No vault files yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Upload a PDF, image, document, or video to get started.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun VaultListItem(document: VaultDocument, onOpen: () -> Unit, onDelete: () -> Unit, onDrive: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            FileIcon(document)
            Spacer(Modifier.width(14.dp))
            FileText(document, Modifier.weight(1f))
            IconButton(onClick = onDrive) { Icon(Icons.Rounded.Link, "Open Drive link") }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, "Delete", tint = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun VaultGridItem(document: VaultDocument, onOpen: () -> Unit, onDelete: () -> Unit, onDrive: () -> Unit) {
    Card(
        modifier = Modifier.clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FileIcon(document)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDrive) { Icon(Icons.Rounded.Link, "Open Drive link") }
                IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, "Delete", tint = MaterialTheme.colorScheme.error) }
            }
            Spacer(Modifier.height(12.dp))
            FileText(document)
        }
    }
}

@Composable
private fun FileIcon(document: VaultDocument) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(document.icon(), null, tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun FileText(document: VaultDocument, modifier: Modifier = Modifier) {
    val dateText = remember(document.uploadedAt) {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(document.uploadedAt))
    }
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(document.title.ifBlank { document.fileName }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            if (document.starred) {
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Rounded.Star, null, modifier = Modifier.size(16.dp), tint = Color(0xFFFFB300))
            }
        }
        Text(
            "${document.fileType.label} - ${document.fileSize.formatBytes()} - $dateText",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun FilePreviewDialog(
    document: VaultDocument,
    cachedPreviewUri: Uri?,
    onDismiss: () -> Unit,
    onOpenDrive: () -> Unit,
    onOpenCached: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onOpenDrive) { Text("Open in Drive") }
        },
        dismissButton = {
            TextButton(onClick = onOpenCached) { Text(if (document.fileType == VaultFileType.PDF) "Open PDF" else "Cache preview") }
        },
        title = { Text(document.fileName) },
        text = {
            when (document.fileType) {
                VaultFileType.IMAGE -> AsyncImage(
                    model = document.thumbnailUrl ?: document.driveLink,
                    contentDescription = document.fileName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                )
                VaultFileType.VIDEO -> {
                    if (cachedPreviewUri == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        VideoPreview(cachedPreviewUri)
                    }
                }
                VaultFileType.PDF -> Text("PDF previews open from a temporary local cache or in Google Drive.")
                else -> Text("This file can be opened in Google Drive or from a temporary cache.")
            }
        },
    )
}

@Composable
private fun VideoPreview(uri: Uri) {
    val context = LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { PlayerView(it).apply { this.player = player } },
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
    )
}

private fun Long.formatBytes(): String {
    if (this <= 0) return "Unknown size"
    val kb = this / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1 -> "%.1f GB".format(gb)
        mb >= 1 -> "%.1f MB".format(mb)
        else -> "%.0f KB".format(kb)
    }
}
