package com.agent.framework.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ActionParserTest {

    @Test
    fun testParseTapAction() {
        val rawLlmResponse = "I need to open Settings.\n<answer>do(action=\"Tap\", element=[500,600])</answer>"
        val action = ActionParser.parse(rawLlmResponse)
        
        assertEquals("Tap", action.type)
        assertEquals(500, action.params["x"])
        assertEquals(600, action.params["y"])
    }

    @Test
    fun testParseTypeAction() {
        val rawLlmResponse = "<answer>do(action=\"Type\", text=\"Hello World\")</answer>"
        val action = ActionParser.parse(rawLlmResponse)
        
        assertEquals("Type", action.type)
        assertEquals("Hello World", action.params["text"])
    }

    @Test
    fun testParseLaunchAction() {
        val rawLlmResponse = "<answer>do(action=\"Launch\", app=\"com.android.settings\")</answer>"
        val action = ActionParser.parse(rawLlmResponse)
        
        assertEquals("Launch", action.type)
        assertEquals("com.android.settings", action.params["app"])
    }

    @Test
    fun testParseFinishAction() {
        val rawLlmResponse = "<answer>finish(message=\"Successfully completed search\")</answer>"
        val action = ActionParser.parse(rawLlmResponse)
        
        assertEquals("finish", action.type)
        assertEquals("Successfully completed search", action.params["message"])
    }

    @Test
    fun testParseUnknown() {
        val rawLlmResponse = "Wait for user."
        val action = ActionParser.parse(rawLlmResponse)
        
        assertEquals("Unknown", action.type)
    }
}
