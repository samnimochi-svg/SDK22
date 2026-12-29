package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AutoInstallTest {

    @Test
    @Config(qualifiers = "ja")
    fun `verify security policy and notification strings in Japanese`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val policyTitle = context.getString(R.string.settings_security_policy_title)
        val notifTitle = context.getString(R.string.notification_pairing_title)
        val notifDesc = context.getString(R.string.notification_pairing_desc)

        assertEquals("セキュリティ事前確認ポリシー", policyTitle)
        assertEquals("ペア設定コードの入力", notifTitle)
        assertTrue(notifDesc.contains("画面の6桁"))
    }

    @Test
    @Config(qualifiers = "en")
    fun `verify security policy and notification strings in English`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val policyTitle = context.getString(R.string.settings_security_policy_title)
        val notifTitle = context.getString(R.string.notification_pairing_title)
        val notifDesc = context.getString(R.string.notification_pairing_desc)

        assertEquals("Security Confirmation Policy", policyTitle)
        assertEquals("Enter Wi-Fi Pairing Code", notifTitle)
        assertTrue(notifDesc.contains("6-digit"))
    }

    @Test
    @Config(qualifiers = "ko")
    fun `verify security policy and notification strings in Korean`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val policyTitle = context.getString(R.string.settings_security_policy_title)
        val notifTitle = context.getString(R.string.notification_pairing_title)
        val notifDesc = context.getString(R.string.notification_pairing_desc)

        assertEquals("보안 사전 확인 정책", policyTitle)
        assertEquals("페어링 코드 입력", notifTitle)
        assertTrue(notifDesc.contains("6자리"))
    }

    @Test
    fun `verify explicit consent state in MainViewModel`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = MainViewModel(app)

        // Default consent must be false
        assertFalse(viewModel.explicitConsentChecked.value)

        // User checks consent
        viewModel.setExplicitConsent(true)
        assertTrue(viewModel.explicitConsentChecked.value)

        // Dismiss dialog resets consent
        viewModel.dismissConfirmDialog()
        assertFalse(viewModel.explicitConsentChecked.value)
    }
}
