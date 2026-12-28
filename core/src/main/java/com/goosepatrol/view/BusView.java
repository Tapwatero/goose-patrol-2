package com.goosepatrol.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.goosepatrol.model.GameConfig;
import com.goosepatrol.model.GameSession;
import com.goosepatrol.model.Facing;
import com.goosepatrol.model.Bus;

public class BusView {

  /** The size of one frame in the goose sheets, in pixels. */
  private static final int FRAME_WIDTH = 92;
  private static final int FRAME_HEIGHT = 42;

  private final GameSession session;
  private final Texture busPicture = new Texture("events/U2Bus.png");

  /** Makes the view for one run. */
  public BusView(GameSession session) {
    this.session = session;
  }

  /** Draws the bus, after the geese so they are on top. */
  public void draw(SpriteBatch batch, OrthographicCamera cam) {
    Bus bus = session.getBus();
    if (bus == null || bus.getState() == Bus.State.GONE) {
      return;
    }

    batch.setProjectionMatrix(cam.combined);
    batch.begin();
    if (session.getNightActive()) {
      if (session.checkNightRenderBus(bus)) {
        drawBus(batch, bus);
      }
    } else {
      drawBus(batch, bus);
    }
    batch.end();
  }

  // The bus frame, mirrored when it faces left.
  private void drawBus(SpriteBatch batch, Bus bus) {
    Rectangle box = bus.getBounds();
    float scale = GameConfig.MAP_SCALE;
    float left = (box.x + box.width / 2 - FRAME_WIDTH / 2f) * scale;
    float bottom = box.y * scale;
    float width = FRAME_WIDTH * scale;
    float height = FRAME_HEIGHT * scale;
    if (bus.getFacing() == Facing.LEFT) {
      batch.draw(busPicture, left + width, bottom, -width, height); // a negative width draws the frame mirrored
    } else {
      batch.draw(busPicture, left, bottom, width, height);
    }
  }

  /** Frees the bus texture. */
  public void dispose() {
    busPicture.dispose();
  }
}
