
package com.goosepatrol.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class ItemsTest {

  private static final float FRAME = 1f / 60;
  private static final Vector2 START = new Vector2(500, 500);
  private static final CampusMap OPEN_GROUND = new CampusMap(1000, 1000, List.of(), START);

  private static void hold(WetFloorSign wetFloorSign, float x, float y, float seconds) {
    int frames = Math.round(seconds * 60);
    for (int i = 0; i < frames; i++) {
      wetFloorSign.update(seconds);
    }
  }

  @Test
  @Tag("FR_")
  void signCleansUpCorrectly() {
    WetFloorSign testSign= new WetFloorSign();
    hold(testSign, 1, 0, 11);

    assertEquals(testSign.active,false);
  }
}


