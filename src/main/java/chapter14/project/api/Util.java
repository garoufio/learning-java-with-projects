package chapter14.project.api;

import chapter14.project.entity.dinosaur.*;
import chapter14.project.entity.employee.Employee;
import chapter14.project.entity.employee.JobTitle;
import chapter14.project.entity.enclosure.*;
import chapter14.project.entity.event.EventType;
import chapter14.project.entity.park.ParkNotification;
import chapter14.project.entity.ticket.TicketType;
import chapter14.project.entity.ticket.Visitor;
import chapter14.project.entity.vehicle.Vehicle;
import chapter14.project.entity.vehicle.VehicleType;
import chapter14.project.exception.AppException;
import chapter14.project.exception.InputException;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Arrays;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Utility class for common operations and input handling related to dinosaurs, employees, enclosures, events, tickets, 
 * and vehicles. Provides methods for reading and validating user input for various entity fields. This class is 
 * intended to centralize common utility functions to reduce code duplication and improve maintainability.
 * @see Dinosaur
 * @see Employee
 * @see Enclosure
 * @see EventType
 * @see TicketType
 * @see Visitor
 * @see Vehicle
 * @see VehicleType
 */
public class Util {
  
  //-------------------------------------------------------------------------------------------------------------------
  // Constants
  //-------------------------------------------------------------------------------------------------------------------
  public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy HH:mm");
  public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy");
  public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
  public static final DateTimeFormatter PARSING_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
  
  private static final BiConsumer<String, Boolean> ERROR =
      (s, b) -> sendNotification(ParkNotification.ERROR, s, b);
  private static final BiConsumer<String, Boolean> ATTENTION =
      (s, b) -> sendNotification(ParkNotification.ATTENTION, s, b);
  private static final BiConsumer<String, Boolean> WARNING =
      (s, b) -> sendNotification(ParkNotification.WARNING, s, b);
  private static final BiConsumer<String, Boolean> INFO =
      (s, b) -> sendNotification(ParkNotification.INFO, s, b);
  private static final BiConsumer<String, Boolean> INVALID_INPUT =
      (s, b) -> sendNotification(ParkNotification.INVALID_INPUT, s, b);
  private static final BiConsumer<String, Boolean> INVALID_CHOICE =
      (s, b) -> sendNotification(ParkNotification.INVALID_CHOICE, s, b);
  private static final Supplier<String> CURRENT_METHOD_NAME = () ->
      StackWalker.getInstance().walk(s -> s.skip(1).findFirst().get().getMethodName());
  
