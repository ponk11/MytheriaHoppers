package me.mytheria.hoppers.hopper;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperTypeTest {

    @Test
    void universalAcceptsEveryItem() {
        assertTrue(HopperType.ALL.accepts(Material.DIRT));
        assertTrue(HopperType.ALL.accepts(Material.DIAMOND));
        assertTrue(HopperType.ALL.accepts(Material.WHEAT));
    }

    @Test
    void typedClassificationsAcceptKnownItemsOnly() {
        assertTrue(HopperType.CROP.accepts(Material.WHEAT_SEEDS));
        assertTrue(HopperType.CROP.accepts(Material.WHEAT));
        assertFalse(HopperType.CROP.accepts(Material.DIAMOND));

        assertTrue(HopperType.MOB.accepts(Material.ROTTEN_FLESH));
        assertTrue(HopperType.MOB.accepts(Material.BONE));
        assertFalse(HopperType.MOB.accepts(Material.COAL));

        assertTrue(HopperType.ORE.accepts(Material.DIAMOND));
        assertTrue(HopperType.ORE.accepts(Material.IRON_ORE));
        assertFalse(HopperType.ORE.accepts(Material.WHEAT));
    }

    @Test
    void typeNamesLoadCaseInsensitivelyAndUnknownTypesBecomeUniversal() {
        assertEquals(HopperType.CROP, HopperType.fromName("crop"));
        assertEquals(HopperType.MOB, HopperType.fromName("MOB"));
        assertEquals(HopperType.ALL, HopperType.fromName("unknown"));
        assertEquals(HopperType.ALL, HopperType.fromName(null));
    }
}
