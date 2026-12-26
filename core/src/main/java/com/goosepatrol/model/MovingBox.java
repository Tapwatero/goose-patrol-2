package com.goosepatrol.model;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import java.util.function.BiFunction;

final class MovingBox {
  /** The box in map pixels, with its bottom-left corner at (x, y). */
  private final Rectangle bounds;

  MovingBox(float x, float y, float width, float height) {
    bounds = new Rectangle(x, y, width, height);
  }

  // Moves across, stopping at the map's walls (solids and deep water).
  boolean moveX(float dx, CampusMap map, boolean isSnow) {
    return moveX(dx, map, map::wallOverlapping, isSnow);
  }

  // Moves across, keeping the box inside the map and out of walls. True means the move was cut short.
  boolean moveX(float dx, CampusMap map, BiFunction<Rectangle, Boolean, Rectangle> wallAt, boolean isSnow) {
    if (dx == 0) {
      return false;
    }
    float oldX = bounds.x;
    float wantedX = oldX + dx;
    bounds.x = MathUtils.clamp(wantedX, 0, map.getWidth() - bounds.width);
    Rectangle wall = wallAt.apply(bounds, isSnow);
    if (wall != null) {
      bounds.x = dx > 0 ? wall.x - bounds.width : wall.x + wall.width; // right against the wall's near side
      if (wallAt.apply(bounds, isSnow) != null) {
        bounds.x = oldX; 
      }
    }
    return bounds.x != wantedX;
  }

  // Moves up or down, the same way as moveX.
  boolean moveY(float dy, CampusMap map, boolean isSnow) {
    return moveY(dy, map, map::wallOverlapping, isSnow);
  }

  // Moves up or down, the same way as moveX.
  boolean moveY(float dy, CampusMap map, BiFunction<Rectangle, Boolean, Rectangle> wallAt, boolean isSnow) {
    if (dy == 0) {
      return false;
    }
    float oldY = bounds.y;
    float wantedY = oldY + dy;
    bounds.y = MathUtils.clamp(wantedY, 0, map.getHeight() - bounds.height);
    Rectangle wall = wallAt.apply(bounds, isSnow);
    if (wall != null) {
      bounds.y = dy > 0 ? wall.y - bounds.height : wall.y + wall.height;
      if (wallAt.apply(bounds, isSnow) != null) {
        bounds.y = oldY;
      }
    }
    return bounds.y != wantedY;
  }

  // The box itself, not a copy, so Player hands out copies.
  Rectangle getBounds() {
    return bounds;
  }
}
