package me.mytheria.hoppers.listeners;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import me.mytheria.hoppers.MytheriaHoppers;
import me.mytheria.hoppers.gui.HopperGUI;
import me.mytheria.hoppers.hopper.HopperData;
import me.mytheria.hoppers.hopper.HopperType;

public class GUIListener implements Listener {

    private final MytheriaHoppers plugin;

    public GUIListener(MytheriaHoppers plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getClickedInventory() == null) return;

        String title = event.getView().getTitle();

        if (HopperGUI.ADMIN_TITLE.equals(title) || HopperGUI.CONFIRM_TITLE.equals(title)
                || HopperGUI.FINAL_CONFIRM_TITLE.equals(title) || HopperGUI.SETTINGS_TITLE.equals(title)
                || HopperGUI.TYPE_DELETE_TITLE.equals(title) || HopperGUI.TYPE_CONFIRM_TITLE.equals(title)
                || HopperGUI.HELP_TITLE.equals(title)) {
            if (!(event.getWhoClicked() instanceof Player)) return;
            event.setCancelled(true);
            Player player = (Player) event.getWhoClicked();
            if (!event.getClickedInventory().equals(event.getView().getTopInventory())) return;
            handleAdminClick(player, event, title);
            return;
        }
        
        boolean upgradeMenu = title != null && title.contains("Hopper Upgrades");
        boolean filterMenu = title != null && title.contains("Hopper Filter");
        if (!upgradeMenu && !filterMenu) return;
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        boolean topInventory = event.getClickedInventory().equals(event.getView().getTopInventory());
        if (upgradeMenu || topInventory || event.isShiftClick()) event.setCancelled(true);

