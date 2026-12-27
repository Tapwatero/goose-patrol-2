package com.goosepatrol.model;

import java.util.Random;

import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;

/**
 * GooseMan movement (FR_BOSS),
 * The Goose Man will move at the same velocity as other geese towards a random point on the map.
 */
public class GooseMan implements Feedable{

  public enum State {
    RUNNING,
    DEFEATED
  }

  /** The width of the goose man's box, in map pixels. */
  public static final float WIDTH = 12;

  /** The height of the goose man's box, in map pixels. */
  public static final float HEIGHT = 12;

  /** The goose man's collision box, in map pixels, which moves and stops at walls. */
  private final MovingBox body;

  /** Pieces of bread eaten so far. */
  private int fullness;

  private State state = State.RUNNING;
  
  /** The point the goose man is walking to, in map pixels. */
  private final Vector2 target = new Vector2();
  private final Random random;

  /** Modifiers added when spinach is used on a goose. Set to 1 by default. */
  private int spinachHealthModifier = 1;
  private float spinachSpeedModifier = 1f;

  /** Indicates if the goose has been fed spinach. */
  private boolean isSpinach = false;
  
  private final Vector2 velocity = new Vector2();
  private final Vector2 direction = new Vector2();
  private Facing facing = Facing.RIGHT;

  /**
   * Makes the goose man, standing still and facing right.
   * 
   * @param centre the centre of the goose man's starting place, such as one of the map's goose spawns
   */
  public GooseMan(Vector2 centre, CampusMap map, Random random){
    body = new MovingBox(centre.x - WIDTH / 2, centre.y - HEIGHT / 2, WIDTH, HEIGHT);
    this.random = random;
    pickTarget(map, false);
  }

  /**
   * Moves the goose man by one frame. The goose man turns to face the target point, then walks towards it at
   * {@link GameConfig#GOOSE_VELOCITY}, moves across and up, stopping at the map's edges and at walls.
   */
  public void update(float delta, CampusMap map, boolean isSnow, List<WetFloorSign> signs) {
    if (state == State.DEFEATED) {
      velocity.x = 0;
      velocity.y = 0;
      return;
    }

    Rectangle box = body.getBounds();
    direction.set(target).sub(box.x + WIDTH / 2, box.y + HEIGHT / 2);
    if (direction.len2() < 1) {
      velocity.setZero();
      pickTarget(map, isSnow);
      return;
    }
    direction.nor();
    facing = facingFor(direction, facing);

    float goose_velocity = GameConfig.GOOSE_VELOCITY;
    goose_velocity *= spinachSpeedModifier;
    for (int i = 0; i < signs.size(); i++) {
      Circle signCircle = new Circle(signs.get(i).getPosition(), GameConfig.WETFLOOR_RADIUS);
      Vector2 goose_position = new Vector2();
      body.getBounds().getCenter(goose_position);
      if (signCircle.contains(goose_position)) {
        goose_velocity *= GameConfig.WETFLOOR_SLOWMULTIPLIER;
        break;
      }
    }
    velocity.set(direction).scl(goose_velocity);

    if (body.moveX(velocity.x * delta, map, map::wallOverlapping, isSnow)) {
      velocity.x = 0;
    }
    if (body.moveY(velocity.y * delta, map, map::wallOverlapping, isSnow)) {
      velocity.y = 0;
    }
    if (velocity.x == 0 || velocity.y == 0) {
      pickTarget(map, isSnow); 	// stuck against a wall, so give up on this point
    }
}

  // Faces the way the goose man walks across, keeping the old facing when it walks straight up or down.
  private static Facing facingFor(Vector2 direction, Facing current) {
    if (direction.x > 0) {
      return Facing.RIGHT;
    }
      if (direction.x < 0) {
        return Facing.LEFT;
      }
      return current;
    }

  private void pickTarget(CampusMap map, boolean isSnow) {
    Rectangle spot = new Rectangle(0, 0, WIDTH, HEIGHT);
    do {
      spot.setPosition(random.nextFloat() * (map.getWidth() - WIDTH),
          random.nextFloat() * (map.getHeight() - HEIGHT));
    } while (map.wallOverlapping(spot, isSnow) != null);
    spot.getCenter(target);
  }

  /** Feeds the goose man one piece, and returns true if that filled it, so it flies away (FR_FULLNESS). */
  public boolean feed() {
    if (state != State.RUNNING) {
      return false;
    }
    fullness ++;
    if (!isFull()) {
      return false;
    }
    state = State.DEFEATED;
    return true;
  }

  /** Superpowers gooseman, increasing his health and speed but in return rewards much more points on defeat. */
  public void feedSpinach() {
    spinachHealthModifier = GameConfig.SPINACH_HEALTH_MODIFIER;
    spinachSpeedModifier = GameConfig.SPINACH_SPEED_MODIFIER;
    isSpinach = true;
  }

  /** Shouldn't be called. */
  public boolean feedMax() {
    if (state != State.RUNNING) {
      return false;
    }
    fullness = (GameConfig.GOOSE_FULLNESS*spinachHealthModifier);
    state = State.DEFEATED;
    return true;
  }

  /** Whether the goose has eaten all the bread it can (FR_FULLNESS). */
  public boolean isFull() {
    return fullness >= (GameConfig.GOOSE_MAN_FULLNESS*spinachHealthModifier);
  }

  /** If the Goose Man is still running, so he can eat (FR_BOSS). */
  @Override
  public boolean canEat() {
    return state == State.RUNNING;
  }

  @Override
  public int getMaxFullness() {
    return (GameConfig.GOOSE_MAN_FULLNESS*spinachHealthModifier);
  }

  public int getFullness() {
    return fullness;
  }

  public State getState() {
    return state;
  }

  /**
   * Returns the goose man's box.
   *
   * @return a copy of the box, in map pixels
   */
  public Rectangle getBounds() {
    return new Rectangle(body.getBounds());
  }


  public Vector2 getVelocity() {
    return new Vector2(velocity);
  }

  public Facing getFacing() {
    return facing;
  }

  public boolean isSpinach() {
    return isSpinach;
  }

  public int scoreMultiplier() {
    if (isSpinach) {
      return GameConfig.SPINACH_SCORE_MODIFIER;
    } else {
      return 1;
    }
  }

  public GooseKind getKind() {
    return null;
  }

}