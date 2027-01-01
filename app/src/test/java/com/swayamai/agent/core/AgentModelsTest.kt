package com.swayamai.agent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AgentModelsTest {
    @Test
    fun rejectsBlankDesignPrompt() {
        assertThrows(IllegalArgumentException::class.java) {
            DesignBrief(prompt = "  ")
        }
    }

    @Test
    fun rejectsUnreasonableOutputDimensions() {
        assertThrows(IllegalArgumentException::class.java) {
            DesignBrief(prompt = "Create a banner", outputWidth = 100, outputHeight = 1080)
        }
    }

    @Test
    fun acceptsInstagramSquareBrief() {
        val brief = DesignBrief(prompt = "मराठी शुभेच्छा बॅनर", outputWidth = 1080, outputHeight = 1080)
        assertEquals(1080, brief.outputWidth)
        assertEquals("mr", brief.language)
    }
}