        Location hopperLocation = HopperGUI.openHopperLocations.get(player.getUniqueId());
        HopperData data = hopperLocation == null ? null
                : plugin.getHopperManager().getHoppers().get(hopperLocation);
        if (data == null || hopperLocation.getBlock().getType() != Material.HOPPER
                || !player.hasPermission("mytheriahoppers.use")) {
            player.closeInventory();
            return;
        }
        if (filterMenu && !player.hasPermission("mytheriahoppers.filter")) {
            player.sendMessage("§cYou do not have permission to use hopper filters.");
            player.closeInventory();
            return;
        }
        if (topInventory && event.getCurrentItem() != null && event.getCurrentItem().hasItemMeta()) {
            handleGuiClick(player, event, title);
        }
    }

    private void handleAdminClick(Player player, InventoryClickEvent event, String title) {
        if (!HopperGUI.HELP_TITLE.equals(title) && !player.hasPermission("mytheriahoppers.admin")) {
            player.closeInventory();
            return;
        }
        int slot = event.getRawSlot();
        if (HopperGUI.ADMIN_TITLE.equals(title)) {
            if (slot >= 0 && slot < 45 && event.getClick() == ClickType.SHIFT_RIGHT) {
                String worldName = plugin.getHopperGUI().getAdminWorldForSlot(player, slot);
                if (worldName != null) plugin.getHopperGUI().openRemovalConfirmation(player, worldName);
            } else if (slot == 45) {
                plugin.getHopperGUI().openAdminGUI(player, -1);
            } else if (slot == 53) {
                plugin.getHopperGUI().openAdminGUI(player, Integer.MAX_VALUE);
            } else if (slot == 49 && plugin.getHopperManager().canUndoLastRemoval()) {
                int restored = plugin.getHopperManager().undoLastRemoval();
                plugin.getHopperManager().saveData();
                player.sendMessage("§aRestored " + restored + " hopper(s) from the last removal.");
                plugin.getHopperGUI().openAdminGUI(player, 0);
            } else if (slot == 48) {
                plugin.getHopperGUI().openAdminSettings(player);
            } else if (slot == 47) {
                plugin.getHopperGUI().openTypeRemovalGUI(player);
            } else if (slot == 50) {
                player.closeInventory();
            }
            return;
        }

        if (HopperGUI.SETTINGS_TITLE.equals(title)) {
            if (slot == 11) {
                boolean enabled = plugin.getConfig().getBoolean("hopper-types.enabled", true);
                plugin.getConfig().set("hopper-types.enabled", !enabled);
                plugin.saveConfig();
                plugin.refreshHopperTaskConfiguration();
                int converted = enabled ? plugin.disableTypedHoppers() : 0;
                player.sendMessage("§dTyped hoppers §7are now " + (!enabled ? "§aenabled" : "§cdisabled") + "§7.");
                if (converted > 0) player.sendMessage("§7Converted §f" + converted + " §7typed hopper(s) to universal Mytheria Hoppers.");
                plugin.getHopperGUI().openAdminSettings(player);
            } else if (slot == 15) {
                player.closeInventory();
            } else if (slot == 14) {
                plugin.reloadConfig();
                plugin.refreshHopperTaskConfiguration();
                if (!plugin.getConfig().getBoolean("hopper-types.enabled", true)) {
                    plugin.disableTypedHoppers();
                }
                player.sendMessage("§aMytheria Hoppers configuration reloaded.");
                plugin.getHopperGUI().openAdminSettings(player);
            } else if (slot == 13) {
                boolean enabled = plugin.getConfig().getBoolean("crafting-recipes.enabled", true);
                plugin.getConfig().set("crafting-recipes.enabled", !enabled);
                plugin.saveConfig();
                player.sendMessage("§6Hopper crafting recipe §7is now "
                        + (!enabled ? "§aenabled" : "§cdisabled") + "§7.");
                plugin.getHopperGUI().openAdminSettings(player);
            }
            return;
        }

        if (HopperGUI.TYPE_DELETE_TITLE.equals(title)) {
            if (slot >= 10 && slot <= 13) {
                HopperType type = HopperType.values()[slot - 10];
                plugin.getHopperGUI().openTypeRemovalConfirmation(player, type);
            } else if (slot == 15) {
                plugin.getHopperGUI().openAdminGUI(player, 0);
            }
            return;
        }

        if (HopperGUI.TYPE_CONFIRM_TITLE.equals(title)) {
            if (slot == 11) {
                HopperType type = plugin.getHopperGUI().getPendingRemovalType(player);
                if (type != null) {
                    int removed = plugin.getHopperManager().removeType(type);
                    plugin.getHopperManager().saveData();
                    plugin.getHopperGUI().clearPendingRemovalType(player);
                    player.sendMessage("§cRemoved " + removed + " " + type.getDisplayName() + " hopper(s).");
                }
                plugin.getHopperGUI().openAdminGUI(player, 0);
            } else if (slot == 15) {
                plugin.getHopperGUI().clearPendingRemovalType(player);
                plugin.getHopperGUI().openAdminGUI(player, 0);
            }
            return;
        }

        if (HopperGUI.HELP_TITLE.equals(title)) {
            if (slot == 10) {
                plugin.getHopperGUI().openHelpGUI(player);
            } else if (slot == 12) {
                if (player.hasPermission("mytheriahoppers.admin")) {
                    plugin.getHopperGUI().openAdminGUI(player, 0);
                } else {
                    player.sendMessage("§cYou do not have permission.");
                }
            } else if (slot == 14) {
                player.performCommand("mh give");
            } else if (slot == 16) {
                player.performCommand("mh reload");
            }
            return;
        }

        if (HopperGUI.CONFIRM_TITLE.equals(title)) {
            if (slot == 11) {
                plugin.getHopperGUI().openFinalRemovalConfirmation(player);
            } else if (slot == 15) {
                plugin.getHopperGUI().clearPendingRemoval(player);
                plugin.getHopperGUI().openAdminGUI(player, 0);
            }
            return;
        }

        if (slot == 11) {
            String worldName = plugin.getHopperGUI().getPendingRemovalWorld(player);
            if (worldName != null) {
                int removed = plugin.getHopperManager().removeWorld(worldName);
                plugin.getHopperManager().saveData();
                plugin.getHopperGUI().clearPendingRemoval(player);
                player.sendMessage("§cRemoved " + removed + " hopper(s) from " + worldName + ".");
            }
            plugin.getHopperGUI().openAdminGUI(player, 0);
        } else if (slot == 15) {
            plugin.getHopperGUI().clearPendingRemoval(player);
            plugin.getHopperGUI().openAdminGUI(player, 0);
        }
    }

    private void handleGuiClick(Player player, InventoryClickEvent event, String title) {
        Location hopperLocation = HopperGUI.openHopperLocations.get(player.getUniqueId());
        if (hopperLocation == null) return;

        HopperData data = plugin.getHopperManager().getData(hopperLocation);
        if (data == null) return;

        int slot = event.getRawSlot();

        if (title.contains("Hopper Upgrades")) {
            if (slot == 11) {
                if (plugin.getUpgradeManager().upgradeSpeed(player, data)) {
                    player.sendMessage("§aSpeed upgrade successful!");
                    plugin.getHopperTask().rescheduleHopper(hopperLocation);
                    plugin.getHopperManager().saveData();
                } else {
                    player.sendMessage("§cFailed to upgrade speed. Check cost or max level.");
                }
                plugin.getHopperGUI().openGUI(player, hopperLocation);
            } else if (slot == 13) {
                if (plugin.getUpgradeManager().upgradeRange(player, data)) {
                    player.sendMessage("§aRange upgrade successful!");
                    plugin.getHopperManager().saveData();
                } else {
                    player.sendMessage("§cFailed to upgrade range. Check cost or max level.");
                }
                plugin.getHopperGUI().openGUI(player, hopperLocation);
            } else if (slot == 15) {
                if (player.hasPermission("mytheriahoppers.filter")) {
                    plugin.getHopperGUI().openFilterGUI(player, hopperLocation);
                } else {
                    player.sendMessage("§cYou do not have permission to use hopper filters.");
                }
            }
        }
        else if (title.contains("Hopper Filter")) {
            if (!player.hasPermission("mytheriahoppers.filter")) {
                player.sendMessage("§cYou do not have permission to use hopper filters.");
                player.closeInventory();
                return;
            }
            if (slot == 13 && !data.isFilterUnlocked()) {
                if (!data.isFilterUnlocked()) {
                    if (plugin.getUpgradeManager().unlockFilter(player, data)) {
                        player.sendMessage("§aFilter unlocked! You can now select 1 item to filter.");
                        plugin.getHopperManager().saveData();
                    } else {
                        double unlockCost = plugin.getConfig().getDouble("filter.unlock-cost",
                                plugin.getConfig().getDouble("filter-unlock-cost", 5000000.0));
                        player.sendMessage("§cFailed to unlock filter. Check the economy balance and unlock cost: $" + unlockCost + ".");
                    }
                }
                plugin.getHopperGUI().openFilterGUI(player, hopperLocation);
            } else if (slot == 26 && data.isFilterUnlocked()) {
                data.getFilteredMaterials().clear();
                data.setFilterEnabled(false);
                data.setSelectedFilterItem(null);
                plugin.getHopperManager().saveData();
                plugin.getHopperGUI().openFilterGUI(player, hopperLocation);
            }
            else if (data.isFilterUnlocked() && slot >= 0 && slot < Math.min(18, data.getUnlockedFilterSlots())) {
                ItemStack cursor = event.getCursor();
                if (cursor != null && cursor.getType() != Material.AIR) {
                    if (plugin.getConfig().getBoolean("hopper-types.enabled", true)
                            && !data.getType().accepts(cursor.getType())) {
                        player.sendMessage("§cThat item is not accepted by a "
                                + data.getType().getDisplayName() + " hopper.");
                        return;
                    }
                    if (!data.getFilteredMaterials().contains(cursor.getType()) &&
                            data.getFilteredMaterials().size() >= data.getUnlockedFilterSlots()) {
                        player.sendMessage("§cUnlock another filter slot before adding more items.");
                        return;
                    }
                    data.addFilterMaterial(cursor.getType());
                    data.setFilterEnabled(true);
                    player.sendMessage("§aAdded " + cursor.getType().name() + " to the hopper filter.");
                    plugin.getHopperManager().saveData();
                    plugin.getHopperGUI().openFilterGUI(player, hopperLocation);
                } else if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.LIGHT_GRAY_STAINED_GLASS_PANE) {
                    data.removeFilterMaterial(event.getCurrentItem().getType());
                    data.setFilterEnabled(!data.getFilteredMaterials().isEmpty());
                    plugin.getHopperManager().saveData();
                    plugin.getHopperGUI().openFilterGUI(player, hopperLocation);
                }
            }
            else if (data.isFilterUnlocked() && slot >= 18 && slot <= 25 && data.getUnlockedFilterSlots() < 18) {
                if (plugin.getUpgradeManager().unlockFilterSlot(player, data)) {
                    player.sendMessage("§aFilter slot unlocked! You now have " + data.getUnlockedFilterSlots() + " slots.");
                    plugin.getHopperManager().saveData();
                } else {
                    double slotCost = plugin.getConfig().getDouble("filter.slot-cost",
                            plugin.getConfig().getDouble("filter-slot-unlock-cost", 250000.0));
                    player.sendMessage("§cFailed to unlock slot. Check the economy balance and slot cost: $" + slotCost + ".");
                }
                plugin.getHopperGUI().openFilterGUI(player, hopperLocation);
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        String title = event.getView().getTitle();

        if (title != null && (title.contains("Hopper Filter") || title.contains("Hopper Upgrades"))
                && event.getRawSlots().stream().anyMatch(slot -> slot < event.getView().getTopInventory().getSize())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getHopperGUI().clearPlayerState(event.getPlayer());
    }
}
