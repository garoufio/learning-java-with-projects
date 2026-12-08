package chapter14.project.service;

import chapter14.project.entity.activity.Activity;
import chapter14.project.entity.dinosaur.Dinosaur;
import chapter14.project.entity.enclosure.Enclosure;
import chapter14.project.entity.park.DinosaurCareSystem;
import chapter14.project.entity.park.ParkNotification;
import chapter14.project.exception.DinosaurIllException;
import chapter14.project.exception.EnclosureBreachException;

import java.util.Arrays;
import java.util.Set;

/**
 * The DinosaurCareSystemService class provides a service layer for managing the DinosaurCareSystem. It offers methods
 * to add, remove, and retrieve dinosaurs and enclosures, check their health and security, and manage activities within
 * the system.
 */
public class DinosaurCareSystemService {
  
  /**
   * The DinosaurCareSystem instance that this service manages. It is responsible for the health and security of
   * dinosaurs and enclosures within the park.
   */
  private DinosaurCareSystem dinosaurCareSystem;
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Constructs a new DinosaurCareSystemService with an empty DinosaurCareSystem. Initializes the service to manage
   * the health and security of dinosaurs and enclosures within the park.
   * @see DinosaurCareSystem
   */
  public DinosaurCareSystemService() {
    this.dinosaurCareSystem = new DinosaurCareSystem();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Adds a single dinosaur to the DinosaurCareSystem. If the provided dinosaur is null or empty, it prints a message
   * and does not add it to the system.
   * @param dinosaurs the dinosaurs to be added to the DinosaurCareSystem.
   */
  public void addDinosaurs(Dinosaur... dinosaurs) {
    if (dinosaurs == null || dinosaurs.length == 0) {
      System.out.println("No dinosaurs were added into the Dinosaur Care System");
      return;
    }
    Arrays.stream(dinosaurs).filter(d -> d != null).forEach(d -> dinosaurCareSystem.addDinosaur(d));
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Adds a set of dinosaurs to the DinosaurCareSystem. If the provided set is null or empty, it prints a message
   * and does not add any dinosaurs to the system.
   * @param dinosaurs the set of dinosaurs to be added to the DinosaurCareSystem.
   */
  public void addDinosaurs(Set<Dinosaur> dinosaurs) {
    if (dinosaurs == null || dinosaurs.isEmpty()) {
      System.out.println("No dinosaurs were added into the Dinosaur Care System");
      return;
    }
    dinosaurs.stream().filter(d -> d != null).forEach(dinosaurCareSystem::addDinosaur);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes a dinosaur from the DinosaurCareSystem. If the provided dinosaur is null, it prints a message
   * and does not remove any dinosaur from the system.
   * @param dinosaur the dinosaur to be removed from the DinosaurCareSystem.
   */
  public void removeDinosaur(Dinosaur dinosaur) {
    if (dinosaur == null) {
      System.out.println("No dinosaur was removed from the Dinosaur Care System");
      return;
    }
    dinosaurCareSystem.removeDinosaur(dinosaur);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Returns a set of all dinosaurs currently in the DinosaurCareSystem. If there are no dinosaurs, it returns an
   * empty set.
   * @return a set of all dinosaurs currently in the DinosaurCareSystem.
   */
  public Set<Dinosaur> getDinosaurs() {
    return dinosaurCareSystem.getDinosaurs();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prints the details of the provided set of dinosaurs. If the set is null or empty, it prints a message indicating
   * that there are no dinosaurs in the collection.
   * @param dinosaurs the set of dinosaurs to be printed.
   * @see Dinosaur
   */
  public void printDinosaurs(Set<Dinosaur> dinosaurs) {
    if (dinosaurs == null || dinosaurs.isEmpty()) {
      System.out.println("No dinosaurs exist in the collection.");
      return;
    }
    dinosaurs.forEach(System.out::println);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Checks the health of all dinosaurs in the DinosaurCareSystem. If any dinosaur is found to be ill (health score
   * below the defined threshold), it throws a DinosaurIllException with a message indicating the number of ill
   * dinosaurs. If all dinosaurs are healthy, it prints a message indicating that all dinosaurs are healthy.
   * @throws DinosaurIllException if any dinosaur is found to be ill.
   * @see Dinosaur
   */
  public void checkDinosaursHealth() {
    try {
      dinosaurCareSystem.checkDinosaursHealth();
      System.out.println("All dinosaurs are healthy");
    } catch (DinosaurIllException e) {
      DinosaurCareSystem.sendNotification(ParkNotification.WARNING, e.getMessage(), true);
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Returns a set of all ill dinosaurs currently in the DinosaurCareSystem, i.e., those with a health score below the
   * defined threshold. If there are no ill dinosaurs, it returns an empty set.
   * @return a set of ill dinosaurs.
   */
  public Set<Dinosaur> getIllDinosaurs() {
    return dinosaurCareSystem.getIllDinosaurs();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Checks the security of all enclosures in the DinosaurCareSystem. If any enclosure is found to be unsafe (security
   * score below the defined threshold), it throws an EnclosureBreachException with a message indicating the number of
   * unsafe enclosures. If all enclosures are safe, it prints a message indicating that all enclosures are safe.
   * @throws EnclosureBreachException if any enclosure is found to be unsafe.
   * @see Enclosure
   */
  public void checkEnclosuresSecurity() {
    try {
      dinosaurCareSystem.checkEnclosuresSecurity();
      System.out.println("All enclosures are safe");
    } catch (EnclosureBreachException e) {
      DinosaurCareSystem.sendNotification(ParkNotification.ATTENTION, e.getMessage(), true);
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Returns a set of all enclosures currently in the DinosaurCareSystem. If there are no enclosures, it returns an
   * empty set.
   * @return a set of all enclosures currently in the DinosaurCareSystem.
   */
  public Set<Enclosure> getEnclosures() {
    return dinosaurCareSystem.getEnclosures();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Returns a set of all breached enclosures currently in the DinosaurCareSystem, i.e., those with a security score
   * below the defined threshold. If there are no breached enclosures, it returns an empty set.
   * @return a set of breached enclosures.
   */
  public Set<Enclosure> getBreachedEnclosures() {
    return dinosaurCareSystem.getBreachedEnclosures();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Adds one or more enclosures to the DinosaurCareSystem. If the provided enclosures are null or empty, it prints a
   * message and does not add any enclosures to the system.
   * @param enclosures the enclosures to be added to the DinosaurCareSystem.
   */
  public void addEnclosures(Enclosure... enclosures) {
    if (enclosures == null || enclosures.length == 0) {
      System.out.println("No enclosures were added into the Dinosaur Care System");
      return;
    }
    Arrays.stream(enclosures).filter(e -> e != null).forEach(dinosaurCareSystem::addEnclosure);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes an enclosure from the DinosaurCareSystem. If the provided enclosure is null, it prints a message
   * and does not remove any enclosure from the system.
   * @param enclosure the enclosure to be removed from the DinosaurCareSystem.
   */
  public void removeEnclosure(Enclosure enclosure) {
    if (enclosure == null) {
      System.out.println("No enclosure was removed from the Dinosaur Care System");
      return;
    }
    dinosaurCareSystem.removeEnclosure(enclosure);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Logs an activity into the DinosaurCareSystem. If the provided activity is null, it prints a message and does not
   * log any activity into the system.
   * @param activity the activity to be logged into the DinosaurCareSystem.
   */
  public void logActivity(Activity activity) {
    if (activity == null) {
      System.out.println("No activity was logged into the Dinosaur Care System");
      return;
    }
    dinosaurCareSystem.logActivity(activity);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes an activity from the DinosaurCareSystem. If the provided activity is null, it prints a message and does not
   * remove any activity from the system.
   * @param activity the activity to be removed from the DinosaurCareSystem.
   * @return true if the activity was successfully removed, false otherwise.
   */
  public boolean removeActivity(Activity activity) {
    return dinosaurCareSystem.removeActivity(activity);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Retrieves all activities currently logged in the DinosaurCareSystem. If there are no activities, it returns an
   * empty set.
   * @return a set of activities currently logged in the DinosaurCareSystem.
   */
  public Set<Activity> getActivities() {
    return dinosaurCareSystem.getActivities();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Checks if a specific activity exists in the DinosaurCareSystem. If the provided activity is null, it returns false.
   * @param activity the activity to check for existence in the DinosaurCareSystem.
   * @return true if the activity exists in the DinosaurCareSystem, false otherwise.
   */
  public boolean activityExists(Activity activity) {
    Set<Activity> activities = dinosaurCareSystem.getActivities();
    
    if (activities == null || activity == null) return false;
    
    return activities.contains(activity);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Boosts the health of the specified dinosaurs by a given amount. If the provided set of dinosaurs is null or empty,
   * it prints a message and does not boost any dinosaur's health.
   * @param dinosaurs the set of dinosaurs whose health will be boosted.
   * @param boostAmount the amount by which to boost the health of each dinosaur.
   */
  public void boostDinosaursHealth(Set<Dinosaur> dinosaurs, int boostAmount) {
    if (dinosaurs == null || dinosaurs.isEmpty()) {
      System.out.println("No dinosaurs were provided for health boosting.");
      return;
    }
    dinosaurs.forEach(d -> d.boostHealthScore(boostAmount));
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Boosts the security level of the specified enclosures by a given boost amount. If the provided set of enclosures
   * is null or empty, it prints a message and does not boost any enclosure's security level.
   * @param enclosures the set of enclosures whose security level will be boosted.
   * @param boostAmount the amount by which to boost the security level of each enclosure.
   */
  public void boostEnclosuresSecurity(Set<Enclosure> enclosures, int boostAmount) {
    if (enclosures == null || enclosures.isEmpty()) {
      System.out.println("No enclosures were provided for security boosting.");
      return;
    }
    enclosures.forEach(e -> e.boostSecurityLevel(boostAmount));
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
