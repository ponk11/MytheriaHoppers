package me.mytheria.hoppers.hopper;

import java.util.Collections;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperDataTest {

    @Test
    void loadingFilterMaterialsDoesNotEnableFilterByDefault() {
        HopperData data = new HopperData();

        data.setFilteredMaterials(Collections.singleton(Material.DIAMOND));

        assertFalse(data.isFilterEnabled());
        assertEquals(Material.DIAMOND, data.getSelectedFilterItem());
    }

    @Test
    void filterStateCanBeRestoredIndependentlyFromMaterials() {
        HopperData data = new HopperData();

        data.setFilterUnlocked(true);
        data.setUnlockedFilterSlots(3);
        data.setFilteredMaterials(Collections.singleton(Material.WHEAT));
        data.setFilterEnabled(true);

        HopperData copy = new HopperData();
        copy.setFilterUnlocked(data.isFilterUnlocked());
        copy.setUnlockedFilterSlots(data.getUnlockedFilterSlots());
        copy.setFilteredMaterials(data.getFilteredMaterials());
        copy.setFilterEnabled(data.isFilterEnabled());

        assertTrue(copy.isFilterUnlocked());
        assertEquals(3, copy.getUnlockedFilterSlots());
        assertTrue(copy.isFilterEnabled());
        assertTrue(copy.isAllowedByFilter(Material.WHEAT));
        assertFalse(copy.isAllowedByFilter(Material.CARROT));
    }

    @Test
    void clearingMaterialsDisablesFilter() {
        HopperData data = new HopperData();
        data.setFilteredMaterials(Collections.singleton(Material.BONE));
        data.setFilterEnabled(true);

        data.setFilteredMaterials(Collections.emptySet());
        data.setFilterEnabled(false);

        assertFalse(data.isFilterEnabled());
        assertNull(data.getSelectedFilterItem());
        assertTrue(data.getFilteredMaterials().isEmpty());
    }

    @Test
    void levelsAndTypesAreDefensivelyClamped() {
        HopperData data = new HopperData();
        data.setSpeedLevel(-10);
        data.setRangeLevel(150);
        data.setType(null);

        assertEquals(0, data.getSpeedLevel());
        assertEquals(100, data.getRangeLevel());
        assertEquals(HopperType.ALL, data.getType());
    }
}
