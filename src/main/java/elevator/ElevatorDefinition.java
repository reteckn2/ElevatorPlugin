package elevator;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/*
*エレベーターの定義ごとにインスタンス生成。
*
**/
public class ElevatorDefinition {
    private final String id;
    private float maxSpeed;
    private float acceleration;
    private static final Map<String, ElevatorDefinition> definitionMap = new HashMap<>();


    ElevatorDefinition(String id){
        this.id = id;
        definitionMap.put(id,this);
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

    public static ElevatorDefinition getById(String id){return definitionMap.get(id);}

    public String getId() {return id;}
}
