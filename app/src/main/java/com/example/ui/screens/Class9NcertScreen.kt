package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminContentItem
import com.example.data.model.Class9Chapter
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.Class9HumanitiesAndPapersCatalog
import com.example.data.model.Class9SamplePaper
import com.example.data.model.Class9Subject
import com.example.data.model.DifficultyLevel
import com.example.data.model.ExamPaperCategory
import com.example.data.model.NcertQuestion
import com.example.data.model.NcertQuestionType
import com.example.data.model.StudentProgress
import com.example.data.pdf.KharePdfHelper
import com.example.data.pdf.OfflineCacheHelper
import com.example.ui.components.StatusPill
import com.example.ui.components.SubjectVisualDiagramsDeck
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class IndexedNcertQuestion(
    val subject: Class9Subject,
    val chapter: Class9Chapter,
    val question: NcertQuestion
)

private val khareModeTabs = listOf(
    3 to "Lessons",
    0 to "NCERT Q&A",
    1 to "Sample Papers",
    2 to "Book PDF",
    5 to "Notes & Maps",
    4 to "Syllabus"
)

@Composable
fun Class9NcertScreen(
    selectedSubjectId: String = Class9ExtendedSubjectsCatalog.allSevenSubjects.first().id,
    onSelectSubjectId: (String) -> Unit = {},
    selectedMode: Int = 0,
    onSelectMode: (Int) -> Unit = {},
    studyMedium: String = "English",
    progress: StudentProgress = StudentProgress(),
    adminItems: List<AdminContentItem> = emptyList(),
    onToggleChapterCompleted: (String) -> Unit = {},
    onRecordRecentChapter: (String) -> Unit = {},
    onToggleQuestionBookmark: (String) -> Unit = {},
    onMarkChapterOffline: (String, Boolean) -> Unit = { _, _ -> },
    onSaveToNotes: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onAskAi: (subject: String, question: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val subjects = remember(adminItems) { Class9ExtendedSubjectsCatalog.mergedSubjects(adminItems) }
    val allSamplePapers = remember(adminItems) { Class9ExtendedSubjectsCatalog.mergedSamplePapers(adminItems) }

    var localSubjectId by rememberSaveable { mutableStateOf(selectedSubjectId) }
    if (localSubjectId != selectedSubjectId) {
        localSubjectId = selectedSubjectId
    }

    var sidebarExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedChapterId by rememberSaveable { mutableStateOf("ALL") }
    var selectedType by rememberSaveable { mutableStateOf<NcertQuestionType?>(null) }
    var globalSearchAllSubjects by rememberSaveable { mutableStateOf(false) }
    var showBookmarksOnly by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activePaperId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAllPapers by rememberSaveable { mutableStateOf(false) }
    var selectedPaperCategory by rememberSaveable { mutableStateOf<ExamPaperCategory?>(null) }
    var selectedPaperDifficulty by rememberSaveable { mutableStateOf<DifficultyLevel?>(null) }
    var showAllSyllabus by rememberSaveable { mutableStateOf(false) }

    var readerChapter by remember { mutableStateOf<Class9Chapter?>(null) }
    var pdfViewerTitle by remember { mutableStateOf<String?>(null) }
    var pdfViewerFile by remember { mutableStateOf<File?>(null) }

    val activeSubject = subjects.firstOrNull { it.id == localSubjectId } ?: subjects.first()
    val activeAccent = Color(activeSubject.accentHex)
    val subjectPapers = allSamplePapers.filter { it.subjectId == activeSubject.id }
    val activePaper = allSamplePapers.firstOrNull { it.id == activePaperId }

    val completedSet = remember(progress.completedChapterIds) { progress.completedChapterIds.toSet() }
    val bookmarkSet = remember(progress.bookmarkedQuestionIds) { progress.bookmarkedQuestionIds.toSet() }
    val offlineSet = remember(progress.downloadedChapterIds) { progress.downloadedChapterIds.toSet() }

    fun openChapterPdf(subject: Class9Subject, chapter: Class9Chapter) {
        onRecordRecentChapter(chapter.id)
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                OfflineCacheHelper.getOfflineChapterFile(context, subject.id, chapter.number)
                    ?: KharePdfHelper.generateChapterPdf(context, subject, chapter)
            }
            pdfViewerTitle = "${Class9ExtendedSubjectsCatalog.khareTitleFor(subject)} • Ch ${chapter.number}: ${chapter.title}"
            pdfViewerFile = file
        }
    }

    fun toggleOfflineChapter(subject: Class9Subject, chapter: Class9Chapter, download: Boolean) {
        scope.launch {
            withContext(Dispatchers.IO) {
                if (download) {
                    OfflineCacheHelper.saveChapterOffline(context, subject, chapter)
                } else {
                    OfflineCacheHelper.removeChapterOffline(context, subject.id, chapter.number)
                }
            }
            onMarkChapterOffline(chapter.id, download)
        }
    }

    fun openPaperPdf(paper: Class9SamplePaper) {
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                KharePdfHelper.generateSamplePaperPdf(context, paper)
            }
            pdfViewerTitle = paper.title
            pdfViewerFile = file
        }
    }

    readerChapter?.let { ch ->
        KhareChapterBookReaderDialog(
            subject = activeSubject,
            chapter = ch,
            onDismiss = { readerChapter = null },
            onGeneratePdf = {
                readerChapter = null
                openChapterPdf(activeSubject, ch)
            }
        )
    }

    val currentPdf = pdfViewerFile
    if (currentPdf != null && pdfViewerTitle != null) {
        KharePdfViewerDialog(
            title = pdfViewerTitle!!,
            pdfFile = currentPdf,
            onDismiss = {
                pdfViewerFile = null
                pdfViewerTitle = null
            }
        )
    }

    if (selectedMode == 1 && activePaper != null) {
        BackHandler { activePaperId = null }
        SamplePaperDetailView(
            paper = activePaper,
            onBack = { activePaperId = null },
            onOpenPdf = { openPaperPdf(activePaper) },
            onAskAi = onAskAi
        )
        return
    }

    val khareTitle = Class9ExtendedSubjectsCatalog.khareTitleFor(activeSubject)
    val khareShort = Class9ExtendedSubjectsCatalog.khareShortNameFor(activeSubject)

    Row(modifier = Modifier.fillMaxSize()) {
        KhareSubjectSidebar(
            subjects = subjects,
            selectedSubjectId = activeSubject.id,
            expanded = sidebarExpanded,
            onToggleExpanded = { sidebarExpanded = !sidebarExpanded },
            onSelectSubject = { subId ->
                localSubjectId = subId
                onSelectSubjectId(subId)
                selectedChapterId = "ALL"
                activePaperId = null
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .testTag("class9_ncert_list"),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                TasleemGlassCard(accentColor = activeAccent) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(text = "${khareTitle.uppercase()} • $studyMedium MEDIUM (2026–27)", color = activeAccent)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = khareTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = activeAccent
                            )
                            Text(
                                text = activeSubject.textbookTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = khareSubjectIcon(activeSubject.id),
                            contentDescription = khareTitle,
                            tint = activeAccent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val subQs = activeSubject.chapters.sumOf { it.questions.size }
                        val doneInSub = activeSubject.chapters.count { it.id in completedSet }
                        Class9StatBadge("Done", "$doneInSub/${activeSubject.chapters.size}", NeonEmerald, Modifier.weight(1f))
                        Class9StatBadge("NCERT Qs", "$subQs", CyberGold, Modifier.weight(1f))
                        Class9StatBadge("Papers", "${subjectPapers.size}", activeAccent, Modifier.weight(1f))
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(khareModeTabs, key = { it.first }) { (modeIdx, label) ->
                        FilterChip(
                            selected = selectedMode == modeIdx,
                            onClick = { onSelectMode(modeIdx) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = activeAccent.copy(alpha = 0.22f),
                                selectedLabelColor = activeAccent
                            ),
                            modifier = Modifier.testTag("class9_mode_$modeIdx")
                        )
                    }
                }
            }

            when (selectedMode) {
                3 -> {
                    khareLessonsItems(
                        subject = activeSubject,
                        studyMedium = studyMedium,
                        completedChapterIds = completedSet,
                        downloadedChapterIds = offlineSet,
                        onToggleCompleted = { ch -> onToggleChapterCompleted(ch.id) },
                        onToggleOffline = { ch, download -> toggleOfflineChapter(activeSubject, ch, download) },
                        onOpenChapterPdf = { ch -> openChapterPdf(activeSubject, ch) },
                        onSaveToNotes = onSaveToNotes,
                        onAskAi = onAskAi
                    )
                }

                2 -> {
                    khareBookPdfItems(
                        subject = activeSubject,
                        subjectPapers = subjectPapers,
                        downloadedChapterIds = offlineSet,
                        onReadChapter = { ch ->
                            onRecordRecentChapter(ch.id)
                            readerChapter = ch
                        },
                        onPreviewChapterPdf = { ch -> openChapterPdf(activeSubject, ch) },
                        onToggleOffline = { ch, download -> toggleOfflineChapter(activeSubject, ch, download) },
                        onPreviewPaperPdf = { paper -> openPaperPdf(paper) },
                        onOpenOfficialNcert = {
                            if (!KharePdfHelper.openOfficialNcertPortal(context)) {
                                Toast.makeText(context, "No browser found for ncert.nic.in", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }

                5 -> {
                    // Notes, SST Dates, Diagrams, Grammar & Vocabulary
                    if (activeSubject.id in setOf("c9_math", "c9_sci", "c9_sst")) {
                        item(key = "notes_diagram_${activeSubject.id}") {
                            SubjectVisualDiagramsDeck(subjectId = activeSubject.id)
                        }
                    }
                    if (activeSubject.id == "c9_sst") {
                        item {
                            Text(
                                "Important Dates & Events (SST Class 9)",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(Class9ExtendedSubjectsCatalog.sstImportantDates, key = { it.year + it.eventTitle }) { dt ->
                            TasleemGlassCard(accentColor = CyberGold) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    StatusPill(dt.year, CyberGold)
                                    StatusPill(dt.chapter, ElectricCyan)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(dt.eventTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(dt.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        Text(
                            "Grammar, Formulas & Vocabulary Vault",
                            style = MaterialTheme.typography.titleMedium,
                            color = activeAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val matchingGrammar = Class9ExtendedSubjectsCatalog.grammarAndVocabNotes.filter {
                        activeSubject.id !in setOf("c9_eng", "c9_hin", "c9_san") || it.subject.equals(activeSubject.name, ignoreCase = true)
                    }
                    items(matchingGrammar, key = { it.id }) { card ->
                        TasleemGlassCard(accentColor = NeonViolet) {
                            StatusPill(card.subject.uppercase(), NeonViolet)
                            Spacer(Modifier.height(6.dp))
                            Text(card.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(card.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            card.rulesAndExamples.forEach { rule ->
                                Text("• $rule", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }

                0 -> {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = {
                                Text(
                                    if (globalSearchAllSubjects) "Global Search (All 7 Class 9 Subjects)"
                                    else "Search $khareTitle NCERT Q&A"
                                )
                            },
                            placeholder = { Text("Search chapter, formula, or question") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = activeAccent) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("class9_search_input")
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = globalSearchAllSubjects,
                                    onClick = { globalSearchAllSubjects = !globalSearchAllSubjects },
                                    label = { Text(if (globalSearchAllSubjects) "All 7 Subjects" else "Only $khareShort") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = showBookmarksOnly,
                                    onClick = { showBookmarksOnly = !showBookmarksOnly },
                                    label = { Text("Bookmarked (${bookmarkSet.size})") }
                                )
                            }
                        }
                    }

                    if (!globalSearchAllSubjects) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedChapterId == "ALL",
                                        onClick = { selectedChapterId = "ALL" },
                                        label = { Text("All Ch (${activeSubject.chapters.size})") }
                                    )
                                }
                                items(activeSubject.chapters, key = { it.id }) { ch ->
                                    FilterChip(
                                        selected = selectedChapterId == ch.id,
                                        onClick = { selectedChapterId = ch.id },
                                        label = { Text("Ch ${ch.number}: ${ch.title.take(14)}") }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedType == null,
                                    onClick = { selectedType = null },
                                    label = { Text("All Types") }
                                )
                            }
                            items(NcertQuestionType.entries) { qType ->
                                FilterChip(
                                    selected = selectedType == qType,
                                    onClick = { selectedType = if (selectedType == qType) null else qType },
                                    label = { Text(qType.label) }
                                )
                            }
                        }
                    }

                    val scopedSubjects = if (globalSearchAllSubjects) subjects else listOf(activeSubject)
                    val filtered = scopedSubjects
                        .flatMap { sub ->
                            sub.chapters
                                .filter { globalSearchAllSubjects || selectedChapterId == "ALL" || it.id == selectedChapterId }
                                .flatMap { ch -> ch.questions.map { q -> IndexedNcertQuestion(sub, ch, q) } }
                        }
                        .filter { selectedType == null || it.question.type == selectedType }
                        .filter { !showBookmarksOnly || it.question.id in bookmarkSet }
                        .filter {
                            val query = searchQuery.trim()
                            query.isEmpty() ||
                                it.subject.name.contains(query, ignoreCase = true) ||
                                it.chapter.title.contains(query, ignoreCase = true) ||
                                it.question.question.contains(query, ignoreCase = true) ||
                                it.question.solution.contains(query, ignoreCase = true) ||
                                it.question.referenceTag.contains(query, ignoreCase = true)
                        }

                    if (filtered.isEmpty()) {
                        item {
                            TasleemGlassCard(accentColor = CyberGold) {
                                Text("No matching NCERT questions found", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Clear filters or tap 'Ask AI' to ask $khareTitle Tutor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.question.id }) { entry ->
                            NcertQuestionCard(
                                entry = entry,
                                isBookmarked = entry.question.id in bookmarkSet,
                                onToggleBookmark = { onToggleQuestionBookmark(entry.question.id) },
                                onSaveToNotes = onSaveToNotes,
                                onAskAi = onAskAi
                            )
                        }
                    }
                }

                1 -> {
                    item {
                        TasleemGlassCard(accentColor = activeAccent) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null, tint = activeAccent)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (showAllPapers) "All 2026–27 Sample Papers" else "$khareTitle Sample Papers",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = activeAccent
                                    )
                                }
                                FilterChip(
                                    selected = showAllPapers,
                                    onClick = { showAllPapers = !showAllPapers },
                                    label = { Text(if (showAllPapers) "All (${allSamplePapers.size})" else "Only $khareShort") }
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedPaperCategory == null,
                                        onClick = { selectedPaperCategory = null },
                                        label = { Text("All Types") }
                                    )
                                }
                                items(ExamPaperCategory.entries) { cat ->
                                    FilterChip(
                                        selected = selectedPaperCategory == cat,
                                        onClick = { selectedPaperCategory = if (selectedPaperCategory == cat) null else cat },
                                        label = { Text(cat.label) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf(DifficultyLevel.Easy, DifficultyLevel.Medium, DifficultyLevel.Hard)) { diff ->
                                    FilterChip(
                                        selected = selectedPaperDifficulty == diff,
                                        onClick = { selectedPaperDifficulty = if (selectedPaperDifficulty == diff) null else diff },
                                        label = { Text(diff.label) }
                                    )
                                }
                            }
                        }
                    }

                    val displayedPapers = (if (showAllPapers) allSamplePapers else subjectPapers)
                        .filter { paper ->
                            val meta = Class9ExtendedSubjectsCatalog.paperMetadata(paper.id)
                            (selectedPaperCategory == null || meta.category == selectedPaperCategory) &&
                                (selectedPaperDifficulty == null || meta.difficulty == selectedPaperDifficulty)
                        }
                    items(displayedPapers, key = { it.id }) { paper ->
                        val accent = Color(paper.accentHex)
                        val meta = Class9ExtendedSubjectsCatalog.paperMetadata(paper.id)
                        TasleemGlassCard(
                            accentColor = accent,
                            onClick = { activePaperId = paper.id },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sample_paper_${paper.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(text = meta.category.label, color = accent)
                                StatusPill(text = "${meta.difficulty.label} • ${paper.totalMarks}M", color = CyberGold)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(paper.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = paper.instructions.firstOrNull().orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { openPaperPdf(paper) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF")
                                }
                                Button(
                                    onClick = { activePaperId = paper.id },
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF001B21)),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("Solve (${paper.questions.size} Qs)")
                                }
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        TasleemGlassCard(accentColor = CyberGold) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$khareTitle • Blueprint 2026–27",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberGold,
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = showAllSyllabus,
                                    onClick = { showAllSyllabus = !showAllSyllabus },
                                    label = { Text(if (showAllSyllabus) "All Subjects" else khareShort) }
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "• Theory: 80 Marks (3 Hours) + Internal Assessment: 20 Marks (IT Code 402: 50+50).\n" +
                                    "• Question Mix: 50% Competency/Case-Based, 20% MCQs & Assertion-Reason, 30% Short/Long Answer.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val weightages = Class9HumanitiesAndPapersCatalog.unitWeightages.filter {
                        showAllSyllabus || it.subjectId == activeSubject.id
                    }
                    items(weightages) { unit ->
                        TasleemGlassCard(accentColor = activeAccent) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(text = unit.subjectName.uppercase(), color = NeonEmerald)
                                StatusPill(text = "${unit.theoryMarks} Marks", color = CyberGold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(unit.unitName, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = unit.chaptersCovered,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun NcertQuestionCard(
    entry: IndexedNcertQuestion,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onSaveToNotes: (String, String, String, String) -> Unit,
    onAskAi: (String, String) -> Unit
) {
    var expanded by rememberSaveable(entry.question.id) { mutableStateOf(false) }
    val accent = Color(entry.subject.accentHex)
    val marksCategory = when {
        entry.question.marks <= 1 -> "Very Short (1M)"
        entry.question.marks in 2..3 -> "Short (${entry.question.marks}M)"
        else -> "Long (${entry.question.marks}M)"
    }

    TasleemGlassCard(
        accentColor = accent,
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ncert_q_${entry.question.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(text = entry.question.referenceTag, color = accent)
                StatusPill(text = marksCategory, color = CyberGold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark question",
                        tint = if (isBookmarked) CyberGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Hide solution" else "Show solution",
                    tint = accent
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${entry.subject.name} • Ch ${entry.chapter.number}: ${entry.chapter.title} • ${entry.question.type.label}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = entry.question.question,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Step-by-Step Solution",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = entry.question.solution,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onSaveToNotes(
                                "Class 9 (2026–27)",
                                Class9ExtendedSubjectsCatalog.khareTitleFor(entry.subject),
                                "${entry.chapter.title} (${entry.question.referenceTag})",
                                "Q: ${entry.question.question}\n\nSol:\n${entry.question.solution}"
                            )
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save Note", maxLines = 1)
                    }
                    Button(
                        onClick = {
                            onAskAi(
                                entry.subject.name,
                                "Class 9 NCERT (2026–27) ${entry.chapter.title}: Explain this step by step: ${entry.question.question}"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = Color.White),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ask AI", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun SamplePaperDetailView(
    paper: Class9SamplePaper,
    onBack: () -> Unit,
    onOpenPdf: () -> Unit,
    onAskAi: (String, String) -> Unit
) {
    val selectedMcqAnswers = remember(paper.id) { mutableStateMapOf<String, Int>() }
    val revealedSolutions = remember(paper.id) { mutableStateMapOf<String, Boolean>() }
    var revealAll by remember(paper.id) { mutableStateOf(false) }

    val mcqQuestions = paper.questions.filter { it.options.isNotEmpty() && it.correctOptionIndex != null }
    val mcqCorrect = mcqQuestions.count { selectedMcqAnswers[it.id] == it.correctOptionIndex }
    val accent = Color(paper.accentHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sample_paper_detail"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("sample_paper_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to papers")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Khare ${paper.subjectName} • ${paper.session}", style = MaterialTheme.typography.labelSmall, color = accent)
                    Text(paper.title, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onOpenPdf, modifier = Modifier.testTag("sample_paper_pdf_btn")) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Open Paper PDF", tint = accent)
                }
            }
        }

        item {
            TasleemGlassCard(accentColor = accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = "${paper.totalMarks} Marks • ${paper.duration}", color = CyberGold)
                    if (mcqQuestions.isNotEmpty()) {
                        StatusPill(text = "MCQ Score: $mcqCorrect/${mcqQuestions.size}", color = NeonEmerald)
                    }
                }
                Spacer(Modifier.height(8.dp))
                paper.instructions.forEach { inst ->
                    Text("• $inst", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { revealAll = !revealAll },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (revealAll) "Hide Solutions" else "All Solutions")
                    }
                    Button(
                        onClick = onOpenPdf,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF001B21)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open PDF")
                    }
                }
            }
        }

        items(paper.questions, key = { it.id }) { q ->
            val showSol = revealAll || (revealedSolutions[q.id] == true)
            val chosenOpt = selectedMcqAnswers[q.id]

            TasleemGlassCard(accentColor = accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = "${q.qNumber} • ${q.sectionLabel}", color = accent)
                    StatusPill(text = "${q.marks}M", color = CyberGold)
                }
                Spacer(Modifier.height(8.dp))
                Text(q.question, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)

                if (q.options.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    q.options.forEachIndexed { idx, opt ->
                        val isPicked = chosenOpt == idx
                        val isCorrect = idx == q.correctOptionIndex
                        val borderCol = when {
                            chosenOpt == null -> MaterialTheme.colorScheme.outline
                            isCorrect -> NeonEmerald
                            isPicked -> CrimsonAlert
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            onClick = { if (chosenOpt == null) selectedMcqAnswers[q.id] = idx },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, borderCol),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${('A' + idx)}. $opt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                if (chosenOpt != null && isCorrect) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = NeonEmerald, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { revealedSolutions[q.id] = !showSol }) {
                        Text(if (showSol) "Hide Marking Scheme" else "View Marking Scheme")
                    }
                    TextButton(
                        onClick = {
                            onAskAi(
                                paper.subjectName,
                                "Class 9 Sample Paper (2026–27) ${q.sectionLabel}: Explain clearly: ${q.question}"
                            )
                        }
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp), tint = NeonViolet)
                        Spacer(Modifier.width(4.dp))
                        Text("Ask AI", color = NeonViolet)
                    }
                }

                AnimatedVisibility(visible = showSol) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = q.solution,
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonEmerald,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun Class9StatBadge(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
