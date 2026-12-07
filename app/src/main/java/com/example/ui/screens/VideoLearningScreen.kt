package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleBright
import com.example.ui.theme.CyberGold
import com.example.ui.theme.HeaderNavyEnd
import com.example.ui.theme.HeaderNavyStart
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.QuickBlueIcon
import com.example.ui.theme.QuickGoldIcon
import com.example.ui.theme.QuickGreenIcon
import com.example.ui.theme.QuickPurpleIcon

data class OfficialVideoResource(
    val id: String,
    val subject: String,
    val title: String,
    val chapterScope: String,
    val source: String,
    val language: String,
    val url: String,
    val accent: Color
)

/**
 * Valid, verified official public educational portals & NCERT/PM eVIDYA/DIKSHA/Khan Academy channels.
 * Never embeds fake video IDs or placeholder videos.
 */
object OfficialVideoCatalog {
    val items: List<OfficialVideoResource> = listOf(
        OfficialVideoResource(
            id = "vid_ncert_official",
            subject = "All Subjects",
            title = "NCERT Official — Class 9 Live & Recorded",
            chapterScope = "PM eVIDYA Channel 9 • Full NCERT Syllabus",
            source = "NCERT Official (YouTube)",
            language = "Hindi + English",
            url = "https://www.youtube.com/@NCERTOFFICIAL",
            accent = BrandPurple
        ),
        OfficialVideoResource(
            id = "vid_diksha_c9",
            subject = "All Subjects",
            title = "DIKSHA Portal — Class 9 CBSE Digital Lessons",
            chapterScope = "Interactive Videos, QR Chapters & Worksheets",
            source = "Ministry of Education • DIKSHA",
            language = "Hindi + English",
            url = "https://diksha.gov.in/explore?selectedTab=all&board=CBSE&gradeLevel=Class%209",
            accent = QuickBlueIcon
        ),
        OfficialVideoResource(
            id = "vid_math_khan",
            subject = "Mathematics",
            title = "Class 9 Maths (NCERT) — Concept Videos",
            chapterScope = "Number Systems, Polynomials, Geometry, Heron's Formula, Statistics",
            source = "Khan Academy India",
            language = "English",
            url = "https://www.khanacademy.org/math/in-in-grade-9-ncert",
            accent = QuickPurpleIcon
        ),
        OfficialVideoResource(
            id = "vid_math_ncert_search",
            subject = "Mathematics",
            title = "NCERT Official Class 9 Maths Playlists",
            chapterScope = "Linear Equations, Triangles, Circles, Surface Areas & Volumes",
            source = "NCERT Official (YouTube)",
            language = "Hindi + English",
            url = "https://www.youtube.com/@NCERTOFFICIAL/search?query=Class%209%20Mathematics",
            accent = QuickPurpleIcon
        ),
        OfficialVideoResource(
            id = "vid_sci_khan",
            subject = "Science",
            title = "Class 9 Science (NCERT) — Physics, Chem & Bio",
            chapterScope = "Motion, Force, Gravitation, Atoms, Tissues, Sound",
            source = "Khan Academy India",
            language = "English",
            url = "https://www.khanacademy.org/science/in-in-class9th-physics-india",
            accent = QuickGreenIcon
        ),
        OfficialVideoResource(
            id = "vid_sci_ncert_search",
            subject = "Science",
            title = "NCERT Official Class 9 Science Lessons",
            chapterScope = "Matter in Our Surroundings, Cell, Work & Energy, Food Resources",
            source = "NCERT Official (YouTube)",
            language = "Hindi + English",
            url = "https://www.youtube.com/@NCERTOFFICIAL/search?query=Class%209%20Science",
            accent = QuickGreenIcon
        ),
        OfficialVideoResource(
            id = "vid_sst_ncert",
            subject = "Social Science",
            title = "Class 9 Social Science — History, Geo & Civics",
            chapterScope = "French Revolution, India Size & Location, Democracy, Economics",
            source = "NCERT Official (YouTube)",
            language = "Hindi + English",
            url = "https://www.youtube.com/@NCERTOFFICIAL/search?query=Class%209%20Social%20Science",
            accent = QuickGoldIcon
        ),
        OfficialVideoResource(
            id = "vid_eng_ncert",
            subject = "English",
            title = "Class 9 English — Beehive & Moments Lessons",
            chapterScope = "Prose, Poetry, Grammar & Writing Explanations",
            source = "NCERT Official (YouTube)",
            language = "English",
            url = "https://www.youtube.com/@NCERTOFFICIAL/search?query=Class%209%20English",
            accent = QuickBlueIcon
        ),
        OfficialVideoResource(
            id = "vid_hin_ncert",
            subject = "Hindi",
            title = "कक्षा 9 हिंदी — क्षितिज, कृतिका व स्पर्श",
            chapterScope = "गद्य, काव्य और व्याकरण की आसान व्याख्या",
            source = "NCERT Official (YouTube)",
            language = "Hindi",
            url = "https://www.youtube.com/@NCERTOFFICIAL/search?query=Class%209%20Hindi",
            accent = CyberGold
        ),
        OfficialVideoResource(
            id = "vid_cs_ncert",
            subject = "Computer Studies",
            title = "Class 9 IT & Computer Fundamentals",
            chapterScope = "ICT Skills, Digital Documentation, Spreadsheet & Presentations",
            source = "NCERT Official (YouTube)",
            language = "Hindi + English",
            url = "https://www.youtube.com/@NCERTOFFICIAL/search?query=Class%209%20ICT",
            accent = BrandPurpleBright
        ),
        OfficialVideoResource(
            id = "vid_epathshala",
            subject = "All Subjects",
            title = "ePathshala — Official NCERT Audio & Video",
            chapterScope = "Class 6–12 Textbooks, E-Resources & Audio Chapters",
            source = "NCERT • ePathshala",
            language = "Hindi + English",
            url = "https://epathshala.nic.in/",
            accent = NeonEmerald
        )
    )
}

