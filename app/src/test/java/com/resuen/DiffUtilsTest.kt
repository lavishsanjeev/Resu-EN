package com.resuen

import com.resuen.core.utils.DiffUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiffUtilsTest {

    @Test
    fun testSameTextsReturnNoImprovement() {
        val text = "This is a software developer resume with experience in Android and Kotlin development."
        val score = DiffUtils.calculateImprovementScore(text, text)
        assertEquals(5, score)
    }

    @Test
    fun testEmptyTextsReturnZero() {
        val score = DiffUtils.calculateImprovementScore("", "")
        assertEquals(0, score)
    }

    @Test
    fun testEnhancedResumeReturnsDynamicHighImprovement() {
        val original = "Created an app and speeded up load time."
        val enhanced = "Engineered and deployed a high-performance Android application, optimizing image loading pipelines and reducing start-up cold latency by 45% using Kotlin Coroutines."
        val score = DiffUtils.calculateImprovementScore(original, enhanced)
        assertTrue(score in 45..95)
    }
}
