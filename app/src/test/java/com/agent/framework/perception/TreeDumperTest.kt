package com.agent.framework.perception

import org.junit.Assert.assertEquals
import org.junit.Test

class TreeDumperTest {

    @Test
    fun testNormalizeCoordinateCenter() {
        val screenWidth = 1080
        val screenHeight = 2400

        val normX = TreeDumper.normalizeCoordinate(540, screenWidth)
        val normY = TreeDumper.normalizeCoordinate(1200, screenHeight)

        assertEquals(500, normX)
        assertEquals(500, normY)
    }

    @Test
    fun testNormalizeCoordinateOrigin() {
        val normX = TreeDumper.normalizeCoordinate(0, 1080)
        val normY = TreeDumper.normalizeCoordinate(0, 2400)

        assertEquals(0, normX)
        assertEquals(0, normY)
    }

    @Test
    fun testNormalizeCoordinateCorner() {
        val normX = TreeDumper.normalizeCoordinate(1080, 1080)
        val normY = TreeDumper.normalizeCoordinate(2400, 2400)

        assertEquals(1000, normX)
        assertEquals(1000, normY)
    }
}
