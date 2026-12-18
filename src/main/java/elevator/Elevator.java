package elevator;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Elevator {
    private final String name;
    private final UUID markerEntityUUID;
    private final ElevatorDefinition definition;
    private final static Map<String, Elevator> elevatorMap = new HashMap<>();
    private float currentSpeed;
    private float currentHeight;
    private int currentFloor;
    private Map<Integer,Integer> floorHeights;//<階層,y座標>

    public void addFloor(int floor, int height){
        floorHeights.put(floor,height);
    }

    public Elevator(String name, ElevatorDefinition definition, UUID markerEntityUUID) {
        this.name = name;
        this.definition = definition;
        this.markerEntityUUID = markerEntityUUID;
        elevatorMap.put(name,this);
    }


    public void moveToFloor(int floor) {
        Entity marker = Bukkit.getEntity(markerEntityUUID);
        Location location = marker.getLocation();
        for (Entity entity : location.getWorld().getNearbyEntities(location, 3, 3, 3)) {
            if(entity instanceof Player player) moveElevator(player,floorHeights.get(currentFloor),floorHeights.get(floor));
        }
    }

    /**
     * @param startY   始点のy座標
     * @param endY     終点のy座標
     */
    public void moveElevator(Player player,
                             double startY, double endY) {
        double acceleration = definition.getAcceleration();
        double maxSpeed = definition.getMaxSpeed();
        if (acceleration <= 0 || maxSpeed <= 0) throw new IllegalArgumentException();

        double a = acceleration / 400.0;      // ブロック/tick²
        double vMax = maxSpeed / 20.0; // ブロック/tick
        double dir = Math.signum(endY - startY);

        Location start = player.getLocation();
        start.setY(startY);
        player.teleport(start);

        boolean oldGravity = player.hasGravity();
        boolean oldAllowFlight = player.getAllowFlight();
        player.setGravity(false);
        player.setAllowFlight(true); // 飛行判定によるキックを防ぐ

        Runnable restore = () -> {
            player.setVelocity(new Vector());
            player.setFallDistance(0);
            player.setGravity(oldGravity);
            player.setAllowFlight(oldAllowFlight);
        };

        double[] remaining = {Math.abs(endY - startY)};
        double[] speed = {0};
        int[] settle = {0};

        player.getScheduler().runAtFixedRate(main.plugin(), task -> {
            if (player.isDead()) {
                restore.run();
                task.cancel();
                return;
            }
            player.setFallDistance(0);

            if (remaining[0] > 1e-6) {
                // 残りの距離でちょうど止まれる速度
                double brake = Math.sqrt(2 * a * remaining[0] + a * a / 4) - a / 2;
                double v = Math.min(Math.min(speed[0] + a, vMax), Math.min(brake, remaining[0]));
                speed[0] = v;
                remaining[0] -= v;
                player.setVelocity(new Vector(0, v * dir, 0));
                return;
            }

            // 到着後、クライアントが追いつくのを少し待つ
            player.setVelocity(new Vector());
            if (++settle[0] < 4) return;

            Location end = player.getLocation();
            end.setY(endY);
            player.teleport(end); // 最後のずれを補正
            restore.run();
            task.cancel();
        }, restore, 1L, 1L); // 第3引数はログアウト時などの後始末
    }

    public static Elevator getById(String id) {return elevatorMap.get(id);}


    public String getName() {
        return name;
    }

    public UUID getMarkerEntityUUID() {
        return markerEntityUUID;
    }
}
