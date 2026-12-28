package com.goosepatrol.model;

import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.List;

/** A hidden event on the map that gives the student a story message the first time they walk into it. Each one fires once per run. */
public class EventHandler {

  public static final String ESCORT_ZONE = "duck_escort";

  public static final String BUS_ZONE= "bus_event";

  private final ZoneTrigger trigger;
  private final String story;
  private final Events eventCode;
  private final double triggerTime;
  private boolean triggered;

  public EventHandler(ZoneTrigger trigger, String story, Events eventCode) {
    this.trigger = trigger;
    this.story = story;
    this.eventCode = eventCode;
    this.triggerTime =-1;
    this.triggered =  false;
  }
  public EventHandler(double triggerTime, String story, Events eventCode) {
    this.story = story;
    this.eventCode = eventCode;
    this.triggerTime=triggerTime;
    this.trigger=null;
    this.triggered = false;
  }

  /** Makes the run's events from the zones the map names. */
  public static List<EventHandler> addEvents(CampusMap map) {
    List<EventHandler> events = new ArrayList<>();
    addIfOnMap(events, map.getEventZone(BUS_ZONE), Events.BUS,
        "The U2 has arrived! Who's getting off?");
    addIfOnMap(events, map.getEventZone(ESCORT_ZONE), Events.DUCK_ESCORT,
        "A duck has gotten lost! Protect them from the geese as they walk along the lake.");
    AddTimerEvent(events, 5, Events.NIGHT,
      "It's getting late... Vision reduced until daybreak, but earn 2x points.");
    AddTimerEvent(events, 60, Events.ICE,
      "It's snowing! Movement is more slippery, but the lake is frozen over and you earn 2x points.");
    AddTimerEvent(events, 120, Events.AIRSTRIKE,
      "Geese are flying overhead... LOOK OUT!");
    return events;
  }

  private static void addIfOnMap(List<EventHandler> events, Rectangle zone, Events eventCode, String story) {
    if (zone != null) {
      ZoneTrigger trigger = new ZoneTrigger(zone.x, zone.y, zone.width, zone.height,
          zone.x + zone.width / 2, zone.y + zone.height / 2);
      events.add(new EventHandler(trigger, story, eventCode));
    }
  }

  private static void AddTimerEvent(List<EventHandler> events, double time, Events eventCode, String story) {
    events.add(new EventHandler(time, story, eventCode));
  }

  /** Says whether the student has just walked into the zone, which is true only the first time. */
  public boolean check(Rectangle studentBox) {
    if (trigger!=null) {
      return trigger.isMet(studentBox);
    }
    else {
      return false;
    }
    
  }
  public boolean timeCheck(double time) {
    return (triggerTime==time);
  }

  public String getStory() {
    return story;
  }

  public Events getEventCode() {
    return eventCode;
  }

  public ZoneTrigger getTrigger() {
    return trigger;
  }

  public double getTriggerTime() {
    return triggerTime;
  }

  public boolean getTriggered() {
    return triggered;
  }

  public void setTriggered(boolean trig) {
    this.triggered = trig;
  }
}
