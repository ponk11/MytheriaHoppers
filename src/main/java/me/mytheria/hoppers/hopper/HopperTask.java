package me.mytheria.hoppers.hopper;

import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

import me.mytheria.hoppers.MytheriaHoppers;

public class HopperTask extends BukkitRunnable implements Listener {

    private final MytheriaHoppers plugin;
    private long currentTick;
    private int[] transferTicks = new int[5];
    private int[] transferAmounts = new int[5];
    private int[] ranges = new int[5];
    private Method setTransferCooldown;
    private Class<?> cooldownClass;
    private int tickStep = 2;
    private int maxHoppersPerRun = 25;
    private boolean typedHoppersEnabled;
    private final Map<String, Set<Location>> hoppersByChunk = new HashMap<>();
    private final Set<String> loadedChunks = new HashSet<>();
    private final PriorityQueue<ScheduledHopper> scheduledHoppers =
            new PriorityQueue<>(Comparator.comparingLong(entry -> entry.dueTick));
    private final Map<Location, ScheduledHopper> scheduledByLocation = new HashMap<>();

    public HopperTask(MytheriaHoppers plugin) {
        this.plugin = plugin;
        refreshConfiguration();
        for (Location location : plugin.getHopperManager().getHoppers().keySet()) {
            indexHopper(location);
        }
    }

    public void refreshConfiguration() {
        typedHoppersEnabled = plugin.getConfig().getBoolean("hopper-types.enabled", true);
        int maxSpeedLevel = Math.max(0, Math.min(100,
                plugin.getConfig().getInt("settings.max-speed-level", 4)));
        int maxRangeLevel = Math.max(0, Math.min(100,
                plugin.getConfig().getInt("settings.max-range-level", 4)));
        transferTicks = new int[maxSpeedLevel + 1];
        transferAmounts = new int[maxSpeedLevel + 1];
        ranges = new int[maxRangeLevel + 1];
        int defaultTicks = Math.max(1, plugin.getConfig().getInt("settings.default-transfer-ticks", 8));
        int defaultAmount = Math.max(1, plugin.getConfig().getInt("settings.default-transfer-amount", 1));
        for (int level = 0; level < transferTicks.length; level++) {
            transferTicks[level] = Math.max(1, plugin.getConfig().getInt("speed-upgrades." + level + ".transfer-ticks", defaultTicks));
            transferAmounts[level] = Math.max(1, plugin.getConfig().getInt("speed-upgrades." + level + ".transfer-amount", defaultAmount));
        }
        for (int level = 0; level < ranges.length; level++) {
            ranges[level] = Math.max(0, Math.min(100,
                    plugin.getConfig().getInt("range-upgrades." + level + ".range", level)));
        }
        tickStep = 2;
        maxHoppersPerRun = Math.max(1, plugin.getConfig().getInt("settings.max-hoppers-per-run", 25));
        scheduledHoppers.clear();
        scheduledByLocation.clear();
        for (Map.Entry<String, Set<Location>> entry : hoppersByChunk.entrySet()) {
            for (Location location : entry.getValue()) schedule(location, currentTick);
        }
    }

