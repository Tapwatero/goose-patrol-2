package com.goosepatrol.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.badlogic.gdx.math.Vector2;

public class SafetyApp {
    String checkInCode="";
    Boolean codeInputActive=false;
    Vector2 hintLocation=new Vector2();
    Boolean hintActive=false;
    ZoneTrigger hintedTriggerZone;
    List<ItemPickup> itemPickups= new ArrayList<>();
    int hintIndex;
    float secondsLeftToRecharge=0.0f;

    boolean inputState;
    boolean victoryState;
    boolean failState;

    public SafetyApp(GameSession session){
        itemPickups.addAll(session.getItemPickups());
    }

    public float secondsLeftToRecharge(){
        return secondsLeftToRecharge;
    }

    public void checkIn(GameSession session){
        //initate check in minigame, gives a hint to an item location as a reward.
        secondsLeftToRecharge=30.0f;
        if (itemPickups.size()>0){
            codeInputActive=true;
            checkInCode="";
            hintActive=false;
            hintLocation=new Vector2();
            Random rand = new Random();
            for (int i = 0; i < 6; i++) {
                checkInCode+=String.format("%d", rand.nextInt(0,10));
            }
            session.setCheckInMessage("Check in!Input code "+checkInCode+ " on the number pad!", 100.0f);
        } else {
            session.setCheckInMessage("No more items to find!", 5f);
        }
    }

    public void codeInput(int digit,GameSession session){
        if (checkInCode!=""){
            if (String.valueOf(digit).charAt(0)==checkInCode.charAt(0)){
                checkInCode=checkInCode.substring(1);
                if (checkInCode=="") {
                    session.setCheckInMessage("check in complete!",5);
                    codeInputActive=false;
                    hintPointer(session);
                    setVictoryState(true);
                } else {
                    setInputState(true);
                }
            } else {
                checkInFailed(session);
            }
        }
    }

    public void checkInFailed(GameSession session){
        session.setCheckInMessage("check in failed...",5);
        checkInCode="";
        codeInputActive=false;
        setFailState(true);
    }

    public boolean getCodeInputActive(){
        return codeInputActive;
    }

    public boolean getHintActive(){
        return hintActive;
    }

    private void hintPointer(GameSession session){
        //draws a line to a randomly selected item that has not been picked up as a reward for the minigame.
        if (itemPickups.size()>0){
            Random rand= new Random();
            hintIndex=rand.nextInt(0,itemPickups.size());
            hintedTriggerZone=itemPickups.get(hintIndex).getTrigger();
            hintLocation=new Vector2(hintedTriggerZone.getSpawnX()*GameConfig.MAP_SCALE,hintedTriggerZone.getSpawnY()*GameConfig.MAP_SCALE);
            hintActive=true;
        }
    }

    public Vector2 getHintLocation(){
        return hintLocation;
    }

    public void update(float delta) {
        if(secondsLeftToRecharge>0.0f){
            secondsLeftToRecharge=Math.max(0,secondsLeftToRecharge-delta);
        }
        if (hintedTriggerZone!=null) {
            if (hintActive && hintedTriggerZone.hasBeenMet()){
                hintActive=false;
                itemPickups.remove(hintIndex);
            }
        }
    }

    public boolean getInputState() {
        return inputState;
    }

    public void setInputState(boolean state) {
        inputState = state;
    }

    public boolean getVictoryState() {
        return victoryState;
    }

    public void setVictoryState(boolean state) {
        victoryState = state;
    }

    public boolean getFailState() {
        return failState;
    }

    public void setFailState(boolean state) {
        failState = state;
    }
}
