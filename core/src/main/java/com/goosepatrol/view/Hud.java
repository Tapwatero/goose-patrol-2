package com.goosepatrol.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.goosepatrol.model.GameSession;
import com.goosepatrol.model.Items;
import com.goosepatrol.model.RunState;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;

/**
 * The overlay, the time left, and a message line for the start prompt and the paused
 * message.
 */
public class Hud {

  private static final float MARGIN = 24;
  private static final int INVENTORY_SCALE = 3;

  private final GameSession session;
  private final BitmapFont font;
  private final ShapeRenderer shapeRenderer = new ShapeRenderer();

  private final Texture inventoryTexture = new Texture("items/Inventory.png");
  private final int inventoryWidth = inventoryTexture.getWidth() * INVENTORY_SCALE;
  private final int inventoryHeight = inventoryTexture.getHeight() * INVENTORY_SCALE;

  private final Texture coffeeItemTexture = new Texture("items/Coffee.png");
  private final Texture breadItemTexture = new Texture("items/Bread.png");
  private final Texture lanyardItemTexture = new Texture("items/Lanyard.png");
  private final Texture wetFloorSignItemTexture =  new Texture("items/WetFloorSign.png");
  private final Texture safetyAppItemTexture =  new Texture("items/CampusSafetyApp.png");
  private final Texture spinachItemTexture = new Texture("items/Spinach.png");
  private final Texture eggItemTexture = new Texture("items/Egg.png");
  private final int itemSize = 16 * INVENTORY_SCALE;
  private final int itemGap = itemSize + INVENTORY_SCALE;

  // Shows whether an achievement has been achieved or not.
  private List<Boolean> achievements = new ArrayList<>();

  /**
   * Makes the HUD for one run.
   */
  public Hud(GameSession session, BitmapFont font) {
    this.session = session;
    this.font = font;
  }

