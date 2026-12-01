package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("VOLUME OS", appName)
  }

  @Test
  fun `builtin themes catalog contains 36 or more themes with concept badges`() {
    val themes = com.example.data.model.BuiltinThemes.allThemes
    org.junit.Assert.assertTrue("Expected at least 36 built-in themes", themes.size >= 36)
    val concepts = themes.filter { it.conceptTheme }
    org.junit.Assert.assertTrue("Expected concept themes", concepts.any { it.id == "android_17_concept" })
    org.junit.Assert.assertTrue("Expected RGB Edge Volume theme", themes.any { it.id == "rgb_edge_volume" })
  }

  @Test
  fun `permission manager detects device profile and collects permissions`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val mgr = com.example.data.permissions.PermissionManager(context)
    val profile = mgr.detectDeviceProfile()
    org.junit.Assert.assertTrue(profile.androidRelease.isNotBlank())
    val perms = mgr.collectAllPermissions(null, false)
    org.junit.Assert.assertTrue(perms.any { it.id == com.example.data.permissions.PermissionId.OVERLAY })
    org.junit.Assert.assertTrue(perms.any { it.id == com.example.data.permissions.PermissionId.AUDIO_CONTROL })
  }
}
