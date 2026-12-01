package me.mytheria.hoppers.listeners;

import me.mytheria.hoppers.MytheriaHoppers;
import me.mytheria.hoppers.hopper.HopperData;
import me.mytheria.hoppers.hopper.HopperKeys;
import me.mytheria.hoppers.hopper.HopperType;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class HopperPlaceListener implements Listener {

    private final MytheriaHoppers plugin;

    public HopperPlaceListener(MytheriaHoppers plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {

        if (event.getBlock().getType() != Material.HOPPER) {
            return;
        }

        ItemStack item =
                event.getItemInHand();

        int speedLevel = 0;
        int rangeLevel = 0;
        HopperType type = HopperType.ALL;
        int maxSpeedLevel = Math.max(0, Math.min(100,
                plugin.getConfig().getInt("settings.max-speed-level", 4)));
        int maxRangeLevel = Math.max(0, Math.min(100,
                plugin.getConfig().getInt("settings.max-range-level", 4)));

        if (item.hasItemMeta()) {

            if (item.getItemMeta()
                    .getPersistentDataContainer()
                    .has(
                            HopperKeys.speedLevel(),
                            PersistentDataType.INTEGER
                    )) {

                Integer storedSpeedLevel = item.getItemMeta()
                        .getPersistentDataContainer().get(HopperKeys.speedLevel(), PersistentDataType.INTEGER);
                if (storedSpeedLevel != null) {
                    speedLevel = Math.max(0, Math.min(storedSpeedLevel, maxSpeedLevel));
                }
            }

            String typeName = item.getItemMeta().getPersistentDataContainer().get(
                    HopperKeys.type(), PersistentDataType.STRING);
            type = HopperType.fromName(typeName);

            if (item.getItemMeta()
                    .getPersistentDataContainer()
                    .has(
                            HopperKeys.rangeLevel(),
                            PersistentDataType.INTEGER
                    )) {

                Integer storedRangeLevel = item.getItemMeta()
                        .getPersistentDataContainer().get(HopperKeys.rangeLevel(), PersistentDataType.INTEGER);
                if (storedRangeLevel != null) {
                    rangeLevel = Math.max(0, Math.min(storedRangeLevel, maxRangeLevel));
                }
            }

            if (!plugin.getConfig().getBoolean("hopper-types.enabled", true)) {
                type = HopperType.ALL;
            }
        }

        HopperData data =
                new HopperData();

        data.setSpeedLevel(speedLevel);
        data.setRangeLevel(rangeLevel);
        data.setType(type);

        plugin.getHopperManager().getHoppers().put(event.getBlock().getLocation(), data);
        plugin.getHopperTask().indexHopper(event.getBlock().getLocation());

        plugin.getHopperManager().saveData();
    }
}
