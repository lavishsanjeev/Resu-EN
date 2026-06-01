package com.resuen.enhance

data class GeminiRequest(
    val contents: List<Content>,
    val systemInstruction: SystemInstruction? = null,
    val generationConfig: GenerationConfig? = null
) {
    data class Content(
        val role: String = "user",
        val parts: List<Part>
    )

    data class Part(
        val text: String
    )

    data class SystemInstruction(
        val role: String = "system",
        val parts: List<Part>
    )

    data class GenerationConfig(
        val temperature: Float = 0.2f
    )
}
