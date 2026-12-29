package chapter14.project.api;

import chapter14.project.entity.activity.Activity;
import chapter14.project.entity.dinosaur.Dinosaur;
import chapter14.project.entity.enclosure.Enclosure;
import chapter14.project.exception.AppException;
import chapter14.project.exception.InputException;
import chapter14.project.service.DinosaurCareSystemService;
import static chapter14.project.api.Util.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.Set;
import java.util.Scanner;
import java.util.function.BiConsumer;

public class DinosaurCareSystemController {
  
  DinosaurCareSystemService dinosaurCareSystemService;
  Scanner sc;
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Constructs a new DinosaurCareSystemController with the specified Scanner and DinosaurCareSystemService.
   * @param sc the Scanner to read user input.
   * @param dinosaurCareSystemService the service to manage dinosaur care system operations.
   */
  public DinosaurCareSystemController(
      Scanner sc,
      DinosaurCareSystemService dinosaurCareSystemService
  ) {
    this.sc = sc;
    this.dinosaurCareSystemService = dinosaurCareSystemService;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Manages the Dinosaur Care System by providing a menu for various operations such as checking dinosaurs' health, 
   * checking enclosures' security score, and managing activities schedule.
   */
  public void manageDinosaurCareSystem() {
    for (;;) {
      try {
        System.out.print("""
            
            Dinosaurs Care System Service:
            1. Dinosaurs Health
            2. Enclosures Security Score
            3. Activities Schedule
            4. Return to Main Menu
            Enter your choice:\t""");
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> manageDinosaursHealth();
          case 2 -> manageEnclosuresSecurity();
          case 3 -> manageActivitiesSchedule();
          case 4 -> {
            System.out.println();
            return;
          }
          default -> invalidChoice("", true);
        }
      } catch (InputMismatchException e) {
        invalidInput("Select an integer number between 1 and 4.", true);
        sc.nextLine();
      } catch (AppException e) {
        error("Error while managing Dinosaur Care System: " + e.getMessage() + "\n", true);
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Manages the health of dinosaurs by providing a menu for checking health, getting ill dinosaurs, and boosting
   * health.
   */
  private void manageDinosaursHealth() {
    for (;;) {
      try {
        System.out.print("""
            
            Dinosaurs Care System Service - Health Check:
            1. Check Dinosaurs Health
            2. Find Ill Dinosaurs
            3. Boost Dinosaurs Health
            4. Return to Main Menu
            Enter your choice:\t""");
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> dinosaurCareSystemService.checkDinosaursHealth();
          case 2 -> {
            Set<Dinosaur> illDinosaurs = dinosaurCareSystemService.getIllDinosaurs();
            if (illDinosaurs.isEmpty()) {
              info("All dinosaurs are healthy in the Dinosaur Care System.", false);
            } else {
              illDinosaurs.forEach(d ->
                  warning(d.getName() + " is ill with health score = " + d.getHealthScore() + ". ", true)
              );
            }
          }
          case 3 -> healthBoosting();
          case 4 -> {
            System.out.println();
            return;
          }
          default -> invalidChoice("", true);
        }
      } catch (InputMismatchException e) {
        invalidInput("Select an integer number between 1 and 4.", true);
        sc.nextLine();
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Manages the health boosting of dinosaurs by providing a menu for boosting all dinosaurs' health or specific
   * dinosaurs' health.
   */
  private void healthBoosting() {
    for (;;) {
      try {
        System.out.print("""
            
            Dinosaurs Care System Service - Health Boosting:
            1. Boost All Dinosaurs Health
            2. Boost Specific Dinosaur Health
            3. Return to Main Menu
            Enter your choice:\t""");
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> {
            Set<Dinosaur> dinosaurs = dinosaurCareSystemService.getDinosaurs();
            boostDinosaursHealth(dinosaurs);
            printHealthScore(dinosaurs);
          }
          case 2 -> {
            Set<Dinosaur> selectedDinosaurs = selectDinosaur();
            if (selectedDinosaurs.isEmpty()) {
              info("no dinosaurs were selected for health boosting.", false);
              return;
            }
            boostDinosaursHealth(selectedDinosaurs);
            printHealthScore(selectedDinosaurs);
          }
          case 3 -> {
            System.out.println();
            return;
          }
          default -> invalidChoice("", true);
        }
      } catch (InputMismatchException e) {
        invalidInput("select an integer number between 1 and 3.", true);
        sc.nextLine();
      } catch (InputException e) {
        invalidInput(e.getMessage(), true);
        sc.nextLine();
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Boosts the health of the specified dinosaurs by prompting the user for a health boosting amount and applying it.
   * @param dinosaurs the set of dinosaurs whose health will be boosted.
   */
  private void boostDinosaursHealth(Set<Dinosaur> dinosaurs) {
    for (;;) {
      try {
        int boostAmount = readDinosaurIntField(sc, "health boosting amount");
        if (boostAmount < 0) {
          warning("health boosting amount must be a positive integer. Please try again.", false);
          continue;
        }
        dinosaurCareSystemService.boostDinosaursHealth(dinosaurs, boostAmount);
        break;
      } catch (InputException e) {
        invalidInput("cannot process boost amount: " + e.getMessage(), true);
        sc.nextLine();
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Manages the security of enclosures by providing a menu for checking security, finding breached enclosures, and
   * boosting security.
   */
  private void manageEnclosuresSecurity() {
    for (;;) {
      try {
        System.out.print("""
            
            Dinosaurs Care System Service - Enclosures Security Check:
            1. Check Enclosures Security
            2. Find Breached Enclosures
            3. Boost Enclosures Security
            4. Return to Main Menu
            Enter your choice:\t""");
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> dinosaurCareSystemService.checkEnclosuresSecurity();
          case 2 -> {
            Set<Enclosure> breachedEnclosures = dinosaurCareSystemService.getBreachedEnclosures();
            if (breachedEnclosures.isEmpty()) {
              info("all enclosures are secure in the Dinosaur Care System.", false);
            } else {
              breachedEnclosures.forEach(e ->
                  warning(
                      "enclosure of type '%s' is breached with security level = %d."
                          .formatted(e.getEnclosureType(), e.getSecurityLevel()), true
                )
              );
            }
          }
          case 3 -> boostEnclosuresSecurity();
          case 4 -> {
            System.out.println();
            return;
          }
          default -> invalidChoice("", true);
        }
      } catch (InputMismatchException e) {
        invalidInput("select an integer number between 1 and 4.", true);
        sc.nextLine();
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Boosts the security of all enclosures by prompting the user for a security boosting amount and applying it.
   */
  private void boostEnclosuresSecurity() {
    for (;;) {
      try {
        int boostAmount = readEnclosureIntField(sc, "security boosting amount");
        if (boostAmount < 0) {
          invalidInput("security boosting amount must be a positive integer.", true);
          continue;
        }
        dinosaurCareSystemService.boostEnclosuresSecurity(dinosaurCareSystemService.getEnclosures(), boostAmount);
      } catch (InputException e) {
        invalidInput("cannot process security boosting amount: " + e.getMessage(), true);
        sc.nextLine();
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Manages the activities schedule by providing a menu for viewing, adding, and removing activities in the Dinosaur
   * Care System.
   */
  private void manageActivitiesSchedule() {
    for (;;) {
      try {
        System.out.print("""
            
            Dinosaurs Care System Service - Activities Schedule:
            1. View Activities Schedule
            2. Add Activity
            3. Remove Activity
            4. Return to Dinosaur Care System Menu
            Enter your choice:\t""");
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> printActivities();
          case 2 -> addActivity();
          case 3 -> removeActivity();
          case 4 -> {
            System.out.println();
            return;
          }
          default -> invalidChoice("", true);
        }
      } catch (InputMismatchException e) {
        invalidInput("select an integer number between 1 and 4.", true);
        sc.nextLine();
      } catch (InputException e) {
        invalidInput(e.getMessage(), true);
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prints the list of all scheduled activities in the Dinosaur Care System.
   */
  private void printActivities() {
    Set<Activity> activities = dinosaurCareSystemService.getActivities();
    if (activities.isEmpty()) {
      info("no activities are scheduled in the Dinosaur Care System.", false);
      return;
    }
    System.out.println("Activities Schedule:");
    activities.forEach(a -> info(a.toString(), false));
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Adds a new activity to the Dinosaur Care System after collecting necessary details from the user.
   * @throws InputException if there is an error in user input while adding the activity.
   */
  private void addActivity() throws InputException {
    if (dinosaurCareSystemService.getDinosaurs().isEmpty()) {
      info(
          "no dinosaurs are available in the Dinosaur Care System and no activities can be added.", false
      );
      return;
    }
    // name
    String name = readActivityField(sc, "name");
    // description
    String description = readActivityField(sc, "description");
    // tms
    LocalDateTime tms = readActivityTms(sc);
    // duration
    Duration duration = readActivityDuration(sc);
    // select dinosaur from list of dinosaurs
    Set<Dinosaur> dinosaur = selectDinosaur();
    
    Activity activity = new Activity(name, description, dinosaur, tms, duration);
    if (dinosaurCareSystemService.activityExists(activity)) {
      warning("activity already exists in the Dinosaur Care System.", false);
      return;
    }
    dinosaurCareSystemService.logActivity(activity);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes an existing activity from the Dinosaur Care System based on the activity name provided by the user.
   * @throws InputException if there is an error in user input while removing the activity.
-   */
  private void removeActivity() throws InputException {
    String name = readActivityField(sc, "name");
    
    dinosaurCareSystemService.getActivities()
        .forEach(a -> {
          if (a != null && a.getName().equals(name)) {
            if (dinosaurCareSystemService.removeActivity(a)) {
              info(
                  "activity '" + a.getName() + "' was removed from the Dinosaur Care System.", false
              );
            } else {
              warning(
                  "activity '" + a.getName() + "' was not removed from the Dinosaur Care System.", false
              );
            }
          }
        });
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select a dinosaur from the list of available dinosaurs. The user can choose a specific
   * dinosaur or select all dinosaurs. If no dinosaurs are available, an empty set is returned.
   * @return The selected Dinosaur object(s), as a set or an empty set.
   * @throws InputException if there is an error in user input while selecting the dinosaur(s).
   */
  private Set<Dinosaur> selectDinosaur() throws InputException {
    if (dinosaurCareSystemService.getDinosaurs().isEmpty()) return Set.of();
    
    BiConsumer<Dinosaur, Integer> printDinosaurWithIndex = (d, i) ->
        System.out.printf("%d. %s\n", i, d);
    
    int choice;
    Set<Dinosaur> selectedDinosaurs = new HashSet<>();
    for (;;) {
      System.out.println("Select a dinosaur from the list:");
      Integer[] index = { 1 };
      
      dinosaurCareSystemService.getDinosaurs().forEach(d -> printDinosaurWithIndex.accept(d, index[0]++));
      System.out.printf("""
      %d. All
      Enter your choice:\t""",
          index[0]
      );
      
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Invalid number while selecting dinosaur(s).");
      }
      if (choice > 0 && choice < index[0]) {
        selectedDinosaurs.add((Dinosaur) dinosaurCareSystemService.getDinosaurs().toArray()[choice - 1]);
      } else if (choice == index[0]) {
        selectedDinosaurs.addAll(dinosaurCareSystemService.getDinosaurs());
        break;
      } else {
        invalidChoice("", true);
      }
    }
    return selectedDinosaurs;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  private void printHealthScore(Set<Dinosaur> dinosaurs) {
    if (dinosaurs == null || dinosaurs.isEmpty()) return;
    
    dinosaurs.forEach(d -> info("""
            Dinosaur '%s' new health score = '%d'.""".formatted(d.getName(), d.getHealthScore()), false
        )
    );
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
