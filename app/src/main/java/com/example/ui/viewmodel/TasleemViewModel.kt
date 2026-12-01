package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.TasleemRepository
import com.example.data.model.CourseClass
import com.example.data.model.CourseColorTag
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.data.model.TaskPriority
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class TasleemViewModel(
    private val repository: TasleemRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val notesState: StateFlow<UiState<List<StudyNote>>> = repository.observeNotes(currentUserId)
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

    val tasksState: StateFlow<UiState<List<StudyTask>>> = repository.observeTasks(currentUserId)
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

    val flashcardsState: StateFlow<UiState<List<Flashcard>>> = repository.observeFlashcards(currentUserId)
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

    val gameScoresState: StateFlow<UiState<List<GameScore>>> = repository.observeGameScores(currentUserId)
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

    val classesState: StateFlow<UiState<List<CourseClass>>> = repository.observeClasses(currentUserId)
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
        viewModelScope.launch {
            repository.addNote(className, subject, title, content)
                .onSuccess { _events.tryEmit("Note saved to Tasleem Cloud") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not save note") }
        }
    }

    fun toggleNotePinned(note: StudyNote) {
        viewModelScope.launch {
            repository.toggleNotePinned(note.id, !note.pinned)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
                .onSuccess { _events.tryEmit("Note deleted") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun addTask(title: String, subject: String, priority: TaskPriority) {
        viewModelScope.launch {
            repository.addTask(title, subject, priority)
                .onSuccess { _events.tryEmit("Task added to planner") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not add task") }
        }
    }

    fun toggleTask(task: StudyTask) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task.id, !task.completed)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun addFlashcard(subject: String, front: String, back: String) {
        viewModelScope.launch {
            repository.addFlashcard(subject, front, back)
                .onSuccess { _events.tryEmit("Flashcard added") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not add flashcard") }
        }
    }

    fun toggleFlashcardMastered(card: Flashcard) {
        viewModelScope.launch {
            repository.toggleFlashcardMastered(card.id, !card.mastered)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteFlashcard(cardId: String) {
        viewModelScope.launch {
            repository.deleteFlashcard(cardId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun recordScore(gameKey: String, score: Long) {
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
        viewModelScope.launch {
            repository.deleteCourseClass(classId)
                .onSuccess { _events.tryEmit("Course removed from schedule") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    // ---- CLASS 9 PROGRESS, TEST SERIES & ADMIN CMS ----

    val progressState: StateFlow<com.example.data.model.StudentProgress> =
        repository.observeStudentProgress(currentUserId)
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
                com.example.data.model.StudentProgress(
                    id = "class9_profile",
                    userId = currentUserId,
                    examDateEpochDay = java.time.LocalDate.now().plusDays(75).toEpochDay()
                )
            )

    val testResultsState: StateFlow<UiState<List<com.example.data.model.TestResult>>> =
        repository.observeTestResults(currentUserId)
            .map<List<com.example.data.model.TestResult>, UiState<List<com.example.data.model.TestResult>>> { list ->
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

    val adminItemsState: StateFlow<UiState<List<com.example.data.model.AdminContentItem>>> =
        repository.observeAdminItems(currentUserId)
            .map<List<com.example.data.model.AdminContentItem>, UiState<List<com.example.data.model.AdminContentItem>>> { list ->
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
        viewModelScope.launch {
            val current = progressState.value
            val updatedList = if (chapterId in current.completedChapterIds) {
                current.completedChapterIds - chapterId
            } else {
                (current.completedChapterIds + chapterId).distinct()
            }
            val updated = touchStreakAndWeekly(current.copy(completedChapterIds = updatedList), addedMinutes = 5)
            repository.saveStudentProgress(updated)
                .onSuccess {
                    val msg = if (chapterId in updatedList) "Chapter marked completed" else "Chapter marked in progress"
                    _events.tryEmit(msg)
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Progress sync failed") }
        }
    }

    fun recordRecentChapter(chapterId: String) {
        viewModelScope.launch {
            val current = progressState.value
            val nextRecent = (listOf(chapterId) + current.recentChapterIds.filterNot { it == chapterId }).take(10)
            val updated = touchStreakAndWeekly(current.copy(recentChapterIds = nextRecent), addedMinutes = 2)
            repository.saveStudentProgress(updated)
        }
    }

    fun toggleQuestionBookmark(questionId: String) {
        viewModelScope.launch {
            val current = progressState.value
            val updatedBookmarks = if (questionId in current.bookmarkedQuestionIds) {
                current.bookmarkedQuestionIds - questionId
            } else {
                (current.bookmarkedQuestionIds + questionId).distinct()
            }
            repository.saveStudentProgress(current.copy(bookmarkedQuestionIds = updatedBookmarks))
                .onSuccess {
                    val msg = if (questionId in updatedBookmarks) "Question bookmarked" else "Bookmark removed"
                    _events.tryEmit(msg)
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Bookmark sync failed") }
        }
    }

    fun markChapterOffline(chapterId: String, downloaded: Boolean) {
        viewModelScope.launch {
            val current = progressState.value
            val nextList = if (downloaded) {
                (current.downloadedChapterIds + chapterId).distinct()
            } else {
                current.downloadedChapterIds - chapterId
            }
            repository.saveStudentProgress(current.copy(downloadedChapterIds = nextList))
                .onSuccess {
                    _events.tryEmit(if (downloaded) "Saved for offline study" else "Removed from offline cache")
                }
        }
    }

    fun syncStudyPreferences(medium: String, dailyGoalMinutes: Int, examEpochDay: Long, addedFocusMinutes: Int = 0) {
        viewModelScope.launch {
            val current = progressState.value
            val updated = touchStreakAndWeekly(
                current.copy(
                    studyMedium = medium,
                    dailyGoalMinutes = dailyGoalMinutes,
                    examDateEpochDay = examEpochDay
                ),
                addedMinutes = addedFocusMinutes
            )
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
        itemType: com.example.data.model.AdminItemType,
        subjectId: String,
        title: String,
        subtitle: String,
        body: String,
        difficulty: String,
        medium: String,
        localPdfPath: String = ""
    ) {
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
        viewModelScope.launch {
            repository.deleteAdminItem(itemId)
                .onSuccess { _events.tryEmit("Admin item deleted") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    private fun touchStreakAndWeekly(
        base: com.example.data.model.StudentProgress,
        addedMinutes: Int
    ): com.example.data.model.StudentProgress {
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
