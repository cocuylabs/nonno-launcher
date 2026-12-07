package xyz.cocuylabs.nonno.home

import org.junit.Assert.assertEquals
import org.junit.Test

class ClassicPageEdgeTest {
    @Test
    fun theSideOfAnIconRowTurnsThePage() {
        assertEquals(ClassicEdge.NEXT, edge(fingerX = 390f, fingerY = 200f))
        assertEquals(ClassicEdge.PREVIOUS, edge(fingerX = 10f, fingerY = 200f))
    }

    @Test
    fun theGapAboveTheDockDoesNotOpenAScreen() {
        assertEquals(ClassicEdge.NONE, edge(fingerX = 390f, fingerY = 560f))
    }

    @Test
    fun droppingBelowThePickedUpRowDoesNotOpenAScreen() {
        assertEquals(ClassicEdge.NONE, edge(fingerX = 390f, fingerY = 400f))
    }

    @Test
    fun theDockDoesNotOpenAScreen() {
        assertEquals(ClassicEdge.NONE, edge(fingerX = 390f, fingerY = 740f, overDock = true))
    }

    @Test
    fun theMiddleOfARowStaysOnThePage() {
        assertEquals(ClassicEdge.NONE, edge(fingerX = 200f, fingerY = 200f))
    }

    @Test
    fun holdingAnIconThatAlreadySitsOnTheEdgeDoesNotOpenAScreen() {
        assertEquals(false, classicEdgeReady(ClassicEdge.NEXT, ClassicEdge.NEXT))
        assertEquals(false, classicEdgeReady(ClassicEdge.PREVIOUS, ClassicEdge.PREVIOUS))
    }

    @Test
    fun leavingTheEdgeThePressStartedOnArmsTheNextVisit() {
        assertEquals(true, classicEdgeReady(ClassicEdge.NEXT, ClassicEdge.NONE))
        assertEquals(true, classicEdgeReady(ClassicEdge.NEXT, ClassicEdge.NEXT, ready = true))
    }

    @Test
    fun aDragThatStartsInTheMiddleCanEnterTheEdge() {
        assertEquals(true, classicEdgeReady(ClassicEdge.NONE, ClassicEdge.NEXT))
    }

    private fun edge(
        fingerX: Float,
        fingerY: Float,
        overDock: Boolean = false,
    ): ClassicEdge =
        classicPageEdge(
            fingerX = fingerX,
            fingerY = fingerY,
            left = 0f,
            top = 0f,
            right = 400f,
            bottom = 800f,
            rowTop = 160f,
            rowBottom = 280f,
            edgePx = 48f,
            overDock = overDock,
        )
}
