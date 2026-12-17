package elevator;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 時計や演出の起点となるマーカーを管理する。
 */
public class MarkerManager implements Listener {

    private static final Map<UUID, BlockDisplay> MARKERS = new HashMap<>();

    public static Location getNearestMarkerLocation(Player player){
        Location result = null;
        double minDistance = 0;
        boolean isFirst = true;
        for(BlockDisplay marker : MARKERS.values()){
            double distance = player.getLocation().distance(marker.getLocation());
            if(isFirst){
                minDistance = distance;
                result = marker.getLocation();
                isFirst = false;
                continue;
            }
            if(minDistance < distance)continue;
            minDistance = distance;
            result = marker.getLocation();
        }

        return result;
    }

    /** 指定した時計のマーカー一覧(コピー)。描画中にチャンクがロードされてマップが変わっても安全。 */
    public static List<BlockDisplay> markersOf(String id, NamespacedKey key) {
        return MARKERS.values().stream()
                .filter(marker -> marker.isValid()
                        && marker.getPersistentDataContainer().has(key))
                .filter(marker -> marker.getPersistentDataContainer()
                        .get(key,PersistentDataType.STRING).equals(id))
                .toList();
    }

    /** プレイヤーが見ているブロックにマーカーを置く。向きはプレイヤーの向きを 90° 単位に丸める。 */
    public static void summonClockMarker(Player player, String clockID) {
        if (ClockDisplay.get(clockID) == null) {
            player.sendMessage("§c時計 '" + clockID + "' は定義されていません。");
            return;
        }
        Block target = player.getTargetBlockExact(5);
        if (target == null) {
            player.sendMessage("§c視界にブロックがありません。");
            return;
        }
        Location location = target.getLocation();
        location.setRotation(Math.round(player.getYaw() / 90.0f) * 90.0f, 0);

        player.getWorld().spawn(location, BlockDisplay.class, display ->
                display.getPersistentDataContainer().set(main.getClockKey(), PersistentDataType.STRING, clockID));
        player.sendMessage("§aマーカーを配置しました。");
    }

    public static void summonEmitterMarker(Player player, String EmitterID) {
        if (!Emitter.getEmitterIds().contains(EmitterID)) {
            player.sendMessage("§cエミッター '" + EmitterID + "' は定義されていません。");
            return;
        }
        Block target = player.getTargetBlockExact(5);
        if (target == null) {
            player.sendMessage("§c視界にブロックがありません。");
            return;
        }
        Location location = target.getLocation();
        location.setYaw(player.getYaw() + 180);
        location.setPitch(-player.getPitch());

        player.getWorld().spawn(location, BlockDisplay.class, display -> {
            display.getPersistentDataContainer().set(main.getEmitterKey(), PersistentDataType.STRING, EmitterID);
            display.getScoreboardTags().add("emitter");
                });
        player.sendMessage("§aマーカーを配置しました。");
    }

    /** プラグイン起動時にすでにロードされているマーカーを登録する(追加イベントは飛んでこないため)。 */
    public static void scanLoadedEntities() {
        for (World world : Bukkit.getWorlds()) {
            for (BlockDisplay display : world.getEntitiesByClass(BlockDisplay.class)) {
                register(display);
            }
        }
    }

    private static void register(BlockDisplay display) {
        PersistentDataContainer pdc = display.getPersistentDataContainer();
        if(!pdc.has(main.getClockKey()) && !pdc.has(main.getEmitterKey()))return;
        MARKERS.put(display.getUniqueId(), display);
    }

    @EventHandler
    public void onEntityAdd(EntityAddToWorldEvent event) {
        if (event.getEntity() instanceof BlockDisplay display) register(display);
    }

    @EventHandler
    public void onEntityRemove(EntityRemoveFromWorldEvent event) {
        UUID id = event.getEntity().getUniqueId();
        if (MARKERS.remove(id) != null) ClockDisplay.forgetMarker(id);
    }
}
