package com.goosepatrol.model;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Map;
import java.util.Comparator;
import java.util.Collections;

// Comparator to sort by second index of a 2D list (The score)
class SortByScore implements Comparator<List<String>>{
    
    public int compare(List<String> l1, List<String> l2){
        String s1 = l1.get(1);
        String s2 = l2.get(1);
        
        return Integer.parseInt(s2)-Integer.parseInt(s1);
    }
}

public class SaveManager {
    private Preferences achievements = Gdx.app.getPreferences("GoosePatrolAchievements");
    private Preferences save = Gdx.app.getPreferences("GoosePatrolSave");
    
    //Global achievements (Prevents writing false over an achievement saved as true)

    /** Beat a game without taking damage */
    private boolean untouchable = achievements.getBoolean("Untouchable", false);

    /** Have 30 eggs in your inventory at once */
    private boolean eggsinonebasket = achievements.getBoolean("All Your Eggs in One Basket", false);

    /** Visit every building */
    private boolean tourofcampus = achievements.getBoolean("Tour of Campus", false);

    /** Use the toaster item */
    private boolean bestthingsince = achievements.getBoolean("The Best Thing Since...", false);

    /** Protect the duck from the escort event */
    private boolean sittingducks = achievements.getBoolean("Sitting Ducks", false);

    /** Hit 2 geese with one egg */
    private boolean goodforthegoose = achievements.getBoolean("What's Good for the Goose...", false);

    /** Hit 8 geese with one egg */
    private boolean goodforthegander = achievements.getBoolean("...Is Good for the Gander", false);

    /** Hit geese with eggs 15 times */
    private boolean scrambledeggs = achievements.getBoolean("Scrambled Eggs", false);

    /** Hit geese with eggs 30 times */
    private boolean devilledeggs = achievements.getBoolean("Devilled Eggs", false);

    /** Only use bread */
    private boolean bornandbread = achievements.getBoolean("Born and Bread", false);

    /** Use the wet floor sign near a shattered egg */
    private boolean sliphazard = achievements.getBoolean("Slip Hazard", false);

    /** Use every item */
    private boolean resourceful = achievements.getBoolean("Resourceful", false);

    /** See every event */
    private boolean eventful = achievements.getBoolean("Eventful", false);

    /** Try to use the egg launcher 5 times without ammo */
    private boolean thebeautyofit = achievements.getBoolean("Well, that's the Beauty of it...", false);

    /** Don't take damage during the airstrike, but have a goose take damage */
    private boolean genevasuggestion = achievements.getBoolean("Geneva Suggestion", false);

    /** Use 3 items within 5 seconds with 1HP remaining */
    private boolean projecthailmary = achievements.getBoolean("Project: Hail Mary", false);

    /** Use coffee before the first wave of geese arrives */
    private boolean arrhythmiaaddict = achievements.getBoolean("Arrhythmia Addict", false);

    /** Use spinach on gooseman */
    private boolean popeye = achievements.getBoolean("Popeye", false);

    /** Don't stop moving for a minute */
    private boolean anatidaephobia = achievements.getBoolean("Anatidaephobia", false);

    /** Don't move for a minute */
    private boolean lethargic = achievements.getBoolean("Lethargic", false);

    /** Accidentally hit the duck with the airstrike */
    private boolean duckandcover = achievements.getBoolean("Duck and Cover", false);

    /** Fail the checkin code */
    private boolean beentherebuddy = achievements.getBoolean("I've Been There Buddy...", false);

    /** Beat the game without locating gooseman with the campus safety app */
    private boolean elusivetarget = achievements.getBoolean("Elusive Target", false);

    /** Use the campus safety app 5 times */
    private boolean havingagander = achievements.getBoolean("Having a Gander", false);

    /** Lose within 1 minute */
    private boolean martyr = achievements.getBoolean("Martyr", false);

    /** Stay in the snow event for a minute longer than intended */
    private boolean snowheretorun = achievements.getBoolean("Snowhere to Run", false);

    /** Beat the game */
    private boolean bachelor = achievements.getBoolean("Bachelor", false);

