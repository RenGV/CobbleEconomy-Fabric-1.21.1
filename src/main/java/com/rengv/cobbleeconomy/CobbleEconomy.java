package com.rengv.cobbleeconomy;

import com.rengv.cobbleeconomy.commands.MainCommand;
import com.rengv.cobbleeconomy.events.CobblemonEventManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class CobbleEconomy extends JavaPlugin {
    PluginDescriptionFile pdffile = this.getDescription();
    public String version;

    private CobblemonEventManager eventManager;
    private static Economy economy;

    public CobbleEconomy() {
        this.version = pdffile.getVersion();
    }

    public static CobbleEconomy getPlugin() {
        return getPlugin(CobbleEconomy.class);
    }

    @Override
    public void onEnable() {
        getCommand("cobbleeconomy").setExecutor(new MainCommand(this));
        saveDefaultConfig();
        if (!isCobblemonLoaded()) {
            getLogger().severe("¡Cobblemon mod is not installed!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if(!setupEconomy()){
            getLogger().severe(String.format("[%s] - Disabled due to no Vault dependency found!", getDescription().getName()));
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        this.eventManager = new CobblemonEventManager(this);
        registerCobblemonEvents();
        getLogger().info(Utils.format("&8Cobble&4Economy&r &ev" + this.version + " loaded successfully!"));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private boolean isCobblemonLoaded() {
        try {
            Class.forName("com.cobblemon.mod.common.Cobblemon");
            return true;
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return false;
        }
    }

    private void registerCobblemonEvents() {
        this.eventManager.registerBattleEvents();
        this.eventManager.registerCaptureEvents();
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    public static Economy getEconomy() {
        return economy;
    }
}
