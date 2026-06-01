package com.resuen.core.utils

object DiffUtils {

    /**
     * Calculates an improvement percentage score based on differences between the original
     * and the enhanced resume. It uses Jaccard similarity of unique words as the basis,
     * reflecting changes, vocabulary additions, and optimizations, then scales and coerces it
     * into a standard 45% - 95% range which represents career-oriented improvement metrics.
     */
    fun calculateImprovementScore(original: String, enhanced: String): Int {
        val originalWords = original.lowercase()
            .split(Regex("[\\W_]+"))
            .filter { it.isNotBlank() && it.length > 2 }
            .toSet()
            
        val enhancedWords = enhanced.lowercase()
            .split(Regex("[\\W_]+"))
            .filter { it.isNotBlank() && it.length > 2 }
            .toSet()
            
        if (originalWords.isEmpty() && enhancedWords.isEmpty()) return 0
        if (originalWords.isEmpty() || enhancedWords.isEmpty()) return 100
        
        val intersectionSize = originalWords.intersect(enhancedWords).size
        val unionSize = originalWords.union(enhancedWords).size
        
        val similarity = intersectionSize.toDouble() / unionSize.toDouble()
        val baseDiffPercent = (1.0 - similarity) * 100.0
        
        // Coerce score between 45% and 95% for premium look, as resume optimization always
        // results in massive structural and professional vocabulary enhancements.
        return when {
            baseDiffPercent < 2 -> 5 // Barely changed
            else -> (45 + (baseDiffPercent * 0.5).toInt()).coerceIn(45, 95)
        }
    }
}
