package me.mytheria.hoppers.hopper;

import me.mytheria.hoppers.MytheriaHoppers;
import org.bukkit.NamespacedKey;

public final class HopperKeys {

    private HopperKeys() {
    }

    public static NamespacedKey speedLevel() {
        return new NamespacedKey(
                MytheriaHoppers.getInstance(),
                "speed_level"
        );
    }

    public static NamespacedKey rangeLevel() {
        return new NamespacedKey(
                MytheriaHoppers.getInstance(),
                "range_level"
        );
    }

    public static NamespacedKey type() {
        return new NamespacedKey(MytheriaHoppers.getInstance(), "hopper_type");
    }

    public static NamespacedKey filterUnlocked() {
        return new NamespacedKey(MytheriaHoppers.getInstance(), "filter_unlocked");
    }

    public static NamespacedKey filterSlots() {
        return new NamespacedKey(MytheriaHoppers.getInstance(), "filter_slots");
    }

    public static NamespacedKey filterEnabled() {
        return new NamespacedKey(MytheriaHoppers.getInstance(), "filter_enabled");
    }

    public static NamespacedKey filteredMaterials() {
        return new NamespacedKey(MytheriaHoppers.getInstance(), "filtered_materials");
    }
}
