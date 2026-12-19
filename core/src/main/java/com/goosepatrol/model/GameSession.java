package com.goosepatrol.model;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * One run of the game, from the start prompt to the end screen.
 */
public class GameSession {

  private final GameClock clock;
  private final CampusMap map;
  private final Player player;
  private final SoundSystem sound;
  private final SaveManager save;

  private final Inventory inventory = new Inventory(3, 3, 1, 1);

  /** Null until enough geese have been fed (FR_BOSS). */
  private GooseMan gooseMan;
  private Boolean gooseManDefeated = false;

  /** Brings the geese in waves (FR_SPAWN) null means no geese, as in most tests. */
  private final GooseSpawner spawner;

  private final ProjectileDispenser dispenser = new ProjectileDispenser();
  private final List<Goose> geese = new ArrayList<>();
  private final List<Projectile> projectiles = new ArrayList<>();
  private final List<ItemPickup> itemPickups;
  private final List<WetFloorSign> wetFloorSigns = new ArrayList<>();
  private final SafetyApp safetyApp;
  private final List<EventHandler> eventHandler;
  private final List<Circle> yolks = new ArrayList<>();
  private final Random random = new Random();

  // Every run opens waiting for the start key (FR_PAUSE).
  private RunState state = RunState.READY;
  private EndCondition endCondition;

  // The held movement keys, each -1, 0 or 1, set every frame by the input handler (FR_MOVE).
  private int moveX;
  private int moveY;

  // Ensures footstep sounds are not called every frame
  private float footstepTimer;

  /** How many geese have been filled this run. */
  private int geeseFed;
  private int itemsUsed;
  private int eventsTriggered;
  private int score;

  //Given before session starts
  private String name = "";

  private String announcementMessage;
  private double announcementTime;

  private String checkInMessage;
  private double checkInMessageTime;

  private boolean nightActive=false;
  private float nightDuration=0.0f;

  // Local achievements (They are duplicated so as to prevent overwriting true achievements when not achieved in the current run)
  private boolean untouchable = false; //TODO: Implement
  private boolean eggsinonebasket = false; //TODO: Implement
  private boolean tourofcampus = false; //TODO: Implement
  private boolean bestthingsince = false; //TODO: Implement
  private boolean sittingducks = false; //TODO: Implement
  private boolean goodforthegoose = false; //TODO: Implement
  private boolean goodforthegander = false; //TODO: Implement
  private boolean scrambledeggs = false; //TODO: Implement
  private boolean devilledeggs = false; //TODO: Implement
  private boolean bornandbread = false; //TODO: Implement
  private boolean sliphazard = false; //TODO: Implement
  private boolean resourceful = false; //TODO: Implement
  private boolean eventful = false; //TODO: Implement
  private boolean thebeautyofit = false; //TODO: Implement
  private boolean genevasuggestion = false; //TODO: Implement
  private boolean projecthailmary = false; //TODO: Implement
  private boolean arrhythmiaaddict = false; //TODO: Implement
  private boolean popeye = false; //TODO: Implement
  private boolean anatidaephobia = false; //TODO: Implement
  private boolean lethargic = false; //TODO: Implement
  private boolean duckandcover = false; //TODO: Implement
  private boolean beentherebuddy = false; //TODO: Implement
  private boolean elusivetarget = false; //TODO: Implement
  private boolean havingagander = false; //TODO: Implement
  private boolean martyr = false; //TODO: Implement
  private boolean bachelor = false; //TODO: Implement
  private boolean master = false; //TODO: Implement
  private boolean doctor = false; //TODO: Implement

  /** The top 5 scores, filled with blank entries if less than 5 scores exist. */
  private List<List<String>> top5;

  /** The page currently accessed by the help or achievement menu */
  private int page;

  /** The max page count of each traversable menu */
  private int maxPageHelp = 2;
  private int maxPageAchievements = 2;

  /** Makes a run with no geese that waits for the start key, for tests. */
  public GameSession(GameClock clock, CampusMap map, Player player) {
    this(clock, map, player, null, null, null);
  }

  /** Makes a run that waits for the start key. The game builds runs with GameSetup#newSession(CampusMap). */
  public GameSession(GameClock clock, CampusMap map, Player player, GooseSpawner spawner, SoundSystem sound, SaveManager save) {
    this.clock = clock;
    this.map = map;
    this.player = player;
    this.spawner = spawner;
    this.sound = sound;
    this.save = save;
    this.itemPickups = ItemPickup.fromMap(map);
    this.eventHandler = EventHandler.addEvents(map);
    this.safetyApp=new SafetyApp(this);
  }

