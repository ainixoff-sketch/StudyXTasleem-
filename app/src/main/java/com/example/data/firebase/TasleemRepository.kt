package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.CourseClass
import com.example.data.model.CourseColorTag
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.data.model.TaskPriority
import com.example.util.DateCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TasleemRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun requireValidDocId(id: String, label: String = "Document ID"): String {
        val trimmed = id.trim()
        require(VALID_DOC_ID_REGEX.matches(trimmed)) {
            "$label contains invalid characters."
        }
        return trimmed
    }

    // ---- STUDY NOTES ----

    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val safeUserId = requireValidDocId(userId, "User ID")
        val path = "users/$safeUserId/notes"
        emitAll(
            db.collection("users").document(safeUserId).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudyNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addNote(
        className: String,
        subject: String,
        title: String,
        content: String,
        pinned: Boolean = false
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes"
        return try {
            val uid = requireUserId()
            val cleanClass = className.trim().take(40)
            val cleanSubject = subject.trim().take(40)
            val cleanTitle = title.trim().take(120)
            val cleanContent = content.trim().take(4000)
            require(cleanClass.isNotEmpty() && cleanSubject.isNotEmpty() && cleanTitle.isNotEmpty() && cleanContent.isNotEmpty()) {
                "Note fields must not be empty."
            }
            val docRef = db.collection("users").document(uid).collection("notes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "className" to cleanClass,
                "subject" to cleanSubject,
                "title" to cleanTitle,
                "content" to cleanContent,
                "pinned" to pinned,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleNotePinned(noteId: String, pinned: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            val safeNoteId = requireValidDocId(noteId, "Note ID")
            val docRef = db.collection("users").document(uid).collection("notes").document(safeNoteId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            val safeNoteId = requireValidDocId(noteId, "Note ID")
            val docRef = db.collection("users").document(uid).collection("notes").document(safeNoteId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- STUDY TASKS ----

    fun observeTasks(userId: String): Flow<List<StudyTask>> = flow {
        val safeUserId = requireValidDocId(userId, "User ID")
        val path = "users/$safeUserId/tasks"
        emitAll(
            db.collection("users").document(safeUserId).collection("tasks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addTask(title: String, subject: String, priority: TaskPriority): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanSubject = subject.trim().ifBlank { "General" }.take(40)
            require(cleanTitle.isNotEmpty()) { "Task title must not be empty." }
            val docRef = db.collection("users").document(uid).collection("tasks").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "subject" to cleanSubject,
                "priority" to priority.name,
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskCompleted(taskId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val safeTaskId = requireValidDocId(taskId, "Task ID")
            val docRef = db.collection("users").document(uid).collection("tasks").document(safeTaskId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val safeTaskId = requireValidDocId(taskId, "Task ID")
            val docRef = db.collection("users").document(uid).collection("tasks").document(safeTaskId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- FLASHCARDS ----

    fun observeFlashcards(userId: String): Flow<List<Flashcard>> = flow {
        val safeUserId = requireValidDocId(userId, "User ID")
        val path = "users/$safeUserId/flashcards"
        emitAll(
            db.collection("users").document(safeUserId).collection("flashcards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Flashcard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addFlashcard(subject: String, front: String, back: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/flashcards"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().ifBlank { "General" }.take(40)
            val cleanFront = front.trim().take(300)
            val cleanBack = back.trim().take(500)
            require(cleanFront.isNotEmpty() && cleanBack.isNotEmpty()) {
                "Flashcard question and answer are required."
            }
            val docRef = db.collection("users").document(uid).collection("flashcards").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subject" to cleanSubject,
                "front" to cleanFront,
                "back" to cleanBack,
                "mastered" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFlashcardMastered(cardId: String, mastered: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            val safeCardId = requireValidDocId(cardId, "Flashcard ID")
            val docRef = db.collection("users").document(uid).collection("flashcards").document(safeCardId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "mastered" to mastered,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFlashcard(cardId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            val safeCardId = requireValidDocId(cardId, "Flashcard ID")
            val docRef = db.collection("users").document(uid).collection("flashcards").document(safeCardId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- GAME & QUIZ HIGH SCORES ----

    fun observeGameScores(userId: String): Flow<List<GameScore>> = flow {
        val safeUserId = requireValidDocId(userId, "User ID")
        val path = "users/$safeUserId/game_scores"
        emitAll(
            db.collection("users").document(safeUserId).collection("game_scores")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GameScore::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordGameScore(gameKey: String, score: Long): Result<Unit> {
        val safeKey = gameKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(40)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/game_scores/$safeKey"
        return try {
            val uid = requireUserId()
            require(safeKey.isNotBlank() && score >= 0L)
            val docRef = db.collection("users").document(uid).collection("game_scores").document(safeKey)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "gameKey" to safeKey,
                    "highScore" to score.coerceAtMost(100_000_000L),
                    "gamesPlayed" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val currentBest = snapshot.getLong("highScore") ?: 0L
                val nextBest = maxOf(currentBest, score).coerceAtMost(100_000_000L)
                docRef.update(
                    mapOf(
                        "highScore" to nextBest,
                        "gamesPlayed" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // ---- CLASS MANAGER COURSES ----

    fun observeClasses(userId: String): Flow<List<CourseClass>> = flow {
        val safeUserId = requireValidDocId(userId, "User ID")
        val path = "users/$safeUserId/classes"
        emitAll(
            db.collection("users").document(safeUserId).collection("classes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CourseClass::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addCourseClass(
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/classes"
        return try {
            val uid = requireUserId()
            val cleanName = courseName.trim().take(80)
            val cleanCode = courseCode.trim().take(24)
            val cleanProfessor = professorName.trim().take(80)
            val cleanRoom = roomLocation.trim().take(60)
            val validDays = daysOfWeek.filter { it in VALID_WEEK_DAYS }.distinct().take(7)
            val cleanStart = startTime.trim().take(20)
            val cleanEnd = endTime.trim().take(20)

            require(cleanName.isNotEmpty() && cleanProfessor.isNotEmpty() && cleanRoom.isNotEmpty()) {
                "Course name, professor name, and room location are required."
            }
            require(validDays.isNotEmpty()) {
                "Select at least one day of the week."
            }
            require(cleanStart.isNotEmpty() && cleanEnd.isNotEmpty()) {
                "Start and end times are required."
            }

            val docRef = db.collection("users").document(uid).collection("classes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "courseName" to cleanName,
                "courseCode" to cleanCode,
                "professorName" to cleanProfessor,
                "roomLocation" to cleanRoom,
                "daysOfWeek" to validDays,
                "startTime" to cleanStart,
                "endTime" to cleanEnd,
                "colorTag" to colorTag.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCourseClass(
        classId: String,
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/classes/$classId"
        return try {
            val uid = requireUserId()
            val safeClassId = requireValidDocId(classId, "Class ID")
            val cleanName = courseName.trim().take(80)
            val cleanCode = courseCode.trim().take(24)
            val cleanProfessor = professorName.trim().take(80)
            val cleanRoom = roomLocation.trim().take(60)
            val validDays = daysOfWeek.filter { it in VALID_WEEK_DAYS }.distinct().take(7)
            val cleanStart = startTime.trim().take(20)
            val cleanEnd = endTime.trim().take(20)

            require(cleanName.isNotEmpty() && cleanProfessor.isNotEmpty() && cleanRoom.isNotEmpty()) {
                "Course name, professor name, and room location are required."
            }
            require(validDays.isNotEmpty()) {
                "Select at least one day of the week."
            }
            require(cleanStart.isNotEmpty() && cleanEnd.isNotEmpty()) {
                "Start and end times are required."
            }

            val docRef = db.collection("users").document(uid).collection("classes").document(safeClassId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "courseName" to cleanName,
                    "courseCode" to cleanCode,
                    "professorName" to cleanProfessor,
                    "roomLocation" to cleanRoom,
                    "daysOfWeek" to validDays,
                    "startTime" to cleanStart,
                    "endTime" to cleanEnd,
                    "colorTag" to colorTag.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCourseClass(classId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/classes/$classId"
        return try {
            val uid = requireUserId()
            val safeClassId = requireValidDocId(classId, "Class ID")
            val docRef = db.collection("users").document(uid).collection("classes").document(safeClassId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- STUDENT PROGRESS TRACKER ----

    fun observeStudentProgress(userId: String): Flow<com.example.data.model.StudentProgress> = flow {
        val safeUserId = requireValidDocId(userId, "User ID")
        val path = "users/$safeUserId/progress/$PROGRESS_DOC_ID"
        emitAll(
            db.collection("users").document(safeUserId).collection("progress").document(PROGRESS_DOC_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        com.example.data.model.StudentProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: com.example.data.model.StudentProgress(
                        id = PROGRESS_DOC_ID,
                        userId = safeUserId,
                        examDateEpochDay = DateCompat.epochDayPlusDays(75)
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStudentProgress(progress: com.example.data.model.StudentProgress): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/progress/$PROGRESS_DOC_ID"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("progress").document(PROGRESS_DOC_ID)
            docPath = docRef.path
            val safeMedium = if (progress.studyMedium == "Hindi") "Hindi" else "English"
            val safeWeekly = if (progress.weeklyStudyMinutes.size == 7) {
                progress.weeklyStudyMinutes.map { it.coerceIn(0, 1440) }
            } else {
                listOf(0, 0, 0, 0, 0, 0, 0)
            }
            val safeCompleted = progress.completedChapterIds.distinct().take(300)
            val safeBookmarks = progress.bookmarkedQuestionIds.distinct().take(500)
            val safeRecents = progress.recentChapterIds.distinct().take(50)
            val safeDownloaded = progress.downloadedChapterIds.distinct().take(300)
            val safeGoal = progress.dailyGoalMinutes.coerceIn(5, 600)
            val safeStreak = progress.streakDays.coerceIn(0, 36500)
            val safeLastDay = progress.lastStudyDay.coerceIn(0L, 99999999L)
            val safeExamDay = progress.examDateEpochDay.coerceIn(0L, 99999999L)

            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "studyMedium" to safeMedium,
                    "dailyGoalMinutes" to safeGoal,
                    "streakDays" to safeStreak,
                    "lastStudyDay" to safeLastDay,
                    "examDateEpochDay" to safeExamDay,
                    "completedChapterIds" to safeCompleted,
                    "bookmarkedQuestionIds" to safeBookmarks,
                    "recentChapterIds" to safeRecents,
                    "downloadedChapterIds" to safeDownloaded,
                    "weeklyStudyMinutes" to safeWeekly,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updatePayload = mapOf(
                    "studyMedium" to safeMedium,
                    "dailyGoalMinutes" to safeGoal,
                    "streakDays" to safeStreak,
                    "lastStudyDay" to safeLastDay,
                    "examDateEpochDay" to safeExamDay,
                    "completedChapterIds" to safeCompleted,
                    "bookmarkedQuestionIds" to safeBookmarks,
                    "recentChapterIds" to safeRecents,
                    "downloadedChapterIds" to safeDownloaded,
                    "weeklyStudyMinutes" to safeWeekly,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // ---- ONLINE TEST SERIES RESULTS ----

    fun observeTestResults(userId: String): Flow<List<com.example.data.model.TestResult>> = flow {
        val safeUserId = requireValidDocId(userId, "User ID")
        val path = "users/$safeUserId/test_results"
        emitAll(
            db.collection("users").document(safeUserId).collection("test_results")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        com.example.data.model.TestResult::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveTestResult(
        testTitle: String,
        subjectName: String,
        difficulty: String,
        totalQuestions: Int,
        correctCount: Int,
        timeSpentSeconds: Int,
        weakTopics: List<String>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/test_results"
        return try {
            val uid = requireUserId()
            val cleanTitle = testTitle.trim().ifBlank { "Class 9 Practice Test" }.take(120)
            val cleanSubject = subjectName.trim().ifBlank { "Mathematics" }.take(40)
            val safeDiff = if (difficulty in setOf("Easy", "Medium", "Hard", "Mixed")) difficulty else "Mixed"
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val safePercent = ((safeCorrect * 100f) / safeTotal).toInt().coerceIn(0, 100)
            val safeTime = timeSpentSeconds.coerceIn(0, 36000)
            val safeWeak = weakTopics.map { it.trim().take(60) }.filter { it.isNotEmpty() }.distinct().take(30)

            val docRef = db.collection("users").document(uid).collection("test_results").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "testTitle" to cleanTitle,
                "subjectName" to cleanSubject,
                "difficulty" to safeDiff,
                "totalQuestions" to safeTotal,
                "correctCount" to safeCorrect,
                "scorePercent" to safePercent,
                "timeSpentSeconds" to safeTime,
                "weakTopics" to safeWeak,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ---- ADMIN CMS ITEMS ----

    fun observeAdminItems(userId: String): Flow<List<com.example.data.model.AdminContentItem>> = flow {
        val safeUserId = requireValidDocId(userId, "User ID")
        val path = "users/$safeUserId/admin_items"
        emitAll(
            db.collection("users").document(safeUserId).collection("admin_items")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        com.example.data.model.AdminContentItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveAdminItem(
        itemId: String?,
        itemType: com.example.data.model.AdminItemType,
        subjectId: String,
        title: String,
        subtitle: String,
        body: String,
        difficulty: String,
        medium: String,
        localPdfPath: String = ""
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/admin_items"
        return try {
            val uid = requireUserId()
            val cleanSubject = subjectId.trim().ifBlank { "c9_math" }.take(60)
            val cleanTitle = title.trim().take(160)
            val cleanSubtitle = subtitle.trim().take(240)
            val cleanBody = body.trim().ifBlank { cleanTitle }.take(8000)
            val safeDiff = if (difficulty in setOf("Easy", "Medium", "Hard")) difficulty else "Medium"
            val safeMedium = if (medium in setOf("English", "Hindi", "Both")) medium else "Both"
            val safePdf = localPdfPath.trim().take(300)
            require(cleanTitle.isNotEmpty()) { "Title is required." }

            val col = db.collection("users").document(uid).collection("admin_items")
            if (itemId.isNullOrBlank()) {
                val docRef = col.document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "itemType" to itemType.name,
                        "subjectId" to cleanSubject,
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "body" to cleanBody,
                        "difficulty" to safeDiff,
                        "medium" to safeMedium,
                        "localPdfPath" to safePdf,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val safeId = requireValidDocId(itemId, "Admin Item ID")
                val docRef = col.document(safeId)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "itemType" to itemType.name,
                        "subjectId" to cleanSubject,
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "body" to cleanBody,
                        "difficulty" to safeDiff,
                        "medium" to safeMedium,
                        "localPdfPath" to safePdf,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminItem(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/admin_items/$itemId"
        return try {
            val uid = requireUserId()
            val safeId = requireValidDocId(itemId, "Admin Item ID")
            val docRef = db.collection("users").document(uid).collection("admin_items").document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        const val PROGRESS_DOC_ID = "class9_profile"
        val VALID_WEEK_DAYS = setOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val VALID_DOC_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]{1,128}$")
    }
}
