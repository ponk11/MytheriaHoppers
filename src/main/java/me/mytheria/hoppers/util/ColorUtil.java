package me.mytheria.hoppers.util;

import org.bukkit.ChatColor;

public class ColorUtil {

    @SuppressWarnings("deprecation")
    public static String color(String text) {

        return ChatColor.translateAlternateColorCodes(
                '&',
                text
        );

    }
}
