package com.goosepatrol.model;

import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.List;

/** An item icon on the map that gives the student an item and a story message the first time they walk into it. Each one fires once per run. */
public class ItemPickup {

  /** The name of the coffee pickup in the map's item layer. */
  public static final String FREE_COFFEE_ZONE = "free-coffee";

  /** The name of the bread pickup in the map's item layer. */
  public static final String FIRE_DRILL_ZONE = "fire-drill";

  public static final String LANYARD_ZONE ="lanyard";

  public static final String WETFLOORSIGN_ZONE="wet-floor-sign";

  private final ZoneTrigger trigger;
  private final Items reward;
  private final String story;

  public ItemPickup(ZoneTrigger trigger, Items reward, String story) {
    this.trigger = trigger;
    this.reward = reward;
    this.story = story;
  }

  /** Makes the run's pickup items from the zones the map names. A zone the map leaves out has no item. */
  public static List<ItemPickup> fromMap(CampusMap map) {
    List<ItemPickup> itemPickups = new ArrayList<>();
    addIfOnMap(itemPickups, map.getItemZone(FREE_COFFEE_ZONE), Items.COFFEE,
        "Free coffee stand!\n+1 coffee");
    addIfOnMap(itemPickups, map.getItemZone(FIRE_DRILL_ZONE), Items.BREAD,
        "Fire drill! Someone left their lunch behind.\n+1 bread");
    addIfOnMap(itemPickups, map.getEventZone(LANYARD_ZONE), Items.LANYARD, 
      "Must be Gooseman's ID.\nLanyard found");
    addIfOnMap(itemPickups, map.getEventZone(WETFLOORSIGN_ZONE), Items.WETFLOORSIGN, 
      "Looks like the geese got the cleaners too..\n+1 Wet floor sign");
    return itemPickups;
  }

  private static void addIfOnMap(List<ItemPickup> items, Rectangle zone, Items reward, String story) {
    if (zone != null) {
      ZoneTrigger trigger = new ZoneTrigger(zone.x, zone.y, zone.width, zone.height,
          zone.x + zone.width / 2, zone.y + zone.height / 2);
      items.add(new ItemPickup(trigger, reward, story));
    }
  }

  /** Says whether the student has just walked into the zone, which is true only the first time. */
  public boolean check(Rectangle studentBox) {
    return trigger.isMet(studentBox);
  }

  public Items getReward() {
    return reward;
  }

  public String getStory() {
    return story;
  }

  public ZoneTrigger getTrigger(){
    return trigger;
  }
}
