package com.qingcheng.app

import org.junit.Assert.assertEquals
import org.junit.Test

class SmokeTest {
    @Test
    fun `application namespace is available to tests`() {
        assertEquals("com.qingcheng.app", BuildConfig.APPLICATION_ID)
    }
}
