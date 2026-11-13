package com.iqbal.gurmukhikeyboard50

import android.content.Context
import android.graphics.Color
import java.util.Calendar

object GurpurabData {
    private val gurpurabCache = mutableMapOf<Int, List<NanakshahiCalendar.Gurpurab>>()

    data class GurpurabTableRow(
        val guruName: String,
        val prakashPurab: String,
        val gurgaddiPurab: String,
        val jotiJotPurab: String,
        val totalAge: String
    )

    data class AnandpurToMuktsarRow(
        val pohNanakshahiDate: String,
        val gregorianDate: String,
        val dayName: String,
        val eventDetail: String
    )

    data class CalendarSystemComparisonRow(
        val systemName: String,
        val yearType: String,
        val averageDays: String,
        val exactTimeFormat: String
    )

    data class MonthLengthRow(
        val desiMonthName: String,
        val moolNanakshahiDays: String,
        val bikramiSolarDays: String,
        val bikramiLunarDays: String,
        val gregorianCorresponding: String
    )

    val ADHIK_MAAS_FULL_INFO = """
🌙 **ਅਧਿਕ ਮਾਸ (Adhik Maas / ਵਾਧੂ ਮਹੀਨਾ) ਕੀ ਹੈ?**

1. **ਅਧਿਕ ਮਾਸ ਦਾ ਅਰਥ (Meaning)**:
   'ਅਧਿਕ' ਦਾ ਅਰਥ ਹੈ 'ਵਾਧੂ' ਅਤੇ 'ਮਾਸ' ਦਾ ਅਰਥ ਹੈ 'ਮਹੀਨਾ'। ਬਿਕ੍ਰਮੀ ਚੰਦਰ ਕੈਲੰਡਰ (Bikrami Lunar Calendar) ਵਿੱਚ ਹਰ 32.5 ਮਹੀਨਿਆਂ (ਲਗਭਗ 2 ਸਾਲ 8-9 ਮਹੀਨਿਆਂ) ਬਾਅਦ ਇੱਕ ਵਾਧੂ ਚੰਦਰ ਮਹੀਨਾ ਜੋੜਿਆ ਜਾਂਦਾ ਹੈ, ਜਿਸ ਨੂੰ 'ਅਧਿਕ ਮਾਸ' ਕਿਹਾ ਜਾਂਦਾ ਹੈ।

2. **ਇਹ ਕਿਉਂ ਜੋੜਿਆ ਜਾਂਦਾ ਹੈ? (ਖਗੋਲੀ ਤੇ ਗਣਿਤਿਕ ਕਾਰਨ)**:
   • ਸੂਰਜੀ ਸਾਲ (Solar Year): ਧਰਤੀ ਨੂੰ ਸੂਰਜ ਦੁਆਲੇ ਚੱਕਰ ਲਗਾਉਣ ਵਿੱਚ 365 ਦਿਨ, 5 ਘੰਟੇ, 48 ਮਿੰਟ, 46 ਸੈਕਿੰਡ (~365.24 ਦਿਨ) ਲੱਗਦੇ ਹਨ।
   • ਚੰਦਰ ਸਾਲ (Lunar Year): ਚੰਦਰਮਾ ਦੇ 12 ਮਹੀਨਿਆਂ ਵਿੱਚ 354 ਦਿਨ, 8 ਘੰਟੇ, 48 ਮਿੰਟ, 36 ਸੈਕਿੰਡ (~354.36 ਦਿਨ) ਹੁੰਦੇ ਹਨ।
   • ਅੰਤਰ (Difference): ਸੂਰਜੀ ਸਾਲ ਅਤੇ ਚੰਦਰ ਸਾਲ ਵਿੱਚ ਹਰ ਸਾਲ ਲਗਭਗ 11 ਦਿਨਾਂ (10.875 ਦਿਨ) ਦਾ ਫਰਕ ਪੈਂਦਾ ਹੈ।
   • 3 ਸਾਲਾਂ ਵਿੱਚ ਇਹ ਅੰਤਰ ਲਗਭਗ 33 ਦਿਨ (1 ਪੂਰਾ ਮਹੀਨਾ) ਬਣ ਜਾਂਦਾ ਹੈ। ਇਸ ਅੰਤਰ ਨੂੰ ਪੂਰਾ ਕਰਨ ਅਤੇ ਰੁੱਤਾਂ ਨੂੰ ਕੈਲੰਡਰ ਨਾਲ ਸਿੰਕ (Sync) ਰੱਖਣ ਲਈ ਇਹ ਵਾਧੂ ਮਹੀਨਾ ਜੋੜਿਆ ਜਾਂਦਾ ਹੈ।

3. **ਅਧਿਕ ਮਾਸ ਦਾ ਨਿਯਮ (ਖਗੋਲੀ ਪਛਾਣ)**:
   • ਜਿਸ ਚੰਦਰ ਮਹੀਨੇ ਵਿੱਚ ਸੂਰਜ ਦੀ ਕੋਈ ਸੰਕ੍ਰਾਂਤੀ (ਰਾਸ਼ੀ ਪਰਿਵਰਤਨ / ਸੂਰਜ ਦਾ ਇੱਕ ਰਾਸ਼ੀ ਤੋਂ ਦੂਜੀ ਰਾਸ਼ੀ ਵਿੱਚ ਪ੍ਰਵੇਸ਼) ਨਹੀਂ ਹੁੰਦੀ, ਉਸ ਚੰਦਰ ਮਹੀਨੇ ਨੂੰ 'ਅਧਿਕ ਮਾਸ' ਮੰਨਿਆ ਜਾਂਦਾ ਹੈ।

⚠️ **ਜੇਕਰ ਅਧਿਕ ਮਾਸ ਨਾ ਜੋੜਿਆ ਜਾਵੇ ਤਾਂ ਕੀ ਨੁਕਸਾਨ ਹੋਵੇਗਾ? (Consequences of NOT adding Adhik Maas)**:

1. **ਰੁੱਤਾਂ ਅਤੇ ਮਹੀਨਿਆਂ ਦਾ ਸੰਤੁਲਨ ਵਿਗੜ ਜਾਣਾ (Loss of Seasonal Alignment)**:
   • ਹਰ ਸਾਲ ਕੈਲੰਡਰ 11 ਦਿਨ ਪਿੱਛੇ ਖਿਸਕਦਾ ਜਾਵੇਗਾ।
   • 16 ਸਾਲਾਂ ਵਿੱਚ ਕੈਲੰਡਰ 6 ਮਹੀਨੇ ਪਿੱਛੇ ਹੋ ਜਾਵੇਗਾ (ਸਰਦੀਆਂ ਵਾਲੇ ਮਹੀਨੇ ਗਰਮੀਆਂ ਵਿੱਚ ਆ ਜਾਣਗੇ ਅਤੇ ਗਰਮੀਆਂ ਵਾਲੇ ਮਹੀਨੇ ਸਰਦੀਆਂ ਵਿੱਚ)।
   • 33 ਸਾਲਾਂ ਵਿੱਚ ਪੂਰਾ 1 ਸਾਲ ਦਾ ਚੱਕਰ ਘੁੰਮ ਜਾਵੇਗਾ (ਜਿਵੇਂ ਹਿਜਰੀ/ਇਸਲਾਮਿਕ ਚੰਦਰ ਕੈਲੰਡਰ ਵਿੱਚ ਰਮਜ਼ਾਨ ਦਾ ਮਹੀਨਾ ਹਰ ਸਾਲ ਵੱਖ-ਵੱਖ ਰੁੱਤਾਂ ਵਿੱਚ ਆਉਂਦਾ ਹੈ)।

2. **ਤਿਉਹਾਰਾਂ ਅਤੇ ਰੁੱਤਾਂ ਵਿੱਚ ਫਰਕ**:
   • ਚੇਤ/ਵੈਸਾਖ ਦੇ ਬਸੰਤੀ ਦਿਨ ਕਦੇ ਕੜਾਕੇ ਦੀ ਸਰਦੀ ਵਿੱਚ ਆ ਜਾਣਗੇ ਅਤੇ ਕਦੇ ਭਿਆਨਕ ਗਰਮੀ ਵਿੱਚ।
   • ਦੀਵਾਲੀ/ਦੁਸਹਿਰਾ ਜੋ ਪੱਤਝੜ/ਸਰਦੀ ਦੀ ਸ਼ੁਰੂਆਤ ਵਿੱਚ ਆਉਂਦੇ ਹਨ, ਉਹ ਗਰਮੀਆਂ ਦੇ ਅੱਧ ਵਿੱਚ ਆ ਜਾਣਗੇ।

3. **ਕੁਦਰਤੀ ਚੱਕਰ ਅਤੇ ਖੇਤੀਬਾੜੀ ਦਾ ਨੁਕਸਾਨ**:
   • ਦੇਸੀ ਮਹੀਨੇ ਜੋ ਰੁੱਤਾਂ ਨਾਲ ਜੁੜੇ ਹੋਏ ਹਨ (ਜਿਵੇਂ ਹਾੜ/ਸਾਵਣ ਦੀ ਬਾਰਿਸ਼, ਮਾਘ ਦੀ ਸਰਦੀ) ਉਹ ਮਹੀਨੇ ਆਪਣੀ ਰੁੱਤ ਤੋਂ ਬਿਲਕੁਲ ਭਟਕ ਜਾਣਗੇ।


    """.trimIndent()

