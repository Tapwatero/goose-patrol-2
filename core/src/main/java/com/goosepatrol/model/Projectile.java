package com.goosepatrol.model;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** A projectile flying to a goose. It follows the goose, so it can't miss. Each projectile will have a different effect.*/
public class Projectile {
/** The middle of the projectile, in map pixels. */
  private final Vector2 middle;
  private final Feedable target;
  private final Vector2 way = new Vector2();
  private final ProjectileType type;
  private boolean gone;

  /** Throws a projectile from a point, in map pixels, at a goose. */
  public Projectile(Vector2 from, Feedable target, ProjectileType type) {
    this.middle = new Vector2(from);
    this.target = target;
    this.type = type;
  }

  /** Moves the projectile one frame, and returns true when it reaches its goose. */
  public boolean update(float delta) {
    if (gone) {
      return false;
    }
    if (!target.canEat()) {
      gone = true; // the goose is already full and flying off, so nobody eats this piece
      return false;
    }
    Rectangle box = target.getBounds();
    way.set(box.x + box.width / 2, box.y + box.height / 2).sub(middle);
    float distance = way.len();
    float step = GameConfig.PROJECTILE_SPEED * delta;
    if (distance <= step) {
      middle.add(way);
      gone = true;
      return true;
    }
    middle.mulAdd(way, step / distance);
    return false;
  }

  public Feedable getTarget() {
    return target;
  }

  public boolean isGone() {
    return gone;
  }

  public Vector2 getMiddle() {
    return new Vector2(middle);
  }

  public ProjectileType getProjectileType() {
    return type;
  }
}
