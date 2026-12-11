package chapter14.project.api;

import chapter14.project.collections.EnclosureComparator;
import chapter14.project.entity.dinosaur.DinosaurSpecies;
import chapter14.project.entity.dinosaur.DinosaurType;
import chapter14.project.entity.employee.JobTitle;
import chapter14.project.entity.enclosure.Enclosure;
import chapter14.project.entity.enclosure.EnclosureType;
import chapter14.project.entity.enclosure.SafetyLevel;
import chapter14.project.exception.AppException;
import chapter14.project.exception.InputException;
import chapter14.project.service.DinosaurCareSystemService;
import chapter14.project.service.EnclosureService;
import static chapter14.project.api.Util.*;

import java.util.*;

/**
 * The EnclosureController class is responsible for managing the enclosures in the dinosaur park. It provides methods to
 * add, find, edit, and remove enclosures, as well as to display all enclosures. It interacts with the EnclosureService
 * and DinosaurCareSystemService to perform these operations.
 */
public class EnclosureController {
  
  private EnclosureService enclosureService;
  private DinosaurCareSystemService dinosaurCareSystemService;
  private Scanner sc;
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Constructor for EnclosureController class. Initializes the Scanner, EnclosureService, and
   * DinosaurCareSystemService objects.
   * @param sc Scanner object for user input.
   * @param enclosureService EnclosureService object for managing enclosures.
   * @param dinosaurCareSystemService DinosaurCareSystemService object for managing dinosaur care system.
   */
  public EnclosureController(
      Scanner sc,
      EnclosureService enclosureService,
      DinosaurCareSystemService dinosaurCareSystemService
  ) {
    this.sc = sc;
    this.enclosureService = enclosureService;
    this.dinosaurCareSystemService = dinosaurCareSystemService;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Manages the enclosures by providing a menu for the user to choose from various options such as showing all
   * enclosures, adding an enclosure, finding an enclosure, editing an enclosure, removing an enclosure and returning
   * to the main menu.
   */
  public void manageEnclosures() {
    for (;;) {
      try {
        System.out.printf("""
            
            Enclosures service:
            1. Show all Enclosures
            2. Add Enclosure
            3. Find Enclosure
            4. Edit Enclosure
            5. Remove Enclosure
            6. Return to main menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> printEnclosures();
          case 2 -> addEnclosure();
          case 3 -> findEnclosure();
          case 4 -> editEnclosure();
          case 5 -> removeEnclosure();
          case 6 -> {
            System.out.println();
            return;
          }
          default -> invalidChoiceNotification.accept("");
        }
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 6.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      } catch (AppException e) {
        errorNotification.accept("error occurred while managing enclosures: %s\n".formatted(e.getMessage()));
        break;
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prints the Enclosure(s) to the console.
   * @param enclosures Collection of Enclosure objects to be printed.
   */
  private void printEnclosures(Collection<Enclosure> enclosures) {
    if (enclosures == null) {
      infoBriefNotification.accept("no Enclosures were added.");
      return;
    }
    enclosures.stream().filter(e -> e != null).forEach(System.out::println);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prints the enclosures sorted by user-selected criteria. The user is prompted to choose a sorting option,
   * and the corresponding sorted list of enclosures is printed to the console. The available sorting options include
   * no sorting, default sorting, sorting by type, safety level, and security level. The user can also choose to return
   * to the Enclosure menu.
   */
  public void printEnclosures() {
    for (;;) {
      try {
        System.out.print("""
            
            Enclosures service - Print enclosures sorted by:
            1. No sorting
            2. Default
            3. Type
            4. Safety Level
            5. Security Level
            6. Return to Enclosure menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> printEnclosures(enclosureService.getAllEnclosures());
          case 2 -> printEnclosures(sortEnclosures(enclosureService.getAllEnclosures(), null));
          case 3 -> printEnclosures(sortEnclosures(enclosureService.getAllEnclosures(), EnclosureComparator.BY_TYPE));
          case 4 ->
              printEnclosures(sortEnclosures(enclosureService.getAllEnclosures(), EnclosureComparator.BY_SAFETY_LEVEL));
          case 5 ->
              printEnclosures(sortEnclosures(enclosureService.getAllEnclosures(), EnclosureComparator.BY_SECURITY_LEVEL));
          case 6 -> System.out.println();
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 7) break;
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 6.");
        sc.nextLine();
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Adds a new Enclosure to the system by reading the EnclosureType, SafetyLevel and SecurityLevel from user input.
   * The new Enclosure is then added to the EnclosureService and DinosaurCareSystemService. It also checks if the user
   * wants to edit the security level before adding the enclosure.
   * @throws InputException if there is an error in user input.
   */
  public void addEnclosure() throws InputException {
    EnclosureType enclosureType = readEnclosureType(sc);
    SafetyLevel  safetyLevel = readSafetyLevel(sc);
    int securityLevel = 100;
    if (readEditEnclosure(sc, null, "security level", "Add").equals("Y")) {
      securityLevel = readEnclosureIntField(sc, "security level (0-100)");
    }
    Enclosure enclosure = new Enclosure(
        enclosureType,
        safetyLevel,
        new HashSet<>(),
        new HashSet<>(),
        securityLevel
    );
    enclosureService.addEnclosure(enclosure);
    dinosaurCareSystemService.addEnclosures(enclosure);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Finds an Enclosure based on various search criteria such as EnclosureType, SafetyLevel, Dinosaur name,
   * Dinosaur type, Dinosaur species, Employee name, Employee job title, Dinosaur detail search, and Employee detail
   * search. The user is prompted to choose a search option, and the corresponding Enclosure(s) are retrieved from the
   * EnclosureService and printed to the console.
   */
  public void findEnclosure() {
    for (;;) {
      try {
        System.out.printf("""
            Enclosures service - Search by:
            1. Enclosure Type
            2. SafetyLevel
            3. Dinosaur name
            4. Dinosaur type
            5. Dinosaur species
            6. Employee name
            7. Employee job title
            8. Dinosaur detail search
            9. Employee detail search
            10. Return to enclosure menu
            Enter your choice:\t""");
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> { // by enclosure type
            EnclosureType enclosureType = readEnclosureType(sc);
            Enclosure enclosure = enclosureService.getEnclosure(enclosureType);
            if (enclosure == null) infoBriefNotification.accept("no enclosure found for type '%s'.".formatted(enclosureType));
            else System.out.println(enclosure);
          }
          case 2 -> { // by safety level
            SafetyLevel safetyLevel = readSafetyLevel(sc);
            Set<Enclosure> enclosures = enclosureService.getEnclosure(safetyLevel);
            if (enclosures.isEmpty()) {
              infoBriefNotification.accept("no enclosures found with safety level '%s'.".formatted(safetyLevel));
            }
            else printEnclosures(enclosures);
          }
          case 3 -> { // by dinosaur name
            String dinosaurName = readDinosaurName(sc);
            Set<Enclosure> enclosures = enclosureService.getEnclosure(dinosaurName, true);
            if (enclosures.isEmpty()) {
              infoBriefNotification.accept("no enclosure found for dinosaur '%s'.".formatted(dinosaurName));
            }
            else printEnclosures(enclosures);
          }
          case 4 -> { // by dinosaur type
            DinosaurType dinosaurType = readDinosaurType(sc);
            Set<Enclosure> enclosures = enclosureService.getEnclosure(dinosaurType);
            if (enclosures.isEmpty()) {
              infoBriefNotification.accept("no enclosure found for dinosaur type '%s'.".formatted(dinosaurType.name()));
            }
            else printEnclosures(enclosures);
          }
          case 5 -> { // by dinosaur species
            DinosaurSpecies dinosaurSpecies = readDinosaurSpecies(sc);
            Set<Enclosure> enclosures = enclosureService.getEnclosure(dinosaurSpecies);
            if (enclosures == null) {
              infoBriefNotification.accept("no enclosure found for dinosaur species '%s'.".formatted(dinosaurSpecies.name()));
            }
            else printEnclosures(enclosures);
          }
          case 6 -> { // by employee name
            String employeeName = readEmployeeName(sc);
            Set<Enclosure> enclosures = enclosureService.getEnclosure(employeeName, false);
            if (enclosures.isEmpty()) {
              infoBriefNotification.accept("no enclosure found for employee '%s'.".formatted(employeeName));
            }
            else printEnclosures(enclosures);
          }
          case 7 -> { // by employee's job title
            JobTitle jobTitle = readEmployeeJobTitle(sc);
            Set<Enclosure> enclosures = enclosureService.getEnclosure(jobTitle);
            if (enclosures.isEmpty()) {
              infoBriefNotification.accept("no enclosure found for job title '%s'.".formatted(jobTitle));
            }
            else printEnclosures(enclosures);
          }
          case 8 -> { // by dinosaur detail search
            EnclosureType enclosureType = readEnclosureType(sc);
            String dinosaurName = readDinosaurName(sc);
            DinosaurType dinosaurType = readDinosaurType(sc);
            DinosaurSpecies dinosaurSpecies = readDinosaurSpecies(sc);
            Enclosure enclosure = enclosureService.getEnclosure(enclosureType, dinosaurType, dinosaurSpecies, dinosaurName);
            if (enclosure == null) infoBriefNotification.accept("no enclosure found.");
            else System.out.println(enclosure);
          }
          case 9 -> { // by employee detail search
            EnclosureType enclosureType = readEnclosureType(sc);
            String employeeName = readEmployeeName(sc);
            JobTitle jobTitle = readEmployeeJobTitle(sc);
            Set<Enclosure> enclosures = enclosureService.getEnclosure(enclosureType, jobTitle, employeeName);
            if (enclosures.isEmpty()) infoBriefNotification.accept("no enclosure found.");
            else printEnclosures(enclosures);
          }
          case 10 -> System.out.println();
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 11) break;
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 10.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Edits the details of an existing Enclosure. The user is prompted to choose whether to edit the safety level and/or
   * security level of the enclosure. If the user chooses to edit, the new values are read from user input and updated
   * in the Enclosure object.
   * @param enclosure The Enclosure object to be edited.
   * @throws InputException if there is an error in user input while editing the enclosure details.
   */
  private void editEnclosureDetails(Enclosure enclosure) throws InputException {
    // change safety level
    if (Util.readEditEnclosure(sc, null, "safety level", "Edit").equals("Y")) {
      SafetyLevel safetyLevel = readSafetyLevel(sc);
      enclosure.setSafetyLevel(safetyLevel);
    }
    
    // change security level
    if (Util.readEditEnclosure(sc, null, "security level", "Edit").equals("Y")) {
      int securityLevel = readEnclosureIntField(sc, "security level (0-100)");
      enclosure.setSecurityLevel(securityLevel);
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Edits an existing Enclosure by prompting the user to choose an EnclosureType or return to the enclosure menu.
   * If an EnclosureType is chosen, the corresponding Enclosure is retrieved from the EnclosureService and the user
   * is prompted to edit its details.
   */
  public void editEnclosure() {
    for (;;) {
      try {
        System.out.printf("""
            
            Enclosures service - Edit by:
            1. Enclosure Type
            2. Return to enclosure menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> {
            EnclosureType enclosureType = readEnclosureType(sc);
            Enclosure enclosure = enclosureService.getEnclosure(enclosureType);
            if (enclosure == null) {
              infoBriefNotification.accept("no enclosure found for type '%s'.".formatted(enclosureType));
            } else editEnclosureDetails(enclosure);
          }
          case 2 -> System.out.println();
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 3) break;
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 2.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes an existing Enclosure by prompting the user to choose an EnclosureType or return to the enclosure menu.
   * If an EnclosureType is chosen, the corresponding Enclosure is retrieved from the EnclosureService and removed from
   * both the EnclosureService and DinosaurCareSystemService.
   */
  public void removeEnclosure() {
    for (;;) {
      try {
        System.out.printf("""
            Enclosures service - Remove by:
            1. Enclosure Type
            2. Return to enclosure menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> {
            EnclosureType enclosureType = readEnclosureType(sc);
            Enclosure enclosure = enclosureService.getEnclosure(enclosureType);
            if (enclosure != null) {
              enclosureService.removeEnclosure(enclosure);
              dinosaurCareSystemService.removeEnclosure(enclosure);
              infoBriefNotification.accept("enclosure removed.");
            } else infoBriefNotification.accept("no enclosure found for type '%s'.".formatted(enclosureType));
          }
          case 2 -> System.out.println();
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 3) break;
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 2.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sorts a collection of Enclosures based on a provided Comparator. If the Comparator is null, the default Comparator 
   * defined in the EnclosureComparator class is used. The method returns a sorted list of Enclosures.
   * @param enclosures Collection of Enclosure objects to be sorted.
   * @param comparator Comparator to define the sorting order. If null, a default Comparator is used.
   * @return A List of sorted Enclosure objects. If the input collection is null or empty, an empty list is returned.
   */
  public List<Enclosure> sortEnclosures(Collection<Enclosure> enclosures, Comparator<Enclosure> comparator) {
    if (enclosures == null || enclosures.isEmpty()) return List.of();
    
    List<Enclosure> sortedEnclosures = new ArrayList<>(enclosures);
    Collections.sort(sortedEnclosures, comparator == null ? EnclosureComparator.DEFAULT : comparator);
    return sortedEnclosures;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
