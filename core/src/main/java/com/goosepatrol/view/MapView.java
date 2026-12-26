package com.goosepatrol.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Circle;
import com.goosepatrol.model.GameSession;
import com.goosepatrol.model.ItemPickup;
import com.goosepatrol.model.WetFloorSign;
import com.goosepatrol.model.GameConfig;

/**
 * Renders the CampusMap loaded in the current session
 */
public class MapView {

  private final GameSession session;
  private final OrthogonalTiledMapRenderer mapRenderer;

  private final Texture coffeeItemTexture = new Texture("items/Coffee.png");
  private final Texture breadItemTexture = new Texture("items/Bread.png");
  private final Texture lanyardItemTexture = new Texture("items/Lanyard.png");
  private final Texture wetFloorSignItemTexture =  new Texture("items/WetFloorSign.png");
  private final Texture eggItemTexture = new Texture("items/Egg.png");
  private final Texture eggItemTextureWhite = new Texture("items/White Egg.png");
  private final Texture eggItemTextureYolk = new Texture("items/EggYolk.png");

  public MapView(GameSession session, TiledMap tiledMap) {
    this.session = session;
    mapRenderer = new OrthogonalTiledMapRenderer(tiledMap, GameConfig.MAP_SCALE);
  }

  /**
   * Draws the map. Called in render function of GameScreen.
   */
  public void drawMap(OrthographicCamera cam) {
    constrainCamera(cam);
    mapRenderer.setView(cam);
    mapRenderer.render();
  }
  /**
   * Draws item pickup icons, placed items and egg yolks on the map. Called in GameScreen render()
   *
   */
  public void drawItems(SpriteBatch batch, OrthographicCamera cam) {
    batch.setProjectionMatrix(cam.combined);
    batch.begin();
    for (ItemPickup item : session.getItemPickups()) {
      if (!item.getTrigger().hasBeenMet()) {
          Texture pickup_texture;
          switch (item.getReward()) {
            case BREAD:
              pickup_texture=breadItemTexture;
              break;
            case COFFEE:
              pickup_texture=coffeeItemTexture;
              break;
            case LANYARD:
              pickup_texture=lanyardItemTexture;
              break;
            case WETFLOORSIGN:
              pickup_texture=wetFloorSignItemTexture;
              break;
            case EGGLAUNCHER:
              if (item.getVariant() == 0) {
                pickup_texture = eggItemTexture;
              } else {
                pickup_texture = eggItemTextureWhite;
              }
              break;
            default:
              pickup_texture=coffeeItemTexture;
              break;
          }
          if (session.getNightActive()) {
            if (session.checkNightRenderItem(item)) {
              drawCentred(batch, pickup_texture, item.getTrigger().getSpawnX(), item.getTrigger().getSpawnY());
            }
          } else {
            drawCentred(batch, pickup_texture, item.getTrigger().getSpawnX(), item.getTrigger().getSpawnY());
          }
      }
    }
    for (WetFloorSign sign : session.getWetFloorSigns()) {
      drawCentred(batch, wetFloorSignItemTexture, sign.getPosition().x, sign.getPosition().y);
    }
    for (Circle yolk : session.getYolks()) {
      drawCentred(batch, eggItemTextureYolk, yolk.x, yolk.y);
    }
    batch.end();
  }

  private static void drawCentred(SpriteBatch batch, Texture picture, float x, float y) {
    float scale = GameConfig.MAP_SCALE;
    float width = picture.getWidth() * scale;
    float height = picture.getHeight() * scale;
    batch.draw(picture, x * scale - width / 2, y * scale - height / 2, width, height);
  }

  /**
   * Constrains the camera to the bounds of the map so that out-of-bounds areas
   * are not visible when the player approaches the edge.
   */
  private void constrainCamera(OrthographicCamera cam) {
    float mapWidth = session.getMap().getWidth() * GameConfig.MAP_SCALE;
    float mapHeight = session.getMap().getHeight() * GameConfig.MAP_SCALE;

    cam.position.x = MathUtils.clamp(cam.position.x, cam.viewportWidth / 2f, mapWidth - cam.viewportWidth / 2f);
    cam.position.y = MathUtils.clamp(cam.position.y, cam.viewportHeight / 2f, mapHeight - cam.viewportHeight / 2f);

    cam.update();
  }

  public void dispose() {
    mapRenderer.dispose();
    coffeeItemTexture.dispose();
    breadItemTexture.dispose();
    lanyardItemTexture.dispose();
    wetFloorSignItemTexture.dispose();
    eggItemTexture.dispose();
    eggItemTextureWhite.dispose();
    eggItemTextureYolk.dispose();
  }
}