  /**
   * Starts the run READY becomes PLAYING (FR_PAUSE). In any other state it does nothing.
   */
  public void start() {
    if (state == RunState.READY) {
      if (sound != null) {
        sound.playMusic();
      }
      state = RunState.PLAYING;
    }
  }

  /**
   * Pauses or resumes the run PLAYING becomes PAUSED, and PAUSED becomes PLAYING (FR_PAUSE). 
   */
  public void togglePause() {
    if (state == RunState.PLAYING || state == RunState.HELP || state == RunState.ACHIEVEMENTS) {
      state = RunState.PAUSED;
      if (sound != null) {
        sound.pauseMusic();
      }
    } else if (state == RunState.PAUSED) {
      state = RunState.PLAYING;
      if (sound != null) {
        sound.resumeMusic();
      }
    }
  }

  /**
   * Transitions to a Help screen. Can be accessed from PLAYING, PAUSED or ACHIEVEMENTS. 
   */
  public void toggleHelp() {
    if (state == RunState.PLAYING || state == RunState.PAUSED || state == RunState.ACHIEVEMENTS) {
      state = RunState.HELP;
      page = 1;
      if (sound != null) {
        sound.pauseMusic();
      }
    } else if (state == RunState.HELP) {
      state = RunState.PLAYING;
      if (sound != null) {
        sound.resumeMusic();
      }
    }
  }

  /**
   * Transitions to a screen showing the Achievements and their requirements. Can be accessed from PLAYING, PAUSED or HELP. 
   */
  public void toggleAchievements() {
    if (state == RunState.PLAYING || state == RunState.PAUSED || state == RunState.HELP) {
      state = RunState.ACHIEVEMENTS;
      page = 1;
      if (sound != null) {
        sound.pauseMusic();
      }
    } else if (state == RunState.ACHIEVEMENTS) {
      state = RunState.PLAYING;
      if (sound != null) {
        sound.resumeMusic();
      }
    }
  }

  public void traverseRight() {
    if (page != maxPageHelp && state == RunState.HELP || page != maxPageAchievements && state == RunState.ACHIEVEMENTS) {
      page +=1;
    }
  }

  public void traverseLeft() {
    if (page != 1) {
      page -=1;
    }
  }

  /**
   * Pauses the run when PLAYING, becomes PLAYING if PAUSED, HELP or ACHIEVEMENTS. 
   */
  public void escape() {
    if (state == RunState.PLAYING) {
      state = RunState.PAUSED;
      if (sound != null) {
        sound.pauseMusic();
      }
    } else if (state == RunState.PAUSED || state == RunState.HELP || state == RunState.ACHIEVEMENTS) {
      state = RunState.PLAYING;
      if (sound != null) {
        sound.resumeMusic();
      }
    }
  }

  /**
   * Moves the run on by one frame. Only a PLAYING run changes the clock counts down, the run ends when the
   * time is up (FR_TIMER), and otherwise the student, the geese and the bread move (FR_MOVE, FR_SPAWN, FR_BREAD).
   */
  public void update(float delta) {
    if (state != RunState.PLAYING) {
      return; 
    }
    float frame = Math.min(delta, GameConfig.MAX_FRAME_SECONDS);
    clock.tick(frame);

    if (announcementTime > 0) {
      announcementTime -= frame;
    }
    if (checkInMessageTime > 0) {
      checkInMessageTime -= frame;
    } else if(safetyApp.getCodeInputActive()) {
      safetyApp.checkInFailed(this);
    }
    
    if (clock.isUp()) {
      endGame(EndCondition.TIMER);
      return;
    }
    updateSlippyValue();
    player.update(moveX, moveY, frame, map);
    updateFootsteps();
    updateItemPickups();
    updateHiddenEvents();
    updateGeese(frame);
    updateGooseMan(frame);
    throwBread(frame);
    updateProjectile(frame);
    updateWetFloorSigns(delta);
    updateSafetyApp(delta);
    updateNightEvent(delta);
  }

