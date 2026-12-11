package com.pocketphone;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * PocketPhone: every player has a phone in hotbar slot 9. Pressing 9 opens it: a phone screen with apps to call
 * and text players who are online, take photos of what you see, send photos, and change your ringtone and wallpaper.
 */
public final class PocketPhone extends JavaPlugin {

    private Settings settings;
    private PhoneData data;
    private PhoneItem phones;
    private Texting texting;
    private Calls calls;
    private Camera camera;
    private Photos photos;
    private PhoneMenu menu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        settings = new Settings(getConfig(), getLogger());
        data = new PhoneData(this);
        data.load();
        phones = new PhoneItem(this);
        texting = new Texting(this);
        calls = new Calls(this);
        camera = new Camera(this);
        photos = new Photos(this);
        menu = new PhoneMenu(this);

        Bukkit.getPluginManager().registerEvents(phones, this);
        Bukkit.getPluginManager().registerEvents(texting, this);
        Bukkit.getPluginManager().registerEvents(calls, this);
        Bukkit.getPluginManager().registerEvents(camera, this);
        Bukkit.getPluginManager().registerEvents(photos, this);
        Bukkit.getPluginManager().registerEvents(menu, this);
        photos.loadAll();

        PhoneCommand cmd = new PhoneCommand(this);
        for (String name : new String[]{"phone", "text", "reply", "call"}) {
            PluginCommand pc = getCommand(name);
            if (pc != null) {
                pc.setExecutor(cmd);
                pc.setTabCompleter(cmd);
            }
        }

        for (Player p : Bukkit.getOnlinePlayers()) {
            data.profile(p.getUniqueId(), p.getName());
            if (p.hasPermission("pocketphone.use")) phones.ensure(p);
        }
        // put phones back if something took them, every 2 seconds
        Bukkit.getScheduler().runTaskTimer(this, () -> phones.check(), 40L, 40L);
        // save every minute if something changed (and always on shutdown)
        Bukkit.getScheduler().runTaskTimer(this, () -> data.saveIfDirty(), 1200L, 1200L);
        getLogger().info("PocketPhone is on: the phone is in hotbar slot " + settings.slot + ".");
    }

    @Override
    public void onDisable() {
        if (calls != null) calls.endAll();
        // take the phones away, so nobody keeps a useless item if the plugin is removed (they come back on the next start)
        if (phones != null) {
            for (Player p : Bukkit.getOnlinePlayers()) phones.removeAll(p);
        }
        if (data != null) data.save();
    }

    /** /phone reload */
    public void reload() {
        int oldIndex = settings.index();
        reloadConfig();
        settings = new Settings(getConfig(), getLogger());
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (settings.index() != oldIndex) phones.removeAll(p); // the phone moves to its new slot
            if (p.hasPermission("pocketphone.use")) phones.ensure(p);
            phones.refresh(p);
        }
        data.save();
    }

    public Settings settings() {
        return settings;
    }

    public PhoneData data() {
        return data;
    }

    public PhoneItem phones() {
        return phones;
    }

    public Texting texting() {
        return texting;
    }

    public Calls calls() {
        return calls;
    }

    public Camera camera() {
        return camera;
    }

    public Photos photos() {
        return photos;
    }

    public PhoneMenu menu() {
        return menu;
    }
}
