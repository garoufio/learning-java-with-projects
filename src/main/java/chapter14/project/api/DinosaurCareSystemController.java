package chapter14.project.api;

import chapter14.project.entity.activity.Activity;
import chapter14.project.entity.dinosaur.Dinosaur;
import chapter14.project.entity.enclosure.Enclosure;
import chapter14.project.entity.park.DinosaurCareSystem;
import chapter14.project.entity.park.ParkNotification;
import chapter14.project.exception.AppException;
import chapter14.project.exception.InputException;
import chapter14.project.service.DinosaurCareSystemService;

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
        sc.nextLine(); // Consume the newline character after nextInt()
        switch (choice) {
          case 1 -> manageDinosaursHealth();
          case 2 -> manageEnclosuresSecurity();
          case 3 -> manageActivitiesSchedule();
          case 4 -> {
            System.out.println();
            return;
          }
          default -> System.out.println("Invalid choice. Please try again.");
        }
      } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number between 1 and 4.");
        sc.nextLine(); // Consume the invalid input
      } catch (AppException e) {
        System.out.printf("""
          Error while managing Dinosaur Care System: %s
          Please try again or return to the Main Menu...
        """, e.getMessage()
        );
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
        sc.nextLine(); // Consume the newline character after nextInt()
        switch (choice) {
          case 1 -> dinosaurCareSystemService.checkDinosaursHealth();
          case 2 -> {
            Set<Dinosaur> illDinosaurs = dinosaurCareSystemService.getIllDinosaurs();
            if (illDinosaurs.isEmpty()) {
              System.out.println("All dinosaurs are healthy in the Dinosaur Care System.");
            } else {
              illDinosaurs.forEach(d -> DinosaurCareSystem.sendNotification(
                  ParkNotification.WARNING,
                  d.getName() + " is ill with health score = " + d.getHealthScore() + ". ",
                  true
              ));
            }
          }
          case 3 -> healthBoosting();
          case 4 -> {
            System.out.println();
            return;
          }
          default -> System.out.println("Invalid choice. Please try again.");
        }
      } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number between 1 and 4.");
        sc.nextLine(); // Consume the invalid input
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
        sc.nextLine(); // Consume the newline character after nextInt()
        switch (choice) {
          case 1 -> boostDinosaursHealth(dinosaurCareSystemService.getDinosaurs());
          case 2 -> {
            Set<Dinosaur> selectedDinosaurs = selectDinosaur();
            if (selectedDinosaurs.isEmpty()) {
              System.out.println("No dinosaurs were selected for health boosting.");
              return;
            }
            boostDinosaursHealth(selectedDinosaurs);
          }
          case 3 -> {
            System.out.println();
            return;
          }
          default -> System.out.println("Invalid choice. Please try again.");
        }
      } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number between 1 and 3.");
        sc.nextLine(); // Consume the invalid input
      } catch (InputException e) {
        System.out.printf("""
              Error while boosting dinosaurs' health: %s
              Please try again or return to Main Menu...
            """, e.getMessage()
        );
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
        int boostAmount = Util.readDinosaurIntField(sc, "health boosting amount");
        if (boostAmount < 0) {
          System.out.println("Health boosting amount must be a positive integer. Please try again.");
          continue;
        }
        dinosaurCareSystemService.boostDinosaursHealth(dinosaurs, boostAmount);
      } catch (InputException e) {
        System.out.println("Invalid input. Please enter a valid number for health boosting.");
        sc.nextLine(); // Consume the invalid input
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
              System.out.println("All enclosures are secure in the Dinosaur Care System.");
            } else {
              breachedEnclosures.forEach(e -> DinosaurCareSystem.sendNotification(
                  ParkNotification.WARNING,
                  "Enclosure of type '" + e.getEnclosureType() + "' is breached with security level = " +
                      e.getSecurityLevel() + ". ",
                  true
              ));
            }
          }
          case 3 -> boostEnclosuresSecurity();
          case 4 -> {
            System.out.println();
            return;
          }
          default -> System.out.println("Invalid choice. Please try again.");
        }
      } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number between 1 and 4.");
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
        int boostAmount = Util.readEnclosureIntField(sc, "security boosting amount");
        if (boostAmount < 0) {
          System.out.println("Security boosting amount must be a positive integer. Please try again.");
          continue;
        }
        dinosaurCareSystemService.boostEnclosuresSecurity(dinosaurCareSystemService.getEnclosures(), boostAmount);
      } catch (InputException e) {
        System.out.println("Invalid input. Please enter a valid number for security boosting.");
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
        sc.nextLine(); // Consume the newline character after nextInt()
        switch (choice) {
          case 1 -> printActivities();
          case 2 -> addActivity();
          case 3 -> removeActivity();
          case 4 -> {
            System.out.println();
            return;
          }
          default -> System.out.println("Invalid choice. Please try again.");
        }
      } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number between 1 and 4.");
        sc.nextLine(); // Consume the invalid input
      } catch (InputException e) {
        System.out.printf("""
          Error while adding/removing activities: %s
          Please try again or return to Dinosaur Care System Menu...
        """, e.getMessage()
        );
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
      System.out.println("No activities are scheduled in the Dinosaur Care System.");
      return;
    }
    System.out.println("Activities Schedule:");
    activities.forEach(System.out::println);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Adds a new activity to the Dinosaur Care System after collecting necessary details from the user.
   * @throws InputException if there is an error in user input while adding the activity.
   */
  private void addActivity() throws InputException {
    if (dinosaurCareSystemService.getDinosaurs().isEmpty()) {
      System.out.println("No dinosaurs are available in the Dinosaur Care System and no activities can be added.");
      return;
    }
    // name
    String name = Util.readActivityField(sc, "name");
    // description
    String description = Util.readActivityField(sc, "description");
    // tms
    LocalDateTime tms = Util.readActivityTms(sc);
    // duration
    Duration duration = Util.readActivityDuration(sc);
    // select dinosaur from list of dinosaurs
    Set<Dinosaur> dinosaur = selectDinosaur();
    
    Activity activity = new Activity(name, description, dinosaur, tms, duration);
    if (dinosaurCareSystemService.activityExists(activity)) {
      System.out.println("Activity already exists in the Dinosaur Care System.");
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
    String name = Util.readActivityField(sc, "name");
    
    dinosaurCareSystemService.getActivities()
        .forEach(a -> {
          if (a != null && a.getName().equals(name)) {
            if (dinosaurCareSystemService.removeActivity(a)) {
              System.out.printf("Activity '%s' was removed from the Dinosaur Care System\n", a.getName());
            } else {
              System.out.printf("Activity '%s' was not removed from the Dinosaur Care System.\n", a.getName());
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
      
      dinosaurCareSystemService.getDinosaurs().forEach(d -> printDinosaurWithIndex.accept(d, index[0]));
      index[0]++;
      System.out.printf("""
      %d. All
      Enter your choice:\t""",
          index[0]
      );
      
      try {
        choice = sc.nextInt();
        sc.nextLine(); // Consume the newline character after nextInt()
      } catch (InputMismatchException e) {
        sc.nextLine(); // Consume the invalid input
        throw new InputException("Invalid number while selecting dinosaur(s).");
      }
      if (choice > 0 && choice < index[0]) {
        selectedDinosaurs.add((Dinosaur) dinosaurCareSystemService.getDinosaurs().toArray()[choice - 1]);
      } else if (choice == index[0]) {
        selectedDinosaurs.addAll(dinosaurCareSystemService.getDinosaurs());
        break;
      } else {
        System.out.println("Invalid choice. Please try again.");
      }
    }
    return selectedDinosaurs;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