  // Gives the item the player walks into with a story.
  private void updateItemPickups() {
    Rectangle student = player.getBounds();
    for (ItemPickup item : itemPickups) {
      if (item.check(student)) {
        inventory.addItem(item.getReward(), 1);
        if (item.getStory() != null) {
          setHudMessage(item.getStory(), 5);
        }
        if (sound != null) {
          if (item.getReward() != Items.EGGLAUNCHER) {
            sound.playSound(sound.itemAcquire1, 0.75f);
            score += 100;
          } else {
            sound.playSound(sound.itemAcquire2, 0.2f);
            score += 100;
          }
        }
      }
    }
  }

  // Triggers the hidden event the player walks into and displays its story.
  private void updateHiddenEvents() {
    Rectangle student = player.getBounds();
    for (EventHandler event : eventHandler) {
      //setHudMessage(String.valueOf(clock.getTimeLeft()), 5);
      if ((event.check(student) || event.timeCheck(300-((int) clock.getTimeLeft())-1)) && event.getTriggered() == false) {
          event.setTriggered(true);
          triggerEvent(event.getEventCode());
          setHudMessage(event.getStory(), 5);
          eventsTriggered++;
      }
    }
  }

  // Brings in a wave when one is due, moves the geese, and drops the ones that have flown off (FR_SPAWN).
  private void updateGeese(float frame) {
    Rectangle student = player.getBounds();
    if (spawner != null && !gooseManDefeated) {
      if (geese.addAll(spawner.update(frame, student, map, geese)) && sound != null) {
        sound.playSound(sound.gooseHonk1, 0.75f);
      }
    }
    Vector2 target = student.getCenter(new Vector2());
    for (Goose goose : geese) {
      if (gooseManDefeated)
        goose.feedMax();

      goose.update(target, geese, frame, map,wetFloorSigns);

      // Attack the player if the goose is in range
      if (goose.getState() == Goose.State.CHASING) {
        Rectangle gooseBox = goose.getBounds();
        Vector2 gooseCenter = gooseBox.getCenter(new Vector2());

        if (gooseCenter.dst(target) < GameConfig.GOOSE_ATTACK_RANGE) {
          if (sound != null) {
            sound.playSoundRandom(sound.gooseHiss, 0.5f);
          }
          if (player.getShield() == 0) {
            float remainingStamina = player.reduceStamina(GameConfig.GOOSE_ATTACK_POWER);
            if (remainingStamina == 0) {
              endGame(EndCondition.STAMINA);
              return;
            }
          } else {
            player.reduceShield(GameConfig.GOOSE_ATTACK_POWER);
          }
          goose.startCooldown();
        }
      }
    }
    geese.removeIf(goose -> goose.getState() == Goose.State.GONE);
  }

  private void updateGooseMan(float frame) {
    if (gooseMan == null) {
      if (spawner != null && geeseFed >= GameConfig.GOOSE_MAN_AFTER_GEESE) {
        gooseMan = spawner.bringGooseMan(player.getBounds(), map, geese);
        setHudMessage("Goose Man has spawned!\nFeed him and you'll be able to escape!", 5);
      }
      return;
    }
    
    gooseMan.update(frame,map);

    if (gooseMan.getState() == GooseMan.State.DEFEATED) {
      gooseManDefeated = true;
      score += 10000*gooseMan.scoreMultiplier();
      score += ((int) clock.getTimeLeft()) * 500;
      endGame(EndCondition.VICTORY); // TODO: don't end immediately, add a delay or an escape sequence (collect golden egg?)
    }
  }

  // Throws and moves the bread, and feeds the geese; a goose that gets full lays an egg (FR_BREAD, FR_FULLNESS).
  private void throwBread(float frame) {
    Projectile thrown = dispenser.update(frame, player.getBounds(), geese, gooseMan, projectiles);
    if (thrown != null) {
      if (sound != null) {
        sound.playSound(sound.itemThrow1, 0.25f);
      }
      projectiles.add(thrown);
    }
  }

