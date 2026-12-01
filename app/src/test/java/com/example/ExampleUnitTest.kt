package com.example

import com.example.data.model.AdminContentItem
import com.example.data.model.AdminItemType
import com.example.data.model.Class9ExtendedSubjectsCatalog
import com.example.data.model.Class9HumanitiesAndPapersCatalog
import com.example.data.model.Class9TestBankCatalog
import com.example.data.model.DifficultyLevel
import com.example.data.model.TestQuestionFormat
import com.example.data.security.SecurityPreferences
import com.example.ui.screens.MathExpressionEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun accessKeyVerification_acceptsAyangamer95Only() {
        assertTrue(SecurityPreferences.verifyAccessKey("Ayangamer95"))
        assertTrue(SecurityPreferences.verifyAccessKey(" Ayangamer95 "))
        assertFalse(SecurityPreferences.verifyAccessKey("ayangamer95"))
        assertFalse(SecurityPreferences.verifyAccessKey("wrong"))
    }

    @Test
    fun scientificEvaluator_handlesFunctionsAndPrecedence() {
        val res1 = MathExpressionEvaluator.evaluate("2 + 3 * 4^2", useDegrees = true)
        assertEquals(50.0, res1, 1e-9)

        val sin30 = MathExpressionEvaluator.evaluate("sin(30)", useDegrees = true)
        assertEquals(0.5, sin30, 1e-6)

        val sqrtVal = MathExpressionEvaluator.evaluate("sqrt(144) + log(100)", useDegrees = true)
        assertEquals(14.0, sqrtVal, 1e-6)
    }

    @Test
    fun class9Ncert2026Catalog_containsAllSubjectsAndSamplePapers() {
        val subjects = Class9HumanitiesAndPapersCatalog.allSubjects
        assertEquals(5, subjects.size)
        assertEquals(
            listOf("Khare Maths", "Khare Science", "Khare SST", "Khare English", "Khare Hindi"),
            subjects.map { it.khareTitle() }
        )
        val math = subjects.first { it.id == "c9_math" }
        val sci = subjects.first { it.id == "c9_sci" }
        assertEquals(12, math.chapters.size)
        assertEquals(12, sci.chapters.size)
        assertTrue(subjects.all { sub ->
            sub.chapters.all { ch ->
                ch.questions.isNotEmpty() && ch.teachingLesson.isNotBlank() && ch.solvedExample.isNotBlank()
            }
        })

        val papers = Class9HumanitiesAndPapersCatalog.samplePapers
        assertTrue(papers.size >= 6)
        assertTrue(papers.all { it.session == "2026–27" && it.questions.isNotEmpty() })
        assertTrue(subjects.all { sub -> papers.any { it.subjectId == sub.id } })
        assertTrue(Class9HumanitiesAndPapersCatalog.unitWeightages.isNotEmpty())
    }

    @Test
    fun class9ExtendedCatalog_hasAllSevenSubjectsAnd50PlusTestBank() {
        val allSeven = Class9ExtendedSubjectsCatalog.allSevenSubjects
        assertEquals(7, allSeven.size)
        assertEquals(
            listOf(
                "Mathematics",
                "Science",
                "Social Science",
                "English",
                "Hindi",
                "Sanskrit",
                "Information Technology"
            ),
            allSeven.map { it.name }
        )

        val bank = Class9TestBankCatalog.allQuestions
        assertTrue(bank.size >= 50)
        val formats = bank.map { it.format }.toSet()
        assertEquals(TestQuestionFormat.entries.toSet(), formats)

        val fiftySession = Class9TestBankCatalog.buildSessionQuestions(
            subjectId = "ALL",
            difficultyFilter = DifficultyLevel.Mixed,
            targetCount = 50
        )
        assertEquals(50, fiftySession.size)
    }

    @Test
    fun adminCmsMerging_appendsCustomSubjectsChaptersAndPapers() {
        val adminItems = listOf(
            AdminContentItem(
                id = "adm1",
                itemType = AdminItemType.SUBJECT.name,
                subjectId = "c9_vedic",
                title = "Vedic Maths",
                subtitle = "Speed Calculation",
                body = "Nikhilam Sutra tricks"
            ),
            AdminContentItem(
                id = "adm2",
                itemType = AdminItemType.CHAPTER.name,
                subjectId = "c9_math",
                title = "Extra Bridge Chapter",
                subtitle = "2026-27 Practice",
                body = "Core axioms review"
            ),
            AdminContentItem(
                id = "adm3",
                itemType = AdminItemType.SAMPLE_PAPER.name,
                subjectId = "c9_sci",
                title = "Term 1 Science Mock",
                subtitle = "80 Marks",
                body = "Explain Newton's second law",
                difficulty = DifficultyLevel.Hard.name
            )
        )

        val mergedSubs = Class9ExtendedSubjectsCatalog.mergedSubjects(adminItems)
        assertEquals(8, mergedSubs.size)
        val mathSub = mergedSubs.first { it.id == "c9_math" }
        assertTrue(mathSub.chapters.any { it.title.contains("Extra Bridge Chapter") })

        val mergedPapers = Class9ExtendedSubjectsCatalog.mergedSamplePapers(adminItems)
        assertTrue(mergedPapers.any { it.title == "Term 1 Science Mock" })
    }
}
