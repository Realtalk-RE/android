package com.realtalk.design.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun home(id: String, market: String, type: String = "single-family", units: Int = 1) =
    RTCityHome(id = id, market = market, type = type, units = units, rented = true)

private fun homes(count: Int) = List(count) { home("p$it", "") }

private fun CityLayout.lotsOf(kind: CityLotKind) = lots.filter { it.kind == kind }

class PortfolioSceneryTest {
    @Test
    fun theSamePortfolioAlwaysGrowsTheSameTown() {
        val list = listOf(home("a", "PHX"), home("b", "AUS"), home("c", "PHX"))
        assertEquals(sceneryOf(list), sceneryOf(list.reversed()))
    }

    @Test
    fun eachCityAMemberOwnsInGetsItsOwnDistrictColor() {
        val scene = sceneryOf(listOf(home("a", "PHX"), home("b", "AUS"), home("c", "IND")))
        assertEquals(3, scene.districts.map { it.tint }.toSet().size)
    }

    @Test
    fun aPropertyOutsideTheFiveMarketsLandsInTheElsewhereDistrict() {
        val scene = sceneryOf(listOf(home("a", ""), home("b", "NYC")))
        assertEquals(listOf("ELSE"), scene.districts.map { it.code })
    }

    @Test
    fun aTrainNeedsThreePropertiesAndOneOfThemInARailCity() {
        assertNull(sceneryOf(listOf(home("a", "PHX"), home("b", "PHX"))).train)
        assertNull(sceneryOf(listOf(home("a", "AUS"), home("b", "AUS"), home("c", "AUS"))).train)
        assertNotNull(sceneryOf(listOf(home("a", "PHX"), home("b", "AUS"), home("c", "AUS"))).train)
    }

    @Test
    fun aPlaneNeedsTwoPropertiesAndOneOfThemInAnAirHub() {
        assertNull(sceneryOf(listOf(home("a", "DFW"))).plane)
        assertNotNull(sceneryOf(listOf(home("a", "DFW"), home("b", "AUS"))).plane)
    }

    @Test
    fun twoWaterfrontPropertiesBuildAMarinaWithYachts() {
        assertEquals(0, sceneryOf(listOf(home("a", "AUS"))).marinas.size)
        val scene = sceneryOf(listOf(home("a", "AUS"), home("b", "LAS")))
        assertEquals(1, scene.marinas.size)
        assertTrue(scene.marinas[0].yachts.isNotEmpty())
    }

    @Test
    fun trafficGrowsWithThePortfolioButStopsAtFourteenVehicles() {
        val many = List(40) { home("p$it", "PHX") }
        assertEquals(14, sceneryOf(many).vehicles.size)
        assertEquals(4, sceneryOf(listOf(home("a", "PHX"))).vehicles.size)
    }

    @Test
    fun desertCitiesPlantCactiAndOthersDoNot() {
        assertEquals(0.0, sceneryOf(listOf(home("a", "IND"))).cactusShare, 0.0)
        assertEquals(1.0, sceneryOf(listOf(home("a", "PHX"))).cactusShare, 0.0)
    }

    @Test
    fun hashingMatchesTheWebImplementation() {
        assertEquals(2166136261L, hashOf(""))
        assertEquals(3826002220L, hashOf("a"))
    }

    @Test
    fun theSeededGeneratorRepeatsItsSequence() {
        val first = seeded(42)
        val second = seeded(42)
        repeat(5) { assertEquals(first(), second(), 0.0) }
        assertTrue(seeded(42)() in 0.0..1.0)
    }
}

class PortfolioCityLayoutTest {
    @Test
    fun aScenicCityDrawsTrafficATrainAPlaneAndAMarina() {
        val list = listOf(home("a", "PHX"), home("b", "LAS"), home("c", "AUS"), home("d", "DFW"))
        val city = layoutCity(list, scene = sceneryOf(list))
        assertEquals(7, city.traffic?.size)
        assertTrue(city.train!!.parts.isNotEmpty())
        assertTrue(city.plane!!.parts.isNotEmpty())
        assertTrue(city.lots.any { it.kind == CityLotKind.Marina && !it.yachts.isNullOrEmpty() })
    }

