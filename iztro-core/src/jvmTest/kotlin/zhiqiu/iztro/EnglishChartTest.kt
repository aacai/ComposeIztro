package zhiqiu.iztro

import zhiqiu.iztro.astro.bySolar
import zhiqiu.iztro.i18n.kot
import zhiqiu.iztro.i18n.setLanguage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EnglishChartTest {
    @Test
    fun `en-US chart can be created and stems reverse-map`() {
        setLanguage("en-US")
        try {
            assertEquals("jiaHeavenly", kot<String>("Jia", "Heavenly"))
            val chart = bySolar("2000-8-16", 2, "女", language = "en-US")
            assertTrue(chart.palaces.isNotEmpty())
        } finally {
            setLanguage("zh-CN")
        }
    }
}