    @Override
    public void run() {
        currentTick += tickStep;

        int processed = 0;
        while (processed < maxHoppersPerRun
                && !scheduledHoppers.isEmpty() && scheduledHoppers.peek().dueTick <= currentTick) {
            ScheduledHopper scheduled = scheduledHoppers.poll();
            Location location = scheduled.location;
            if (!scheduledByLocation.remove(location, scheduled)) continue;
            String chunkKey = chunkKey(location);
            Set<Location> locations = hoppersByChunk.get(chunkKey);
            if (locations == null || !locations.contains(location)) continue;

            HopperData data = plugin.getHopperManager().getHoppers().get(location);
            if (data == null) continue;

            if (!loadedChunks.contains(chunkKey)) continue;

            Block block = location.getBlock();
            if (block.getType() != Material.HOPPER) {
                plugin.getHopperManager().remove(location);
                unindexHopper(location);
                plugin.getHopperManager().saveData();
                continue;
            }
            data.setLastTransferTick(currentTick);
            schedule(location, currentTick);
            processed++;
            if (block.isBlockPowered() || block.isBlockIndirectlyPowered()) continue;

            int speedLevel = clampLevel(data.getSpeedLevel());
            int configuredTransferTicks = transferTicks[speedLevel];

            int range = ranges[Math.max(0, Math.min(data.getRangeLevel(), ranges.length - 1))];
            int amountToTransfer = transferAmounts[speedLevel];

            org.bukkit.block.Hopper hopper = (org.bukkit.block.Hopper) block.getState();
            if (cooldownClass != hopper.getClass()) {
                cooldownClass = hopper.getClass();
                try {
                    setTransferCooldown = cooldownClass.getMethod("setTransferCooldown", int.class);
                } catch (ReflectiveOperationException ignored) {
                    setTransferCooldown = null;
                }
            }
            boolean customCooldown = false;
            if (setTransferCooldown != null) {
                try {
                    setTransferCooldown.invoke(hopper, configuredTransferTicks);
                    customCooldown = hopper.update(true, false);
                } catch (ReflectiveOperationException ignored) {
                    setTransferCooldown = null;
                }
            }

            Inventory inventory = hopper.getInventory();
            if (hasRoomForItems(inventory)) {
                collectItems(location, data, inventory, range, amountToTransfer, typedHoppersEnabled);
            }
            if (!customCooldown) transferOut(block, inventory, Math.max(1, amountToTransfer));
        }
    }

