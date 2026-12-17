package elevator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
*エレベーターの定義ごとにインスタンス生成。
*
**/
public class ElevatorDefinition {
    private final String name;
    private float maxSpeed;
    private float acceleration;
    private static final Map<String, ElevatorDefinition> definitionMap = new HashMap<>();


    ElevatorDefinition(String name){
        this.name = name;
        definitionMap.put(name,this);
    }


    public float getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(float maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public float getAcceleration() {
        return acceleration;
    }

    public void setAcceleration(float acceleration) {
        this.acceleration = acceleration;
    }

    public static Set<String> getIds(){return definitionMap.keySet();}
}
