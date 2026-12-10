package com.example

import com.example.game.data.CreatureEntity
import com.example.game.data.HabitatEntity
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.HabitatType
import com.example.game.model.Sex
import com.example.game.model.WorldZone
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests for store mechanics and rating logic.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun computeShopRating_rewardsCleanAndDiverseShop() {
    val cleanCage = HabitatEntity(
      id = 1L,
      zone = WorldZone.SHOP,
      type = HabitatType.CAGE_DOME,
      title = "Kafes",
      gridX = 3,
      gridY = -5,
      foodLevel = 100f,
      waterFreshness = 100f,
      cleanliness = 100f
    )
    val cleanTank = HabitatEntity(
      id = 2L,
      zone = WorldZone.SHOP,
      type = HabitatType.TANK_STANDARD,
      title = "Akvaryum",
      gridX = 6,
      gridY = -5,
      ammonia = 0f,
      nitrite = 0f,
      algaeLevel = 0f,
      oxygen = 90f
    )
    val dirtyCage = cleanCage.copy(foodLevel = 15f, waterFreshness = 10f, cleanliness = 10f)
    val dirtyTank = cleanTank.copy(ammonia = 2.0f, nitrite = 1.5f, algaeLevel = 80f, oxygen = 35f)

    val diverseCreatures = listOf(
      CreatureEntity(id = 1L, habitatId = 1L, kind = CreatureKind.BIRD, speciesId = "budgie", morphOrVariantId = "sky", carrierGeneId = "sky", name = "Maviş", sex = Sex.MALE, health = 100f),
      CreatureEntity(id = 2L, habitatId = 1L, kind = CreatureKind.BIRD, speciesId = "cockatiel", morphOrVariantId = "lutino", carrierGeneId = "lutino", name = "Limon", sex = Sex.FEMALE, health = 100f),
      CreatureEntity(id = 3L, habitatId = 2L, kind = CreatureKind.FISH, speciesId = "neon_tetra", morphOrVariantId = "neon", carrierGeneId = "neon", name = "Neon", sex = Sex.MALE, health = 100f),
      CreatureEntity(id = 4L, habitatId = 2L, kind = CreatureKind.FISH, speciesId = "guppy", morphOrVariantId = "red", carrierGeneId = "red", name = "Kızıl", sex = Sex.FEMALE, health = 100f)
    )

    val highRating = WorldViewModel.computeShopRating(listOf(cleanCage, cleanTank), diverseCreatures)
    val lowRating = WorldViewModel.computeShopRating(listOf(dirtyCage, dirtyTank), diverseCreatures)

    assertTrue("Expected clean diverse shop >= 4.4, got $highRating", highRating >= 4.4f)
    assertTrue("Expected dirty shop < clean shop ($lowRating vs $highRating)", lowRating < highRating - 1.0f)
    assertEquals(3.0f, WorldViewModel.computeShopRating(emptyList(), emptyList()), 0.01f)
  }

  @Test
  fun humbleStarter_defaultsAndVetClinicZone() {
    val starter = com.example.game.data.PlayerStateEntity()
    assertEquals(220, starter.gold)
    assertEquals(WorldZone.VET_CLINIC.worldX, 40.5f, 0.01f)
    assertEquals(WorldZone.VET_CLINIC.worldZ, 0.5f, 0.01f)
    assertTrue("Pier should extend past 24m", WorldZone.PIER.worldZ > 24f)
  }

  @Test
  fun careDrivenDisease_cleanHabitatNeverGetsRandomDisease() {
    val player = com.example.game.data.PlayerStateEntity()
    val cleanCage = HabitatEntity(
      id = 1L,
      zone = WorldZone.SHOP,
      type = HabitatType.CAGE_STARTER,
      title = "Başlangıç Kafesi",
      gridX = 3,
      gridY = -6,
      cleanliness = 100f,
      foodLevel = 100f,
      waterFreshness = 100f
    )
    var creatures = listOf(
      CreatureEntity(
        id = 10L,
        habitatId = 1L,
        kind = CreatureKind.BIRD,
        speciesId = "budgie",
        morphOrVariantId = "sky",
        carrierGeneId = "sky",
        name = "Limon",
        sex = Sex.MALE,
        health = 100f,
        hunger = 100f,
        thirst = 100f
      )
    )
    var habs = listOf(cleanCage)
    var p = player
    repeat(40) {
      val res = com.example.game.engine.SimulationTicker.stepBiology4Hz(p, habs, creatures, emptyList(), 0.25f)
      p = res.player
      habs = res.habitats
      creatures = res.creatures
    }
    assertEquals(com.example.game.model.DiseaseType.NONE, creatures.first().disease)
    assertTrue(creatures.first().health >= 95f)
  }

  @Test
  fun starvationAfterOneDay_dropsHealthGraduallyThenDiesIfUntreated() {
    val now = 1_000_000_000L
    val thirtyHoursMs = 30L * 3_600_000L
    val ninetySixHoursMs = 96L * 3_600_000L
    val p30 = com.example.game.data.PlayerStateEntity(lastSavedMs = now - thirtyHoursMs)
    val emptyCage = HabitatEntity(
      id = 1L,
      zone = WorldZone.SHOP,
      type = HabitatType.CAGE_STARTER,
      title = "Kafes",
      gridX = 3,
      gridY = -6,
      foodLevel = 0f,
      waterFreshness = 80f,
      cleanliness = 85f
    )
    val bird = CreatureEntity(
      id = 55L,
      habitatId = 1L,
      kind = CreatureKind.BIRD,
      speciesId = "budgie",
      morphOrVariantId = "sky",
      carrierGeneId = "sky",
      name = "Boncuk",
      sex = Sex.FEMALE,
      health = 100f,
      hunger = 90f,
      lastFedMs = now - thirtyHoursMs
    )

    val gradual = com.example.game.engine.SimulationTicker.stepOfflineElapsed(p30, listOf(emptyCage), listOf(bird), emptyList(), now)
    assertTrue("Bird should still be alive after 30h unfed (gradual decline)", gradual.deadCreatureIds.isEmpty())
    assertEquals(1, gradual.creatures.size)
    assertTrue("Health should have dropped gradually below 100", gradual.creatures.first().health in 40f..95f)
    assertTrue(gradual.creatures.first().unfedHours >= 24f)

    val p96 = com.example.game.data.PlayerStateEntity(lastSavedMs = now - ninetySixHoursMs)
    val neglectedBird = bird.copy(lastFedMs = now - ninetySixHoursMs)
    val fatal = com.example.game.engine.SimulationTicker.stepOfflineElapsed(p96, listOf(emptyCage), listOf(neglectedBird), emptyList(), now)
    assertTrue("Bird left unfed & untreated for 96h should die", fatal.deadCreatureIds.contains(55L))
    assertTrue(fatal.creatures.isEmpty())
  }

  @Test
  fun thiefSpawnProtection_blocksEarlyGameAndCapsCashLoss() {
    // Starter with 0 or 1 creature on Day 1 must NEVER get robbed
    assertFalse(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 0f, dayCount = 1, gold = 220, creatureCount = 0))
    assertFalse(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 0f, dayCount = 1, gold = 220, creatureCount = 1))
    assertFalse(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 0f, dayCount = 1, gold = 220, creatureCount = 2))
    assertFalse(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 30f, dayCount = 3, gold = 600, creatureCount = 4))
    assertTrue(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 0f, dayCount = 2, gold = 260, creatureCount = 2))

    // Cash theft is fair and leaves at least 90 Altin untouched
    assertEquals(0, WorldViewModel.computeCashStealAmount(150))
    val stealFrom220 = WorldViewModel.computeCashStealAmount(220)
    assertTrue("Should steal <= 50 from 220, got $stealFrom220", stealFrom220 in 30..50)
    assertTrue("Should leave at least 90 gold", 220 - stealFrom220 >= 90)
    assertEquals(110, WorldViewModel.computeCashStealAmount(900))
  }

  @Test
  fun taxSystem_accruesProgressivelyAndDispatchesPoliceOnlyWhenOverdue() {
    // Starter day 1 with empty habitats pays 0 tax
    assertEquals(0, com.example.game.engine.SimulationTicker.computeDailyTax(dayCount = 1, habitatCount = 2, creatureCount = 0))
    assertEquals(0, com.example.game.engine.SimulationTicker.computeDailyTax(dayCount = 2, habitatCount = 2, creatureCount = 0))

    val day2Tax = com.example.game.engine.SimulationTicker.computeDailyTax(dayCount = 2, habitatCount = 2, creatureCount = 3)
    assertTrue("Expected reasonable starter tax 35..60, got $day2Tax", day2Tax in 35..60)

    val fine = com.example.game.engine.SimulationTicker.computeTaxFine(taxDue = 100, overdueDays = 2)
    assertTrue("Expected fine 35..60 for 100 overdue tax, got $fine", fine in 35..60)

    // Police must NOT spawn if tax isn't overdue >= 2 days or in creative mode
    assertFalse(WorldViewModel.shouldDispatchPolice(creativeMode = false, taxDue = 80, taxOverdueDays = 0, hasActivePolice = false, cooldownSec = 0f))
    assertFalse(WorldViewModel.shouldDispatchPolice(creativeMode = false, taxDue = 80, taxOverdueDays = 1, hasActivePolice = false, cooldownSec = 0f))
    assertFalse(WorldViewModel.shouldDispatchPolice(creativeMode = true, taxDue = 150, taxOverdueDays = 4, hasActivePolice = false, cooldownSec = 0f))
    assertTrue(WorldViewModel.shouldDispatchPolice(creativeMode = false, taxDue = 120, taxOverdueDays = 2, hasActivePolice = false, cooldownSec = 0f))

    // Day rollover in SimulationTicker increments taxDue and taxOverdueDays cleanly
    val pBefore = com.example.game.data.PlayerStateEntity(dayCount = 2, timeOfDay = 0.999f, taxDue = 50, taxOverdueDays = 1)
    val cage = HabitatEntity(id = 1L, zone = WorldZone.SHOP, type = HabitatType.CAGE_STARTER, title = "Kafes", gridX = 3, gridY = -6)
    val bird = CreatureEntity(id = 1L, habitatId = 1L, kind = CreatureKind.BIRD, speciesId = "budgie", morphOrVariantId = "sky", carrierGeneId = "sky", name = "Maviş", sex = Sex.MALE)
    val res = com.example.game.engine.SimulationTicker.stepBiology4Hz(pBefore, listOf(cage), listOf(bird), emptyList(), 0.25f)
    assertEquals(3, res.player.dayCount)
    assertEquals(2, res.player.taxOverdueDays)
    assertTrue(res.player.taxDue > 50)
  }

  @Test
  fun cityExpansion_vehiclesAndDistantCargoPayout() {
    val contracts = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 0)
    assertEquals(4, contracts.size)
    assertTrue(contracts.all { it.distanceMeters >= 55 })

    val base = 100
    assertEquals(100, WorldViewModel.computeCargoContractPayout(base, com.example.game.model.VehicleType.NONE))
    assertEquals(115, WorldViewModel.computeCargoContractPayout(base, com.example.game.model.VehicleType.SCOOTER))
    assertEquals(135, WorldViewModel.computeCargoContractPayout(base, com.example.game.model.VehicleType.MOTORCYCLE))
    assertEquals(165, WorldViewModel.computeCargoContractPayout(base, com.example.game.model.VehicleType.CARGO_CAR))
    assertTrue(com.example.game.model.VehicleType.SCOOTER.speedMps < com.example.game.model.VehicleType.MOTORCYCLE.speedMps)
    assertTrue(com.example.game.model.VehicleType.MOTORCYCLE.speedMps < com.example.game.model.VehicleType.CARGO_CAR.speedMps)
  }

  @Test
  fun physicalCratesAndPoliceCases_roundtripSerialization() {
    val crate = com.example.game.model.CargoCrateItem(
      id = "cr_1",
      label = "Muhabbet Kuşu Kutusu",
      payloadKind = com.example.game.model.CratePayloadKind.CREATURE,
      deliveryCode = "4821",
      kind = CreatureKind.BIRD,
      speciesId = "budgie",
      morphOrVariantId = "sky",
      targetHabitatId = 3L,
      forSale = true,
      forcedSex = Sex.FEMALE,
      targetZone = WorldZone.SHOP,
      worldX = 4.27f,
      worldZ = -1.65f,
      needsCourierCode = true
    )
    val decodedCrates = WorldViewModel.decodeCrates(WorldViewModel.encodeCrates(listOf(crate)))
    assertEquals(1, decodedCrates.size)
    assertEquals("4821", decodedCrates.first().deliveryCode)
    assertTrue(decodedCrates.first().needsCourierCode)
    assertEquals(Sex.FEMALE, decodedCrates.first().forcedSex)

    val escaped = com.example.game.model.EscapedThiefCase(
      id = "case_1",
      thiefName = "Kurnaz Tilki",
      stolenGold = 180,
      stolenCreatureName = "Limon",
      stolenCreatureKind = CreatureKind.BIRD,
      stolenSpeciesId = "budgie",
      stolenMorphOrVariantId = "lutino",
      targetHabitatId = 2L,
      coatColorLabel = "Kırmızı Ceket",
      accessoryLabel = "Bere Şapka",
      fleeDirectionLabel = "Batı Karakol Bulvarı",
      reportedToPolice = true,
      clueAccuracy = 3,
      searchProgress = 0.5f,
      capturedByPolice = false,
      claimedReward = false
    )
    val decodedCases = WorldViewModel.decodeEscapedCases(WorldViewModel.encodeEscapedCases(listOf(escaped)))
    assertEquals(1, decodedCases.size)
    assertEquals(180, decodedCases.first().stolenGold)
    assertEquals("Kırmızı Ceket", decodedCases.first().coatColorLabel)
    assertEquals(3, decodedCases.first().clueAccuracy)
  }

  @Test
  fun policeStationInvestigation_clueAccuracyGradualSearchAndFiftyPercentRecovery() {
    val c = com.example.game.model.EscapedThiefCase(
      id = "case_p1",
      thiefName = "Gölge Maske",
      stolenGold = 240,
      coatColorLabel = "Lacivert Parka",
      accessoryLabel = "Güneş Gözlüğü",
      fleeDirectionLabel = "Doğu Oto Galeri Yönü",
      reportedToPolice = true
    )
    assertEquals(3, WorldViewModel.computeClueAccuracy(c, "Lacivert Parka", "Güneş Gözlüğü", "Doğu Oto Galeri Yönü"))
    assertEquals(1, WorldViewModel.computeClueAccuracy(c, "Siyah Mont", "Güneş Gözlüğü", "Sahil İskelesi Yönü"))
    assertEquals(0, WorldViewModel.computeClueAccuracy(c, "Siyah Mont", "Bere Şapka", "Sahil İskelesi Yönü"))

    val fastSec = WorldViewModel.computePoliceSearchSeconds(3)
    val slowSec = WorldViewModel.computePoliceSearchSeconds(0)
    assertTrue("Even 3/3 accuracy must take non-instant search time", fastSec >= 30f)
    assertTrue("0/3 accuracy should take noticeably longer", slowSec > fastSec)

    // 1 second of 0.25s ticks with 3/3 accuracy should advance progress, NOT capture immediately
    var activeList = listOf(c.copy(clueAccuracy = 3))
    repeat(4) {
      activeList = WorldViewModel.stepPoliceCases4Hz(activeList, 0.25f).first
    }
    assertFalse("Police should not catch thief in 1 second", activeList.first().capturedByPolice)
    assertTrue(activeList.first().searchProgress > 0f && activeList.first().searchProgress < 0.2f)

    // After full search duration (~32s = 130 ticks of 0.25s), police catches thief
    var notice: String? = null
    repeat(130) {
      val step = WorldViewModel.stepPoliceCases4Hz(activeList, 0.25f)
      activeList = step.first
      if (step.second != null) notice = step.second
    }
    assertTrue(activeList.first().capturedByPolice)
    assertNotNull(notice)
    assertEquals(120, WorldViewModel.computePoliceRecoveryGold(c.stolenGold))
  }

  @Test
  fun expandedVarietyCatalog_vehiclesHabitatsAndRotatingContracts() {
    val purchasableVehicles = com.example.game.model.VehicleType.entries.filter {
      it != com.example.game.model.VehicleType.NONE
    }
    assertEquals(69, purchasableVehicles.size)
    com.example.game.model.VehicleCategory.entries.forEach { cat ->
      val group = purchasableVehicles.filter { it.category == cat }
      val expectedCount = if (cat == com.example.game.model.VehicleCategory.WATERCRAFT) 5 else 16
      assertEquals("Expected $expectedCount vehicles in $cat", expectedCount, group.size)
      for (i in 0 until group.size - 1) {
        assertTrue(
          "Vehicle prices should rise in $cat: ${group[i]} vs ${group[i + 1]}",
          group[i].price < group[i + 1].price
        )
      }
    }
    val aircrafts = purchasableVehicles.filter { it.isAircraft }
    assertEquals(16, aircrafts.size)
    assertTrue(aircrafts.all { it.flightAltitude > 4f })
    val watercrafts = purchasableVehicles.filter { it.isWatercraft }
    assertEquals(7, watercrafts.size) // 5 dedicated watercraft + AMPHIBIAN_BUGGY + SEAPLANE_AMPHIBIAN
    assertEquals(195, WorldViewModel.computeCargoContractPayout(100, com.example.game.model.VehicleType.SPORTS_GT))
    assertEquals(150, WorldViewModel.computeCargoContractPayout(100, com.example.game.model.VehicleType.PICKUP_TRUCK))

    val catalog = com.example.game.model.SpeciesCatalog
    assertTrue("Expected >= 24 bird species", catalog.birdSpecies.size >= 24)
    assertTrue("Expected >= 44 bird morphs", catalog.birdMorphs.size >= 44)
    assertTrue("Expected >= 32 fish species", catalog.fishSpecies.size >= 32)
    assertTrue("Expected >= 32 fish variants", catalog.fishVariants.size >= 32)
    assertTrue("Expected >= 12 aquatic plants", catalog.aquaticPlants.size >= 12)
    assertTrue("Expected >= 45 sandbox items", catalog.sandboxItems.size >= 45)
    assertEquals(25, HabitatType.entries.size)

    // Verify new IDs resolve directly (not falling back to index 0)
    assertEquals("sun_conure", catalog.birdById("sun_conure").id)
    assertEquals("hyacinth_macaw", catalog.birdById("hyacinth_macaw").id)
    assertEquals("obsidian_flare", catalog.morphById("obsidian_flare").id)
    assertEquals("axolotl", catalog.fishById("axolotl").id)
    assertEquals("flowerhorn", catalog.fishById("flowerhorn").id)
    assertEquals("blue_crayfish", catalog.fishById("blue_crayfish").id)
    assertEquals("koi_tancho", catalog.variantById("koi_tancho").id)
    assertNotNull(catalog.plantById("rotala_red"))
    assertNotNull(catalog.sandboxById("tree_lemon"))
    assertNotNull(catalog.sandboxById("shop_paint_ocean"))

    // Verify rotating city cargo contracts keep 4 active per cycle while cycling across the pool
    val batchA = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 0)
    val batchB = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 2)
    assertEquals(4, batchA.size)
    assertEquals(4, batchB.size)
    assertNotEquals(batchA.map { it.title }, batchB.map { it.title })
  }

  @Test
  fun worldExpansion_aircraftIntlTradeStocksHeistsAndRaces() {
    val activities = com.example.game.model.WorldActivitiesCatalog
    assertEquals(8, activities.internationalPartners.size)
    assertEquals(4, activities.heistTargets.size)
    assertEquals(3, activities.raceCourses.size)
    assertTrue(activities.raceCourses.any { it.requiresAircraft })

    val jp = activities.internationalPartners.first { it.code == "JP" }
    val groundPayout = activities.computeIntlProfit(jp, com.example.game.model.VehicleType.SCOOTER, day = 2)
    val jetPayout = activities.computeIntlProfit(jp, com.example.game.model.VehicleType.CARGO_JUMBO_FREIGHTER, day = 2)
    assertTrue("Aircraft cargo payout ($jetPayout) must exceed scooter ($groundPayout)", jetPayout > groundPayout)

    val groundDur = activities.computeIntlDurationSec(jp, com.example.game.model.VehicleType.SCOOTER)
    val jetDur = activities.computeIntlDurationSec(jp, com.example.game.model.VehicleType.CARGO_JUMBO_FREIGHTER)
    assertTrue("Aircraft duration ($jetDur) must be faster than scooter ($groundDur)", jetDur < groundDur)

    val stocksBefore = activities.parseStocks(activities.defaultStocksCsv())
    assertEquals(4, stocksBefore.size)
    val rolled = activities.parseStocks(activities.rollDailyStocksCsv(activities.defaultStocksCsv(), day = 3))
    assertEquals(4, rolled.size)
    assertTrue(rolled.any { it.price != it.prevPrice })

    // Verify bank interest (+8%), loan interest (+10%) on day rollover
    val pBefore = com.example.game.data.PlayerStateEntity(
      dayCount = 1,
      timeOfDay = 0.999f,
      bankSavings = 1000,
      loanDebt = 500
    )
    val cage = HabitatEntity(id = 1L, zone = WorldZone.SHOP, type = HabitatType.CAGE_STARTER, title = "Kafes", gridX = 3, gridY = -6)
    val res = com.example.game.engine.SimulationTicker.stepBiology4Hz(pBefore, listOf(cage), emptyList(), emptyList(), 0.25f)
    assertEquals(2, res.player.dayCount)
    assertEquals(1080, res.player.bankSavings)
    assertEquals(550, res.player.loanDebt)
  }

  @Test
  fun turkeyClockAndSeasons_solarBoundsAndRealTimeSimulation() {
    val trClock = com.example.game.model.TurkeyClock
    assertEquals(com.example.game.model.TurkeySeason.KIS, trClock.seasonForMonth(1))
    assertEquals(com.example.game.model.TurkeySeason.ILKBAHAR, trClock.seasonForMonth(4))
    assertEquals(com.example.game.model.TurkeySeason.YAZ, trClock.seasonForMonth(7))
    assertEquals(com.example.game.model.TurkeySeason.SONBAHAR, trClock.seasonForMonth(10))

    val (winterRise, winterSet) = trClock.solarBoundsForDayOfYear(355)
    val (summerRise, summerSet) = trClock.solarBoundsForDayOfYear(172)
    assertTrue("Summer day length must exceed winter day length", (summerSet - summerRise) > (winterSet - winterRise) + 4f)
    assertTrue("At 06:00, winter should be night while summer is daytime", trClock.isNight(6f / 24f, winterRise, winterSet))
    assertFalse("At 06:00, summer should already be daylight", trClock.isNight(6f / 24f, summerRise, summerSet))

    // Real-time Turkey clock sync preserves real UTC+3 timeOfDay instead of 120s loop
    val cal = java.util.Calendar.getInstance(trClock.timeZone).apply {
      set(2026, java.util.Calendar.JULY, 15, 14, 30, 0)
      set(java.util.Calendar.MILLISECOND, 0)
    }
    val snap = trClock.snapshot(cal.timeInMillis)
    assertEquals(14, snap.hour)
    assertEquals(30, snap.minute)
    assertEquals(com.example.game.model.TurkeySeason.YAZ, snap.season)
    assertFalse(snap.isNight)

    val pBefore = com.example.game.data.PlayerStateEntity(dayCount = 1, lastTurkeyDateKey = "2026-07-15")
    val cage = HabitatEntity(id = 1L, zone = WorldZone.SHOP, type = HabitatType.CAGE_STARTER, title = "Kafes", gridX = 3, gridY = -6)
    val res = com.example.game.engine.SimulationTicker.stepBiology4Hz(
      player = pBefore,
      habitats = listOf(cage),
      creatures = emptyList(),
      eggs = emptyList(),
      dtSec = 0.25f,
      nowMs = cal.timeInMillis,
      useRealTurkeyClock = true
    )
    assertEquals(snap.timeOfDay, res.player.timeOfDay, 0.001f)
    assertEquals(1, res.player.dayCount)
  }

  @Test
  fun chainMarketAndExpandedCityGrid_branchesWorkersAndWalkability() {
    val catalog = com.example.game.model.CityAndChainCatalog
    assertEquals(6, catalog.playableCities.size)
    assertEquals(8, catalog.chainBranches.size)

    val branchDef = catalog.branchById("branch_park_kiosk")!!
    val baseState = com.example.game.model.ChainBranchState(
      id = branchDef.id,
      level = 2,
      workers = mapOf(
        com.example.game.model.BranchWorkerRole.CASHIER to 2,
        com.example.game.model.BranchWorkerRole.COURIER to 1
      ),
      totalEarnedGold = 150
    )
    val goldPerMin = catalog.branchGoldPerMinute(branchDef, baseState)
    assertTrue("Upgraded branch with 3 workers must beat base passive rate", goldPerMin > branchDef.baseGoldPerMin)

    val roundTrip = catalog.decodeBranches(catalog.encodeBranches(listOf(baseState)))
    assertEquals(1, roundTrip.size)
    assertEquals(2, roundTrip.first().level)
    assertEquals(2, roundTrip.first().workers[com.example.game.model.BranchWorkerRole.CASHIER])
    assertEquals(1, roundTrip.first().workers[com.example.game.model.BranchWorkerRole.COURIER])

    // Walkable avenues and airport runway must be collision-free; solid towers/lake must block
    assertFalse("West Airport runway apron should be walkable", WorldViewModel.hasCityBlockCollision(-112f, -57f))
    assertFalse("North-South Central Boulevard should be walkable", WorldViewModel.hasCityBlockCollision(26f, -56f))
    assertTrue("Central Park Lake basin should block walking", WorldViewModel.hasCityBlockCollision(10f, -56f))
    assertTrue("Airport terminal building should block walking", WorldViewModel.hasCityBlockCollision(-120f, -70f))

    val dubaiContracts = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 0, cityId = "DUBAI")
    val centerContracts = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 0, cityId = "MERKEZ")
    assertEquals(4, dubaiContracts.size)
    assertTrue(
      "Dubai contracts should pay higher city bonus than Merkez",
      dubaiContracts.sumOf { it.baseRewardGold } > centerContracts.sumOf { it.baseRewardGold }
    )
  }

  @Test
  fun megaMetropolis_spatialHashCachedClockAndVehicleDefaults() {
    // O(1) spatial hash covers Stadium, Downtown Skyscrapers, University & Waterfront while avenues remain open
    assertTrue("Downtown skyscraper block should collide", WorldViewModel.hasCityBlockCollision(150f, -60f))
    assertTrue("Stadium north stand should collide", WorldViewModel.hasCityBlockCollision(-152f, -238f))
    assertFalse("Stadium interior pitch should stay playable", WorldViewModel.hasCityBlockCollision(-152f, -222f))
    assertFalse("Far East 260m Avenue should stay walkable/drivable", WorldViewModel.hasCityBlockCollision(261.5f, -56f))

    // Zero-alloc cached TurkeyClock snapshot & sunWorldPositionInto
    val sunOut = FloatArray(3)
    val snap = com.example.game.model.TurkeyClock.cachedSnapshot(1_780_000_000_000L)
    com.example.game.model.TurkeyClock.sunWorldPositionInto(sunOut, 0.5f, snap.dayOfYear, snap.season)
    assertTrue("Noon sun Y elevation should be positive", sunOut[1] > 10f)

    // Default cockpit view enabled and neutral driving telemetry
    val uiDefaults = com.example.game.engine.WorldUiState()
    assertTrue(uiDefaults.vehicleCockpitView)
    assertEquals(0f, uiDefaults.vehicleSpeedMps, 0.001f)
    assertEquals(0f, uiDefaults.vehicleSteerNorm, 0.001f)
  }

  @Test
  fun seaTravelDeliveryCodesAndScammer_validation() {
    val contracts = WorldViewModel.buildCityCargoContracts(day = 2, deliveriesDone = 1, cityId = "MERKEZ")
    assertEquals(4, contracts.size)
    assertTrue(contracts.all { it.deliveryCode.length == 4 && it.deliveryCode.all(Char::isDigit) })
    assertTrue(contracts.all { it.orderNumber.startsWith("#") })
    assertTrue("At least one contract should feature a scammer impersonator", contracts.any { it.hasScammer })
    contracts.filter { it.hasScammer }.forEach { sc ->
      assertNotEquals("Scammer claim code should not match real code", sc.deliveryCode, sc.scammerClaimCode)
      assertTrue(sc.scammerName.isNotBlank())
    }

    val cities = com.example.game.model.CityAndChainCatalog.playableCities
    val seaCoords = cities.map { it.seaWorldX to it.seaWorldZ }.toSet()
    assertEquals("All 6 cities must have distinct sea coordinates", 6, seaCoords.size)
    assertEquals(WorldZone.OPEN_SEA.title.isNotBlank(), true)
  }
}
