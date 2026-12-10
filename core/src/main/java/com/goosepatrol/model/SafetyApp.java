package com.goosepatrol.model;

import java.util.Random;

import com.goosepatrol.input.InputHandler;

public class SafetyApp {
    String checkInCode="";
    public int secondsLeftToRecharge(){
        return 0;
    }
    public void checkIn(GameSession session){
        checkInCode="";
        Random rand = new Random();
        for (int i = 0; i < 6; i++) {
            checkInCode+=String.format("%d", rand.nextInt(0,9));
        }
        session.setHudMessage("Check in! Items disabled- Input code "+checkInCode+ " on the number pad!", 100.0f);
    }
    public void codeInput(int digit,GameSession session){
        if (checkInCode!=""){
            if (String.valueOf(digit).charAt(0)==checkInCode.charAt(0)){
                session.setHudMessage("check in complete!",5);
            }
        }
    }
}
