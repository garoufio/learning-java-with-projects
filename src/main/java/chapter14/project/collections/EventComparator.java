package chapter14.project.collections;

import chapter14.project.entity.event.EventType;
import chapter14.project.entity.event.SpecialEvent;

import java.util.Comparator;

/**
 * Comparator for SpecialEvent objects based on date, time, name, and event type. EventComparator implements the
 * Comparator interface for SpecialEvent objects.
 */
public class EventComparator implements Comparator<SpecialEvent> {
  
  private static final Comparator<EventType> EVENT_TYPE_BY_NAME =
      Comparator.comparing(EventType::name, String::compareToIgnoreCase);
  public static final Comparator<SpecialEvent> BY_ID = Comparator.comparing(SpecialEvent::getUuid);
  public static final Comparator<SpecialEvent> BY_NAME =
      Comparator.comparing(SpecialEvent::getName, String::compareToIgnoreCase);
  public static final Comparator<SpecialEvent> BY_DESCRIPTION =
      Comparator.comparing(SpecialEvent::getDescription, String::compareToIgnoreCase);
  public static final Comparator<SpecialEvent> BY_CONTACT_NUMBER = Comparator.comparing(SpecialEvent::getContactNumber);
  public static final Comparator<SpecialEvent> BY_CONTACT_NAME =
      Comparator.comparing(SpecialEvent::getContactName, String::compareToIgnoreCase);
  public static final Comparator<SpecialEvent> BY_CONTACT_EMAIL =
      Comparator.comparing(SpecialEvent::getContactEmail, String::compareToIgnoreCase);
  public static final Comparator<SpecialEvent> BY_DATE = Comparator.comparing(SpecialEvent::getDate);
  public static final Comparator<SpecialEvent> BY_TIME = Comparator.comparing(SpecialEvent::getTime);
  public static final Comparator<SpecialEvent> BY_EVENT_TYPE =
      Comparator.comparing(SpecialEvent::getEventType, EVENT_TYPE_BY_NAME);
  public static final Comparator<SpecialEvent> DEFAULT = Comparator.nullsFirst(
    Comparator.comparing(SpecialEvent::getDate)
        .thenComparing(SpecialEvent::getTime)
        .thenComparing(SpecialEvent::getName, String::compareToIgnoreCase)
        .thenComparing(SpecialEvent::getEventType, EVENT_TYPE_BY_NAME)
  );
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Compares two SpecialEvent objects based on date, time, name, and event type.
   * @param e1 the first object to be compared.
   * @param e2 the second object to be compared.
   * @return a negative integer, zero, or a positive integer as the first argument is less than, equal to, or greater
   * than the second.
   */
  @Override
    public int compare(SpecialEvent e1, SpecialEvent e2) {
      return DEFAULT.compare(e1, e2);
    }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