  //-------------------------------------------------------------------------------------------------------------------
  // Dinosaurs
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to confirm editing a specific field of a dinosaur. Displays a question asking if the user wants 
   * to edit the specified field of the given dinosaur. Accepts "Y" or "N" as valid input and returns the uppercase 
   * version of the answer. If the input is invalid, it will prompt the user again until a valid response is provided. 
   * In case of an input error, an AppException will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @param dinosaur the Dinosaur object whose field is being edited, see {@link Dinosaur}.
   * @param field the name of the field being edited.
   * @param question the question to display to the user.
   * @return "Y" if the user confirms editing, "N" otherwise.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static String readEditDinosaur(Scanner sc, Dinosaur dinosaur, String field, String question) throws AppException {
    String answer;
    for (;;) {
      if (dinosaur == null) System.out.printf("%s dinosaur's %s? (Y/N) ", question, field);
      else System.out.printf("%s dinosaur '%s'? (Y/N) ", question, dinosaur);
      try {
        answer = sc.next();
        sc.nextLine();
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      
      if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("N")) {
        return answer.toUpperCase();
      }
      invalidChoice("Select Y or N. Please try again", false);
    }
}
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the name of a dinosaur. In case of an input error, an AppException will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @return the name of the dinosaur entered by the user.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static String readDinosaurName(Scanner sc) throws AppException {
    try {
      System.out.print("Enter dinosaur name: ");
      return sc.nextLine();
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the birthdate of a dinosaur. In case of an input error, an InputException will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @return the birthdate of the dinosaur entered by the user.
   * @throws InputException if an error occurs while reading or parsing user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static LocalDate readDinosaurBirthDate(Scanner sc) throws InputException, AppException {
    try {
      System.out.print("Enter dinosaur birthdate (YYYY-MM-DD): ");
      LocalDate birthDate = LocalDate.parse(sc.next());
      sc.nextLine();
      return birthDate;
    } catch (DateTimeParseException e) {
      sc.nextLine();
      throw new InputException("Cannot read 'birthdate': " + e.getMessage());
    } catch (NoSuchElementException | IllegalArgumentException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter an integer field of a dinosaur. In case of an input error, an InputException will be 
   * thrown.
   * @param sc the Scanner object used for reading user input.
   * @param field the name of the field being entered.
   * @return the integer value entered by the user for the specified field.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static int readDinosaurIntField(Scanner sc, String field) throws InputException, AppException {
    try {
      System.out.printf("Enter dinosaur's %s: ", field);
      int value = sc.nextInt();
      sc.nextLine();
      return value;
    } catch (InputMismatchException e) {
      sc.nextLine();
      throw new InputException("Cannot read '" + field + "': " + e.getMessage());
    }  catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter whether the dinosaur is amphibious. In case of an input error, an InputException will be 
   * thrown.
   * @param sc the Scanner object used for reading user input.
   * @return true if the dinosaur is amphibious, false otherwise.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static boolean readDinosaurAmphibiousCapability(Scanner sc) throws InputException, AppException {
    try {
      System.out.print("Is the dinosaur amphibious? (true/false):");
      boolean amphibious = sc.nextBoolean();
      sc.nextLine();
      return amphibious;
    } catch (InputMismatchException e) {
      sc.nextLine();
      throw new AppException("Cannot read 'amphibious capability': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------

  /**
   * Prompts the user to select the type of dinosaur from the available options. In case of an input error, an 
   * InputException will be thrown. 
   * @param sc the Scanner object used for reading user input.
   * @return the selected DinosaurType, see {@link DinosaurType} for available options.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static DinosaurType readDinosaurType(Scanner sc) throws InputException, AppException {
    DinosaurType type;
    do {
      System.out.println("Select the dinosaur type: ");
      int[] count = { 1 };
      Arrays.stream(DinosaurType.values()).forEach(d -> System.out.printf("%d. %s\n", count[0]++, d.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'dinosaur type': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      type = switch (choice) {
        case 1 -> DinosaurType.CARNIVORE;
        case 2 -> DinosaurType.HERBIVORE;
        case 3 -> DinosaurType.OMNIVORE;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (type == null);
    
    return type;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select the species of a dinosaur from the available options. In case of an input error, an 
   * InputException will be thrown. 
   * @param sc the Scanner object used for reading user input.
   * @return the selected DinosaurSpecies, see {@link DinosaurSpecies} for available options.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static DinosaurSpecies readDinosaurSpecies(Scanner sc) throws InputException, AppException {
    DinosaurSpecies species;
    do {
      System.out.println("Select the dinosaur species: ");
      int[] count = { 1 };
      Arrays.stream(DinosaurSpecies.values()).forEach(s -> System.out.printf("%d. %s\n", count[0]++, s.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'dinosaur species': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      species = switch (choice) {
        case 1 -> DinosaurSpecies.TYRANNOSAURUS;
        case 2 -> DinosaurSpecies.TRICERATOPS;
        case 3 -> DinosaurSpecies.VELOCIRAPTOR;
        case 4 -> DinosaurSpecies.STEGOSAURUS;
        case 5 -> DinosaurSpecies.BRACHIOSAURUS;
        case 6 -> DinosaurSpecies.SPINOSAURUS;
        case 7 -> DinosaurSpecies.PARASAUROLOPHUS;
        case 8 -> DinosaurSpecies.ANKYLOSAURUS;
        case 9 -> DinosaurSpecies.PTEROSAUR;
        case 10 -> DinosaurSpecies.PLIOSAURS;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (species == null);
    
    return species;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select the size of a dinosaur from the available options. In case of an input error, an 
   * InputException will be thrown. 
   * @param sc the Scanner object used for reading user input.
   * @return the selected DinosaurSize, see {@link DinosaurSize} for available options.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static DinosaurSize readDinosaurSize(Scanner sc) throws InputException, AppException {
    DinosaurSize size;
    do {
      System.out.println("Select the dinosaur size: ");
      int[] count = { 1 }; 
      Arrays.stream(DinosaurSize.values()).forEach(s -> System.out.printf("%d. %s\n", count[0]++, s.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'dinosaur size': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      size = switch (choice) {
        case 1 -> DinosaurSize.SMALL;
        case 2 -> DinosaurSize.MEDIUM;
        case 3 -> DinosaurSize.BIG;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (size == null);
    
    return size;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Tickets
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter a specific field for a visitor. In case of an input error, an InputException will be 
   * thrown.
   * @param sc the Scanner object used for reading user input.
   * @param field the name of the field to be entered (e.g., "firstname", "lastname", "phoneNumber").
   * @return the value entered by the user for the specified field.                                                                                                                                                                                                                               
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static String readVisitorField(Scanner sc, String field) throws AppException {
    try {
      System.out.printf("Enter visitor's %s: ", field);
      return sc.nextLine();
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the details of a visitor, including firstname, lastname, and phone number. In case of an 
   * input error, an InputException will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @return a Visitor object containing the entered details, see {@link Visitor}.
   * @throws AppException if a critical and unrecoverable error occurs while reading visitor details.
   */
  protected static Visitor readVisitor(Scanner sc) throws AppException {
    String firstname = readVisitorField(sc, "firstname");
    String lastname = readVisitorField(sc, "lastname");
    String phoneNumber = readVisitorField(sc, "phoneNumber");

    return new Visitor(firstname, lastname, phoneNumber);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select a ticket type from the available options. In case of an input error, an InputException 
   * will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @return the selected TicketType, see {@link TicketType}.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static TicketType readTicketType(Scanner sc) throws InputException, AppException {
    TicketType ticketType;
    do {
      System.out.println("Select the ticket type: ");
      int[] count = { 1 };
      Arrays.stream(TicketType.values()).forEach(t -> System.out.printf("%d. %s\n", count[0]++, t.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'ticket type': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      ticketType = switch (choice) {
        case 1 -> TicketType.INFANT;
        case 2 -> TicketType.CHILD;
        case 3 -> TicketType.ADULT;
        case 4 -> TicketType.ELDER;
        case 5 -> TicketType.DISABLED_PERSON;
        case 6 -> TicketType.SCHOOL;
        case 7 -> TicketType.FORBIDDEN;
        case 8 -> TicketType.VIP;
        case 9 -> TicketType.ALL_DAY;
        case 10 -> TicketType.SEASON_3;
        case 11 -> TicketType.SEASON_6;
        case 12 -> TicketType.SEASON_8;
        case 13 -> TicketType.SEASON_12;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (ticketType == null);
    
    return ticketType;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the date for the ticket, either for today or a specific date. In case of an input error, 
   * an InputException will be thrown. 
   * @param sc the Scanner object used for reading user input.
   * @return the selected date as a LocalDate object.
   * @throws InputException if an error occurs while reading or parsing user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static LocalDate readTicketDate(Scanner sc) throws InputException, AppException {    
    for (;;) {
      try {
        System.out.print("Ticket for today (Y/N)? ");
        String answer = sc.next();
        sc.nextLine();

        if (answer.equalsIgnoreCase("Y")) {
          return LocalDate.now();
        } else if (answer.equalsIgnoreCase("N")) {
          System.out.print("Please enter a date: ");
          LocalDate date = LocalDate.parse(sc.next());
          sc.nextLine();
          return date;
        }
        invalidChoice("Select Y or N. Please try again.", false);
      } catch (DateTimeParseException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'ticket date': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      } 
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the ticket ID. In case of an input error, an InputException will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @return the entered ticket ID as a UUID object.
   * @throws InputException if an error occurs while reading or parsing user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static UUID readTicketUUID(Scanner sc) throws InputException, AppException {
    try {
      System.out.print("Enter ticket ID: ");
      String ticketID = sc.next();
      sc.nextLine();
      return UUID.fromString(ticketID);
    } catch (IllegalArgumentException e) {
      sc.nextLine();
      throw new InputException("Cannot read 'ticketID': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to decide whether to reserve a parking spot.
   * @param sc the Scanner object used for reading user input.
   * @return true if the user wants to reserve a parking spot, false otherwise.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static boolean reserveParkingSpot(Scanner sc) throws AppException {
    for (;;) {
      try {
        System.out.print("Do you want to reserve a parking spot (Y/N)? ");
        String answer = sc.next();
        sc.nextLine();

        if (answer.equalsIgnoreCase("Y")) {
          return true;
        } else if (answer.equalsIgnoreCase("N")) {
          return false;
        }
        invalidChoice("Select Y or N. Please try again.", false);
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Employees
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to decide whether to edit a specific field of an employee. In case of an input error, an 
   * InputException will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @param employee the Employee object being edited, can be null if creating a new employee.
   * @param field the name of the field being edited.
   * @return "Y" if the user wants to edit the field, "N" otherwise.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static String readEditEmployee(Scanner sc, Employee employee, String field) throws AppException {
    for (;;) {
      try {
        if (employee == null) System.out.printf("Edit employee's %s? (Y/N) ", field);
        else System.out.printf("Edit employee '%s'? (Y/N) ", employee);
        String answer = sc.next();
        sc.nextLine();
        
        if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("N")) {
          return answer.toUpperCase();
        }
        invalidChoice("Select Y or N. Please try again.", false);
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the employee's name. In case of an input error, an InputException will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @return the entered employee name as a String.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static String readEmployeeName(Scanner sc) throws AppException {
    try {
      System.out.print("Enter employee name: ");
      return sc.nextLine();
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter an integer value for a specific employee field. In case of an input error, an 
   * InputException will be thrown and an AppException will be thrown if a critical and unrecoverable error occurs
   * while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @param msg the message indicating which field the user is entering.
   * @return the entered integer value.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static int readEmployeeIntField(Scanner sc, String msg) throws InputException, AppException {
    try {
      System.out.printf("Enter %s ", msg);
      int value = sc.nextInt();
      sc.nextLine();
      return value;
    } catch (InputMismatchException e) {
      sc.nextLine();
      throw new InputException("Cannot read 'employee's " + msg + "': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select the employee's job title from a list of available job titles. In case of an input 
   * error, an InputException will be thrown and an AppException will be thrown if a critical and unrecoverable error
   * occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the selected JobTitle enum value, see {@link JobTitle} for available job titles.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static JobTitle readEmployeeJobTitle(Scanner sc) throws InputException, AppException {
    JobTitle jobTitle;
    do {
      System.out.println("Select the employee's job title: ");
      int[] count = { 1 };
      Arrays.stream(JobTitle.values()).forEach(t -> System.out.printf("%d. %s\n", count[0]++, t.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'employee's job title': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      jobTitle = switch (choice) {
        case 1 -> JobTitle.CURATOR;
        case 2 -> JobTitle.ZOOKEEPER;
        case 3 -> JobTitle.VETERINARIAN;
        case 4 -> JobTitle.VETERINARY_TECHNICIAN;
        case 5 -> JobTitle.GENERAL_DIRECTOR;
        case 6 -> JobTitle.OPERATIONS_DIRECTOR;
        case 7 -> JobTitle.HR_MANAGER;
        case 8 -> JobTitle.HR_ASSISTANT;
        case 9 -> JobTitle.TICKETS_MANAGER;
        case 10 -> JobTitle.EVENTS_MANAGER;
        case 11 -> JobTitle.PUBLIC_RELATIONS_MANAGER;
        case 12 -> JobTitle.FINANCE_MANAGER;
        case 13 -> JobTitle.EDUCATOR;
        case 14 -> JobTitle.ZOOLOGIST;
        case 15 -> JobTitle.SECURITY_OFFICER;
        case 16 -> JobTitle.SECURITY_MANAGER;
        case 17 -> JobTitle.PARK_MANAGER;
        case 18 -> JobTitle.CLEANING_STAFF;
        case 19 -> JobTitle.MAINTENANCE_STAFF;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (jobTitle == null);
    
    return jobTitle;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select the day of week the day of starts. In case of an input error, an InputException will be 
   * thrown and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the selected DayOfWeek enum value.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static DayOfWeek readEmployeeDayOfWeek(Scanner sc) throws InputException, AppException {
    DayOfWeek dayOfWeek;
    do {
      System.out.println("Select the day of the week the day off starts: ");
      int[] count = { 1 };
      Arrays.stream(DayOfWeek.values()).forEach(d -> System.out.printf("%d. %s\n", count[0]++, d.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'employee's day of the week': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      dayOfWeek = switch (choice) {
        case 1 -> DayOfWeek.MONDAY;
        case 2 -> DayOfWeek.TUESDAY;
        case 3 -> DayOfWeek.WEDNESDAY;
        case 4 -> DayOfWeek.THURSDAY;
        case 5 -> DayOfWeek.FRIDAY;
        case 6 -> DayOfWeek.SATURDAY;
        case 7 -> DayOfWeek.SUNDAY;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (dayOfWeek == null);
    
    return dayOfWeek;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the employee's birthdate in the format YYYY-MM-DD. In case of an input error, an
   * InputException will be thrown and an AppException will be thrown if a critical and unrecoverable error occurs
   * while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the entered birthdate as a LocalDate object.
   * @throws InputException if an error occurs while reading or parsing user input.
   * @throws AppException if a critical and unrecoverable error occurs.
   */
  protected static LocalDate readEmployeeBirthDate(Scanner sc) throws InputException, AppException {
    try {
      System.out.print("Enter employee birthdate (YYYY-MM-DD): ");
      LocalDate birthDate = LocalDate.parse(sc.next());
      sc.nextLine();
      return birthDate;
    } catch (DateTimeParseException e) {
      sc.nextLine();
      throw new InputException("Cannot read 'employee's birthdate': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Enclosures
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to edit a specific field of an enclosure with a yes/no question. An AppException will be thrown
   * if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @param enclosure the Enclosure object being edited, can be null.
   * @param field the specific field of the enclosure to be edited.
   * @param question the question to ask the user.
   * @return the user's answer as a string ("Y" or "N").
   * @throws AppException if a critical and unrecoverable error occurs.
   */
  protected static String readEditEnclosure(Scanner sc, Enclosure enclosure, String field, String question) throws AppException {
    for (;;) {
      try {
        if (enclosure == null) System.out.printf("%s enclosure's %s? (Y/N) ", question, field);
        else System.out.printf("%s enclosure '%s'? (Y/N) ", question, enclosure);

        String answer = sc.next();
        sc.nextLine();
        
        if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("N")) {
          return answer.toUpperCase();
        } 
        invalidChoice("Select Y or N. Please try again", false);
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select the type of enclosure. In case of an input error, an InputException will be thrown and
   * an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the selected EnclosureType enum value, see {@link EnclosureType} for available enclosure types.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static EnclosureType readEnclosureType(Scanner sc) throws InputException, AppException {
    EnclosureType enclosureType;

    do {
      System.out.println("Select the enclosure type: ");
      int[] count = { 1 };
      Arrays.stream(EnclosureType.values()).forEach(e -> System.out.printf("%d. %s\n", count[0]++, e.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'enclosure type': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      enclosureType = switch (choice) {
        case 1 -> EnclosureType.RAPTORS_PARK;
        case 2 -> EnclosureType.FLYING_CAGE;
        case 3 -> EnclosureType.POOL_PARK;
        case 4 -> EnclosureType.FREE_PARK;
        case 5 -> EnclosureType.CENTRAL_BUILDING;
        case 6 -> EnclosureType.TICKETS_KIOSK;
        case 7 -> EnclosureType.VET_CENTER;
        case 8 -> EnclosureType.FOOD_STORE;
        case 9 -> EnclosureType.PARKING_LOT;
        case 10 -> EnclosureType.SURVEILLANCE_BUILDING;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (enclosureType == null);
    
    return enclosureType;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select the safety level of an enclosure. In case of an input error, an InputException will be 
   * thrown and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the selected SafetyLevel enum value, see {@link SafetyLevel} for available safety levels.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static SafetyLevel readSafetyLevel(Scanner sc) throws InputException, AppException {
    SafetyLevel safetyLevel;
    
    do {
      System.out.println("Select the safety level: ");
      int[] count = { 1 };
      Arrays.stream(SafetyLevel.values()).forEach(s -> System.out.printf("%d. %s\n", count[0]++, s.name()));

      System.out.println("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'safety level': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      safetyLevel = switch (choice) {
        case 1 -> SafetyLevel.LOW;
        case 2 -> SafetyLevel.MEDIUM;
        case 3 -> SafetyLevel.HIGH;
        case 4 -> SafetyLevel.EMERGENCY;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (safetyLevel == null);
    
    return safetyLevel;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the security level of an enclosure. In case of an input error, an InputException will be 
   * thrown and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @param fieldName the name of the field for which the security level is being entered.
   * @return the entered security level as an integer (0-100).
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static int readEnclosureIntField(Scanner sc, String fieldName) throws InputException, AppException {
    try {
      System.out.printf("Enter %s: ", fieldName);
      int value = sc.nextInt();
      sc.nextLine();
      return value;
    } catch (InputMismatchException e) {
      sc.nextLine();
      throw new InputException("Cannot read '" + fieldName + "': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Special events
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the time of a special event. In case of an input error, an InputException will be thrown
   * and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the entered time as a LocalTime object.
   * @throws InputException if an error occurs while reading or parsing user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static LocalTime readSpecialEventTime(Scanner sc) throws InputException, AppException {
    try {
      System.out.print("Please enter a time (HH:mm (24h format)): ");
      LocalTime time = LocalTime.parse(sc.next());
      sc.nextLine();
      return time;
    } catch (DateTimeParseException e) {
      sc.nextLine();
      throw new InputException("Cannot read 'special event time': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the date of a special event. In case of an input error, an InputException will be thrown
   * and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the entered date as a LocalDate object.
   * @throws InputException if an error occurs while reading or parsing user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static LocalDate readSpecialEventDate(Scanner sc) throws InputException, AppException {
    try {
      System.out.print("Please enter a date (YYYY-MM-DD): ");
      LocalDate date = LocalDate.parse(sc.next());
      sc.nextLine();
      return date;
    } catch (DateTimeParseException e) {
      throw new InputException("Cannot read 'special event date': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter a specific field of a special event. In case of an input error, an AppException will be
   * thrown.
   * @param sc the Scanner object used for reading user input.
   * @param field the name of the field to be entered.
   * @return the entered value as a String.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static String readSpecialEventField(Scanner sc, String field) throws AppException {
    try {
      System.out.printf("Enter event's %s: ", field);
      return sc.nextLine();
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select the type of special event. In case of an input error, an InputException will be thrown
   * and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the selected EventType enum value, see {@link EventType} for available event types.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static EventType readSpecialEventType(Scanner sc) throws InputException, AppException {
    EventType eventType;
    do {
      System.out.println("Select the event's type: ");
      int[] count = { 1 };
      Arrays.stream(EventType.values()).forEach(e -> System.out.printf("%d. %s\n", count[0]++, e.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'event type': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      eventType = switch (choice) {
        case 1 -> EventType.SCHOOL;
        case 2 -> EventType.GROUP;
        case 3 -> EventType.SUMMER_CAMP;
        case 4 -> EventType.VIP;
        case 5 -> EventType.EMERGENCY;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (eventType == null);
    
    return eventType;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Vehicles
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to select the vehicle type. In case of an input error, an InputException will be thrown and an
   * AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the select vehicle type enum value, see {@link VehicleType} for available vehicle types.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  public static VehicleType readVehicleType(Scanner sc) throws InputException, AppException {
    VehicleType vehicleType;
    do {
      System.out.println("Select the vehicle type: ");
      int[] count = { 1 };
      Arrays.stream(VehicleType.values()).forEach(t -> System.out.printf("%d. %s\n", count[0]++, t.name()));

      System.out.print("Enter your choice: ");
      int choice;
      try {
        choice = sc.nextInt();
        sc.nextLine();
      } catch (InputMismatchException e) {
        sc.nextLine();
        throw new InputException("Cannot read 'vehicle type': " + e.getMessage());
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
      vehicleType = switch (choice) {
        case 1 -> VehicleType.CAR;
        case 2 -> VehicleType.MOTORCYCLE;
        case 3 -> VehicleType.TRUCK;
        case 4 -> VehicleType.HELICOPTER;
        default -> {
          invalidChoice("", true);
          yield null;
        }
      };
    } while (vehicleType == null);
    
    return vehicleType;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter a specific field of a vehicle. In case of an input error, an AppException will be
   * thrown.
   * @param sc the Scanner object used for reading user input.
   * @param field the name of the field to be entered.
   * @return the entered value as a String.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  public static String readVehicleField(Scanner sc, String field) throws AppException {
    try {
      System.out.printf("Enter vehicle's %s: ", field);
      return sc.nextLine();
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter a specific integer field of a vehicle. In case of an input error, an InputException will 
   * be thrown and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @param field the name of the field to be entered.
   * @return the entered value as an int.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  public static int readVehicleIntField(Scanner sc, String field) throws InputException, AppException {
    try {
      System.out.printf("Enter vehicle's %s: ", field);
      int value = sc.nextInt();
      sc.nextLine();
      return value;
    } catch (InputMismatchException e) {
      sc.nextLine();
      throw new InputException("Cannot read vehicle's '" + field + "': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter a specific double field of a vehicle. In case of an input error, an InputException will
   * be thrown and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @param field the name of the field to be entered.
   * @return the entered value as a double.
   * @throws InputException if an error occurs while reading user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  public static double readVehicleDoubleField(Scanner sc, String field) throws InputException, AppException {
    try {
      System.out.printf("Enter vehicle's %s: ", field);
      double value = sc.nextDouble();
      sc.nextLine();
      return value;
    } catch (InputMismatchException e) {
      sc.nextLine();
      throw new InputException("Cannot read vehicle's '" + field + "': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to decide whether to edit a specific field of a vehicle. In case of an input error, an 
   * AppException will be thrown.
   * @param sc the Scanner object used for reading user input.
   * @param vehicle the vehicle object to be edited.
   * @param field the name of the field to be edited.
   * @return the user's choice as a String ("Y" or "N").
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static String readEditVehicle(Scanner sc, Vehicle vehicle, String field) throws AppException {
    for (;;) {
      try {
        if (vehicle == null) System.out.printf("Edit vehicle's %s? (Y/N) ", field);
        else System.out.printf("Edit vehicle '%s'? (Y/N) ", vehicle);
        
        String answer = sc.next();
        sc.nextLine();

        if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("N")) {
          return answer.toUpperCase();
        }
        invalidChoice("Select Y or N. Please try again.", false);
      } catch (NoSuchElementException | IllegalStateException e) {
        sc.nextLine();
        throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Activities
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter a specific field of an activity. In case of an input error, an AppException will be
   * thrown.
   * @param sc the Scanner object used for reading user input.
   * @param field the name of the field to be entered.
   * @return the entered value as a String.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static String readActivityField(Scanner sc, String field) throws AppException {
    try {
      System.out.printf("Enter activity's %s: ", field);
      return sc.nextLine();
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the date and time of an activity. In case of an input error, an InputException will be 
   * thrown and an AppException will be thrown if a critical and unrecoverable error occurs while reading user input.
   * @param sc the Scanner object used for reading user input.
   * @return the entered date and time as a LocalDateTime object.
   * @throws InputException if an error occurs while reading or parsing user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static LocalDateTime readActivityTms(Scanner sc) throws InputException, AppException {
    try {
      System.out.print("Please enter a date and time (yyyy-MM-dd HH:mm): ");
      return LocalDateTime.parse(sc.nextLine(), PARSING_DATE_TIME_FORMAT);
    } catch (DateTimeParseException e) {
      throw new InputException("Cannot read activity's 'date and time': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to enter the duration of an activity in minutes. In case of an input error, an InputException 
   * will be thrown and an AppException will be thrown if a critical and unrecoverable error occurs while reading
   * user input.
   * @param sc the Scanner object used for reading user input.
   * @return the entered duration as a Duration object.
   * @throws InputException if an error occurs while reading or converting user input.
   * @throws AppException if a critical and unrecoverable error occurs while reading user input.
   */
  protected static Duration readActivityDuration(Scanner sc) throws InputException, AppException {
    try {
      System.out.print("Please enter activity duration in minutes: ");
      Duration duration = Duration.ofMinutes(sc.nextLong());
      sc.nextLine();
      return duration;
    } catch (InputMismatchException | ArithmeticException e) {
      sc.nextLine();
      throw new InputException("Cannot read activity's 'duration': " + e.getMessage());
    } catch (NoSuchElementException | IllegalStateException e) {
      sc.nextLine();
      throw new AppException("Critical error occurred in '%s': %s".formatted(CURRENT_METHOD_NAME.get(), e.getMessage()));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Notifications handling
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sends a notification with the specified message and notification details. The notification is printed to the
   * console.
   * @param notification the notification details, see {@link ParkNotification}, including level and description.
   * @param message the message to be sent in the notification.
   * @param printDescription a boolean indicating whether to print the notification description along with the message.
   */
  private static void sendNotification(ParkNotification notification, String message, boolean printDescription) {
    if (!(message.isEmpty() || message.endsWith("."))) message += ".";
    System.out.println(
        notification.getLevel() + message + (printDescription ? "" + notification.getDescription() : "")
    );
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sends an error notification with the specified message and notification details. The notification is printed to the
   * console.
   * @param message the message to be sent in the notification.
   * @param printDescription a boolean indicating whether to print the notification description along with the message.
   */
  public static void error(String message, boolean printDescription) {
    ERROR.accept(message, printDescription);
  }
  
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sends an attention notification with the specified message and notification details. The notification is printed to
   * the console.
   * @param message the message to be sent in the notification.
   * @param printDescription a boolean indicating whether to print the notification description along with the message.
   */
  public static void attention(String message, boolean printDescription) {
    ATTENTION.accept(message, printDescription);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sends a warning notification with the specified message and notification details. The notification is printed to
   * the console.
   * @param message the message to be sent in the notification.
   * @param printDescription a boolean indicating whether to print the notification description along with the message.
   */
  public static void warning(String message, boolean printDescription) {
    WARNING.accept(message, printDescription);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sends an info notification with the specified message and notification details. The notification is printed to
   * the console.
   * @param message the message to be sent in the notification.
   * @param printDescription a boolean indicating whether to print the notification description along with the message.
   */
  public static void info(String message, boolean printDescription) {
    INFO.accept(message, printDescription);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sends an invalid input notification with the specified message and notification details. The notification is
   * printed to the console.
   * @param message the message to be sent in the notification.
   * @param printDescription a boolean indicating whether to print the notification description along with the message.
   */
  public static void invalidInput(String message, boolean printDescription) {
    INVALID_INPUT.accept(message, printDescription);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sends an invalid choice notification with the specified message and notification details. The notification is
   * printed to the console.
   * @param message the message to be sent in the notification.
   * @param printDescription a boolean indicating whether to print the notification description along with the message.
   */
  public static void invalidChoice(String message, boolean printDescription) {
    INVALID_CHOICE.accept(message, printDescription);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