  /**
   * Draws the HUD. Call draw between batch.begin() and batch.end().
   */
  public void draw(SpriteBatch batch, float width, float height) {
    // Display generic message based on current state
    if (session.getState() == RunState.READY) {
      font.draw(batch, "Move with WASD or the arrow keys.\n" + 
      "Use items by pressing the number keys (e.g. 1, 2)\n" +
      "P or ESC pauses the game, H brings up a help screen and C brings up the challenges list.\n" + 
      "Input a name and then press SPACE or ENTER to start.\n\n" + 
      "Name: " + session.getName(), 0, height / 2 - MARGIN/2, width, Align.center, false);
    } else {
      font.draw(batch, "Time left " + formatTime(session.getTimeLeft()), MARGIN, height - MARGIN);

      if (session.getState() != RunState.PAUSED && session.getState() != RunState.HELP && session.getState()!= RunState.ACHIEVEMENTS) {
        if (session.getHudMessageTime() > 0) {
          font.draw(batch, session.getHudMessage(), 0, height / 2 + MARGIN*10, width, Align.center, false);
        }
        if (session.getCheckInMessageTime() > 0) {
          font.draw(batch, session.getCheckInMessage(), 0, height / 2 + MARGIN*9, width, Align.center, false);
        }
        if (session.getAchievementMessageTime() > 0) {
          font.draw(batch, session.getAchievementMessage(), 0, height/2 + MARGIN*8, width, Align.center, false);
        }
      } else if (session.getState() == RunState.PAUSED) {
        font.draw(batch, "Paused\n" + 
        "Press P or ESC to carry on.\n" + 
        "Press H to go to a help menu.\n" + 
        "Press C to go to see a list of challenges.", 0, height / 2 - MARGIN/2, width, Align.center, false);
      } else if (session.getState() == RunState.HELP) {
        font.draw(batch, "Help Menu\n" + 
        "Press H or ESC to carry on.\n" + 
        "Press P to go to the pause menu.\n" + 
        "Press C to go to see a list of challenges.\n" + 
        "Press <- or -> to traverse pages.", 0, height - (height/8), width, Align.center, false);
        switch (session.getPage()) {
          case 1:
            font.draw(batch, "General & Items (1/2)\n\n" + 
            "Move with WASD or the arrow keys.\n" +
            "Protect yourself from the geese! Every few seconds a wave of geese will spawn, and every wave, their numbers increase.\n" + 
            "You will automatically fire bread at the geese every few seconds, you do not need to aim.\n" + 
            "If a goose hits you, you take damage. If a damaging projectile (Bread, Egg) hits a goose, it takes damage.\n" + 
            "After 30 geese have flown away, Goose Man will spawn on the map. Defeat him to win, but his movement is unpredictable...\n\n" + 
            "Use items by pressing the number keys (e.g. 1, 2).\n" + 
            "Items 6-10 must be found on the map before they can be used.\n\n" + 
            "The coffee item (1) provides a 2x speed boost for 10 seconds.\n" + 
            "The bread item (2) boosts your bread firing rate for 10 seconds.\n" + 
            "The spinach item (3) acts like bread, but instead of damaging a goose, it gives it 2x movement speed and 2x health. In exchange, you will gain 4x points on defeating it.\n" + 
            "(A clever player may use it on the high scoring Goose Man...)\n" + 
            "The campus safety app item (4) asks you to input a check-in code on the numpad to the right of your keypad. It has infinite uses.\n" + 
            "Get the code right, and it will reveal the location of an item, event or even Goose Man. Get it wrong and you lose points.\n" + 
            "The egg launcher item (5) starts with no uses, but picking up the eggs the geese drop when defeated adds ammo.\n" + 
            "The egg fires like bread, but deals damage in an area. This area leaves a slippy yolk behind. Once you step on it you will stay slippy until you come to a complete stop.\n" + 
            "The lanyard item (6) gives you another health bar, essentially doubling your starting health. Healing items won't affect this second health bar.\n" + 
            "The wet floor sign item (7) slows down all geese in an area around it. It lasts for 1 minute before disappearing.\n" + 
            "The ??? item (8) does a thing.\n" + 
            "The ??? item (9) does a thing.\n" + 
            "The ??? item (0) does a thing.\n", 0, height - (height/4) - (height/16), width, Align.center, true);
            break;
          case 2:
            font.draw(batch, "Scoring & Events (2/2)\n\n" + 
            "Defeating a goose earns you 100 points.\n" +
            "Picking up an item earns you 100 points.\n" + 
            "Defeating Goose Man earns you 10,000 points.\n" + 
            "Hitting a goose with spinach earns you 1000 points and multiplies the score you get for defeating that goose by 4.\n" + 
            "Succeeding the campus safety app check-in code earns you 100 points.\n" + 
            "Failing the campus safety app check-in code loses you 100 points.\n" + 
            "Stepping on a slippy yolk from the egg launcher loses you 100 points.\n" + 
            "Using the coffee item, the bread item, the lanyard item or the wet floor sign item earns you 1000 points.\n" + 
            "Fulfilling the requirements for a challenge for the first time each game will earn you points, as shown on the challenges page.\n" + 
            "At the end of the game, you earn 500 points for every second remaining on the timer.\n\n" + 
            "Some events are triggered at a random time, others are triggered when you reach a hidden point on the map.\n" + 
            "Events may make the game harder, but all will have a positive impact on your score.\n\n" + 
            "The night event hides geese and items outside a small area around you. You can't fire at geese you can't see, but during night, earned score is doubled.\n" + 
            "The snow event makes movement a lot more slippery, but you can cross the frozen lake. Earned score is doubled and the event won't end while on the lake...\n" + 
            "The airstrike event does a thing.\n" + 
            "The duck event does a thing.\n" + 
            "The bus event brings the U2 bus to you. Unfortunately, it's chock full of geese! Geese that earn 4x points...\n", 0, height - (height/4) - (height/16), width, Align.center, true);
            break;
        }
      } else if (session.getState() == RunState.ACHIEVEMENTS) {
        font.draw(batch, "Challenges Menu\n" + 
        "Press C or ESC to carry on.\n" + 
        "Press P to go to the pause menu.\n" + 
        "Press H to go to the help menu.\n" + 
        "Press <- or -> to traverse pages.", 0, height - (height/8), width, Align.center, false);
        compareAchievements();
        switch (session.getPage()) {
          case 1:
            font.draw(batch, "Challenges (1/2)\n" + 
            "Challenges are shown in the following format:\n" + 
            "Name - How to achieve - Score reward - Completed/Not Completed\n" + 
            "Redacted challenges will be revealed once their criteria have been met.\n\n" + 
            "Untouchable - Beat a game without taking damage - 10000 - " + getAchievedString(achievements.get(0)) + "\n" + 
            "All Your Eggs in One Basket - Have thirty eggs in your inventory at once - 2000 - " + getAchievedString(achievements.get(1)) + "\n" + 
            "Tour of Campus - Visit every building - 1000 - " + getAchievedString(achievements.get(2)) + "\n" + 
            "The Best Thing Since... - Change your default fire with an item - 500 - " + getAchievedString(achievements.get(3)) + "\n" + 
            "Sitting Ducks - Protect the duck from the escort event - 10000 - " + getAchievedString(achievements.get(4)) + "\n" + 
            "What's Good for the Goose... - Hit two geese with one egg - 500 - " + getAchievedString(achievements.get(5)) + "\n" + 
            "...Is Good for the Gander - Hit eight geese with one egg - 2000 - " + getAchievedString(achievements.get(6)) + "\n" + 
            "Scrambled Eggs - Hit fifteen geese with eggs - 500 - " + getAchievedString(achievements.get(7)) + "\n" + 
            "Devilled Eggs - Hit thirty geese with eggs - 500 - " + getAchievedString(achievements.get(8)) + "\n" + 
            "Born and Bread - Only use the default bread attack for the whole game - 10000 - " + getAchievedString(achievements.get(9)) + "\n" + 
            "Slip Hazard - Have a slippy egg yolk in the range of the wet floor sign - 2000 - " + getAchievedString(achievements.get(10)) + "\n" + 
            "Resourceful - Use every item - 2000 - " + getAchievedString(achievements.get(11)) + "\n" + 
            "Eventful - See every event - 2000 - " + getAchievedString(achievements.get(12)) + "\n" + 
            "Well, that's the Beauty of it... - " + achievementRedactor(achievements.get(13), 13) + " - 500 - " + getAchievedString(achievements.get(13)) + "\n" +
            "Geneva Suggestion - " + achievementRedactor(achievements.get(14), 14) + " - 10000 - " + getAchievedString(achievements.get(14)) + "\n" +
            "Project: Hail Mary - " + achievementRedactor(achievements.get(15), 15) + " - 1000 - " + getAchievedString(achievements.get(15)) + "\n" +
            "Arrhythmia Addict - " + achievementRedactor(achievements.get(16), 16) + " - 500 - " + getAchievedString(achievements.get(16)) + "\n" +
            "Popeye - Use the spinach item on Goose Man - 10000 - " + getAchievedString(achievements.get(17)) + "\n" +
            "Anatidaephobia - Don't stop moving for a minute - 5000 - " + getAchievedString(achievements.get(18)) + "\n" +
            "Lethargic - Don't move for a minute - 10000 - " + getAchievedString(achievements.get(19)), 0, height - (height/4) - (height/16), width, Align.center, true);
            break;
          case 2:
            font.draw(batch, "Challenges (2/2)\n" + 
            "Challenges are shown in the following format:\n" + 
            "Name - How to achieve - Score reward - Completed/Not Completed\n" + 
            "Redacted challenges will be revealed once their criteria have been met.\n\n" + 
            "Duck and Cover - " + achievementRedactor(achievements.get(20), 20) + " - 5000 - " + getAchievedString(achievements.get(20)) + "\n" + 
            "I've Been There Buddy... - " + achievementRedactor(achievements.get(21), 21) + " - 500 - " + getAchievedString(achievements.get(21)) + "\n" + 
            "Elusive Target - Beat the game without locating Goose Man with the campus safety app item - 2000 - " + getAchievedString(achievements.get(22)) + "\n" + 
            "Having a Gander - Use the campus safety app and insert the correct check-in code five times in one game - 1000 - " + getAchievedString(achievements.get(23)) + "\n" + 
            "Martyr - " + achievementRedactor(achievements.get(24), 24) + " - 10000 - " + getAchievedString(achievements.get(24)) + "\n" + 
            "Snowhere to Run - " + achievementRedactor(achievements.get(25), 25) + " - 10000 - " + getAchievedString(achievements.get(25)) + "\n" + 
            "Bachelor - Beat the game - 500 - " + getAchievedString(achievements.get(26)) + "\n" + 
            "Master - Beat the game with a score of at least 25000 - 500 - " + getAchievedString(achievements.get(27)) + "\n" + 
            "Doctor - Beat the game with a score of at least 50000 - 500 - " + getAchievedString(achievements.get(28)), 0, height - (height/4) - (height/16), width, Align.center, true);
            break;
        }
      }

      font.draw(batch, "Geese fed: " + session.getGeeseFed(), MARGIN, height - MARGIN * 3);
      font.draw(batch, "Items used: " + session.getItemsUsed(), MARGIN, height - MARGIN * 4);
      font.draw(batch, "Events triggered: " + session.getEventsTriggered(), MARGIN, height - MARGIN * 5);
      font.draw(batch, "Score: " + session.getScore(), MARGIN, height - MARGIN * 6);

      // Draw the inventory
      float inventoryX = width/2 - inventoryWidth/2;
      float inventoryY = height - inventoryHeight/2 - MARGIN*1.5f;

      batch.draw(inventoryTexture, inventoryX, inventoryY, inventoryWidth, inventoryHeight);

      if (session.getInventory().getItemCount(Items.COFFEE) > 0) {
        batch.draw(coffeeItemTexture, inventoryX + INVENTORY_SCALE, inventoryY + INVENTORY_SCALE, itemSize, itemSize);

        float boostTime = session.getPlayer().getBoostSecondsLeft();
        if (boostTime == 0)
          font.draw(batch, "1 (x" + session.getInventory().getItemCount(Items.COFFEE) + ")", inventoryX + INVENTORY_SCALE, inventoryY - INVENTORY_SCALE);
        else
          font.draw(batch, formatTime(boostTime), inventoryX + INVENTORY_SCALE, inventoryY - INVENTORY_SCALE);
      }

      if (session.getInventory().getItemCount(Items.BREAD) > 0) {
        batch.draw(breadItemTexture, inventoryX + INVENTORY_SCALE + itemGap, inventoryY + INVENTORY_SCALE, itemSize, itemSize);

        float boostTime = session.getDispenser().getDispenseBoostSecondsRemaining();
        if (boostTime == 0)
          font.draw(batch, "2 (x" + session.getInventory().getItemCount(Items.BREAD) + ")", inventoryX + INVENTORY_SCALE + itemGap, inventoryY - INVENTORY_SCALE);
        else
          font.draw(batch, formatTime(boostTime), inventoryX + INVENTORY_SCALE + itemGap, inventoryY - INVENTORY_SCALE);
      }

      if (session.getInventory().getItemCount(Items.SAFETYAPP) > 0) {
        batch.draw(safetyAppItemTexture, inventoryX + INVENTORY_SCALE + 3*itemGap, inventoryY + INVENTORY_SCALE, itemSize, itemSize);
        if (session.getSafetyApp().secondsLeftToRecharge()<=0) {
          font.draw(batch, "4 (x" + session.getInventory().getItemCount(Items.SAFETYAPP) + ")", inventoryX + INVENTORY_SCALE + 3*itemGap, inventoryY - INVENTORY_SCALE);
        } else {
          font.draw(batch, formatTime(session.getSafetyApp().secondsLeftToRecharge()), inventoryX + INVENTORY_SCALE+3*itemGap, inventoryY - INVENTORY_SCALE);
        }
      }

      if (session.getInventory().getItemCount(Items.LANYARD) > 0) {
        batch.draw(lanyardItemTexture, inventoryX + INVENTORY_SCALE + 5*itemGap, inventoryY + INVENTORY_SCALE, itemSize, itemSize);
        font.draw(batch, "6 (x" + session.getInventory().getItemCount(Items.LANYARD) + ")", inventoryX + INVENTORY_SCALE + 5*itemGap, inventoryY - INVENTORY_SCALE);
      }

      if (session.getInventory().getItemCount(Items.SPINACH) > 0) {
        batch.draw(spinachItemTexture, inventoryX + INVENTORY_SCALE + 2*itemGap, inventoryY + INVENTORY_SCALE, itemSize, itemSize);
        font.draw(batch, "3 (x" + session.getInventory().getItemCount(Items.SPINACH) + ")", inventoryX + INVENTORY_SCALE + 2*itemGap, inventoryY - INVENTORY_SCALE);
      }

      if (session.getInventory().getItemCount(Items.WETFLOORSIGN) > 0) {
        batch.draw(wetFloorSignItemTexture, inventoryX + INVENTORY_SCALE + 6*itemGap, inventoryY + INVENTORY_SCALE, itemSize, itemSize);
        font.draw(batch, "7 (x" + session.getInventory().getItemCount(Items.WETFLOORSIGN) + ")", inventoryX + INVENTORY_SCALE + 6*itemGap, inventoryY - INVENTORY_SCALE);
      }

      batch.draw(eggItemTexture, inventoryX + INVENTORY_SCALE + 4*itemGap, inventoryY + INVENTORY_SCALE, itemSize, itemSize);
      font.draw(batch, "5 (x" + session.getInventory().getItemCount(Items.EGGLAUNCHER) + ")", inventoryX + INVENTORY_SCALE + 4*itemGap, inventoryY - INVENTORY_SCALE);
    }
  }

