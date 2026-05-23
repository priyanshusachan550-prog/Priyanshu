package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.StudyMaterial
import com.example.ui.viewmodel.KingdomViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyMaterialScreen(
    viewModel: KingdomViewModel,
    initialTypeFilter: String, // "QUESTION_PAPER" | "SAMPLE_PAPER" | "IMPORTANT_QUESTION"
    modifier: Modifier = Modifier
) {
    val selectedClass by viewModel.selectedClass.collectAsState()
    val materials by viewModel.materials.collectAsState()
    val downloadsInProgress by viewModel.downloadsInProgress.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isOfflineMode by viewModel.isOfflineMode.collectAsState()

    var activeTypeFilter by remember { mutableStateOf(initialTypeFilter) }
    var selectedSubjectTab by remember { mutableStateOf("All") }
    var activeDocumentForReading by remember { mutableStateOf<StudyMaterial?>(null) }

    val subjects = listOf("All", "Mathematics", "Physics", "Chemistry", "Biology", "Science", "English")

    // Filtered materials
    val filteredList = remember(materials, selectedClass, activeTypeFilter, selectedSubjectTab, searchQuery, isOfflineMode) {
        materials.filter { material ->
            val matchClass = material.classLevel == selectedClass
            val matchType = material.type == activeTypeFilter
            val matchSubject = selectedSubjectTab == "All" || material.subject.equals(selectedSubjectTab, ignoreCase = true)
            val matchSearch = searchQuery.isEmpty() || material.title.contains(searchQuery, ignoreCase = true)
            val matchOffline = !isOfflineMode || material.downloadProgress >= 1.0f
            matchClass && matchType && matchSubject && matchSearch && matchOffline
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("study_material_view")
    ) {
        // 1. Library Title Area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Library Material Vault",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Currently viewing class $selectedClass study guides. Use filters below to adjust.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("Search materials (e.g., algebra, 2024)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_field_materials"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // 2. Document Type Selector Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("QUESTION_PAPER", Icons.Filled.History, "10-Yr Papers"),
                Triple("SAMPLE_PAPER", Icons.Filled.Assignment, "Sample Models"),
                Triple("IMPORTANT_QUESTION", Icons.Filled.Grade, "Important Qs")
            ).forEach { (type, icon, label) ->
                val isSelected = activeTypeFilter == type
                Button(
                    onClick = { activeTypeFilter = type },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_btn_$type")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(icon, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. Horizontal Subject Row Filter
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(subjects) { subj ->
                val isSelected = selectedSubjectTab == subj
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedSubjectTab = subj },
                    label = { Text(subj) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("subject_chip_$subj")
                )
            }
        }

        // 4. Material List State rendering
        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (isOfflineMode) Icons.Rounded.CloudOff else Icons.Rounded.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isOfflineMode) "No downloaded materials match" else "No study material found",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isOfflineMode) "You are currently in Offline Mode. We only display items you have already downloaded to your device treasury. Turn off Offline Mode in your Saved Treasury to discover more!"
                               else "We don't have papers seeded for Class $selectedClass in $selectedSubjectTab. Choose another class or subject tab above!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredList) { mat ->
                    val isDownloading = downloadsInProgress.containsKey(mat.id)
                    val progress = downloadsInProgress[mat.id] ?: 0f

                    StudyCard(
                        material = mat,
                        isDownloading = isDownloading,
                        downloadProgress = progress,
                        onDownload = { viewModel.startDownload(mat.id) },
                        onBookmark = { viewModel.toggleSavedState(mat.id, mat.isSaved) },
                        onRead = { activeDocumentForReading = mat }
                    )
                }
            }
        }
    }

    // 5. Mock PDF Document Viewer Dialog
    activeDocumentForReading?.let { doc ->
        PdfViewerDialog(
            document = doc,
            onDismiss = { activeDocumentForReading = null }
        )
    }
}

