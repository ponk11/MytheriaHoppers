package me.mytheria.hoppers.gui;

import org.bukkit.entity.Player;

import me.mytheria.hoppers.MytheriaHoppers;
import me.mytheria.hoppers.economy.EconomyProvider;
import me.mytheria.hoppers.hopper.HopperData;

public class UpgradeManager {

    private final MytheriaHoppers plugin;

    public UpgradeManager(MytheriaHoppers plugin) {
        this.plugin = plugin;
    }

    public boolean upgradeSpeed(
            Player player,
            HopperData data
    ) {

        int nextLevel =
                data.getSpeedLevel() + 1;

        int maxLevel =
                plugin.getConfig().getInt(
                        "settings.max-speed-level",
                        4
                );
        maxLevel = Math.max(0, Math.min(maxLevel, 100));

        if (nextLevel > maxLevel) {
            return false;
        }

        String path =
                "speed-upgrades."
                        + nextLevel;

        if (!plugin.getConfig().contains(path)) {
            return false;
        }

        double cost =
                plugin.getConfig().getDouble(
                        path + ".cost",
                        -1
                );
        if (!isValidCost(cost)) return false;

        EconomyProvider economy = plugin.getEconomyManager() == null ? null : plugin.getEconomyManager().getProvider();

        if (economy == null) {
            return false;
        }

        if (!economy.has(player, cost)) {
            return false;
        }

        if (!economy.withdraw(player, cost)) {
            return false;
        }

        data.setSpeedLevel(nextLevel);

        return true;
    }

    public boolean upgradeRange(
            Player player,
            HopperData data
    ) {

        int nextLevel =
                data.getRangeLevel() + 1;

        int maxLevel =
                plugin.getConfig().getInt(
                        "settings.max-range-level",
                        4
                );
        maxLevel = Math.max(0, Math.min(maxLevel, 100));

        if (nextLevel > maxLevel) {
            return false;
        }

        String path =
                "range-upgrades."
                        + nextLevel;

        if (!plugin.getConfig().contains(path)) {
            return false;
        }

        double cost =
                plugin.getConfig().getDouble(
                        path + ".cost",
                        -1
                );
        if (!isValidCost(cost)) return false;

        EconomyProvider economy = plugin.getEconomyManager() == null ? null : plugin.getEconomyManager().getProvider();

        if (economy == null) {
            return false;
        }

        if (!economy.has(player, cost)) {
            return false;
        }

        if (!economy.withdraw(player, cost)) {
            return false;
        }

        data.setRangeLevel(nextLevel);

        return true;
    }

    public boolean unlockFilter(Player player, HopperData data) {
        if (data.isFilterUnlocked()) {
            return false;
        }

        double cost = plugin.getConfig().getDouble("filter.unlock-cost", plugin.getConfig().getDouble("filter-unlock-cost", 5000000.0));
        if (!isValidCost(cost)) return false;
        EconomyProvider economy = plugin.getEconomyManager() == null ? null : plugin.getEconomyManager().getProvider();

        if (economy == null) {
            return false;
        }

        if (!economy.has(player, cost)) {
            return false;
        }

        if (!economy.withdraw(player, cost)) {
            return false;
        }

        data.setFilterUnlocked(true);
        data.setUnlockedFilterSlots(1);
        return true;
    }

    public boolean unlockFilterSlot(Player player, HopperData data) {
        if (!data.isFilterUnlocked()) {
            return false;
        }

        int maxSlots = Math.max(1, Math.min(18, plugin.getConfig().getInt("filter.max-slots", 18)));
        if (data.getUnlockedFilterSlots() >= maxSlots) {
            return false;
        }

        double cost = plugin.getConfig().getDouble("filter.slot-cost", plugin.getConfig().getDouble("filter-slot-unlock-cost", 250000.0));
        if (!isValidCost(cost)) return false;
        EconomyProvider economy = plugin.getEconomyManager() == null ? null : plugin.getEconomyManager().getProvider();

        if (economy == null) {
            return false;
        }

        if (!economy.has(player, cost)) {
            return false;
        }

        if (!economy.withdraw(player, cost)) {
            return false;
        }

        data.setUnlockedFilterSlots(data.getUnlockedFilterSlots() + 1);
        return true;
    }

    private boolean isValidCost(double cost) {
        return !Double.isNaN(cost) && !Double.isInfinite(cost) && cost >= 0.0;
    }
}
