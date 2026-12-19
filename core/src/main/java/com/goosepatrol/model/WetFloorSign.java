package com.goosepatrol.model;

import com.badlogic.gdx.math.Vector2;

public class WetFloorSign {
    //template for the entities placed by the floor sign item, actual logic handled in Goose class
    private Vector2 position;
    private float secondsToLive = GameConfig.WETFLOOR_DURATION;
    public boolean active = true;
    
    public void place(Vector2 position){
        this.position = position;
        active = true;
    }
    public Vector2 getPosition(){
        return position;
    }
    public void update(float delta) {
        if (secondsToLive>0.0f) {
            secondsToLive = Math.max(0, secondsToLive - delta);
        }
        else {
            active=false;
        }
    }
}
