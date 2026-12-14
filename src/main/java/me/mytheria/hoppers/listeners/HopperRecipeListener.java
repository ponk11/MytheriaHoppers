package me.mytheria.hoppers.listeners;

import me.mytheria.hoppers.MytheriaHoppers;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;

public class HopperRecipeListener implements Listener {

    private final MytheriaHoppers plugin;

    public HopperRecipeListener(MytheriaHoppers plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (isHopperRecipeEnabled() || event.getRecipe() == null
                || event.getRecipe().getResult().getType() != Material.HOPPER) {
            return;
        }
        event.getInventory().setResult(null);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (!isHopperRecipeEnabled() && event.getRecipe() != null
                && event.getRecipe().getResult().getType() == Material.HOPPER) {
            event.setCancelled(true);
        }
    }

    private boolean isHopperRecipeEnabled() {
        return plugin.getConfig().getBoolean("crafting-recipes.enabled", true);
    }
}