  /**
   * Draw a translucent rectangle behind the HUD during certain states to dim the background
   */
  public void drawBackground(Matrix4 projectionMatrix, float width, float height) {
    switch (session.getState()) {
      case READY, PAUSED, HELP, ACHIEVEMENTS -> {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(projectionMatrix);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.75f);
        shapeRenderer.rect(0, 0, width, height);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
      }
      default -> {
      }
    }
    if (session.getNightActive()) {
      Gdx.gl.glEnable(GL20.GL_BLEND);
      shapeRenderer.setProjectionMatrix(projectionMatrix);
      shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
      shapeRenderer.setColor(0f, 0f, 0f, 0.75f);
      shapeRenderer.rect(0, 0, width, height);
      shapeRenderer.end();
      Gdx.gl.glDisable(GL20.GL_BLEND);
    }
  }

  public void dispose() {
    inventoryTexture.dispose();
    coffeeItemTexture.dispose();
    breadItemTexture.dispose();
    lanyardItemTexture.dispose();
    spinachItemTexture.dispose();
    eggItemTexture.dispose();
    shapeRenderer.dispose();
  }

  /**
   * Formats seconds as m:ss.
   */
  static String formatTime(double seconds) {
    int whole = (int) Math.ceil(seconds);
    return String.format(Locale.ROOT, "%d:%02d", whole / 60, whole % 60);
  }

  private void compareAchievements() {
    List<Boolean> local = session.getLocalAchievements();
    List<Boolean> global = session.getGlobalAchievements();
    for (int i = 0; i < local.size(); i++) {
      if (local.get(i) == true || global.get(i) == true) {
        achievements.add(true);
      } else {
        achievements.add(false);
      }
    }
  }

  private String getAchievedString(boolean bool) {
    if (bool == true) {
      return "Completed";
    } else {
      return "Not Completed";
    }
  }

  private String achievementRedactor(boolean bool, int id) {
    if (bool == true) {
      switch (id) {
        case 13:
          return "Try to use the egg launcher five times without ammo";
        case 14:
          return "Don't take damage during the airstrike event, but have a goose take damage";
        case 15:
          return "Use three items within five seconds with one health remaining";
        case 16:
          return "Use the coffee item before the first wave of geese arrives";
        case 20:
          return "Accidentally hit the duck with the airstrike event";
        case 21:
          return "Fail the check-in code";
        case 24:
          return "Lose within one minute";
        case 25:
          return "Stay in the snow event for a minute longer than intended";
        default:
          return "[REDACTED]";
      }
    } else {
      return "[REDACTED]";
    }
  }
}
