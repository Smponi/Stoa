package com.smponias.stoa

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class StoaIntegrationTest : BasePlatformTestCase() {
  fun testSettingsPageCanBeCreated() {
    val configurable = StoaConfigurable()
    try {
      assertNotNull(configurable.createComponent())
    } finally {
      configurable.disposeUIResources()
    }
  }

}
