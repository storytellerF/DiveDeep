package com.storyteller_f.divedeep

import android.content.pm.ApplicationInfo
import androidx.test.platform.app.InstrumentationRegistry
import com.storyteller_f.divedeep.shared.ScreenTextNode
import com.storyteller_f.divedeep.shared.TextBounds
import com.storyteller_f.divedeep.shared.TranslationRequest
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class LlmdMockProtocolTest {
    @Test
    fun mockProviderCompletesAllBinderRequests() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("llmdMock") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val target = LlmdTarget.Release
        val info = context.packageManager.getPackageInfo(target.packageName, 0)
        val app = requireNotNull(info.applicationInfo)
        assertTrue(app.flags and ApplicationInfo.FLAG_TEST_ONLY != 0)
        assertEquals("divedeep-mock", info.versionName)
        assertEquals("llmd", app.loadLabel(context.packageManager).toString())
        assertTrue(app.uid != context.applicationInfo.uid)

        val client = LlmdIpcTranslationService(context) {
            TranslationConfig(llmdTarget = target, model = "mock-model", useMockTranslation = false)
        }
        try {
            runBlocking {
                val health = JSONObject(client.health())
                assertEquals("ok", health.getString("status"))
                assertEquals("mock", health.getString("provider"))
                val models = JSONObject(client.listModels()).getJSONArray("data")
                assertEquals("mock-model", models.getJSONObject(0).getString("id"))
                val node = ScreenTextNode("sample", "示例", TextBounds(0, 0, 100, 50))
                val result = client.translate(TranslationRequest(targetLanguage = "en", items = listOf(node)))
                assertEquals("mock translation", result.single().translatedText)
            }
        } finally {
            client.close()
        }
    }
}
