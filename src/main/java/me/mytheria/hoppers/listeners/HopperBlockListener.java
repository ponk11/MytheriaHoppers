package me.mytheria.hoppers.listeners;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import me.mytheria.hoppers.MytheriaHoppers;
import me.mytheria.hoppers.hopper.HopperData;
import me.mytheria.hoppers.hopper.HopperItem;

public class HopperBlockListener implements Listener {

    private final MytheriaHoppers plugin;

    public HopperBlockListener(MytheriaHoppers plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.getBlock().getType() == Material.HOPPER) {
            plugin.getHopperManager().getData(event.getBlock().getLocation());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        movePistonedHoppers(event.getBlocks(), event.getDirection().getModX(),
                event.getDirection().getModY(), event.getDirection().getModZ());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        org.bukkit.block.BlockFace movement = event.getDirection().getOppositeFace();
        movePistonedHoppers(event.getBlocks(), movement.getModX(), movement.getModY(), movement.getModZ());
    }

    private void movePistonedHoppers(java.util.List<Block> blocks, int dx, int dy, int dz) {
        boolean changed = false;
        for (Block block : blocks) {
            if (block.getType() != Material.HOPPER) continue;
            Location oldLocation = block.getLocation();
            HopperData data = plugin.getHopperManager().getHoppers().remove(oldLocation);
            if (data == null) continue;
            Location newLocation = oldLocation.clone().add(dx, dy, dz);
            plugin.getHopperTask().unindexHopper(oldLocation);
            plugin.getHopperManager().getHoppers().put(newLocation, data);
            plugin.getHopperTask().indexHopper(newLocation);
            changed = true;
        }
        if (changed) plugin.getHopperManager().saveData();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockExplosion(BlockExplodeEvent event) {
        removeExplodedHoppers(event.blockList());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityExplosion(EntityExplodeEvent event) {
        removeExplodedHoppers(event.blockList());
    }

    private void removeExplodedHoppers(java.util.List<Block> blocks) {
        boolean changed = false;
        for (Block block : blocks) {
            if (block.getType() != Material.HOPPER) continue;
            HopperData data = plugin.getHopperManager().getHoppers().remove(block.getLocation());
            plugin.getHopperTask().unindexHopper(block.getLocation());
            if (data != null) {
                ItemStack item = HopperItem.create(
                        data.getType(),
                        data.getSpeedLevel(),
                        data.getRangeLevel(),
                        data.isFilterUnlocked(),
                        data.getUnlockedFilterSlots(),
                        data.isFilterEnabled(),
                        data.getFilteredMaterials()
                );
                block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), item);
            }
            changed = true;
        }
        if (changed) plugin.getHopperManager().saveData();
    }
}
