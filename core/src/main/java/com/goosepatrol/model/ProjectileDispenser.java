package com.goosepatrol.model;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;
import java.util.ArrayList;

/** Throws a projectile by itself at the nearest hungry goose goose or Goose Man in range. */
public class ProjectileDispenser {
  /** Seconds until the next bread throw; 0 means ready. */
  private float secondsToReady;
  private float dispenseBoostSeconds;
  private float dispenseBoostFactor;
  private int throwsWhileGooseManNear;

  /** Throws a bread piece if it is ready and a goose is in range, and returns it, or null (FR_BREAD). */
  public Projectile update(float delta, Rectangle student, List<Goose> geese, GooseMan gooseMan, List<Projectile> projectiles, boolean isNight) {
    dispenseBoostSeconds = Math.max(0, dispenseBoostSeconds - delta);
    secondsToReady = Math.max(0, secondsToReady - delta);
    if (secondsToReady > 0) {
        return null;
    }

    Vector2 from = student.getCenter(new Vector2());
    Feedable target = pickTarget(from, geese, gooseMan, projectiles, ProjectileType.BREAD, isNight);

    if (target == null) {
      return null;
    }
    secondsToReady = GameConfig.BREAD_GAP_SECONDS;
    if (dispenseBoostSeconds > 0) {
        secondsToReady /= dispenseBoostFactor;
    }
    return new Projectile(from, target, ProjectileType.BREAD);
  }

    /** Throws a non bread projectile if it is ready and a goose is in range, and returns it, or null. */
  public Projectile update(Rectangle student, List<Goose> geese, GooseMan gooseMan, List<Projectile> projectiles, ProjectileType type, boolean isNight) {
    Vector2 from = student.getCenter(new Vector2());
    Feedable target = pickTarget(from, geese, gooseMan, projectiles, type, isNight);

    if (target == null) {
      return null;
    }
    return new Projectile(from, target, type);
  }

// If the Goose Man is in range and hungry, the last throw of each bread round goes to the nearest hungry goose and
  // the rest go to him (FR_BOSS). Otherwise the nearest hungry goose gets it. For all other items, target the nearest feedable.
  private Feedable pickTarget(Vector2 from, List<Goose> geese, GooseMan gooseMan, List<Projectile> projectiles, ProjectileType type, boolean isNight) {
    List<Feedable> gooseList = new ArrayList<>();
    for (Goose gooseIterate : geese) {
      gooseList.add(gooseIterate);
    }
    Feedable goose = nearestHungryGoose(from, gooseList, projectiles, type, isNight);
    if (gooseMan == null || !isHungryInRange(from, gooseMan, projectiles, isNight)) {
      return goose;
    }
    if (type == ProjectileType.BREAD) {
        throwsWhileGooseManNear++;
        boolean gooseTurn = throwsWhileGooseManNear % GameConfig.GOOSE_MAN_ROUND_THROWS == 0;
        if (gooseTurn && goose != null) {
            return goose;
        }
    }
    gooseList.add(gooseMan);

    return nearestHungryGoose(from, gooseList, projectiles, type, isNight);
  }

  // The nearest goose in range or gooseman that can eat and that the projectiles on its way won't fill, or null.
  private static Feedable nearestHungryGoose(Vector2 from, List<Feedable> geese, List<Projectile> projectiles, ProjectileType type, Boolean isNight) {
    Feedable nearest = null;
    float nearestDistance2 = Float.MAX_VALUE;
    for (Feedable goose : geese) {
      float distance2 = distance2(from, goose);
      if (isHungryInRange(from, goose, projectiles, isNight) && distance2 < nearestDistance2) {
        nearest = goose;
        nearestDistance2 = distance2;
      }
    }
    return nearest;
  }

  // Whether it can eat, is in range, and won't be filled by the projectiles already on its way.
  private static boolean isHungryInRange(Vector2 from, Feedable target, List<Projectile> projectiles, boolean isNight) {
    float range;
    if (isNight) {
      range = GameConfig.NIGHT_RADIUS;
    } else {
      range = GameConfig.PROJECTILE_RANGE;
    }
    boolean hungry = target.getFullness() + piecesOnTheWay(target, projectiles) < target.getMaxFullness();
    boolean inRange = distance2(from, target) <= range * range;
    return target.canEat() && hungry && inRange;
  }

    // The squared distance to the middle of its box, which skips the square root.
  private static float distance2(Vector2 from, Feedable target) {
    Rectangle box = target.getBounds();
    return from.dst2(box.x + box.width / 2, box.y + box.height / 2);
  }

// How many pieces are flying to this target.
  private static int piecesOnTheWay(Feedable target, List<Projectile> projectiles) {
    int count = 0;
    for (Projectile piece : projectiles) {
      if (piece.getTarget() == target && !piece.isGone()) {
        if (piece.getProjectileType() == ProjectileType.BREAD || piece.getProjectileType() == ProjectileType.EGG) {
            count++;
        }
      }
    }
    return count;
  }

  public void dispenseBoost(float factor, float seconds) {
    dispenseBoostSeconds = seconds;
    dispenseBoostFactor = factor;
    secondsToReady /= factor;
  }

  public float getDispenseBoostSecondsRemaining() {
    return dispenseBoostSeconds;
  }
}
