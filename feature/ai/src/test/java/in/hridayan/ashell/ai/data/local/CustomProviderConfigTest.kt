package `in`.hridayan.ashell.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CustomProviderConfigTest {

    @Test
    fun `versioned base url gains chat completions path`() {
        assertEquals(
            "http://host.example:8097/v1/chat/completions",
            CustomProviderConfig.chatCompletionsUrl("http://host.example:8097/v1")
        )
    }

    @Test
    fun `trailing slash is trimmed before appending`() {
        assertEquals(
            "https://api.example.com/v1/chat/completions",
            CustomProviderConfig.chatCompletionsUrl("  https://api.example.com/v1/  ")
        )
    }

    @Test
    fun `full endpoint is kept as typed`() {
        assertEquals(
            "https://api.example.com/v1/chat/completions",
            CustomProviderConfig.chatCompletionsUrl("https://api.example.com/v1/chat/completions")
        )
    }

    @Test
    fun `missing scheme or host is rejected`() {
        assertNull(CustomProviderConfig.chatCompletionsUrl("host.example/v1"))
        assertNull(CustomProviderConfig.chatCompletionsUrl("http:///v1"))
        assertNull(CustomProviderConfig.chatCompletionsUrl(""))
    }
}