  //Moves the projectiles, and if necessary, feeds the geese; a goose that gets full lays an egg (FR_BREAD, FR_FULLNESS).
  private void updateProjectile(float frame) {
    for (Projectile attack : projectiles) {
      Feedable target = attack.getTarget();
      // A full Goose Man is defeated (FR_BOSS), but he isn't a goose fed and lays no egg.
      if (attack.getProjectileType() == ProjectileType.BREAD) {
        if (attack.update(frame)) {
          if (sound != null) {
            sound.playSound(sound.breadHit1, 0.25f);
          }
          if (target.feed() && target != gooseMan) {
            if (sound != null) {
              sound.playSound(sound.gooseFlap1, 1f);
            }
            geeseFed++;
            score += 100*target.scoreMultiplier();
            Rectangle box = target.getBounds();
            int isWhite = 0;
            if (target.getKind() == GooseKind.WHITE) {
              isWhite = 1;
            }
            if (random.nextFloat() < GameConfig.EGG_SPAWN_CHANCE) {
              ItemPickup.addEgg(itemPickups, box, Items.EGGLAUNCHER, isWhite);
            }
          }
        }
      } else if (attack.getProjectileType() == ProjectileType.SPINACH) {
        if (attack.update(frame)) {
          target.feedSpinach();
          if (sound != null) {
            sound.playSound(sound.spinachHit1, 1f);
          }
          score += 1000;
        }
      } else if (attack.getProjectileType() == ProjectileType.EGG) {
        if (attack.update(frame)) {
          Vector2 middle = attack.getMiddle();
          Circle area = new Circle(middle.x, middle.y, GameConfig.EGG_YOLK_RADIUS);
          yolks.add(area);
          if (sound != null) {
            sound.playSound(sound.eggHit1, 1f);
          }
          for (Goose goose : geese) {
            if (Intersector.overlaps(area, goose.getBounds())) {
              if (goose.feed()) {
                if (sound != null) {
                  sound.playSound(sound.gooseFlap1, 1f);
                }
                geeseFed++;
                score += 100*target.scoreMultiplier();
              }
            }
          }
          if (gooseMan != null && Intersector.overlaps(area, gooseMan.getBounds())) {
            gooseMan.feed();
          }
        }
      }
    }
    projectiles.removeIf(Projectile::isGone);

  }

  private void updateWetFloorSigns(float delta){
    for (int i = 0; i < wetFloorSigns.size(); i++) {   
      wetFloorSigns.get(i).update(delta);
      if (!wetFloorSigns.get(i).active){
        wetFloorSigns.remove(i);
        i=i-1; //decreases loop variable since we removed an element.
      }
    }
  }
  
  private void updateSafetyApp(float delta){
    safetyApp.update(delta);
    boolean inputState = safetyApp.getInputState();
    boolean victoryState = safetyApp.getVictoryState();
    boolean failureState = safetyApp.getFailState();
    if (sound != null) {
      if (inputState == true) {
        sound.playSound(sound.appBeep1, 0.5f);
        safetyApp.setInputState(false);
      } else if (victoryState == true) {
        sound.playSound(sound.appBeep2, 0.5f);
        score += 100;
        safetyApp.setVictoryState(false);
      } else if (failureState == true) {
        sound.playSound(sound.appBeep3, 0.5f);
        score -= 100;
        safetyApp.setFailState(false);
      }
    }
  }

  private void updateSlippyValue() {
    for (int i = yolks.size() - 1; i >= 0; i--) {
      Circle yolk = yolks.get(i);
      if (Intersector.overlaps(yolk, player.getBounds())) {
        player.setSlippyModifier(true);
        yolks.remove(yolk);
        if (sound != null) {
          sound.playSound(sound.eggSlip1, 1f);
        }
        score -= 100;
      }
    }
  }

  /**
   * Sets the direction the player is asking the student to move in (FR_MOVE). The input handler calls this every
   * frame.
   */
  public void setMoveInput(int x, int y) {
    moveX = x;
    moveY = y;
  }

  /**
   * Increments the footstepTimer by 1 (2 if boosted) every frame. Once it breaches a certain threshold, a footstep sound plays.
   * will not play if the player is stationary.
   */
  public void updateFootsteps() {
    Vector2 velocity = player.getVelocity();
    float x = velocity.x;
    float y = velocity.y;
    if (sound != null) {
      footstepTimer += Gdx.graphics.getDeltaTime()*player.getSpeedBoost();
    }
    if ((x != 0 || y != 0) && footstepTimer >= 0.5f && sound != null) {
      sound.playSoundRandom(sound.playerFootstep, 1.0f);
      footstepTimer = 0;
    }
  }

  public void updateNightEvent(float delta){
    if (nightDuration>0.0f) {
            nightDuration=Math.max(0,nightDuration-delta);
    } else if (nightActive) {
      nightActive=false;
      if (sound!= null) {
        sound.switchMusic(SoundSystem.Songs.DEFAULT);
        sound.disposeEventMusic(SoundSystem.Songs.NIGHT);
      }
    }
  }