    /** Beat the game with 25,000 points or more */
    private boolean master = achievements.getBoolean("Master", false);

    /** Beat the game with 50,000 points or more */
    private boolean doctor = achievements.getBoolean("Doctor", false);

    private List<Boolean> global = new ArrayList<Boolean>(Arrays.asList(untouchable, eggsinonebasket, tourofcampus, bestthingsince, sittingducks, 
        goodforthegoose, goodforthegander, scrambledeggs, devilledeggs, bornandbread, sliphazard, resourceful, eventful, thebeautyofit, genevasuggestion, 
        projecthailmary, arrhythmiaaddict, popeye, anatidaephobia, lethargic, duckandcover, beentherebuddy, elusivetarget, havingagander, martyr, snowheretorun,
        bachelor, master, doctor));

    public List<List<String>> retrieveScore() {
        Map<String, ?> scores = save.get();
        List<List<String>> leaderboard = new ArrayList<>();
        List<List<String>> top5 = new ArrayList<>();
        for (Map.Entry<String, ?> score : scores.entrySet()) {
            leaderboard.add(new ArrayList<String>(Arrays.asList(score.getKey(), (String) score.getValue())));
        }
        Collections.sort(leaderboard, new SortByScore());
        for (int i = 0; i < 5; i++) {
            try {
                top5.add(leaderboard.get(i));
            } catch (Exception e) {
                //Ensures the code works even when there are less than 5 saves registered
                top5.add(new ArrayList<String>(Arrays.asList("~~~", "~~~")));
            }
        }
        return top5;
    }

    public void saveScore(List<Boolean> local, String name, String score) {
        for (int i = 0; i < global.size(); i++) {
            if (global.get(i) == true) {
                local.set(i, true);
            }
        }
        achievements.putBoolean("Untouchable", local.get(0));
        achievements.putBoolean("All Your Eggs in One Basket", local.get(1));
        achievements.putBoolean("Tour of Campus", local.get(2));
        achievements.putBoolean("The Best Thing Since...", local.get(3));
        achievements.putBoolean("Sitting Ducks", local.get(4));
        achievements.putBoolean("What's Good for the Goose...", local.get(5));
        achievements.putBoolean("...Is Good for the Gander", local.get(6));
        achievements.putBoolean("Scrambled Eggs", local.get(7));
        achievements.putBoolean("Devilled Eggs", local.get(8));
        achievements.putBoolean("Born and Bread", local.get(9));
        achievements.putBoolean("Slip Hazard", local.get(10));
        achievements.putBoolean("Resourceful", local.get(11));
        achievements.putBoolean("Eventful", local.get(12));
        achievements.putBoolean("Well, that's the Beauty of it...", local.get(13));
        achievements.putBoolean("Geneva Suggestion", local.get(14));
        achievements.putBoolean("Project: Hail Mary", local.get(15));
        achievements.putBoolean("Arrhythmia Addict", local.get(16));
        achievements.putBoolean("Popeye", local.get(17));
        achievements.putBoolean("Anatidaephobia", local.get(18));
        achievements.putBoolean("Lethargic", local.get(19));
        achievements.putBoolean("Duck and Cover", local.get(20));
        achievements.putBoolean("I've Been There Buddy...", local.get(21));
        achievements.putBoolean("Elusive Target", local.get(22));
        achievements.putBoolean("Having a Gander", local.get(23));
        achievements.putBoolean("Martyr", local.get(24));
        achievements.putBoolean("Snowhere to Run", local.get(25));
        achievements.putBoolean("Bachelor", local.get(26));
        achievements.putBoolean("Master", local.get(27));
        achievements.putBoolean("Doctor", local.get(28));
        achievements.flush();
        // Saves the highest score of each given name.
        if (save.contains(name)) {
            String conflict = save.getString(name);
            if (Integer.parseInt(conflict) < Integer.parseInt(score)) {
                save.putString(name, score);
            }
        } else {
            save.putString(name, score);
        }
        save.flush();
    }

    public List<Boolean> getAchievements() {
        return global;
    }
}
