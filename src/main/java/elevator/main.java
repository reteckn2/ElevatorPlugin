package elevator;

import org.bukkit.plugin.java.JavaPlugin;

public final class main extends JavaPlugin {

    private static JavaPlugin plugin;

    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static JavaPlugin plugin(){return plugin;}
}
