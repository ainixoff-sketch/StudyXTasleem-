package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminContentItem
import com.example.data.model.AdminItemType
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.DifficultyLevel
import com.example.data.pdf.OfflineCacheHelper
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.viewmodel.UiState
import java.io.File

@Composable
fun AdminPanelScreen(
    adminItemsState: UiState<List<AdminContentItem>>,
    onSaveAdminItem: (
        itemId: String?,
        itemType: AdminItemType,
        subjectId: String,
        title: String,
        subtitle: String,
        body: String,
        difficulty: String,
        medium: String,
        localPdfPath: String
    ) -> Unit,
    onDeleteAdminItem: (String) -> Unit
) {
    val context = LocalContext.current
    var editingItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedType by rememberSaveable { mutableStateOf(AdminItemType.QA) }
    var selectedSubjectId by rememberSaveable { mutableStateOf("c9_math") }
    var customSubjectId by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var subtitle by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var difficulty by rememberSaveable { mutableStateOf(DifficultyLevel.Medium.name) }
    var medium by rememberSaveable { mutableStateOf("Both") }
    var localPdfPath by rememberSaveable { mutableStateOf("") }

    var previewPdfFile by remember { mutableStateOf<File?>(null) }
    var previewPdfTitle by remember { mutableStateOf("") }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = OfflineCacheHelper.saveUploadedAdminPdf(context, uri, title.ifBlank { "admin_doc" })
            localPdfPath = savedPath
            if (title.isBlank()) title = "Uploaded Class 9 PDF"
            Toast.makeText(context, "PDF imported into private library", Toast.LENGTH_SHORT).show()
        }
    }

    if (previewPdfFile != null) {
        KharePdfViewerDialog(
            title = previewPdfTitle,
            pdfFile = previewPdfFile!!,
            onDismiss = { previewPdfFile = null }
        )
    }

    val subjects = Class9ExtendedSubjectsCatalog.allSevenSubjects
    val itemsList = (adminItemsState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_panel_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TasleemGlassCard(accentColor = NeonViolet) {
                StatusPill("OWNER CMS • STUDYXTASLEEM ADMIN", NeonViolet)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Manage Class 9 Subjects, Q&As, Papers, MCQs & PDFs",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Everything published here syncs via Firestore and appears live inside Subjects, Sample Papers, and Online Tests.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            TasleemGlassCard(accentColor = ElectricCyan) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (editingItemId == null) "Publish New Content" else "Editing Existing Item",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElectricCyan
                    )
                    if (editingItemId != null) {
                        TextButton(onClick = {
                            editingItemId = null
                            title = ""
                            subtitle = ""
                            body = ""
                            localPdfPath = ""
                        }) { Text("Cancel Edit") }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Content Type", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AdminItemType.entries) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCyan
                            )
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("Target Subject", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(subjects) { sub ->
                        FilterChip(
                            selected = selectedSubjectId == sub.id,
                            onClick = { selectedSubjectId = sub.id },
                            label = { Text(sub.name) }
                        )
                    }
                }

                if (selectedType == AdminItemType.SUBJECT) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customSubjectId,
                        onValueChange = { customSubjectId = it },
                        label = { Text("New Subject ID (e.g., c9_comp)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Question") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_title_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / NCERT Tag / Answer Hint") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = {
                        Text(
                            if (selectedType == AdminItemType.MCQ) "Options separated by | (1st option = correct answer)"
                            else "Lesson Content / Solution / Syllabus Details"
                        )
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("admin_body_input")
                )

                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Easy", "Medium", "Hard").forEach { diff ->
                        FilterChip(
                            selected = difficulty == diff,
                            onClick = { difficulty = diff },
                            label = { Text(diff) }
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Both", "English", "Hindi").forEach { med ->
                        FilterChip(
                            selected = medium == med,
                            onClick = { medium = med },
                            label = { Text(med) }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (localPdfPath.isBlank()) "Attach PDF Document (Photo/Doc Picker)" else "PDF Attached (${File(localPdfPath).name})")
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val effectiveSub = if (selectedType == AdminItemType.SUBJECT && customSubjectId.isNotBlank()) {
                            customSubjectId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                        } else {
                            selectedSubjectId
                        }
                        if (title.isBlank()) {
                            Toast.makeText(context, "Enter a title first", Toast.LENGTH_SHORT).show()
                        } else {
                            onSaveAdminItem(
                                editingItemId,
                                selectedType,
                                effectiveSub,
                                title,
                                subtitle,
                                body.ifBlank { title },
                                difficulty,
                                medium,
                                localPdfPath
                            )
                            editingItemId = null
                            title = ""
                            subtitle = ""
                            body = ""
                            localPdfPath = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_publish_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (editingItemId == null) "Publish to StudyXTasleem" else "Save Changes", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text(
                "Published Admin Items (${itemsList.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(itemsList, key = { it.id }) { item ->
            TasleemGlassCard(accentColor = NeonEmerald) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(item.typeEnum().label, NeonViolet)
                        StatusPill(item.medium, ElectricCyan)
                        StatusPill(item.difficulty, CyberGold)
                    }
                    Row {
                        if (item.localPdfPath.isNotBlank() && File(item.localPdfPath).exists()) {
                            IconButton(onClick = {
                                previewPdfTitle = item.title
                                previewPdfFile = File(item.localPdfPath)
                            }) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "Open PDF", tint = NeonEmerald)
                            }
                        }
                        IconButton(onClick = {
                            editingItemId = item.id
                            selectedType = item.typeEnum()
                            selectedSubjectId = item.subjectId
                            title = item.title
                            subtitle = item.subtitle
                            body = item.body
                            difficulty = item.difficulty
                            medium = item.medium
                            localPdfPath = item.localPdfPath
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit item", tint = ElectricCyan)
                        }
                        IconButton(onClick = { onDeleteAdminItem(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete item", tint = CrimsonAlert)
                        }
                    }
                }
                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (item.subtitle.isNotBlank()) {
                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(4.dp))
                Text(item.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
