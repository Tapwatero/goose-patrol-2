package com.goosepatrol.model;

import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.List;

/** A hidden event on the map that gives the student a story message the first time they walk into it. Each one fires once per run. */
public class EventHandler {

  private final ZoneTrigger trigger;
  private final String story;
  private final Events eventCode;

  public EventHandler(ZoneTrigger trigger, String story, Events eventCode) {
    this.trigger = trigger;
    this.story = story;
    this.eventCode = eventCode;
  }

  /** Makes the run's events from the zones the map names. */
  public static List<EventHandler> fromMap(CampusMap map) {
    List<EventHandler> events = new ArrayList<>();
    return events;
  }

  private static void addIfOnMap(List<EventHandler> events, Rectangle zone,  String story, Events eventCode) {
    if (zone != null) {
      ZoneTrigger trigger = new ZoneTrigger(zone.x, zone.y, zone.width, zone.height,
          zone.x + zone.width / 2, zone.y + zone.height / 2);
      events.add(new EventHandler(trigger, story, eventCode));
    }
  }

  /** Says whether the student has just walked into the zone, which is true only the first time. */
  public boolean check(Rectangle studentBox) {
    return trigger.isMet(studentBox);
  }

  public String getStory() {
    return story;
  }

  public Events getEventCode() {
    return eventCode;
  }

  public ZoneTrigger getTrigger(){
    return trigger;
  }
}
