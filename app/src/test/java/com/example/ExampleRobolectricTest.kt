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
    assertEquals("Kuş ve Akva Dünyası", appName)
  }

  @Test
  fun `starter repository seeds humble balance with zero creatures`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.deleteDatabase("kus_akva_world.db")
    val repo = com.example.game.data.WorldRepository(context)
    val loaded = repo.loadOrSeedWorld()
    assertEquals(220, loaded.player.gold)
    assertEquals(2, loaded.habitats.size)
    assertEquals(0, loaded.creatures.size)
    assertEquals(0, loaded.eggs.size)
  }
}
