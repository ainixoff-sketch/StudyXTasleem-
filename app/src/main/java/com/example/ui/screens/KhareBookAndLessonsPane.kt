package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Class9Chapter
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.Class9SamplePaper
import com.example.data.model.Class9Subject
import com.example.data.pdf.KharePdfHelper
import com.example.data.pdf.OfflineCacheHelper
import com.example.ui.components.StatusPill
import com.example.ui.components.SubjectVisualDiagramsDeck
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun khareSubjectIcon(subjectId: String): ImageVector = when (subjectId) {
    "c9_math" -> Icons.Default.Calculate
    "c9_sci" -> Icons.Default.Science
    "c9_sst" -> Icons.Default.Public
    "c9_eng" -> Icons.Default.AutoStories
    "c9_hin" -> Icons.Default.Translate
    "c9_san" -> Icons.Default.HistoryEdu
    "c9_it" -> Icons.Default.Computer
    else -> Icons.Default.School
}

@Composable
fun KhareSubjectSidebar(
    subjects: List<Class9Subject>,
    selectedSubjectId: String,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectSubject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .width(if (expanded) 152.dp else 74.dp)
            .fillMaxHeight()
            .testTag("khare_sidebar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                onClick = onToggleExpanded,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("khare_sidebar_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (expanded) {
                        Text(
                            text = "KHARE 9TH",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ChevronLeft else Icons.Default.ChevronRight,
                        contentDescription = if (expanded) "Collapse Khare sidebar" else "Expand Khare sidebar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            subjects.forEach { subject ->
                val isSelected = subject.id == selectedSubjectId
                val accent = Color(subject.accentHex)
                val title = Class9ExtendedSubjectsCatalog.khareTitleFor(subject)
                val shortName = Class9ExtendedSubjectsCatalog.khareShortNameFor(subject)

                Surface(
                    onClick = { onSelectSubject(subject.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("khare_side_${subject.id}")
                ) {
                    if (expanded) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = khareSubjectIcon(subject.id),
                                contentDescription = title,
                                tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) accent else MaterialTheme.colorScheme.onBackground,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${subject.chapters.size} Ch • 26–27",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = khareSubjectIcon(subject.id),
                                contentDescription = title,
                                tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "Khare\n$shortName",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

fun LazyListScope.khareLessonsItems(
    subject: Class9Subject,
    studyMedium: String,
    completedChapterIds: Set<String>,
    downloadedChapterIds: Set<String>,
    onToggleCompleted: (Class9Chapter) -> Unit,
    onToggleOffline: (Class9Chapter, Boolean) -> Unit,
    onOpenChapterPdf: (Class9Chapter) -> Unit,
    onSaveToNotes: (String, String, String, String) -> Unit,
    onAskAi: (String, String) -> Unit
) {
    val accent = Color(subject.accentHex)
    val khareTitle = Class9ExtendedSubjectsCatalog.khareTitleFor(subject)

    item(key = "khare_lessons_intro_${subject.id}") {
        TasleemGlassCard(accentColor = accent) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "$khareTitle • $studyMedium Medium Guide",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Chapter intros, step-by-step teaching, solved examples, formulas, offline download, and one-tap PDF export.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (subject.id in setOf("c9_math", "c9_sci", "c9_sst")) {
        item(key = "khare_diagrams_${subject.id}") {
            SubjectVisualDiagramsDeck(subjectId = subject.id)
        }
    }

    items(subject.chapters, key = { "lesson_${it.id}" }) { chapter ->
        KhareLessonChapterCard(
            subject = subject,
            chapter = chapter,
            studyMedium = studyMedium,
            isCompleted = chapter.id in completedChapterIds,
            isDownloaded = chapter.id in downloadedChapterIds,
            onToggleCompleted = { onToggleCompleted(chapter) },
            onToggleOffline = { onToggleOffline(chapter, chapter.id !in downloadedChapterIds) },
            onOpenChapterPdf = { onOpenChapterPdf(chapter) },
            onSaveToNotes = onSaveToNotes,
            onAskAi = onAskAi
        )
    }
}

@Composable
private fun KhareLessonChapterCard(
    subject: Class9Subject,
    chapter: Class9Chapter,
    studyMedium: String,
    isCompleted: Boolean,
    isDownloaded: Boolean,
    onToggleCompleted: () -> Unit,
    onToggleOffline: () -> Unit,
    onOpenChapterPdf: () -> Unit,
    onSaveToNotes: (String, String, String, String) -> Unit,
    onAskAi: (String, String) -> Unit
) {
    val context = LocalContext.current
    var expanded by rememberSaveable("lesson_${chapter.id}") { mutableStateOf(chapter.number == 1) }
    val accent = Color(subject.accentHex)
    val khareTitle = Class9ExtendedSubjectsCatalog.khareTitleFor(subject)
    val displayTitle = Class9ExtendedSubjectsCatalog.displayChapterTitle(chapter, studyMedium)

    TasleemGlassCard(
        accentColor = if (isCompleted) NeonEmerald else accent,
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("khare_lesson_${chapter.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(text = "CH ${chapter.number}", color = accent)
                StatusPill(text = "${chapter.questions.size} Qs", color = CyberGold)
                if (isCompleted) {
                    StatusPill(text = "DONE", color = NeonEmerald)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleCompleted) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (isCompleted) "Completed" else "Mark completed",
                        tint = if (isCompleted) NeonEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse lesson" else "Expand lesson",
                    tint = accent
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(displayTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text(
            text = chapter.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (chapter.teachingLesson.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "$khareTitle • Concept Teaching",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = chapter.teachingLesson,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                if (chapter.solvedExample.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Solved Step-by-Step Example",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = chapter.solvedExample,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                if (chapter.keyPoints.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Important Points & Definitions",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberGold,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            chapter.keyPoints.forEach { pt ->
                                Text("• $pt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }

                if (chapter.formulas.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Key Formulas / Quick Rules",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGold,
                            fontWeight = FontWeight.Bold
                        )
                        chapter.formulas.forEach { formula ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = formula,
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenChapterPdf,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onToggleOffline,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                            contentDescription = null,
                            tint = if (isDownloaded) NeonEmerald else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isDownloaded) "Offline" else "Save Off", maxLines = 1)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onSaveToNotes(
                                "Class 9 (2026–27)",
                                khareTitle,
                                "Ch ${chapter.number}: ${chapter.title}",
                                "${chapter.teachingLesson}\n\n${chapter.solvedExample}"
                            )
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save Note", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val noteText = "StudyXTasleem • ${subject.name} Ch ${chapter.number}: ${chapter.title}\n\n${chapter.summary}\n\n${chapter.teachingLesson}"
                            if (!OfflineCacheHelper.sharePlainText(context, chapter.title, noteText)) {
                                Toast.makeText(context, "Unable to open share target", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share", maxLines = 1)
                    }
                }

                Button(
                    onClick = {
                        onAskAi(
                            subject.name,
                            "Teach me Class 9 NCERT ${subject.name} Chapter ${chapter.number} (${chapter.title}) in $studyMedium medium with 2 exam tips."
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ask $khareTitle AI Teacher")
                }
            }
        }
    }
}

fun LazyListScope.khareBookPdfItems(
    subject: Class9Subject,
    subjectPapers: List<Class9SamplePaper>,
    downloadedChapterIds: Set<String>,
    onReadChapter: (Class9Chapter) -> Unit,
    onPreviewChapterPdf: (Class9Chapter) -> Unit,
    onToggleOffline: (Class9Chapter, Boolean) -> Unit,
    onPreviewPaperPdf: (Class9SamplePaper) -> Unit,
    onOpenOfficialNcert: () -> Unit
) {
    val accent = Color(subject.accentHex)
    val khareTitle = Class9ExtendedSubjectsCatalog.khareTitleFor(subject)

    item(key = "khare_book_header_${subject.id}") {
        TasleemGlassCard(accentColor = accent) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StatusPill(text = "${khareTitle.uppercase()} BOOK & PDF", color = accent)
                    Spacer(Modifier.height(6.dp))
                    Text(subject.textbookTitle, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Read offline chapters or generate, download & print A4 PDF booklets for $khareTitle.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = accent, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenOfficialNcert,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("khare_official_ncert_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Official NCERT eBook PDF Portal (ncert.nic.in)")
            }
        }
    }

    items(subject.chapters, key = { "pdf_ch_${it.id}" }) { chapter ->
        val isDownloaded = chapter.id in downloadedChapterIds
        TasleemGlassCard(accentColor = accent) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(text = "CHAPTER ${chapter.number}", color = accent)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isDownloaded) {
                        StatusPill(text = "OFFLINE SAVED", color = NeonEmerald)
                    }
                    IconButton(onClick = { onToggleOffline(chapter, !isDownloaded) }) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.Download,
                            contentDescription = "Offline save toggle",
                            tint = if (isDownloaded) NeonEmerald else accent
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(chapter.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(3.dp))
            Text(
                text = chapter.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onReadChapter(chapter) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("khare_read_book_${chapter.id}")
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Read Book")
                }
                Button(
                    onClick = { onPreviewChapterPdf(chapter) },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF001B21)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("khare_pdf_btn_${chapter.id}")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open PDF")
                }
            }
        }
    }

    if (subjectPapers.isNotEmpty()) {
        item(key = "khare_paper_pdf_header_${subject.id}") {
            Text(
                text = "$khareTitle • Sample Paper PDFs (2026–27)",
                style = MaterialTheme.typography.titleMedium,
                color = CyberGold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        items(subjectPapers, key = { "pdf_paper_${it.id}" }) { paper ->
            TasleemGlassCard(accentColor = CyberGold) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null, tint = CyberGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(paper.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onPreviewPaperPdf(paper) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = Color(0xFF1F1600)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("khare_paper_pdf_${paper.id}")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate & View Paper PDF (${paper.totalMarks}M)")
                }
            }
        }
    }
}

@Composable
fun KhareChapterBookReaderDialog(
    subject: Class9Subject,
    chapter: Class9Chapter,
    onDismiss: () -> Unit,
    onGeneratePdf: () -> Unit
) {
    val accent = Color(subject.accentHex)
    val khareTitle = Class9ExtendedSubjectsCatalog.khareTitleFor(subject)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$khareTitle • Book Reader",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Text(
                                text = "Ch ${chapter.number}: ${chapter.title}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = onGeneratePdf, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF", color = accent)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close book reader")
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TasleemGlassCard(accentColor = accent) {
                            Text("1. Chapter Overview", style = MaterialTheme.typography.titleMedium, color = accent)
                            Spacer(Modifier.height(6.dp))
                            Text(chapter.summary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (chapter.teachingLesson.isNotBlank()) {
                        item {
                            TasleemGlassCard(accentColor = ElectricCyan) {
                                Text("2. Complete Concept Lesson", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                                Spacer(Modifier.height(6.dp))
                                Text(chapter.teachingLesson, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    if (chapter.solvedExample.isNotBlank()) {
                        item {
                            TasleemGlassCard(accentColor = NeonEmerald) {
                                Text("3. Worked Example", style = MaterialTheme.typography.titleMedium, color = NeonEmerald)
                                Spacer(Modifier.height(6.dp))
                                Text(chapter.solvedExample, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    item {
                        TasleemGlassCard(accentColor = CyberGold) {
                            Text("4. Key Points & Formulas", style = MaterialTheme.typography.titleMedium, color = CyberGold)
                            Spacer(Modifier.height(6.dp))
                            chapter.keyPoints.forEach { pt ->
                                Text("• $pt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                            chapter.formulas.forEach { f ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        text = f,
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                    items(chapter.questions, key = { "reader_${it.id}" }) { q ->
                        TasleemGlassCard(accentColor = accent) {
                            StatusPill(text = "${q.referenceTag} • ${q.marks}M", color = accent)
                            Spacer(Modifier.height(6.dp))
                            Text(q.question, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text(q.solution, style = MaterialTheme.typography.bodySmall, color = NeonEmerald)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KharePdfViewerDialog(
    title: String,
    pdfFile: File,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var renderedPages by remember(pdfFile.absolutePath) { mutableStateOf<List<Bitmap>?>(null) }
    var renderError by remember(pdfFile.absolutePath) { mutableStateOf<String?>(null) }

    LaunchedEffect(pdfFile.absolutePath) {
        try {
            renderedPages = withContext(Dispatchers.IO) {
                KharePdfHelper.renderPdfPages(pdfFile)
            }
        } catch (e: Exception) {
            renderError = e.localizedMessage ?: "Could not render PDF pages"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(text = "STUDYXTASLEEM PDF VIEWER", color = ElectricCyan)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close PDF viewer")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (!KharePdfHelper.printOrSavePdf(context, pdfFile, title)) {
                                        Toast.makeText(context, "Print/Save PDF unavailable", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save / Print PDF")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!KharePdfHelper.sharePdf(context, pdfFile, title)) {
                                        Toast.makeText(context, "No PDF share target available", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share PDF")
                            }
                        }
                    }
                }

                when {
                    renderError != null -> {
                        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(renderError!!, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    renderedPages == null -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    else -> {
                        val pages = renderedPages.orEmpty()
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF10141D)),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(pages.size) { index ->
                                val bmp = pages[index]
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Page ${index + 1} of ${pages.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.LightGray,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "PDF Page ${index + 1}",
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(bmp.width.toFloat() / bmp.height.toFloat())
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