@Composable
fun StudyCard(
    material: StudyMaterial,
    isDownloading: Boolean,
    downloadProgress: Float,
    onDownload: () -> Unit,
    onBookmark: () -> Unit,
    onRead: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("study_card_${material.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Subject tag & File Size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = material.subject.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Attachment,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = material.fileSize,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Title
            Text(
                text = material.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Actions & Download triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Secondary Left Bookmark trigger
                IconButton(onClick = onBookmark) {
                    Icon(
                        imageVector = if (material.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark item",
                        tint = if (material.isSaved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                // Interactive download layout
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (material.downloadProgress >= 1.0f) {
                        // Fully downloaded offline asset
                        Button(
                            onClick = onRead,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Saved PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (isDownloading) {
                        // Download dynamic loading progress slider
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "Downloading ${(downloadProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { downloadProgress },
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    } else {
                        // Needs download first
                        OutlinedButton(
                            onClick = onDownload,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("download_btn_${material.id}")
                        ) {
                            Icon(Icons.Filled.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download PDF", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PdfViewerDialog(
    document: StudyMaterial,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top header bar of modal
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Concept Kingdom Reader",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close PDF", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp)
                        .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.CenterHorizontally), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "OFFLINE DOCUMENT UNLOCKED",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = document.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                    }

                    HorizontalDivider()

                    // Simulated board solved study PDF document content
                    StudyPdfSimContent(document)
                }

                // Close Button bar at bottom
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Done Reading")
                }
            }
        }
    }
}

@Composable
fun StudyPdfSimContent(document: StudyMaterial) {
    val items = when (document.type) {
        "QUESTION_PAPER" -> listOf(
            Pair("QUESTION 1 (5 Marks)", "Find the general solution to the differential equation: dy/dx + 2y = e^(-x). Plot its visual trajectory passing through (0,1)."),
            Pair("SOLVED ANSWER & RETENTION TIP", "This is a linear differential equation of the form dy/dx + Py = Q. Here P = 2 and Q = e^(-x). \nIntegrating Factor (I.F.) = e^(∫P dx) = e^(2x). \nMultiplying and integrating yields: y * e^(2x) = ∫e^(-x) * e^(2x) dx = e^x + C. \ny = e^(-x) + C * e^(-2x).\nApplying initial conditions: 1 = 1 + C => C = 0. Wavelength trajectory is stable!"),
            Pair("QUESTION 2 (3 Marks)", "Explain why standard interference patterns disappear when the slit width becomes too wide?"),
            Pair("SOLVED ANSWER", "When slit widths exceed the wavelength scale, each slit acts as an independent broad source of incoherent wavelets. The phase synchronization breaks down, causing individual fringes to overlap and wash out into a uniform background radiation field.")
        )
        "SAMPLE_PAPER" -> listOf(
            Pair("SECTION A (Multiple Choice)", "Pick the correct formula representing the time complexity of resolving recursive binary divisions of scale N:"),
            Pair("SOLVED SAMPLE ANSWER", "T(N) = 2T(N/2) + O(N). Solving via Master Theorem reveals case 2: T(N) = O(N log N). This indicates balanced splits."),
            Pair("SECTION B: Physics Numerical", "Calculate the velocity of an electron orbiting in the first Bohr orbit of atomic hydrogen."),
            Pair("SOLVED SAMPLE ANSWER", "v1 = e^2 / (2 * ε0 * h) ≈ 2.18 × 10^6 m/s. This represents roughly 1/137 the speed of light (often called the Fine Structure Constant!). Keep this fraction saved in memory for fast estimation.")
        )
        else -> listOf(
            Pair("CORE TRICK: Organic Reactions", "How to remember Aldol condensation reactions easily?"),
            Pair("RETENTION FORMULA", "Aldol requires 'Alpha-Hydrogen'! \n1. Aldehyde + Dilute NaOH -> β-hydroxyaldehyde (Aldol).\n2. Heat -> α,β-unsaturated aldehyde.\nAlways spot the adjacent Carbon first, strip two hydrogens and one oxygen to snap form the double bond straight away!"),
            Pair("MANDATORY BOARD FORMULAS", "Quadratic Root: x = (-b ± √(b^2 - 4ac)) / 2a.\nLens Maker: 1/f = (μ - 1) * (1/R1 - 1/R2).\nGauss Electric Flux: Φ = ∮ E•dA = q(enclosed) / ε0.")
        )
    }

    items.forEach { (heading, text) ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (heading.contains("SOLVED") || heading.contains("RETENTION")) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = if (heading.contains("SOLVED") || heading.contains("RETENTION")) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
