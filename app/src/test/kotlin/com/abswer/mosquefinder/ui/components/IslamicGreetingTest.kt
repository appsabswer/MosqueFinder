package com.abswer.mosquefinder.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslamicGreetingTest {
  @Test
  fun allHours_useFullSalamAndPureIslamicGreeting() {
    val forbidden = listOf("শুভ", "সকাল", "দুপুর", "রাত্রি")
    for (hour in 0..23) {
      val text = islamicGreetingForHour(hour)
      assertTrue(
        "Hour $hour greeting must contain full salam",
        text.contains("আসসালামু আলাইকুম ওয়ারাহমাতুল্লাহ"),
      )
      for (word in forbidden) {
        assertFalse("Hour $hour greeting must not contain '$word': $text", text.contains(word))
      }
    }
  }
}
