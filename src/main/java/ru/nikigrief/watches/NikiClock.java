package ru.nikigrief.watches;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.TextDisplay;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class NikiClock extends JavaPlugin {
    private final List<TextDisplay> displays = new ArrayList<>();
    private ZoneId zone;
    private DateTimeFormatter fmt;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        zone = ZoneId.of(getConfig().getString("timezone", "Europe/Moscow"));
        fmt = DateTimeFormatter.ofPattern(getConfig().getString("format", "HH:mm"));

        spawnDisplays();
        startTicker();
    }

    @Override
    public void onDisable() {
        displays.forEach(TextDisplay::remove);
        displays.clear();
    }

    private void spawnDisplays() {
        List<?> list = getConfig().getList("locations");
        if (list == null) return;
        for (Object obj : list) {
            if (!(obj instanceof ConfigurationSection)) continue;
            ConfigurationSection sec = (ConfigurationSection) obj;
            World world = Bukkit.getWorld(sec.getString("world", "world_spawn"));
            if (world == null) continue;
            Location loc = new Location(world,
                    sec.getDouble("x"), sec.getDouble("y"), sec.getDouble("z"));
            TextDisplay display = world.spawn(loc, TextDisplay.class);
            display.setBillboard(Billboard.CENTER);
            displays.add(display);
        }
    }

    private void startTicker() {
        new BukkitRunnable() {
            @Override
            public void run() {
                ZonedDateTime now = ZonedDateTime.now(zone);
                String time = fmt.format(now);
                for (TextDisplay display : displays) {
                    display.setText(ChatColor.translateAlternateColorCodes('&', "&f" + time));
                }
            }
        }.runTaskTimer(this, 0L, 20L * 30);
    }
}
