package me.mytheria.hoppers.hopper;

import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public enum HopperType {
    ALL("Universal", Material.HOPPER, ChatColor.DARK_PURPLE),
    CROP("Crop", Material.WHEAT, ChatColor.DARK_GREEN),
    MOB("Mob", Material.ROTTEN_FLESH, ChatColor.DARK_RED),
    ORE("Ore", Material.DIAMOND, ChatColor.BLUE);

    private final String displayName;
    private final Material icon;
    private final ChatColor color;
    private static final Set<String> CROP_ITEMS = new HashSet<>(Arrays.asList(
            "WHEAT", "CARROT", "POTATO", "POISONOUS_POTATO", "BEETROOT", "MELON",
            "MELON_SLICE", "PUMPKIN", "SUGAR_CANE", "CACTUS", "COCOA_BEANS",
            "NETHER_WART", "SWEET_BERRIES", "GLOW_BERRIES", "BAMBOO", "APPLE"
    ));
    private static final Set<String> MOB_ITEMS = new HashSet<>(Arrays.asList(
            "ROTTEN_FLESH", "BONE", "STRING", "SPIDER_EYE", "GUNPOWDER", "ENDER_PEARL",
            "SLIME_BALL", "MAGMA_CREAM", "LEATHER", "FEATHER", "RABBIT_HIDE", "RABBIT_FOOT",
            "PHANTOM_MEMBRANE", "SHULKER_SHELL", "BLAZE_ROD", "GHAST_TEAR", "BEEF",
            "PORKCHOP", "CHICKEN", "MUTTON", "RABBIT", "COD", "SALMON", "TROPICAL_FISH",
            "PUFFERFISH", "INK_SAC", "GLOW_INK_SAC", "NAUTILUS_SHELL", "TURTLE_SCUTE",
            "HONEYCOMB"
    ));
    private static final Set<String> ORE_ITEMS = new HashSet<>(Arrays.asList(
            "DIAMOND", "EMERALD", "GOLD_INGOT", "IRON_INGOT", "COPPER_INGOT", "REDSTONE",
            "LAPIS_LAZULI", "COAL", "QUARTZ", "RAW_IRON", "RAW_GOLD", "RAW_COPPER",
            "GOLD_NUGGET", "IRON_NUGGET", "AMETHYST_SHARD", "ANCIENT_DEBRIS",
            "NETHERITE_SCRAP", "NETHERITE_INGOT", "FLINT"
    ));

    HopperType(String displayName, Material icon, ChatColor color) {
        this.displayName = displayName;
        this.icon = icon;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getIcon() {
        return icon;
    }

    public ChatColor getColor() {
        return color;
    }

    public Material getGuiPane() {
        switch (this) {
            case CROP:
                return Material.GREEN_STAINED_GLASS_PANE;
            case MOB:
                return Material.RED_STAINED_GLASS_PANE;
            case ORE:
                return Material.BLUE_STAINED_GLASS_PANE;
            default:
                return Material.PURPLE_STAINED_GLASS_PANE;
        }
    }

    public Material getGuiAccent() {
        switch (this) {
            case CROP:
                return Material.GREEN_WOOL;
            case MOB:
                return Material.RED_WOOL;
            case ORE:
                return Material.CYAN_WOOL;
            default:
                return Material.PURPLE_WOOL;
        }
    }

    public String[] getDescription() {
        switch (this) {
            case CROP:
                return new String[]{
                        "Collects crops and farm drops.",
                        "Starts in its current chunk only.",
                        "Each range upgrade adds 1 chunk radius."
                };
            case MOB:
                return new String[]{
                        "Collects mob drops and loot.",
                        "Starts in its current chunk only.",
                        "Each range upgrade adds 1 chunk radius."
                };
            case ORE:
                return new String[]{
                        "Collects ores and mining drops.",
                        "Starts in its current chunk only.",
                        "Each range upgrade adds 1 chunk radius."
                };
            default:
                return new String[]{
                        "Collects every item type.",
                        "Picks up items around the hopper.",
                        "Range upgrades increase block coverage."
                };
        }
    }

    public boolean accepts(Material material) {
        if (this == ALL) return true;
        String name = material.name();
        if (this == CROP) {
            return CROP_ITEMS.contains(name) || name.endsWith("_SEEDS");
        }
        if (this == MOB) {
            return MOB_ITEMS.contains(name);
        }
        return name.endsWith("_ORE") || ORE_ITEMS.contains(name);
    }

    public String coloredName() {
        return color + displayName + " Hopper";
    }

    public static HopperType fromName(String value) {
        if (value == null) return ALL;
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return ALL;
        }
    }
}