    public void indexHopper(Location location) {
        if (location == null || location.getWorld() == null) return;
        String key = chunkKey(location);
        if (hoppersByChunk.computeIfAbsent(key, ignored -> new HashSet<>()).add(location)) {
            schedule(location, currentTick);
        }
        if (location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)) loadedChunks.add(key);
    }

    public void unindexHopper(Location location) {
        if (location == null || location.getWorld() == null) return;
        Set<Location> locations = hoppersByChunk.get(chunkKey(location));
        if (locations != null && locations.remove(location) && locations.isEmpty()) {
            hoppersByChunk.remove(chunkKey(location));
        }
        scheduledByLocation.remove(location);
    }

    public void rescheduleHopper(Location location) {
        scheduledByLocation.remove(location);
        schedule(location, currentTick);
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!typedHoppersEnabled) {
            if (plugin.registerUniversalHoppers(event.getChunk()) > 0) {
                plugin.getHopperManager().saveData();
            }
        }
        String key = chunkKey(event.getWorld().getUID().toString(), event.getChunk().getX(), event.getChunk().getZ());
        loadedChunks.add(key);
        Set<Location> locations = hoppersByChunk.get(key);
        if (locations != null) {
            for (Location location : locations) schedule(location, currentTick);
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        loadedChunks.remove(chunkKey(event.getWorld().getUID().toString(), event.getChunk().getX(), event.getChunk().getZ()));
    }

    private String chunkKey(Location location) {
        return chunkKey(location.getWorld().getUID().toString(), location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }

    private String chunkKey(String worldId, int x, int z) {
        return worldId + ':' + x + ':' + z;
    }

    private int clampLevel(int level) {
        return Math.max(0, Math.min(level, transferTicks.length - 1));
    }

    private void schedule(Location location, long fromTick) {
        HopperData data = plugin.getHopperManager().getHoppers().get(location);
        if (data == null) return;
        int interval = transferTicks[clampLevel(data.getSpeedLevel())];
        long dueTick = Math.max(fromTick + tickStep, data.getLastTransferTick() + interval);
        ScheduledHopper existing = scheduledByLocation.get(location);
        if (existing != null && existing.dueTick <= dueTick) return;

        ScheduledHopper scheduled = new ScheduledHopper(location, dueTick);
        scheduledByLocation.put(location, scheduled);
        scheduledHoppers.add(scheduled);
    }

    private static final class ScheduledHopper {
        private final Location location;
        private final long dueTick;

        private ScheduledHopper(Location location, long dueTick) {
            this.location = location;
            this.dueTick = dueTick;
        }
    }

    private void transferOut(Block block, Inventory source, int amount) {
        org.bukkit.block.data.BlockData blockData = block.getBlockData();
        if (!(blockData instanceof org.bukkit.block.data.type.Hopper)) return;

        BlockFace facing = ((org.bukkit.block.data.type.Hopper) blockData).getFacing();
        Block destination = block.getRelative(facing);
        org.bukkit.block.BlockState destinationState = destination.getState();
        if (!(destinationState instanceof InventoryHolder)) return;

        Inventory target = ((InventoryHolder) destinationState).getInventory();
        for (int slot = 0; slot < source.getSize(); slot++) {
            ItemStack stack = source.getItem(slot);
            if (stack == null || stack.getType() == Material.AIR || stack.getAmount() <= 0) continue;

            int moving = Math.min(stack.getAmount(), amount);
            ItemStack transfer = stack.clone();
            transfer.setAmount(moving);
            Map<Integer, ItemStack> leftovers = target.addItem(transfer);
            int remaining = 0;
            for (ItemStack leftover : leftovers.values()) remaining += leftover.getAmount();
            int moved = moving - remaining;
            if (moved <= 0) continue;

            if (moved >= stack.getAmount()) source.setItem(slot, null);
            else {
                stack.setAmount(stack.getAmount() - moved);
                source.setItem(slot, stack);
            }
            return;
        }
    }

    private void collectItems(Location location, HopperData data, Inventory inventory, int range, int maxAmount,
            boolean typedHoppers) {
        boolean chunkRange = typedHoppers && data.getType() != HopperType.ALL;
        int searchRadius = chunkRange ? (range + 1) * 16 : Math.max(1, range);
        for (Entity entity : location.getWorld().getNearbyEntities(location, searchRadius, searchRadius, searchRadius)) {
            if (!(entity instanceof Item)) {
                continue;
            }
            Item item = (Item) entity;

            Location itemLocation = item.getLocation();
            if (chunkRange && (Math.abs((itemLocation.getBlockX() >> 4) - (location.getBlockX() >> 4)) > range
                    || Math.abs((itemLocation.getBlockZ() >> 4) - (location.getBlockZ() >> 4)) > range)) {
                continue;
            }

            if (!item.isValid() || item.isDead()) {
                continue;
            }

            ItemStack stack = item.getItemStack();
            if (stack.getType() == Material.AIR || stack.getAmount() <= 0) {
                continue;
            }

            if (!data.isAllowedByFilter(stack.getType())) {
                continue;
            }
            if (chunkRange && !data.getType().accepts(stack.getType())) {
                continue;
            }

            int transferCount = Math.min(stack.getAmount(), maxAmount);
            ItemStack stackToInsert = stack.clone();
            stackToInsert.setAmount(transferCount);

            Map<Integer, ItemStack> leftover = inventory.addItem(stackToInsert);

            int leftoverAmount = 0;
            for (ItemStack remaining : leftover.values()) {
                leftoverAmount += remaining.getAmount();
            }
            int successfullyAdded = transferCount - leftoverAmount;

            if (successfullyAdded > 0) {
                if (stack.getAmount() <= successfullyAdded) {
                    item.remove();
                } else {
                    stack.setAmount(stack.getAmount() - successfullyAdded);
                    item.setItemStack(stack);
                }
                break;
            }
        }
    }

    private boolean hasRoomForItems(Inventory inventory) {
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack == null || stack.getType() == Material.AIR
                    || stack.getAmount() < Math.min(inventory.getMaxStackSize(), stack.getMaxStackSize())) {
                return true;
            }
        }
        return false;
    }
}