  public void useItem(Items item) {
    if (inventory.useItem(item)) {
      switch (item) {
        case COFFEE:
          // Give a 2x speed boost, but only if there is no boost currently active
          if (player.getBoostSecondsLeft() == 0) {
            player.boostSpeed(2f, 10f);
            setHudMessage("Drank coffee!\n2x movement speed for 10 seconds!", 5);
            if (sound != null) {
              sound.playSound(sound.coffeeDrink1, 1f);
            }
            itemsUsed++;
            score+=1000;
          } else {
            // If there is already a boost, return the unused coffee to the inventory
            inventory.addItem(Items.COFFEE, 1);
          }
          break;
        case BREAD:
          // Increase dispense rate by 2x for 10 seconds, but only if there is no boost currently active
          if (dispenser.getDispenseBoostSecondsRemaining() == 0) {
            dispenser.dispenseBoost(2f, 10f);
            setHudMessage("Bread dispenser boost!\n2x dispense rate for 10 seconds!", 5);
            itemsUsed++;
            score+=1000;
          } else {
            // If there is already a boost, return the unused bread to the inventory
            inventory.addItem(Items.BREAD, 1);
          }
          break;
        case LANYARD:
          if (player.getShield() == 0) {
            player.addShield();
            setHudMessage("Lanyard equipped!\nGain a second health bar!", 5);
            if (sound != null) {
              sound.playSound(sound.lanyardEquip1, 0.75f);
            }
            itemsUsed++;
            score+=1000;
          } else {
            inventory.addItem(Items.LANYARD, 1);
            setHudMessage("You can only wear one lanyard at a time!", 5);
          }
          break;
        case WETFLOORSIGN:
          //Adds a new wetFloorSign enitity, so adds it to the list of session entities.
          WetFloorSign placedSign = new WetFloorSign();
          Vector2 player_pos=new Vector2();
          player.getBounds().getCenter(player_pos);
          placedSign.place(player_pos);
          wetFloorSigns.add(placedSign);
          setHudMessage("Wet floor sign deployed!\nGeese will slow down near it!", 5);
          if (sound != null) {
            sound.playSound(sound.signPlace1, 0.75f);
          }
          itemsUsed++;
          score+=1000;
          break;
        case SAFETYAPP:
          if (safetyApp.secondsLeftToRecharge() <= 0) {
            safetyApp.checkIn(this);
            itemsUsed++;
          } else {
            if (!safetyApp.hintActive){
              //only display the need recharge message if there's no current hint active, as the player will understand the recharge is the problem and not the current use.
              setHudMessage("Eduroam is down, try again later!", 5);
            }
          }
          break;
        case SPINACH:
          Projectile spinach = dispenser.update(player.getBounds(), geese, gooseMan, projectiles, ProjectileType.SPINACH);
          if (spinach == null) {
            inventory.addItem(Items.SPINACH, 1);
            setHudMessage("There are no geese nearby!", 5);
          } else {
            projectiles.add(spinach);
            if (sound != null) {
              sound.playSound(sound.itemThrow1, 1f);
            }
            setHudMessage("Doubles a goose's health and speed, but rewards x4 points on defeat!", 5);
            itemsUsed++;
          }
          break;
        case EGGLAUNCHER:
          Projectile egg = dispenser.update(player.getBounds(), geese, gooseMan, projectiles, ProjectileType.EGG);
          if (egg == null) {
            inventory.addItem(Items.EGGLAUNCHER, 1);
            setHudMessage("There are no geese nearby!", 5);
          } else {
            projectiles.add(egg);
            if (sound != null) {
              sound.playSound(sound.itemThrow1, 1f);
            }
            setHudMessage("Eggs attack an area, but watch out for slippy floors!", 5);
            itemsUsed++;
          }
          break;
      }
    } else if (item == Items.EGGLAUNCHER) {
        setHudMessage("You don't have any eggs! Geese drop them when fed!", 5);
    }
  }

  public void triggerEvent(Events event) {
    switch (event) {
      case BUS:
        if (sound != null) {
          sound.switchMusic(SoundSystem.Songs.BUS);
        }
        break;
      case DUCK_ESCORT:
        if (sound != null) {
          sound.switchMusic(SoundSystem.Songs.RESCUE);
        }
        break;
      case NIGHT:
        if (sound != null) {
          sound.switchMusic(SoundSystem.Songs.NIGHT);
        }
        nightActive=true;
        nightDuration=GameConfig.NIGHT_DURATION;
        setHudMessage("Night triggered", 5);
        break;
      case ICE:
        if (sound != null) {
          sound.switchMusic(SoundSystem.Songs.SNOW);
        }
        break;
      case AIRSTRIKE:
        if (sound != null) {
          sound.switchMusic(SoundSystem.Songs.STRIKE);
        }
        break;
    }
  }

