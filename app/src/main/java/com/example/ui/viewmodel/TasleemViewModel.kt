package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.TasleemRepository
import com.example.data.model.AdminContentItem
import com.example.data.model.AdminItemType
import com.example.data.model.CourseClass
import com.example.data.model.CourseColorTag
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudentProgress
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.data.model.TaskPriority
import com.example.data.model.TestResult
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class TasleemViewModel(
    private val repository: TasleemRepository?,
    private val currentUserId: String
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val localNotes = MutableStateFlow<List<StudyNote>>(emptyList())
    private val localTasks = MutableStateFlow<List<StudyTask>>(emptyList())
    private val localFlashcards = MutableStateFlow<List<Flashcard>>(emptyList())
    private val localScores = MutableStateFlow<List<GameScore>>(emptyList())
    private val localClasses = MutableStateFlow<List<CourseClass>>(emptyList())
    private val localTestResults = MutableStateFlow<List<TestResult>>(emptyList())
    private val localAdminItems = MutableStateFlow<List<AdminContentItem>>(emptyList())
    private val localProgress = MutableStateFlow(
        StudentProgress(
            id = "class9_profile",
            userId = currentUserId,
            examDateEpochDay = java.time.LocalDate.now().plusDays(75).toEpochDay()
        )
    )

    val notesState: StateFlow<UiState<List<StudyNote>>> = (
        repository?.observeNotes(currentUserId) ?: localNotes
        )
        .map<List<StudyNote>, UiState<List<StudyNote>>> { list ->
            val sorted = list.sortedWith(
                compareByDescending<StudyNote> { it.pinned }
                    .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            )
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing notes", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load study notes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val tasksState: StateFlow<UiState<List<StudyTask>>> = (
        repository?.observeTasks(currentUserId) ?: localTasks
        )
        .map<List<StudyTask>, UiState<List<StudyTask>>> { list ->
            val sorted = list.sortedWith(
                compareBy<StudyTask> { it.completed }
                    .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
            )
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing tasks", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load study tasks"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val flashcardsState: StateFlow<UiState<List<Flashcard>>> = (
        repository?.observeFlashcards(currentUserId) ?: localFlashcards
        )
        .map<List<Flashcard>, UiState<List<Flashcard>>> { list ->
            val sorted = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing flashcards", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load flashcards"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val gameScoresState: StateFlow<UiState<List<GameScore>>> = (
        repository?.observeGameScores(currentUserId) ?: localScores
        )
        .map<List<GameScore>, UiState<List<GameScore>>> { list ->
            UiState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing game scores", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load scores"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val classesState: StateFlow<UiState<List<CourseClass>>> = (
        repository?.observeClasses(currentUserId) ?: localClasses
        )
        .map<List<CourseClass>, UiState<List<CourseClass>>> { list ->
            val sorted = list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing classes", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load course schedule"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    fun addNote(className: String, subject: String, title: String, content: String) {
        if (repository == null) {
            val cleanTitle = title.trim().take(120)
            val cleanContent = content.trim().take(4000)
            if (cleanTitle.isEmpty() || cleanContent.isEmpty()) {
                _events.tryEmit("Note title and content are required")
                return
            }
            val now = Timestamp.now()
            localNotes.update { list ->
                list + StudyNote(
                    id = UUID.randomUUID().toString(),
                    userId = currentUserId,
                    className = className.trim().ifBlank { "Class 9" }.take(40),
                    subject = subject.trim().ifBlank { "General" }.take(40),
                    title = cleanTitle,
                    content = cleanContent,
                    pinned = false,
                    createdAt = now,
                    updatedAt = now
                )
            }
            _events.tryEmit("Note saved locally (Offline Mode)")
            return
        }
        viewModelScope.launch {
            repository.addNote(className, subject, title, content)
                .onSuccess { _events.tryEmit("Note saved to Tasleem Cloud") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not save note") }
        }
    }

    fun toggleNotePinned(note: StudyNote) {
        if (repository == null) {
            localNotes.update { list ->
                list.map { if (it.id == note.id) it.copy(pinned = !note.pinned, updatedAt = Timestamp.now()) else it }
            }
            return
        }
        viewModelScope.launch {
            repository.toggleNotePinned(note.id, !note.pinned)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteNote(noteId: String) {
        if (repository == null) {
            localNotes.update { list -> list.filterNot { it.id == noteId } }
            _events.tryEmit("Note deleted")
            return
        }
        viewModelScope.launch {
            repository.deleteNote(noteId)
                .onSuccess { _events.tryEmit("Note deleted") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun addTask(title: String, subject: String, priority: TaskPriority) {
        if (repository == null) {
            val cleanTitle = title.trim().take(120)
            if (cleanTitle.isEmpty()) {
                _events.tryEmit("Task title must not be empty")
                return
            }
            val now = Timestamp.now()
            localTasks.update { list ->
                list + StudyTask(
                    id = UUID.randomUUID().toString(),
                    userId = currentUserId,
                    title = cleanTitle,
                    subject = subject.trim().ifBlank { "General" }.take(40),
                    priority = priority.name,
                    completed = false,
                    createdAt = now,
                    updatedAt = now
                )
            }
            _events.tryEmit("Task added locally (Offline Mode)")
            return
        }
        viewModelScope.launch {
            repository.addTask(title, subject, priority)
                .onSuccess { _events.tryEmit("Task added to planner") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not add task") }
        }
    }

    fun toggleTask(task: StudyTask) {
        if (repository == null) {
            localTasks.update { list ->
                list.map { if (it.id == task.id) it.copy(completed = !task.completed, updatedAt = Timestamp.now()) else it }
            }
            return
        }
        viewModelScope.launch {
            repository.toggleTaskCompleted(task.id, !task.completed)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteTask(taskId: String) {
        if (repository == null) {
            localTasks.update { list -> list.filterNot { it.id == taskId } }
            return
        }
        viewModelScope.launch {
            repository.deleteTask(taskId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun addFlashcard(subject: String, front: String, back: String) {
        if (repository == null) {
            val cleanFront = front.trim().take(300)
            val cleanBack = back.trim().take(500)
            if (cleanFront.isEmpty() || cleanBack.isEmpty()) {
                _events.tryEmit("Question and answer are required")
                return
            }
            val now = Timestamp.now()
            localFlashcards.update { list ->
                list + Flashcard(
                    id = UUID.randomUUID().toString(),
                    userId = currentUserId,
                    subject = subject.trim().ifBlank { "General" }.take(40),
                    front = cleanFront,
                    back = cleanBack,
                    mastered = false,
                    createdAt = now,
                    updatedAt = now
                )
            }
            _events.tryEmit("Flashcard added locally")
            return
        }
        viewModelScope.launch {
            repository.addFlashcard(subject, front, back)
                .onSuccess { _events.tryEmit("Flashcard added") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not add flashcard") }
        }
    }

    fun toggleFlashcardMastered(card: Flashcard) {
        if (repository == null) {
            localFlashcards.update { list ->
                list.map { if (it.id == card.id) it.copy(mastered = !card.mastered, updatedAt = Timestamp.now()) else it }
            }
            return
        }
        viewModelScope.launch {
            repository.toggleFlashcardMastered(card.id, !card.mastered)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteFlashcard(cardId: String) {
        if (repository == null) {
            localFlashcards.update { list -> list.filterNot { it.id == cardId } }
            return
        }
        viewModelScope.launch {
            repository.deleteFlashcard(cardId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun recordScore(gameKey: String, score: Long) {
        if (repository == null) {
            val safeScore = score.coerceIn(0L, 100_000_000L)
            val now = Timestamp.now()
            localScores.update { list ->
                val existing = list.firstOrNull { it.gameKey == gameKey }
                if (existing == null) {
                    list + GameScore(
                        id = gameKey,
                        userId = currentUserId,
                        gameKey = gameKey,
                        highScore = safeScore,
                        gamesPlayed = 1L,
                        createdAt = now,
                        updatedAt = now
                    )
                } else {
                    list.map {
                        if (it.gameKey == gameKey) {
                            it.copy(
                                highScore = maxOf(it.highScore, safeScore),
                                gamesPlayed = it.gamesPlayed + 1L,
                                updatedAt = now
                            )
                        } else it
                    }
                }
            }
            return
        }
        viewModelScope.launch {
            repository.recordGameScore(gameKey, score)
                .onFailure { Log.w(TAG, "Score sync failed", it) }
        }
    }

    fun addCourseClass(
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ) {
        if (repository == null) {
            val cleanName = courseName.trim().take(80)
            val cleanProf = professorName.trim().take(80)
            val cleanRoom = roomLocation.trim().take(60)
            if (cleanName.isEmpty() || cleanProf.isEmpty() || cleanRoom.isEmpty() || daysOfWeek.isEmpty()) {
                _events.tryEmit("Please fill all required course fields")
                return
            }
            val now = Timestamp.now()
            localClasses.update { list ->
                list + CourseClass(
                    id = UUID.randomUUID().toString(),
                    userId = currentUserId,
                    courseName = cleanName,
                    courseCode = courseCode.trim().take(24),
                    professorName = cleanProf,
                    roomLocation = cleanRoom,
                    daysOfWeek = daysOfWeek.distinct().take(7),
                    startTime = startTime.trim().take(20),
                    endTime = endTime.trim().take(20),
                    colorTag = colorTag.name,
                    createdAt = now,
                    updatedAt = now
                )
            }
            _events.tryEmit("Course added locally (Offline Mode)")
            return
        }
        viewModelScope.launch {
            repository.addCourseClass(
                courseName = courseName,
                courseCode = courseCode,
                professorName = professorName,
                roomLocation = roomLocation,
                daysOfWeek = daysOfWeek,
                startTime = startTime,
                endTime = endTime,
                colorTag = colorTag
            )
                .onSuccess { _events.tryEmit("Course added to schedule") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not save course") }
        }
    }

    fun updateCourseClass(
        classId: String,
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ) {
        if (repository == null) {
            localClasses.update { list ->
                list.map {
                    if (it.id == classId) {
                        it.copy(
                            courseName = courseName.trim().take(80),
                            courseCode = courseCode.trim().take(24),
                            professorName = professorName.trim().take(80),
                            roomLocation = roomLocation.trim().take(60),
                            daysOfWeek = daysOfWeek.distinct().take(7),
                            startTime = startTime.trim().take(20),
                            endTime = endTime.trim().take(20),
                            colorTag = colorTag.name,
                            updatedAt = Timestamp.now()
                        )
                    } else it
                }
            }
            _events.tryEmit("Course schedule updated")
            return
        }
        viewModelScope.launch {
            repository.updateCourseClass(
                classId = classId,
                courseName = courseName,
                courseCode = courseCode,
                professorName = professorName,
                roomLocation = roomLocation,
                daysOfWeek = daysOfWeek,
                startTime = startTime,
                endTime = endTime,
                colorTag = colorTag
            )
                .onSuccess { _events.tryEmit("Course schedule updated") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not update course") }
        }
    }

    fun deleteCourseClass(classId: String) {
        if (repository == null) {
            localClasses.update { list -> list.filterNot { it.id == classId } }
            _events.tryEmit("Course removed from schedule")
            return
        }
        viewModelScope.launch {
            repository.deleteCourseClass(classId)
                .onSuccess { _events.tryEmit("Course removed from schedule") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    // ---- CLASS 9 PROGRESS, TEST SERIES & ADMIN CMS ----

    val progressState: StateFlow<StudentProgress> = (
        repository?.observeStudentProgress(currentUserId) ?: localProgress
        )
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing student progress", firestoreError ?: error)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            StudentProgress(
                id = "class9_profile",
                userId = currentUserId,
                examDateEpochDay = java.time.LocalDate.now().plusDays(75).toEpochDay()
            )
        )

    val testResultsState: StateFlow<UiState<List<TestResult>>> = (
        repository?.observeTestResults(currentUserId) ?: localTestResults
        )
        .map<List<TestResult>, UiState<List<TestResult>>> { list ->
            val sorted = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing test results", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load test history"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminItemsState: StateFlow<UiState<List<AdminContentItem>>> = (
        repository?.observeAdminItems(currentUserId) ?: localAdminItems
        )
        .map<List<AdminContentItem>, UiState<List<AdminContentItem>>> { list ->
            val sorted = list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing admin items", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load admin items"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    fun toggleChapterCompleted(chapterId: String) {
        val current = progressState.value
        val updatedList = if (chapterId in current.completedChapterIds) {
            current.completedChapterIds - chapterId
        } else {
            (current.completedChapterIds + chapterId).distinct()
        }
        val updated = touchStreakAndWeekly(current.copy(completedChapterIds = updatedList), addedMinutes = 5)
        if (repository == null) {
            localProgress.value = updated
            val msg = if (chapterId in updatedList) "Chapter marked completed" else "Chapter marked in progress"
            _events.tryEmit(msg)
            return
        }
        viewModelScope.launch {
            repository.saveStudentProgress(updated)
                .onSuccess {
                    val msg = if (chapterId in updatedList) "Chapter marked completed" else "Chapter marked in progress"
                    _events.tryEmit(msg)
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Progress sync failed") }
        }
    }

    fun recordRecentChapter(chapterId: String) {
        val current = progressState.value
        val nextRecent = (listOf(chapterId) + current.recentChapterIds.filterNot { it == chapterId }).take(10)
        val updated = touchStreakAndWeekly(current.copy(recentChapterIds = nextRecent), addedMinutes = 2)
        if (repository == null) {
            localProgress.value = updated
            return
        }
        viewModelScope.launch {
            repository.saveStudentProgress(updated)
        }
    }

    fun toggleQuestionBookmark(questionId: String) {
        val current = progressState.value
        val updatedBookmarks = if (questionId in current.bookmarkedQuestionIds) {
            current.bookmarkedQuestionIds - questionId
        } else {
            (current.bookmarkedQuestionIds + questionId).distinct()
        }
        if (repository == null) {
            localProgress.value = current.copy(bookmarkedQuestionIds = updatedBookmarks)
            _events.tryEmit(if (questionId in updatedBookmarks) "Question bookmarked" else "Bookmark removed")
            return
        }
        viewModelScope.launch {
            repository.saveStudentProgress(current.copy(bookmarkedQuestionIds = updatedBookmarks))
                .onSuccess {
                    val msg = if (questionId in updatedBookmarks) "Question bookmarked" else "Bookmark removed"
                    _events.tryEmit(msg)
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Bookmark sync failed") }
        }
    }

    fun markChapterOffline(chapterId: String, downloaded: Boolean) {
        val current = progressState.value
        val nextList = if (downloaded) {
            (current.downloadedChapterIds + chapterId).distinct()
        } else {
            current.downloadedChapterIds - chapterId
        }
        if (repository == null) {
            localProgress.value = current.copy(downloadedChapterIds = nextList)
            _events.tryEmit(if (downloaded) "Saved for offline study" else "Removed from offline cache")
            return
        }
        viewModelScope.launch {
            repository.saveStudentProgress(current.copy(downloadedChapterIds = nextList))
                .onSuccess {
                    _events.tryEmit(if (downloaded) "Saved for offline study" else "Removed from offline cache")
                }
        }
    }

    fun syncStudyPreferences(medium: String, dailyGoalMinutes: Int, examEpochDay: Long, addedFocusMinutes: Int = 0) {
        val current = progressState.value
        val updated = touchStreakAndWeekly(
            current.copy(
                studyMedium = medium,
                dailyGoalMinutes = dailyGoalMinutes,
                examDateEpochDay = examEpochDay
            ),
            addedMinutes = addedFocusMinutes
        )
        if (repository == null) {
            localProgress.value = updated
            return
        }
        viewModelScope.launch {
            repository.saveStudentProgress(updated)
        }
    }

    fun saveOnlineTestResult(
        testTitle: String,
        subjectName: String,
        difficulty: String,
        totalQuestions: Int,
        correctCount: Int,
        timeSpentSeconds: Int,
        weakTopics: List<String>
    ) {
        if (repository == null) {
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val safePercent = ((safeCorrect * 100f) / safeTotal).toInt().coerceIn(0, 100)
            val now = Timestamp.now()
            localTestResults.update { list ->
                list + TestResult(
                    id = UUID.randomUUID().toString(),
                    userId = currentUserId,
                    testTitle = testTitle.trim().ifBlank { "Class 9 Practice Test" }.take(120),
                    subjectName = subjectName.trim().ifBlank { "Mathematics" }.take(40),
                    difficulty = difficulty,
                    totalQuestions = safeTotal,
                    correctCount = safeCorrect,
                    scorePercent = safePercent,
                    timeSpentSeconds = timeSpentSeconds.coerceIn(0, 36000),
                    weakTopics = weakTopics,
                    createdAt = now,
                    updatedAt = now
                )
            }
            val mins = (timeSpentSeconds / 60).coerceAtLeast(1)
            localProgress.value = touchStreakAndWeekly(progressState.value, addedMinutes = mins)
            _events.tryEmit("Test score saved locally (Offline Mode)")
            return
        }
        viewModelScope.launch {
            repository.saveTestResult(
                testTitle = testTitle,
                subjectName = subjectName,
                difficulty = difficulty,
                totalQuestions = totalQuestions,
                correctCount = correctCount,
                timeSpentSeconds = timeSpentSeconds,
                weakTopics = weakTopics
            )
                .onSuccess {
                    _events.tryEmit("Test score saved to Progress Tracker")
                    val mins = (timeSpentSeconds / 60).coerceAtLeast(1)
                    val updated = touchStreakAndWeekly(progressState.value, addedMinutes = mins)
                    repository.saveStudentProgress(updated)
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to save test score") }
        }
    }

    fun saveAdminItem(
        itemId: String?,
        itemType: AdminItemType,
        subjectId: String,
        title: String,
        subtitle: String,
        body: String,
        difficulty: String,
        medium: String,
        localPdfPath: String = ""
    ) {
        if (repository == null) {
            val cleanTitle = title.trim().take(160)
            if (cleanTitle.isEmpty()) {
                _events.tryEmit("Title is required")
                return
            }
            val now = Timestamp.now()
            if (itemId.isNullOrBlank()) {
                localAdminItems.update { list ->
                    list + AdminContentItem(
                        id = UUID.randomUUID().toString(),
                        userId = currentUserId,
                        itemType = itemType.name,
                        subjectId = subjectId,
                        title = cleanTitle,
                        subtitle = subtitle.trim().take(240),
                        body = body.trim().ifBlank { cleanTitle }.take(8000),
                        difficulty = difficulty,
                        medium = medium,
                        localPdfPath = localPdfPath.trim().take(300),
                        createdAt = now,
                        updatedAt = now
                    )
                }
            } else {
                localAdminItems.update { list ->
                    list.map {
                        if (it.id == itemId) {
                            it.copy(
                                itemType = itemType.name,
                                subjectId = subjectId,
                                title = cleanTitle,
                                subtitle = subtitle.trim().take(240),
                                body = body.trim().ifBlank { cleanTitle }.take(8000),
                                difficulty = difficulty,
                                medium = medium,
                                localPdfPath = localPdfPath.trim().take(300),
                                updatedAt = now
                            )
                        } else it
                    }
                }
            }
            _events.tryEmit("Admin content saved locally")
            return
        }
        viewModelScope.launch {
            repository.saveAdminItem(
                itemId = itemId,
                itemType = itemType,
                subjectId = subjectId,
                title = title,
                subtitle = subtitle,
                body = body,
                difficulty = difficulty,
                medium = medium,
                localPdfPath = localPdfPath
            )
                .onSuccess { _events.tryEmit("Admin content published") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to publish content") }
        }
    }

    fun deleteAdminItem(itemId: String) {
        if (repository == null) {
            localAdminItems.update { list -> list.filterNot { it.id == itemId } }
            _events.tryEmit("Admin item deleted")
            return
        }
        viewModelScope.launch {
            repository.deleteAdminItem(itemId)
                .onSuccess { _events.tryEmit("Admin item deleted") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    private fun touchStreakAndWeekly(
        base: StudentProgress,
        addedMinutes: Int
    ): StudentProgress {
        val today = java.time.LocalDate.now()
        val todayEpoch = today.toEpochDay()
        val nextStreak = when {
            base.lastStudyDay == todayEpoch -> base.streakDays.coerceAtLeast(1)
            base.lastStudyDay == todayEpoch - 1L -> (base.streakDays + 1).coerceAtLeast(1)
            else -> 1
        }
        val dayIdx = (today.dayOfWeek.value - 1).coerceIn(0, 6)
        val weekly = if (base.weeklyStudyMinutes.size == 7) {
            base.weeklyStudyMinutes.toMutableList()
        } else {
            MutableList(7) { 0 }
        }
        if (addedMinutes > 0) {
            weekly[dayIdx] = (weekly[dayIdx] + addedMinutes).coerceAtMost(1440)
        }
        return base.copy(
            streakDays = nextStreak,
            lastStudyDay = todayEpoch,
            weeklyStudyMinutes = weekly
        )
    }

    private companion object {
        const val TAG = "TasleemVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
