package com.abswer.mosquefinder.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class BanglaNumberFormatterTest {
  @Test
  fun toBangla_convertsDigitsCorrectly() {
    assertEquals("১.৫ কিমি দূরে", BanglaNumberFormatter.toBangla("1.5 কিমি দূরে"))
    assertEquals("১২৩৪৫৬৭৮৯০", BanglaNumberFormatter.toBangla("1234567890"))
    assertEquals("৪৫টি", BanglaNumberFormatter.toBangla(45) + "টি")
  }

  @Test
  fun toEnglishDigits_normalizesBanglaNumericInput() {
    assertEquals("1985", BanglaNumberFormatter.toEnglishDigits("১৯৮৫"))
    assertEquals("10", BanglaNumberFormatter.toEnglishDigits("১০"))
    assertEquals("5000 জন", BanglaNumberFormatter.toEnglishDigits("৫০০০ জন"))
    assertEquals("", BanglaNumberFormatter.toEnglishDigits(""))
  }
}
