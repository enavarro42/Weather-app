package com.bold.weather_app.data.network

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AndroidNetworkMonitorTest {
    private val registrar = mockk<NetworkCallbackRegistrar>()
    private val unregister = mockk<() -> Unit>(relaxUnitFun = true)
    private lateinit var listener: (Boolean) -> Unit

    @Before
    fun setUp() {
        every { registrar.currentOnlineStatus() } returns true
        every { registrar.register(any()) } answers {
            listener = firstArg()
            unregister
        }
    }

    @Test
    fun `emits initial and subsequent connectivity changes`() = runTest {
        val monitor = AndroidNetworkMonitor(registrar)

        monitor.isOnline.test {
            assertTrue(awaitItem())
            listener(false)
            assertFalse(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 1) { registrar.currentOnlineStatus() }
        verify(exactly = 1) { registrar.register(any()) }
    }

    @Test
    fun `collection cancellation unregisters network callback`() = runTest {
        AndroidNetworkMonitor(registrar).isOnline.test {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        verify(exactly = 1) { unregister.invoke() }
    }
}