    val GURPURAB_HISTORICAL_TABLE = listOf(
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ",
            prakashPurab = "21 ਕੱਤਕ, ਕੱਤਕ ਸੁਦੀ 15 ਸੰਮਤ 1 ਨਾਨਕਸ਼ਾਹੀ, 20 ਅਕਤੂਬਰ 1469",
            gurgaddiPurab = "ਜਨਮ ਤੋਂ",
            jotiJotPurab = "7 ਅੱਸੂ ਅੱਸੂ ਵਦੀ 10 ਸੰਮਤ 71 , ਐਤਵਾਰ 7 ਸਤੰਬਰ 1539",
            totalAge = "69 ਸਾਲ, 10 ਮਹੀਨੇ 18 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਅੰਗਦ ਦੇਵ ਜੀ",
            prakashPurab = "4 ਵੈਸਾਖ, ਵੈਸਾਖ ਵਦੀ 1 ਸੰਮਤ 36, ਐਤਵਾਰ 31 ਮਾਰਚ 1504 ,",
            gurgaddiPurab = "3 ਅੱਸੂ, ਅੱਸੂ ਵਦੀ 5, ਸੰਮਤ ਨਾਨਕਸ਼ਾਹੀ 71, 3 ਸਤੰਬਰ, ਬੁਧਵਾਰ 1539",
            jotiJotPurab = "2 ਵੈਸਾਖ, ਚੇਤ ਸੁਦੀ 4 ਸੰਮਤ 84, 29 ਮਾਰਚ 1552 , ਮੰਗਲਵਾਰ",
            totalAge = "47 ਸਾਲ 11 ਮਹੀਨੇ 27 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਅਮਰਦਾਸ ਜੀ",
            prakashPurab = "8 ਜੇਠ, ਵੈਸਾਖ ਸੁਦੀ 14 ਸੰਮਤ 11 , 5 ਮਈ ਬੁਧਵਾਰ 1479",
            gurgaddiPurab = "21 ਚੇਤ, ਚੇਤ ਸੁਦੀ 4, ਨਾਨਕਸ਼ਾਹੀ ਸੰਮਤ 84, 18 ਮਾਰਚ , ਸ਼ਨੀਚਰਵਾਰ, 1552",
            jotiJotPurab = "1 ਅੱਸੂ, ਭਾਦੋਂ ਸੁਦੀ 15 ਬੁਧਵਾਰ ਸੰਮਤ 106, 1 ਸਤੰਬਰ 1574",
            totalAge = "95 ਸਾਲ, 3 ਮਹੀਨੇ 27 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਰਾਮਦਾਸ ਜੀ",
            prakashPurab = "24 ਅੱਸੂ ,ਕੱਤਕ ਵਦੀ 2 ਸੰਮਤ 66 ਨਾਨਕਸ਼ਾਹੀ ,ਵੀਰਵਾਰ 24 ਸਤੰਬਰ 1534",
            gurgaddiPurab = "1ਅੱਸੂ, ਭਾਦੋਂ ਸੁਦੀ 15, ਸੰਮਤ 106, 1 ਸਤੰਬਰ, ਬੁਧਵਾਰ, 1574",
            jotiJotPurab = "1 ਅੱਸੂ , ਭਾਦੋਂ ਸੁਦੀ 3 ਸੰਮਤ 113 ,1 ਸਤੰਬਰ ਸ਼ੁਕਰਵਾਰ 1581",
            totalAge = "46 ਸਾਲ, 11 ਮਹੀਨੇ, 8 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ",
            prakashPurab = "18 ਵੈਸਾਖ ,ਵੈਸਾਖ ਵਦੀ 7 ਸੰਮਤ 95 , 15 ਅਪ੍ਰੈਲ ਵੀਰਵਾਰ 1563",
            gurgaddiPurab = "1 ਅੱਸੂ, ਭਾਦੋਂ ਸੁਦੀ 3, ਸੰਮਤ 113, 1 ਸਤੰਬਰ, ਸ਼ੁਕਰਵਾਰ 1581",
            jotiJotPurab = "2 ਹਾੜ, ਜੇਠ ਸੁਦੀ 4 ਸੰਮਤ 138, 31 ਮਈ ਸ਼ਨੀਚਰਵਾਰ 1606",
            totalAge = "43 ਸਾਲ, 1 ਮਹੀਨਾ, 16ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਹਰਿਗੋਬਿੰਦ ਜੀ",
            prakashPurab = "21 ਹਾੜ ,ਹਾੜ ਵਦੀ 7 ਸੰਮਤ 127, ਵੀਰਵਾਰ 19 ਜੂਨ 1595",
            gurgaddiPurab = "27 ਜੇਠ, ਜੇਠ ਵਦੀ 14,ਸੰਮਤ 138, 25 ਮਈ,ਐਤਵਾਰ 1606",
            jotiJotPurab = "4 ਵੈਸਾਖ, ਚੇਤ ਸੁਦੀ 5 ਸੰਮਤ 176, 1 ਅਪ੍ਰੈਲ ਸੋਮਵਾਰ 1644",
            totalAge = "48 ਸਾਲ, 9 ਮਹੀਨੇ, 13 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਹਰਿਰਾਇ ਜੀ",
            prakashPurab = "19 ਮਾਘ ,ਮਾਘ ਸੁਦੀ 13 ਸੰਮਤ 161, 16 ਜਨਵਰੀ ਸ਼ਨੀਚਰਵਾਰ 1630",
            gurgaddiPurab = "31ਚੇਤ, ਚੇਤ ਵਦੀ 15, ਸੰਮਤ 175, 28 ਮਾਰਚ, ਵੀਰਵਾਰ, 1644",
            jotiJotPurab = "5 ਕੱਤਕ, ਕੱਤਕ ਵਦੀ 9 ਸੰਮਤ 193 ,6 ਅਕਤੂਬਰ ਐਤਵਾਰ 1661",
            totalAge = "31 ਸਾਲ, 8 ਮਹੀਨੇ, 20 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਹਰਿਕ੍ਰਿਸ਼ਨ ਜੀ",
            prakashPurab = "8 ਸਾਵਣ, ਸਾਵਣ ਵਦੀ 10 ਸੰਮਤ 188, ਸੋਮਵਾਰ 7 ਜੁਲਾਈ 1656",
            gurgaddiPurab = "5 ਕੱਤਕ, ਕੱਤਕ ਵਦੀ 9, ਸੰਮਤ 193, 6 ਅਕਤੂਬਰ, ਐਤਵਾਰ, 1661",
            jotiJotPurab = "2 ਵੈਸਾਖ, ਚੇਤ ਸੁਦੀ 14 ਸੰਮਤ 196, ਬੁਧਵਾਰ 30 ਮਾਰਚ 1664",
            totalAge = "7 ਸਾਲ, 8 ਮਹੀਨੇ 23 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਤੇਗਬਹਾਦਰ ਜੀ",
            prakashPurab = "4 ਵੈਸਾਖ, ਵੈਸਾਖ ਵਦੀ 5 ਸੰਮਤ 153 , ਐਤਵਾਰ 1 ਅਪ੍ਰੈਲ 1621",
            gurgaddiPurab = "2 ਵੈਸਾਖ,ਚੇਤ ਸੁਦੀ 14, ਸੰਮਤ 196, 30 ਮਾਰਚ, ਬੁਧਵਾਰ 1664",
            jotiJotPurab = "11 ਮੱਘਰ, ਮੱਘਰ ਸੁਦੀ 5 ਸੰਮਤ 207, ਵੀਰਵਾਰ 11 ਨਵੰਬਰ 1675",
            totalAge = "54 ਸਾਲ, 7 ਮਹੀਨੇ 10 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ",
            prakashPurab = "23 ਪੋਹ ,ਪੋਹ ਸੁਦੀ 7 ਸੰਮਤ 198 , ਸ਼ਨੀਚਰਵਾਰ 22 ਦਸੰਬਰ 1666",
            gurgaddiPurab = "11 ਮੱਘਰ, ਮੱਘਰ ਸੁਦੀ 5, ਸੰਮਤ 207, 11 ਨਵੰਬਰ, ਵੀਰਵਾਰ 1675",
            jotiJotPurab = "6 ਕੱਤਕ, ਕੱਤਕ ਸੁਦੀ 5 ਸੰਮਤ 240, ਵੀਰਵਾਰ 7 ਅਕਤੂਬਰ 1708",
            totalAge = "41 ਸਾਲ, 9 ਮਹੀਨੇ 15 ਦਿਨ"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਦਾ ਪਹਿਲਾ ਪ੍ਰਕਾਸ਼, ਦਰਬਾਰ ਸਾਹਿਬ",
            prakashPurab = "16 ਭਾਦੋਂ,ਭਾਦੋਂ ਸੁਦੀ 1, ਸੰਮਤ 136, 15 ਅਗਸਤ, ਬੁਧਵਾਰ 1604",
            gurgaddiPurab = "-",
            jotiJotPurab = "-",
            totalAge = "-"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ ਦਾ ਸੰਪੂਰਨਤਾ ਦਿਵਸ ਦਮਦਮਾ ਸਾਹਿਬ",
            prakashPurab = "14 ਭਾਦੋਂ, ਭਾਦੋਂ ਵਦੀ 3,ਸੰਮਤ 238, 15 ਅਗਸਤ, ਵੀਰਵਾਰ 1706",
            gurgaddiPurab = "-",
            jotiJotPurab = "-",
            totalAge = "-"
        ),
        GurpurabTableRow(
            guruName = "ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਗੁਰਗੱਦੀ ਦਿਵਸ, ਹਜ਼ੂਰ ਸਾਹਿਬ",
            prakashPurab = "5 ਕੱਤਕ, ਕੱਤਕ ਸੁਦੀ 4, ਸੰਮਤ 240, 6 ਅਕਤੂਬਰ, ਬੁਧਵਾਰ 1708",
            gurgaddiPurab = "-",
            jotiJotPurab = "-",
            totalAge = "-"
        ),
        GurpurabTableRow(
            guruName = "ਸਿਰਜਣਾ ਸ਼੍ਰੀ ਅਕਾਲ ਤਖਤ ਸਾਹਿਬ",
            prakashPurab = "16 ਹਾੜ,ਹਾੜ ਵਦੀ 5,ਸੰਮਤ 138, 14 ਜੂਨ ਸ਼ਨੀਚਰਵਾਰ 1606",
            gurgaddiPurab = "-",
            jotiJotPurab = "-",
            totalAge = "-"
        )
    )

    val ANANDPUR_TO_MUKTSAR_25_DAYS_CHART = listOf(
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "6 ਪੋਹ, ਪੋਹ ਵਦੀ 15 (ਮੱਸਿਆ), ਸੰਮਤ 237",
            gregorianDate = "5 ਦਸੰਬਰ 1705",
            dayName = "ਬੁੱਧਵਾਰ",
            eventDetail = "ਗੁਰੂ ਜੀ, ਮਾਤਾ ਜੀ ਅਤੇ ਚਾਰੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਨੇ ਰਾਤ ਦੇ ਸਮੇਂ ਸ੍ਰੀ ਅਨੰਦਪੁਰ ਸਾਹਿਬ ਦਾ ਕਿਲ੍ਹਾ ਛੱਡਿਆ ਅਤੇ ਕੀਰਤਪੁਰ ਸਾਹਿਬ ਵੱਲ ਵਧੇ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "7 ਪੋਹ, ਪੋਹ ਸੁਦੀ 1, ਸੰਮਤ 237",
            gregorianDate = "6 ਦਸੰਬਰ 1705",
            dayName = "ਵੀਰਵਾਰ",
            eventDetail = "ਅੰਮ੍ਰਿਤ ਵੇਲੇ ਸਰਸਾ ਨਦੀ 'ਤੇ ਪਰਿਵਾਰ ਵਿਛੋੜਾ ਹੋਇਆ। ਮਾਤਾ ਗੁਜਰੀ ਜੀ ਅਤੇ ਛੋਟੇ ਸਾਹਿਬਜ਼ਾਦੇ ਗੰਗੂ ਨਾਲ ਉਸਦੇ ਪਿੰਡ ਖੇੜੀ (ਸਹੇੜੀ) ਪਹੁੰਚੇ। ਗੁਰੂ ਜੀ ਵੱਡੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਅਤੇ 40 ਸਿੱਖਾਂ ਨਾਲ ਰੋਪੜ ਵੱਲ ਵਧੇ; ਰਾਤ ਕੋਟਲਾ ਨੀਹੰਗ ਖ਼ਾਨ (ਭੱਠਾ ਸਾਹਿਬ) ਰੁਕੇ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "8 ਪੋਹ, ਪੋਹ ਸੁਦੀ 2, ਸੰਮਤ 237",
            gregorianDate = "7 ਦਸੰਬਰ 1705",
            dayName = "ਸ਼ੁੱਕਰਵਾਰ",
            eventDetail = "• ਗੁਰੂ ਜੀ ਵੱਡੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਸਮੇਤ ਚਮਕੌਰ ਸਾਹਿਬ ਪਹੁੰਚੇ। ਦੁਪਹਿਰ ਤੱਕ ਲੱਖਾਂ ਦੀ ਮੁਗਲ ਫ਼ੌਜ ਨੇ ਘੇਰਾ ਪਾਇਆ। ਚਮਕੌਰ ਦੀ ਇਤਿਹਾਸਕ ਜੰਗ ਸ਼ੁਰੂ ਹੋਈ ਅਤੇ ਦੋਵੇਂ ਵੱਡੇ ਸਾਹਿਬਜ਼ਾਦੇ (ਬਾਬਾ ਅਜੀਤ ਸਿੰਘ ਜੀ ਅਤੇ ਬਾਬਾ ਜੁਝਾਰ ਸਿੰਘ ਜੀ) ਸ਼ਹੀਦ ਹੋਏ।\n• ਦੂਜੇ ਪਾਸੇ, ਗੰਗੂ ਨੇ ਗ਼ੱਦਾਰੀ ਕਰਕੇ ਮਾਤਾ ਜੀ ਅਤੇ ਛੋਟੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਨੂੰ ਮੋਰਿੰਡਾ ਵਿਖੇ ਗ੍ਰਿਫ਼ਤਾਰ ਕਰਵਾਇਆ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "9 ਪੋਹ, ਪੋਹ ਸੁਦੀ 4, ਸੰਮਤ 237",
            gregorianDate = "8 ਦਸੰਬਰ 1705",
            dayName = "ਸ਼ਨੀਵਾਰ",
            eventDetail = "• ਰਾਤ ਦੇ ਪਿਛਲੇ ਪਹਿਰ (ਅੰਮ੍ਰਿਤ ਵੇਲੇ ਤੋਂ ਪਹਿਲਾਂ) ਪੰਜ ਪਿਆਰਿਆਂ ਦੇ ਹੁਕਮ 'ਤੇ ਗੁਰੂ ਜੀ ਤਾੜੀ ਮਾਰ ਕੇ ਚਮਕੌਰ ਦੀ ਗੜ੍ਹੀ ਵਿੱਚੋਂ ਨਿਕਲ ਗਏ।\n• ਮਾਤਾ ਜੀ ਅਤੇ ਛੋਟੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਨੂੰ ਮੋਰਿੰਡਾ ਤੋਂ ਲਿਆ ਕੇ ਸਰਹੰਦ ਦੇ ਠੰਢੇ ਬੁਰਜ ਵਿੱਚ ਕੈਦ ਕੀਤਾ ਗਿਆ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "10 ਪੋਹ, ਪੋਹ ਸੁਦੀ 5, ਸੰਮਤ 237",
            gregorianDate = "9 ਦਸੰਬਰ 1705",
            dayName = "ਐਤਵਾਰ",
            eventDetail = "• ਗੁਰੂ ਜੀ ਇਕੱਲੇ ਪੈਦਲ ਚੱਲਦੇ ਹੋਏ ਮਾਛੀਵਾੜਾ ਦੇ ਜੰਗਲ ਪਹੁੰਚੇ। ਝਾੜੀਆਂ ਵਿੱਚ ਆਰਾਮ ਕੀਤਾ। ਭਾਈ ਧਰਮ ਸਿੰਘ, ਭਾਈ ਦਇਆ ਸਿੰਘ ਤੇ ਭਾਈ ਮਾਨ ਸਿੰਘ ਆ ਮਿਲੇ। ਰਾਤ ਭਾਈ ਗੁਲਾਬੇ ਦੇ ਘਰ ਕੱਟੀ।\n• ਛੋਟੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਦੀ ਵਜ਼ੀਰ ਖ਼ਾਨ ਦੀ ਕਚਹਿਰੀ ਵਿੱਚ ਪਹਿਲੀ ਪੇਸ਼ੀ ਹੋਈ। ਲਾਲਚ ਠੁਕਰਾਏ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "11-12 ਪੋਹ , ਪੋਹ ਸੁਦੀ 6, 7",
            gregorianDate = "10-11 ਦਸੰਬਰ 1705",
            dayName = "ਸੋਮਵਾਰ - ਮੰਗਲਵਾਰ",
            eventDetail = "• ਗੁਰੂ ਜੀ ਭਾਈ ਨਬੀ ਖ਼ਾਨ ਅਤੇ ਗਨੀ ਖ਼ਾਨ ਦੇ ਘਰ ਰਹੇ। ਗੁਰੂ ਜੀ ਨੂੰ ਨੀਲੇ ਬਸਤਰ ਪਹਿਨਾ ਕੇ 'ਉੱਚ ਦਾ ਪੀਰ' ਬਣਾਇਆ ਗਿਆ ਤਾਂ ਜੋ ਮੁਗਲ ਘੇਰੇ ਵਿੱਚੋਂ ਕੱਢਿਆ ਜਾ ਸਕੇ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "11 ਪੋਹ , ਪੋਹ ਸੁਦੀ 6",
            gregorianDate = "11 ਦਸੰਬਰ 1705",
            dayName = "ਮੰਗਲਵਾਰ",
            eventDetail = "• ਛੋਟੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਦੀ ਦੂਜੀ ਪੇਸ਼ੀ ਹੋਈ। ਸੁੱਚਾ ਨੰਦ ਨੇ ਉਕਸਾਇਆ। ਨਵਾਬ ਮਲੇਰਕੋਟਲਾ ਨੇ \"ਹਾਅ ਦਾ ਨਾਅਰਾ\" ਮਾਰਿਆ। ਕਾਜ਼ੀ ਨੇ ਨੀਹਾਂ ਵਿੱਚ ਚਿਣਨ ਦਾ ਫ਼ਤਵਾ ਦਿੱਤਾ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "12 ਪੋਹ (ਦਿਨ-ਰਾਤ), ਪੋਹ ਸੁਦੀ 7",
            gregorianDate = "10 ਦਸੰਬਰ 1705",
            dayName = "ਮੰਗਲਵਾਰ (ਰਾਤ)",
            eventDetail = "ਸਾਹਿਬਜ਼ਾਦੇ ਦਿਨ ਵੇਲੇ ਮਾਤਾ ਜੀ ਦੇ ਨਾਲ ਠੰਢੇ ਬੁਰਜ ਵਿੱਚ ਰਹੇ ਅਤੇ ਰਾਤ ਨੂੰ ਵੀ ਮਾਤਾ ਜੀ ਦੀ ਗੋਦ ਵਿੱਚ ਦਾਦਾ ਗੁਰੂ (ਸ੍ਰੀ ਗੁਰੂ ਤੇਗ ਬਹਾਦਰ ਜੀ) ਦੀ ਸ਼ਹੀਦੀ ਦੀ ਗਾਥਾ ਸੁਣਦਿਆਂ ਅਤੇ ਪਰਮ 'ਤੇ ਦ੍ਰਿੜ੍ਹ ਰਹਿਣ ਦੀ ਸਿੱਖਿਆ ਲੈਂਦਿਆਂ ਆਖ਼ਰੀ ਰਾਤ ਬਿਤਾਈ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "13 ਪੋਹ, ਪੋਹ ਸੁਦੀ 8, ਸੰਮਤ 237",
            gregorianDate = "12 ਦਸੰਬਰ 1705",
            dayName = "ਬੁੱਧਵਾਰ",
            eventDetail = "• ਗੁਰੂ ਜੀ ਨੂੰ ਪਾਲਕੀ ਵਿੱਚ ਬਿਠਾ ਕੇ ਮਾਛੀਵਾੜਾ ਤੋਂ ਅੱਗੇ ਲਿਜਾਇਆ ਗਿਆ।\n• ਛੋਟੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਨੂੰ ਜਿਉਂਦੇ ਜੀਅ ਨੀਹਾਂ ਵਿੱਚ ਚਿਣ ਕੇ ਸ਼ਹੀਦ ਕੀਤਾ ਗਿਆ। ਖ਼ਬਰ ਸੁਣ ਕੇ ਮਾਤਾ ਗੁਜਰੀ ਜੀ ਵੀ ਠੰਢੇ ਬੁਰਜ ਵਿੱਚ ਅਕਾਲ ਚਲਾਣਾ ਕਰ ਗਏ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "14-16 ਪੋਹ, ਪੋਹ ਸੁਦੀ 9-11",
            gregorianDate = "13-15 ਦਸੰਬਰ 1705",
            dayName = "ਵੀਰ-ਸ਼ੁੱਕਰ-ਸ਼ਨੀਵਾਰ",
            eventDetail = "ਗੁਰੂ ਜੀ ਕਨੇਚ, ਆਲਮਗੀਰ, ਹੇਹਰਾਂ ਅਤੇ ਲੱਲ ਕਲਾਂ ਹੁੰਦੇ ਹੋਏ ਅੱਗੇ ਵਧੇ। ਆਲਮਗੀਰ ਵਿਖੇ ਭਾਈ ਨਬੀ ਖ਼ਾਨ ਤੇ ਗਨੀ ਖ਼ਾਨ ਨੂੰ ਖੁਸ਼ਖਤ ਦੇ ਕੇ ਰੁਖਸਤ ਕੀਤਾ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "17-19 ਪੋਹ, ਪੋਹ ਸੁਦੀ 12-14",
            gregorianDate = "16-18 ਦਸੰਬਰ 1705",
            dayName = "ਐਤ-ਸੋਮ-ਮੰਗਲਵਾਰ",
            eventDetail = "ਗੁਰੂ ਜੀ ਰਾਇਕੋਟ ਪਹੁੰਚੇ। ਰਾਇ ਕੱਲਾ ਨੇ ਸੇਵਾ ਕੀਤੀ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "20-22 ਪੋਹ, ਪੋਹ ਸੁਦੀ 15 (ਪੂਰਨਿਮਾ) ਤੋਂ ਮਾਘ ਵਦੀ 1-2",
            gregorianDate = "19-21 ਦਸੰਬਰ 1705",
            dayName = "ਬੁਧ-ਵੀਰ-ਸ਼ੁੱਕਰਵਾਰ",
            eventDetail = "ਗੁਰੂ ਜੀ ਲੰਮੇ-ਜੱਟਪੁਰੇ ਹੁੰਦੇ ਹੋਏ ਮਾਲਵੇ ਦੇ ਪਿੰਡਾਂ ਵੱਲ ਵਧੇ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "23-27 ਪੋਹ, ਮਾਘ ਵਦੀ 3 ਤੋਂ 7",
            gregorianDate = "22-26 ਦਸੰਬਰ 1705",
            dayName = "ਸ਼ੁੱਕਰਵਾਰ ਤੋਂ ਬੁੱਧਵਾਰ",
            eventDetail = "ਗੁਰੂ ਜੀ ਦੀਨਾ ਕਾਂਗੜ ਪਹੁੰਚੇ ਅਤੇ ਪੰਜ ਦਿਨ ਰੁਕੇ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "28 ਪੋਹ, ਮਾਘ ਵਦੀ 8",
            gregorianDate = "27 ਦਸੰਬਰ 1705",
            dayName = "ਵੀਰਵਾਰ",
            eventDetail = "ਗੁਰੂ ਜੀ ਭਗਤਾ ਭਾਈਕਾ ਅਤੇ ਬਰਗਾੜੀ ਹੁੰਦੇ ਹੋਏ ਕੋਟਕਪੂਰਾ ਪਹੁੰਚੇ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "29 ਪੋਹ, ਮਾਘ ਵਦੀ 9",
            gregorianDate = "28 ਦਸੰਬਰ 1705",
            dayName = "ਸ਼ੁੱਕਰਵਾਰ",
            eventDetail = "ਗੁਰੂ ਜੀ ਕੋਟਕਪੂਰਾ ਤੋਂ ਜੈਤੋ ਹੁੰਦੇ ਹੋਏ ਖਿਦਰਾਣੇ ਦੀ ਢਾਬ (ਮੁਕਤਸਰ) ਵੱਲ ਵਧੇ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "30 ਪੋਹ, ਮਾਘ ਵਦੀ 10, ਸੰਮਤ 237",
            gregorianDate = "29 ਦਸੰਬਰ 1705",
            dayName = "ਸ਼ਨੀਵਾਰ",
            eventDetail = "ਖਿਦਰਾਣੇ ਦੀ ਢਾਬ (ਸ੍ਰੀ ਮੁਕਤਸਰ ਸਾਹਿਬ) ਦੀ ਇਤਿਹਾਸਕ ਜੰਗ ਹੋਈ। ਮਾਈ ਭਾਗੋ ਅਤੇ ਭਾਈ ਮਹਾਂ ਸਿੰਘ ਦੀ ਅਗਵਾਈ ਵਿੱਚ 40 ਸਿੱਖਾਂ ਨੇ ਮੁਗਲ ਫ਼ੌਜ ਨਾਲ ਭਿਆਨਕ ਜੰਗ ਲੜੀ ਅਤੇ ਸ਼ਹੀਦੀਆਂ ਪਾਈਆਂ। ਗੁਰੂ ਜੀ ਨੇ ਬੇਦਾਵਾ ਫਾੜ ਕੇ ਟੁੱਟੀ ਗੰਢੀ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "1 ਮਾਘ, ਮਾਘ ਵਦੀ 11, ਸੰਮਤ 237",
            gregorianDate = "30 ਦਸੰਬਰ 1705",
            dayName = "ਐਤਵਾਰ",
            eventDetail = "ਸਮੂਹ ਮੁਕਤੀਆਂ ਦਾ ਗੁਰੂ ਜੀ ਨੇ ਆਪਣੇ ਹੱਥੀਂ ਸੰਸਕਾਰ ਕੀਤਾ ਅਤੇ ਇਸ ਪਵਿੱਤਰ ਥਾਂ ਦਾ ਨਾਮ 'ਸ੍ਰੀ ਮੁਕਤਸਰ ਸਾਹਿਬ' ਰੱਖਿਆ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "-",
            gregorianDate = "-",
            dayName = "-",
            eventDetail = "20 ਜਨਵਰੀ 1706 ਨੂੰ ਗੁਰੂ ਜੀ ਸਾਬੋ ਕੀ ਤਲਵੰਡੀ (ਤਖ਼ਤ ਸ੍ਰੀ ਦਮਦਮਾ ਸਾਹਿਬ) ਪਹੁੰਚੇ। ਭਾਈ ਡੱਲਾ (ਚੌਧਰੀ ਡੱਲਾ) ਨੇ ਗੁਰੂ ਜੀ ਦੀ ਸੇਵਾ ਕੀਤੀ ਅਤੇ ਉਨ੍ਹਾਂ ਨੂੰ ਆਪਣੇ ਇਲਾਕੇ ਵਿੱਚ ਸੁਰੱਖਿਅਤ ਰੱਖਿਆ। ਇਹ ਤਾਰੀਖ ਐਨਸਾਈਕਲੋਪੀਡੀਆ ਆਫ਼ ਸਿੱਖਿਜ਼ਮ, ਐੱਸ.ਜੀ.ਪੀ.ਸੀ. ਅਤੇ ਹੋਰ ਮਿਆਰੀ ਸਰੋਤਾਂ ਵਿੱਚ ਦਰਜ ਹੈ।"
        ),
        AnandpurToMuktsarRow(
            pohNanakshahiDate = "-",
            gregorianDate = "-",
            dayName = "-",
            eventDetail = "ਇੱਥੇ ਗੁਰੂ ਜੀ ਨੇ ਲਗਭਗ 9 ਮਹੀਨੇ ਠਹਿਰ ਕੇ ਸ੍ਰੀ ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ ਦੀ ਦਮਦਮੀ ਬੀੜ ਤਿਆਰ ਕਰਵਾਈ (ਭਾਈ ਮਨੀ ਸਿੰਘ ਜੀ ਲਿਖਾਰੀ ਵਜੋਂ)। ਇਸ ਥਾਂ ਨੂੰ \"ਗੁਰੂ ਕੀ ਕਾਸ਼ੀ\" ਵੀ ਕਿਹਾ ਜਾਣ ਲੱਗਾ।"
        )
    )

    val CALENDAR_SYSTEM_COMPARISON_TABLE = listOf(
        CalendarSystemComparisonRow(
            systemName = "ਮੂਲ ਨਾਨਕਸ਼ਾਹੀ (Mool Nanakshahi)",
            yearType = "ਸੂਰਜੀ (Tropical Solar)",
            averageDays = "365.2422 ਦਿਨ",
            exactTimeFormat = "365 ਦਿਨ, 5 ਘੰਟੇ, 48 ਮਿੰਟ, 46 ਸੈਕਿੰਡ (ਲੀਪ ਸਾਲ 366 ਦਿਨ)"
        ),
        CalendarSystemComparisonRow(
            systemName = "ਬਿਕ੍ਰਮੀ ਦ੍ਰਿਕ ਗਣਿਤ (Bikrami Drik)",
            yearType = "ਨਿਰਯਣ ਸੂਰਜੀ (Sidereal Solar)",
            averageDays = "365.2564 ਦਿਨ",
            exactTimeFormat = "365 ਦਿਨ, 6 ਘੰਟੇ, 9 ਮਿੰਟ, 10 ਸੈਕਿੰਡ"
        ),
        CalendarSystemComparisonRow(
            systemName = "ਸੂਰਜ ਸਿਧਾਂਤ (Surya Siddhanta)",
            yearType = "ਪ੍ਰਾਚੀਨ ਸੂਰਜੀ (Traditional Sidereal)",
            averageDays = "365.2588 ਦਿਨ",
            exactTimeFormat = "365 ਦਿਨ, 6 ਘੰਟੇ, 12 ਮਿੰਟ, 36.56 ਸੈਕਿੰਡ"
        ),
        CalendarSystemComparisonRow(
            systemName = "ਚੰਦਰਮਾ / ਚੰਦਰ ਮਹੀਨਾ (Bikrami Lunar)",
            yearType = "ਚੰਦਰ ਸਾਲ (12 Synodic Months)",
            averageDays = "354.3670 ਦਿਨ",
            exactTimeFormat = "354 ਦਿਨ, 8 ਘੰਟੇ, 48 ਮਿੰਟ, 36 ਸੈਕਿੰਡ (ਅਧਿਕ ਮਾਸ ਸਾਲ ~384 ਦਿਨ)"
        ),
        CalendarSystemComparisonRow(
            systemName = "ਗ੍ਰੈਗੋਰੀਅਨ / ਅੰਗਰੇਜ਼ੀ (Gregorian)",
            yearType = "ਸੂਰਜੀ (Mean Gregorian)",
            averageDays = "365.2425 ਦਿਨ",
            exactTimeFormat = "365 ਦਿਨ, 5 ਘੰਟੇ, 49 ਮਿੰਟ, 12 ਸੈਕਿੰਡ (ਲੀਪ ਸਾਲ 366 ਦਿਨ)"
        )
    )

    val MONTH_LENGTHS_TABLE = listOf(
        MonthLengthRow(
            desiMonthName = "ਚੇਤ (Chet)",
            moolNanakshahiDays = "31 ਦਿਨ (14 ਮਾਰਚ – 13 ਅਪ੍ਰੈਲ)",
            bikramiSolarDays = "30 - 31 ਦਿਨ (ਸੰਕ੍ਰਾਂਤੀ ਅਨੁਸਾਰ)",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਮਾਰਚ – ਅਪ੍ਰੈਲ (March - April)"
        ),
        MonthLengthRow(
            desiMonthName = "ਵੈਸਾਖ (Vaisakh)",
            moolNanakshahiDays = "31 ਦਿਨ (14 ਅਪ੍ਰੈਲ – 14 ਮਈ)",
            bikramiSolarDays = "30 - 31 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਅਪ੍ਰੈਲ – ਮਈ (April - May)"
        ),
        MonthLengthRow(
            desiMonthName = "ਜੇਠ (Jeth)",
            moolNanakshahiDays = "31 ਦਿਨ (15 ਮਈ – 14 ਜੂਨ)",
            bikramiSolarDays = "31 - 32 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਮਈ – ਜੂਨ (May - June)"
        ),
        MonthLengthRow(
            desiMonthName = "ਹਾੜ (Harh)",
            moolNanakshahiDays = "31 ਦਿਨ (15 ਜੂਨ – 15 ਜੁਲਾਈ)",
            bikramiSolarDays = "31 - 32 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਜੂਨ – ਜੁਲਾਈ (June - July)"
        ),
        MonthLengthRow(
            desiMonthName = "ਸਾਵਣ (Sawan)",
            moolNanakshahiDays = "31 ਦਿਨ (16 ਜੁਲਾਈ – 15 ਅਗਸਤ)",
            bikramiSolarDays = "31 - 32 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਜੁਲਾਈ – ਅਗਸਤ (July - August)"
        ),
        MonthLengthRow(
            desiMonthName = "ਭਾਦੋਂ (Bhadon)",
            moolNanakshahiDays = "30 ਦਿਨ (16 ਅਗਸਤ – 14 ਸਤੰਬਰ)",
            bikramiSolarDays = "30 - 31 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਅਗਸਤ – ਸਤੰਬਰ (August - September)"
        ),
        MonthLengthRow(
            desiMonthName = "ਅੱਸੂ (Assu)",
            moolNanakshahiDays = "30 ਦਿਨ (15 ਸਤੰਬਰ – 14 ਅਕਤੂਬਰ)",
            bikramiSolarDays = "30 - 31 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਸਤੰਬਰ – ਅਕਤੂਬਰ (September - October)"
        ),
        MonthLengthRow(
            desiMonthName = "ਕੱਤਕ (Kattak)",
            moolNanakshahiDays = "30 ਦਿਨ (15 ਅਕਤੂਬਰ – 13 ਨਵੰਬਰ)",
            bikramiSolarDays = "29 - 30 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਅਕਤੂਬਰ – ਨਵੰਬਰ (October - November)"
        ),
        MonthLengthRow(
            desiMonthName = "ਮੱਘਰ (Magghar)",
            moolNanakshahiDays = "30 ਦਿਨ (14 ਨਵੰਬਰ – 13 ਦਸੰਬਰ)",
            bikramiSolarDays = "29 - 30 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਨਵੰਬਰ – ਦਸੰਬਰ (November - December)"
        ),
        MonthLengthRow(
            desiMonthName = "ਪੋਹ (Poh)",
            moolNanakshahiDays = "30 ਦਿਨ (14 ਦਸੰਬਰ – 12 ਜਨਵਰੀ)",
            bikramiSolarDays = "29 - 30 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਦਸੰਬਰ – ਜਨਵਰੀ (December - January)"
        ),
        MonthLengthRow(
            desiMonthName = "ਮਾਘ (Magh)",
            moolNanakshahiDays = "30 ਦਿਨ (13 ਜਨਵਰੀ – 11 ਫਰਵਰੀ)",
            bikramiSolarDays = "29 - 30 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਜਨਵਰੀ – ਫਰਵਰੀ (January - February)"
        ),
        MonthLengthRow(
            desiMonthName = "ਫੱਗਣ (Phaggun)",
            moolNanakshahiDays = "30/31 ਦਿਨ (12 ਫਰਵਰੀ – 13 ਮਾਰਚ)",
            bikramiSolarDays = "29 - 30 ਦਿਨ",
            bikramiLunarDays = "29 - 30 ਦਿਨ",
            gregorianCorresponding = "ਫਰਵਰੀ – ਮਾਰਚ (February - March)"
        )
    )

    fun getSgpcGurpurabs(ctx: Context, nsY: Int): List<NanakshahiCalendar.Gurpurab> {
        if (NanakshahiCalendar.isMoolNanakshahiMode) {
            return emptyList()
        }
        gurpurabCache[nsY]?.let { return it }
        val g = mutableListOf<NanakshahiCalendar.Gurpurab>()
        data class E(val m: String, val p: String, val t: Int, val s: Int, val n: String, val d: String)
        val evs = listOf(
            E("ਕੱਤਕ", NanakshahiCalendar.SUDI, 15, 1, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ", "ਸਿੱਖ ਧਰਮ ਦੇ ਬਾਨੀ ਜਗਤ ਗੁਰੂ ਬਾਬਾ ਨਾਨਕ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਕੱਤਕ ਸੁਦੀ ੧੫)।"),
            E("ਅੱਸੂ", NanakshahiCalendar.VADI, 10, 71, "ਜੋਤੀ ਜੋਤਿ ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ", "ਗੁਰੂ ਨਾਨਕ ਦੇਵ ਜੀ ਦੇ ਕਰਤਾਰਪੁਰ ਸਾਹਿਬ ਵਿਖੇ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣ ਦਾ ਦਿਨ (ਅੱਸੂ ਵਦੀ ੧੦)।"),

            E("ਵੈਸਾਖ", NanakshahiCalendar.VADI, 1, 36, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਅੰਗਦ ਦੇਵ ਜੀ", "ਦੂਜੀ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਅੰਗਦ ਦੇਵ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਵੈਸਾਖ ਵਦੀ ੧)।"),
            E("ਅੱਸੂ", NanakshahiCalendar.VADI, 5, 71, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਅੰਗਦ ਦੇਵ ਜੀ", "ਗੁਰੂ ਅੰਗਦ ਦੇਵ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਅੱਸੂ ਵਦੀ ੫)।"),
            E("ਚੇਤ", NanakshahiCalendar.SUDI, 4, 84, "ਜੋਤੀ ਜੋਤਿ ਗੁਰੂ ਅੰਗਦ ਦੇਵ ਜੀ", "ਗੁਰੂ ਅੰਗਦ ਦੇਵ ਜੀ ਦੇ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣ ਦਾ ਦਿਨ (ਚੇਤ ਸੁਦੀ ੪)।"),

            E("ਵੈਸਾਖ", NanakshahiCalendar.SUDI, 14, 11, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਅਮਰ ਦਾਸ ਜੀ", "ਤੀਜੀ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਅਮਰ ਦਾਸ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਵੈਸਾਖ ਸੁਦੀ ੧੪)।"),
            E("ਚੇਤ", NanakshahiCalendar.SUDI, 4, 84, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਅਮਰ ਦਾਸ ਜੀ", "ਗੁਰੂ ਅਮਰ ਦਾਸ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਚੇਤ ਸੁਦੀ ੪)।"),
            E("ਭਾਦੋਂ", NanakshahiCalendar.SUDI, 15, 106, "ਜੋਤੀ ਜੋਤਿ ਗੁਰੂ ਅਮਰ ਦਾਸ ਜੀ", "ਗੁਰੂ ਅਮਰ ਦਾਸ ਜੀ ਦੇ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣ ਦਾ ਦਿਨ (ਭਾਦੋਂ ਸੁਦੀ ੧੫)।"),

            E("ਕੱਤਕ", NanakshahiCalendar.VADI, 2, 66, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਰਾਮਦਾਸ ਜੀ", "ਚੌਥੀ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਰਾਮਦਾਸ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਕੱਤਕ ਵਦੀ ੨)।"),
            E("ਭਾਦੋਂ", NanakshahiCalendar.SUDI, 15, 106, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਰਾਮਦਾਸ ਜੀ", "ਗੁਰੂ ਰਾਮਦਾਸ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਭਾਦੋਂ ਸੁਦੀ ੧੫)।"),
            E("ਭਾਦੋਂ", NanakshahiCalendar.SUDI, 3, 113, "ਜੋਤੀ ਜੋਤਿ ਗੁਰੂ ਰਾਮਦਾਸ ਜੀ", "ਗੁਰੂ ਰਾਮਦਾਸ ਜੀ ਦੇ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣ ਦਾ ਦਿਨ (ਭਾਦੋਂ ਸੁਦੀ ੩)।"),

            E("ਵੈਸਾਖ", NanakshahiCalendar.VADI, 7, 95, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ", "ਪੰਜਵੀਂ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਵੈਸਾਖ ਵਦੀ ੭)।"),
            E("ਭਾਦੋਂ", NanakshahiCalendar.SUDI, 3, 113, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ", "ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਭਾਦੋਂ ਸੁਦੀ ੩)।"),
            E("ਜੇਠ", NanakshahiCalendar.SUDI, 4, 138, "ਸ਼ਹੀਦੀ ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ", "ਗੁਰੂ ਅਰਜਨ ਦੇਵ ਜੀ ਦੀ ਲਾਸਾਨੀ ਸ਼ਹਾਦਤ ਦਾ ਦਿਨ (ਜੇਠ ਸੁਦੀ ੪)।"),

            E("ਹਾੜ", NanakshahiCalendar.VADI, 7, 127, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਹਰਿਗੋਬਿੰਦ ਸਾਹਿਬ ਜੀ", "ਛੇਵੀਂ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਹਰਿਗੋਬਿੰਦ ਸਾਹਿਬ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਹਾੜ ਵਦੀ ੭)।"),
            E("ਜੇਠ", NanakshahiCalendar.VADI, 14, 138, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਹਰਿਗੋਬਿੰਦ ਸਾਹਿਬ ਜੀ", "ਗੁਰੂ ਹਰਿਗੋਬਿੰਦ ਸਾਹਿਬ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਜੇਠ ਵਦੀ ੧੪)।"),
            E("ਚੇਤ", NanakshahiCalendar.SUDI, 5, 176, "ਜੋਤੀ ਜੋਤਿ ਗੁਰੂ ਹਰਿਗੋਬਿੰਦ ਸਾਹਿਬ ਜੀ", "ਗੁਰੂ ਹਰਿਗੋਬਿੰਦ ਸਾਹਿਬ ਜੀ ਦੇ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣ ਦਾ ਦਿਨ (ਚੇਤ ਸੁਦੀ ੫)।"),

            E("ਮਾਘ", NanakshahiCalendar.SUDI, 13, 161, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਹਰਿ ਰਾਇ ਜੀ", "ਸੱਤਵੀਂ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਹਰਿ ਰਾਇ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਮਾਘ ਸੁਦੀ ੧੩)।"),
            E("ਚੇਤ", NanakshahiCalendar.VADI, 15, 175, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਹਰਿ ਰਾਇ ਜੀ", "ਗੁਰੂ ਹਰਿ ਰਾਇ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਚੇਤ ਵਦੀ ੧੫)।"),
            E("ਕੱਤਕ", NanakshahiCalendar.VADI, 9, 193, "ਜੋਤੀ ਜੋਤਿ ਗੁਰੂ ਹਰਿ ਰਾਇ ਜੀ", "ਗੁਰੂ ਹਰਿ ਰਾਇ ਜੀ ਦੇ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣ ਦਾ ਦਿਨ (ਕੱਤਕ ਵਦੀ ੯)।"),

            E("ਸਾਵਣ", NanakshahiCalendar.VADI, 10, 188, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਹਰਿ ਕ੍ਰਿਸ਼ਨ ਜੀ", "ਅੱਠਵੀਂ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਹਰਿ ਕ੍ਰਿਸ਼ਨ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਸਾਵਣ ਵਦੀ ੧੦)।"),
            E("ਕੱਤਕ", NanakshahiCalendar.VADI, 9, 193, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਹਰਿ ਕ੍ਰਿਸ਼ਨ ਜੀ", "ਗੁਰੂ ਹਰਿ ਕ੍ਰਿਸ਼ਨ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਕੱਤਕ ਵਦੀ ੯)।"),
            E("ਚੇਤ", NanakshahiCalendar.SUDI, 14, 196, "ਜੋਤੀ ਜੋਤਿ ਗੁਰੂ ਹਰਿ ਕ੍ਰਿਸ਼ਨ ਜੀ", "ਗੁਰੂ ਹਰਿ ਕ੍ਰਿਸ਼ਨ ਜੀ ਦੇ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣ ਦਾ ਦਿਨ (ਚੇਤ ਸੁਦੀ ੧੪)।"),

            E("ਵੈਸਾਖ", NanakshahiCalendar.VADI, 5, 153, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਤੇਗ ਬਹਾਦਰ ਜੀ", "ਨੌਵੀਂ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਤੇਗ ਬਹਾਦਰ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਵੈਸਾਖ ਵਦੀ ੫)।"),
            E("ਚੇਤ", NanakshahiCalendar.SUDI, 14, 196, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਤੇਗ ਬਹਾਦਰ ਜੀ", "ਗੁਰੂ ਤੇਗ ਬਹਾਦਰ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਚੇਤ ਸੁਦੀ ੧੪)।"),
            E("ਮੱਘਰ", NanakshahiCalendar.SUDI, 5, 207, "ਸ਼ਹੀਦੀ ਗੁਰੂ ਤੇਗ ਬਹਾਦਰ ਜੀ", "ਹਿੰਦ ਦੀ ਚਾਦਰ ਗੁਰੂ ਤੇਗ ਬਹਾਦਰ ਜੀ ਦੀ ਸ਼ਹਾਦਤ ਦਾ ਦਿਨ (ਮੱਘਰ ਸੁਦੀ ੫)।"),

            E("ਪੋਹ", NanakshahiCalendar.SUDI, 7, 198, "ਪ੍ਰਕਾਸ਼ ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ", "ਦਸਵੀਂ ਪਾਤਸ਼ਾਹੀ ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ ਦਾ ਪ੍ਰਕਾਸ਼ ਪੁਰਬ (ਪੋਹ ਸੁਦੀ ੭)।"),
            E("ਮੱਘਰ", NanakshahiCalendar.SUDI, 5, 207, "ਗੁਰਗੱਦੀ ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ", "ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ ਦੇ ਗੁਰਗੱਦੀ ਦਿਵਸ (ਮੱਘਰ ਸੁਦੀ ੫)।"),
            E("ਕੱਤਕ", NanakshahiCalendar.SUDI, 5, 240, "ਜੋਤੀ ਜੋਤਿ ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ", "ਗੁਰੂ ਗੋਬਿੰਦ ਸਿੰਘ ਜੀ ਦੇ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣ ਦਾ ਦਿਨ (ਕੱਤਕ ਸੁਦੀ ੫)।"),

            E("ਪੋਹ", NanakshahiCalendar.SUDI, 2, 237, "ਸ਼ਹੀਦੀ ਵੱਡੇ ਸਾਹਿਬਜ਼ਾਦੇ (ਚਮਕੌਰ ਸਾਹਿਬ)", "ਚਮਕੌਰ ਸਾਹਿਬ ਦੀ ਜੰਗ ਵਿੱਚ ਬਾਬਾ ਅਜੀਤ ਸਿੰਘ ਜੀ ਅਤੇ ਬਾਬਾ ਜੁਝਾਰ ਸਿੰਘ ਜੀ ਦੀ ਸ਼ਹਾਦਤ।"),
            E("ਪੋਹ", NanakshahiCalendar.SUDI, 8, 237, "ਸ਼ਹੀਦੀ ਛੋਟੇ ਸਾਹਿਬਜ਼ਾਦੇ ਤੇ ਮਾਤਾ ਗੁਜਰੀ ਜੀ (ਸਰਹਿੰਦ)", "ਸਰਹਿੰਦ ਵਿਖੇ ਛੋਟੇ ਸਾਹਿਬਜ਼ਾਦਿਆਂ ਦੀ ਸ਼ਹਾਦਤ ਅਤੇ ਮਾਤਾ ਗੁਜਰੀ ਜੀ ਦਾ ਜੋਤੀ-ਜੋਤਿ ਸਮਾਉਣਾ।"),
            E("ਮਾਘ", NanakshahiCalendar.VADI, 11, 237, "ਸ਼ਹੀਦੀ ੪੦ ਮੁਕਤੇ (ਮੁਕਤਸਰ ਸਾਹਿਬ)", "ਖਿਦਰਾਣੇ ਦੀ ਢਾਬ (ਮੁਕਤਸਰ ਸਾਹਿਬ) ਵਿਖੇ ੪੦ ਮੁਕਤਿਆਂ ਦੀ ਸ਼ਹਾਦਤ।"),

            E("ਭਾਦੋਂ", NanakshahiCalendar.SUDI, 1, 136, "ਪਹਿਲਾ ਪ੍ਰਕਾਸ਼ ਸ੍ਰੀ ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ", "ਹਰਿਮੰਦਰ ਸਾਹਿਬ ਵਿਖੇ ਸ੍ਰੀ ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ ਦਾ ਪਹਿਲਾ ਪ੍ਰਕਾਸ਼ (ਭਾਦੋਂ ਸੁਦੀ ੧)।"),
            E("ਭਾਦੋਂ", NanakshahiCalendar.VADI, 3, 238, "ਸੰਪੂਰਨਤਾ ਸ੍ਰੀ ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ", "ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ ਦੀ ਸੰਪੂਰਨਤਾ ਦਾ ਦਿਵਸ (ਭਾਦੋਂ ਵਦੀ ੩)।"),
            E("ਕੱਤਕ", NanakshahiCalendar.SUDI, 4, 240, "ਗੁਰਗੱਦੀ ਸ੍ਰੀ ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ", "ਸ੍ਰੀ ਗੁਰੂ ਗ੍ਰੰਥ ਸਾਹਿਬ ਜੀ ਨੂੰ ਗੁਰਗੱਦੀ ਸੌਂਪਣ ਦਾ ਦਿਨ (ਕੱਤਕ ਸੁਦੀ ੪)।"),
            E("ਹਾੜ", NanakshahiCalendar.VADI, 5, 138, "ਸਿਰਜਣਾ ਸ੍ਰੀ ਅਕਾਲ ਤਖਤ ਸਾਹਿਬ", "ਸ੍ਰੀ ਅਕਾਲ ਤਖਤ ਸਾਹਿਬ ਜੀ ਦੀ ਸਿਰਜਣਾ ਦਾ ਦਿਨ (ਹਾੜ ਵਦੀ ੫)।")
        )

        val wC = NanakshahiCalendar.findChet1ForYear(ctx, nsY + 1468)
        for (i in 0..384) {
            val jd = AstronomyUtils.julianDay(wC)
            val sr = NanakshahiCalendar.calculateSunriseJD(jd, NanakshahiCalendar.LocationConfig.AMRITSAR.lat, NanakshahiCalendar.LocationConfig.AMRITSAR.lon)
            val tR = NanakshahiCalendar.getTithiResultFromJD(ctx, sr, NanakshahiCalendar.LocationConfig.AMRITSAR.lat, NanakshahiCalendar.LocationConfig.AMRITSAR.lon)
            val nD = NanakshahiCalendar.getNanakshahiDate(ctx, wC.get(Calendar.DAY_OF_MONTH), wC.get(Calendar.MONTH) + 1, NanakshahiCalendar.getAstronomicalYear(wC))
            if (nD.year > nsY) break
            if (nD.year == nsY) {
                for (e in evs) {
                    if (nsY < e.s) continue
                    var m = false
                    
                    // Match Bikrami Lunar date by Vadi/Sudi tithi (including skipped/Kshaya tithis)
                    if (tR.monthName.contains(e.m)) {
                        m = if (e.t == 15) {
                            (e.p == NanakshahiCalendar.SUDI && tR.isPunia) || (e.p == NanakshahiCalendar.VADI && tR.isMasaya)
                        } else {
                            (tR.paksha == e.p && tR.tithi == e.t) || (tR.paksha == e.p && tR.skippedTithi == e.t)
                        }
                    }

                    if (m && g.none { it.name == e.n }) {
                        val isSkipped = (tR.skippedTithi == e.t)
                        val tithiText = if (isSkipped) {
                            "${e.m} ${e.p} ${NanakshahiCalendar.toGurmukhiNumber(e.t)} (ਛੱਡੀ)"
                        } else {
                            "${e.m} ${e.p} ${NanakshahiCalendar.toGurmukhiNumber(e.t)}"
                        }
                        g.add(
                            NanakshahiCalendar.Gurpurab(
                                day = nD.day,
                                month = nD.month,
                                name = e.n,
                                history = e.d,
                                gurpurabColor = if (e.n.contains("ਸ਼ਹੀਦੀ")) Color.RED else if (e.n.contains("ਗੁਰਗੱਦੀ")) Color.BLUE else Color.parseColor("#FF5733"),
                                gregDate = wC.clone() as Calendar,
                                tithiInfo = tithiText
                            )
                        )
                    }
                }
            }
            wC.add(Calendar.DAY_OF_MONTH, 1)
        }
        gurpurabCache[nsY] = g
        return g
    }

    fun clearCache() {
        gurpurabCache.clear()
    }
}
