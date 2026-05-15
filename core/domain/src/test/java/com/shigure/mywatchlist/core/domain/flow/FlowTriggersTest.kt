package com.shigure.mywatchlist.core.domain.flow

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FlowTriggersTest {

    @Test
    fun `refreshable trigger emits initial value and refresh events`() = runTest {
        val trigger = refreshableTrigger()

        trigger.test {
            assertEquals(Unit, awaitItem())

            trigger.refresh()

            assertEquals(Unit, awaitItem())
            expectNoEvents()
        }
    }
}
