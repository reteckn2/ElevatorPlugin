package elevator;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class main extends JavaPlugin {

    private static JavaPlugin plugin;
    private static NamespacedKey elevatorKey;



    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        elevatorKey = new NamespacedKey(this, "elevator");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static JavaPlugin plugin(){return plugin;}
    public static NamespacedKey getElevatorKey() {return elevatorKey;}
}
