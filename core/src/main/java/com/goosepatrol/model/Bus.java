package com.goosepatrol.model;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;

/** A bus that chases the student within a certain radius, deposits its load of geese and then leaves. */
public class Bus {

  /** What the bus is doing. */
  public enum State {
    ENTERING,
    DEPOSITING,
    EXITING,
    GONE
  }

  /** The width of the bus's box, in map pixels. Twice the height.*/
  public static final float WIDTH = 32;

  /** The height of the bus's box, in map pixels. */
  public static final float HEIGHT = 16;

  private final GooseSpawner spawner;

  /** Seconds between depositing each goose. */
  private float cooldownSeconds = 0;
  private int geeseToSpawn = GameConfig.BUS_DEPOSIT_LOAD;

  /** The bus's collision box, in map pixels, which moves and stops at walls and deep water. */
  private final MovingBox body;

  private State state = State.ENTERING;

  private final Vector2 velocity = new Vector2();
  private final Vector2 direction = new Vector2();
  private Facing facing = Facing.RIGHT;

  /** Flags for sound effects */
  private boolean busDepositing = false;
  private boolean busExiting = false;

  /** Makes a bus standing at a point, facing right. */
  public Bus(Vector2 centre, GooseSpawner passedSpawner) {
    body = new MovingBox(centre.x - WIDTH / 2, centre.y - HEIGHT / 2, WIDTH, HEIGHT);
    spawner = passedSpawner;
  }

  /** Moves the bus one frame. It drives within the target's range, deposits its load, then leaves. */
  public void update(Vector2 target, float delta, CampusMap map, List<Goose> geese) {
    Rectangle box = body.getBounds();
    switch (state) {
        case ENTERING:
            direction.set(target).sub(box.x + WIDTH / 2, box.y + HEIGHT / 2);
            if (direction.len() < GameConfig.BUS_DEPOSIT_RADIUS) {
                velocity.setZero(); // already within the target radius
                state = State.DEPOSITING;
                busDepositing = true;
                return;
            }
            direction.nor();
            facing = facingFor(direction, facing);
            velocity.set(direction).scl(GameConfig.BUS_VELOCITY);

            // Each axis separately, so a goose blocked across can still slide up or down.
            // A dummy boolean is passed through the lambda to allow the BiFunction in MovingBox, and thus the snow event, to work.
            if (body.moveX(velocity.x * delta, map, map::wallOverlapping, false)) {
                velocity.x = 0;
            }
            if (body.moveY(velocity.y * delta, map, map::wallOverlapping, false)) {
                velocity.y = 0;
            }
            return;
        case DEPOSITING:
            if (cooldownSeconds == 0) {
                Vector2 spawnPoint = new Vector2();
                Goose goose = spawner.spawnSingle(box.getCenter(spawnPoint));
                goose.setBus();
                geese.add(goose);
                geeseToSpawn -= 1;
            }
            cooldownSeconds += delta;
            if (cooldownSeconds >= GameConfig.BUS_DEPOSIT_SPEED) {
                cooldownSeconds = 0;
            }
            if (geeseToSpawn == 0) {
                state = State.EXITING;
                busExiting = true;
            }
            return;
        case EXITING:
            direction.set(target).sub(box.x + WIDTH / 2, box.y + HEIGHT / 2);
            if (direction.len() > GameConfig.BUS_EXIT_RADIUS) {
                state = State.GONE;
                return;
            }
            direction.nor();
            facing = facingFor(direction, facing);
            velocity.set(direction).scl(GameConfig.BUS_VELOCITY);

            // Each axis separately, so a goose blocked across can still slide up or down. It is minused, so it moves away from the target
            // A dummy boolean is passed through the lambda to allow the BiFunction in MovingBox, and thus the snow event, to work.
            if (body.moveX(-velocity.x * delta, map, map::wallOverlapping, false)) {
                velocity.x = 0;
            }
            if (body.moveY(-velocity.y * delta, map, map::wallOverlapping, false)) {
                velocity.y = 0;
            }
            return;
        case GONE:
            return;
    }
  }
  
  // Faces the way the bus moves across, keeping the old facing when it moves straight up or down.
  private static Facing facingFor(Vector2 direction, Facing current) {
    if (direction.x > 0) {
      return Facing.RIGHT;
    }
    if (direction.x < 0) {
      return Facing.LEFT;
    }
    return current;
  }

  public State getState() {
    return state;
  }

  public Rectangle getBounds() {
    return new Rectangle(body.getBounds());
  }

  public Vector2 getVelocity() {
    return new Vector2(velocity);
  }

  public Facing getFacing() {
    return facing;
  }

  public boolean checkDepositingFlag() {
    if (busDepositing) {
        busDepositing = false;
        return true;
    }
    return false;
  }

  public boolean checkExitingFlag() {
    if (busExiting) {
        busExiting = false;
        return true;
    }
    return false;
  }
}