  private void endGame(EndCondition endCondition) {
    this.endCondition = endCondition;
    if (sound != null) {
      sound.pauseMusic();
    }
    List<Boolean> local = new ArrayList<Boolean>(Arrays.asList(untouchable, eggsinonebasket, tourofcampus, bestthingsince, sittingducks, 
        goodforthegoose, goodforthegander, scrambledeggs, devilledeggs, bornandbread, sliphazard, resourceful, eventful, thebeautyofit, genevasuggestion, 
        projecthailmary, arrhythmiaaddict, popeye, anatidaephobia, lethargic, duckandcover, beentherebuddy, elusivetarget, havingagander, martyr, bachelor, 
        master, doctor));
    if (save != null) {
      save.saveScore(local, name, Integer.toString(score));
      top5 = save.retrieveScore();
    }
    state = RunState.ENDED;
  }

  public void setHudMessage(String message, double displayTime) {
    announcementMessage = message;
    announcementTime = displayTime;
  }

  public String getHudMessage() {
    return announcementMessage;
  }
  
  public double getHudMessageTime() {
    return announcementTime;
  }

  public void setCheckInMessage(String message, double displayTime) {
    checkInMessage = message;
    checkInMessageTime = displayTime;
  }

  public String getCheckInMessage() {
    return checkInMessage;
  }
  
  public double getCheckInMessageTime() {
    return checkInMessageTime;
  }

  public int getMoveX() {
    return moveX;
  }
 
  public int getMoveY() {
    return moveY;
  }

  public RunState getState() {
    return state;
  }

  public double getTimeLeft() {
    return clock.getTimeLeft();
  }

  public Player getPlayer() {
    return player;
  }

  public CampusMap getMap() {
    return map;
  }

  public List<Goose> getGeese() {
    return Collections.unmodifiableList(geese);
  }

  public List<Projectile> getProjectiles() {
    return Collections.unmodifiableList(projectiles);
  }

  public List<ItemPickup> getItemPickups(){
    return Collections.unmodifiableList(itemPickups);
  }

  public List<EventHandler> getEvents(){
    return Collections.unmodifiableList(eventHandler);
  }

  public GooseMan getGooseMan(){
    return gooseMan;
  }

  public int getGeeseFed() {
    return geeseFed;
  }

  public int getItemsUsed() {
    return itemsUsed;
  }

  public int getEventsTriggered() {
    return eventsTriggered;
  }

  public int getScore() {
    return score;
  }

  public Inventory getInventory() {
    return inventory;
  }

  public ProjectileDispenser getDispenser() {
    return dispenser;
  }

  public EndCondition getEndCondition() {
    return endCondition;
  }

  public List<WetFloorSign> getWetFloorSigns() {
    return wetFloorSigns;
  }

  public List<Circle> getYolks() {
    return yolks;
  }

  public SafetyApp getSafetyApp() {
    return safetyApp;
  }

  public Boolean getNightActive() {
    return nightActive;
  }

  public List<List<String>> getTopFive() {
    return top5;
  }

  public String getName() {
    return name;
  }

  public void addNameLetter(char letter) {
    name += letter;
  }

  public void removeNameLetter() {
    if (name != "") {
      name = name.substring(0, name.length() - 1);
    }
  }

  public int getPage() {
    return page;
  }

  public List<Boolean> getLocalAchievements() {
    List<Boolean> local = new ArrayList<Boolean>(Arrays.asList(untouchable, eggsinonebasket, tourofcampus, bestthingsince, sittingducks, goodforthegoose, 
    goodforthegander, scrambledeggs, devilledeggs, bornandbread, sliphazard, resourceful, eventful, thebeautyofit, genevasuggestion, projecthailmary, 
    arrhythmiaaddict, popeye, anatidaephobia, lethargic, duckandcover, beentherebuddy, elusivetarget, havingagander, martyr, bachelor, master, doctor));
    return local;
  }

  public List<Boolean> getGlobalAchievements() {
    return save.getAchievements();
  }
}