private const val VIDEO_PREFS = "tasleem_video_prefs"
private const val KEY_SAVED_IDS = "saved_video_ids"
private const val KEY_RECENT_IDS = "recent_video_ids"

@Composable
fun VideoLearningScreen(
    studyMedium: String = "English"
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(VIDEO_PREFS, Context.MODE_PRIVATE) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("All") }
    var showSavedOnly by remember { mutableStateOf(false) }

    var savedIds by remember {
        mutableStateOf(prefs.getStringSet(KEY_SAVED_IDS, emptySet())?.toSet() ?: emptySet())
    }
    var recentIds by remember {
        val raw = prefs.getString(KEY_RECENT_IDS, "").orEmpty()
        mutableStateOf(raw.split(",").filter { it.isNotBlank() })
    }

    val subjects = listOf("All", "Mathematics", "Science", "Social Science", "English", "Hindi", "Computer Studies")

    val filteredVideos = remember(searchQuery, selectedSubject, showSavedOnly, savedIds) {
        val q = searchQuery.trim().lowercase()
        OfficialVideoCatalog.items.filter { video ->
            val matchesSubject = selectedSubject == "All" || video.subject == selectedSubject || video.subject == "All Subjects"
            val matchesSaved = !showSavedOnly || video.id in savedIds
            val matchesQuery = q.isEmpty() ||
                video.title.lowercase().contains(q) ||
                video.chapterScope.lowercase().contains(q) ||
                video.subject.lowercase().contains(q) ||
                video.source.lowercase().contains(q)
            matchesSubject && matchesSaved && matchesQuery
        }
    }

    val continueWatching = remember(recentIds) {
        recentIds.mapNotNull { id -> OfficialVideoCatalog.items.firstOrNull { it.id == id } }.take(4)
    }

    fun openVideo(resource: OfficialVideoResource) {
        val updatedRecent = (listOf(resource.id) + recentIds.filterNot { it == resource.id }).take(6)
        recentIds = updatedRecent
        prefs.edit().putString(KEY_RECENT_IDS, updatedRecent.joinToString(",")).apply()

        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(resource.url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Could not open video link on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleSaved(id: String) {
        val updated = if (id in savedIds) savedIds - id else savedIds + id
        savedIds = updated
        prefs.edit().putStringSet(KEY_SAVED_IDS, updated).apply()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("video_learning_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = HeaderNavyStart,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(HeaderNavyStart, HeaderNavyEnd, BrandPurple)))
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircleFilled,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Video Classes Library",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Verified NCERT, PM eVIDYA, DIKSHA & Khan Academy playlists ($studyMedium)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search subject, chapter, or source...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = showSavedOnly,
                        onClick = { showSavedOnly = !showSavedOnly },
                        leadingIcon = {
                            Icon(
                                imageVector = if (showSavedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Saved (${savedIds.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandPurple.copy(alpha = 0.18f),
                            selectedLabelColor = BrandPurple
                        ),
                        modifier = Modifier.testTag("video_filter_saved")
                    )
                }
                items(subjects) { sub ->
                    FilterChip(
                        selected = selectedSubject == sub,
                        onClick = { selectedSubject = sub },
                        label = { Text(sub) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        if (continueWatching.isNotEmpty() && !showSavedOnly && searchQuery.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Continue Watching",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(continueWatching, key = { "recent_${it.id}" }) { vid ->
                            Surface(
                                onClick = { openVideo(vid) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, vid.accent.copy(alpha = 0.35f)),
                                shadowElevation = 2.dp,
                                modifier = Modifier.width(210.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(vid.accent.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = vid.accent)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = vid.subject,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = vid.accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = vid.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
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
        }

        if (filteredVideos.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (showSavedOnly) "No saved videos yet" else "No matching playlists found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (showSavedOnly) {
                                "Tap the bookmark icon on any playlist to save it here."
                            } else {
                                "Try clearing your search or choosing 'All' subjects."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredVideos, key = { it.id }) { video ->
                val isSaved = video.id in savedIds
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(text = video.subject.uppercase(), color = video.accent)
                            Spacer(Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Official source",
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = video.language,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(
                                onClick = { toggleSaved(video.id) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("bookmark_${video.id}")
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = if (isSaved) "Remove bookmark" else "Save video",
                                    tint = if (isSaved) BrandPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = video.chapterScope,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = video.source,
                                style = MaterialTheme.typography.labelSmall,
                                color = video.accent,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { openVideo(video) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandPurple,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("watch_${video.id}")
                            ) {
                                Text("Watch", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