    @Test
    fun aPropertyLotCarriesItsDistrictTint() {
        val list = listOf(home("a", "PHX"), home("b", "AUS"))
        val scene = sceneryOf(list)
        val city = layoutCity(list, scene = scene)
        val lot = city.lots.first { it.property?.id == "b" }
        assertEquals(scene.tints["AUS"], lot.tint)
    }

    @Test
    fun aCityWithNoSceneHasNoTrafficExtras() {
        val city = layoutCity(listOf(home("a", "PHX")))
        assertNull(city.traffic)
        assertNull(city.plane)
        assertNull(city.train)
    }

    @Test
    fun theLayoutReservesALotForEveryMarina() {
        val list = listOf(home("a", "AUS"), home("b", "LAS"), home("c", "AUS"), home("d", "LAS"))
        val scene = sceneryOf(list)
        assertEquals(2, scene.marinas.size)
        val city = layoutCity(list, scene = scene)
        assertEquals(scene.marinas.size, city.lotsOf(CityLotKind.Marina).size)
        assertEquals(sideFor(list.size + 1 + scene.marinas.size), city.side)
    }

    @Test
    fun everyPropertyGetsOneLotAndOneEmptyLotStaysToAdd() {
        for (count in listOf(0, 1, 8, 9, 20, 60)) {
            val city = layoutCity(homes(count))
            val ids = city.lotsOf(CityLotKind.Property).map { it.property!!.id }
            assertEquals(count, ids.size)
            assertEquals(count, ids.toSet().size)
            assertEquals(1, city.lotsOf(CityLotKind.Add).size)
            assertEquals(city.side * city.side, city.lots.size)
        }
    }

    @Test
    fun aCityWithAddingTurnedOffHasNoAddLot() {
        assertEquals(0, layoutCity(homes(2), addLot = false).lotsOf(CityLotKind.Add).size)
    }

    @Test
    fun aTinyPortfolioStillGetsAStreetGrid() {
        assertEquals(3, sideFor(0))
        assertEquals(4, sideFor(10))
    }

    @Test
    fun lotsArePaintedFromTheBackOfTheCityToTheFront() {
        val depths = layoutCity(homes(12)).lots.map { it.offset.y }
        assertEquals(depths.sorted(), depths)
    }

    @Test
    fun tallerBuildingsStandBehindShorterOnes() {
        val city = layoutCity(listOf(home("house", ""), home("tower", "", "multifamily", 40)))
        fun depth(id: String) = city.lots.first { it.property?.id == id }.offset.y
        assertTrue(depth("tower") <= depth("house"))
    }

    @Test
    fun anApartmentBlockWithHundredsOfDoorsStaysAReadableHeight() {
        assertEquals(buildingOf("multifamily", 10, true).height, buildingOf("multifamily", 400, true).height, 0.0)
    }

    @Test
    fun anUnknownPropertyTypeIsDrawnAsAHouse() {
        assertEquals("single-family", kindOf("castle"))
        assertTrue(buildingOf("castle").parts.isNotEmpty())
    }

    @Test
    fun aPropertyWithNoRentHasDarkWindows() {
        val materials = buildingOf("single-family", rented = false).parts.map { it.material }
        assertTrue(CityMaterial.GlassOff in materials)
        assertTrue(CityMaterial.Glass !in materials)
    }

    @Test
    fun everyDrawnPointIsInsideTheView() {
        val types = listOf("single-family", "duplex", "multifamily", "commercial", "short-term", "fixer", "land")
        val city = layoutCity(types.map { RTCityHome(id = it, type = it, units = 12, rented = true) })
        val box = city.ground.viewBox
        for (lot in city.lots) {
            for (part in lot.parts) {
                for (point in part.points) {
                    val x = point.x + lot.offset.x
                    val y = point.y + lot.offset.y
                    assertTrue(x >= box.left && x <= box.left + box.width)
                    assertTrue(y >= box.top && y <= box.top + box.height)
                }
            }
        }
    }
}
