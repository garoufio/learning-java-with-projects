package chapter14.project;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;
import java.util.function.Consumer;

import chapter14.project.api.DinosaurCareSystemController;
import chapter14.project.api.DinosaurController;
import chapter14.project.api.EmployeeController;
import chapter14.project.api.EnclosureController;
import chapter14.project.api.SpecialEventsController;
import chapter14.project.api.TicketController;
import chapter14.project.api.Util;
import static chapter14.project.api.Util.error;
import static chapter14.project.api.Util.info;
import static chapter14.project.api.Util.invalidChoice;
import static chapter14.project.api.Util.invalidInput;
import chapter14.project.api.VehicleController;
import chapter14.project.entity.dinosaur.Dinosaur;
import chapter14.project.entity.dinosaur.DinosaurSize;
import chapter14.project.entity.dinosaur.DinosaurSpecies;
import chapter14.project.entity.dinosaur.DinosaurType;
import chapter14.project.entity.dinosaur.TerrestrialDinosaur;
import chapter14.project.entity.employee.Employee;
import chapter14.project.entity.employee.JobTitle;
import chapter14.project.entity.enclosure.Enclosure;
import chapter14.project.entity.enclosure.EnclosureType;
import chapter14.project.entity.enclosure.SafetyLevel;
import chapter14.project.entity.park.Park;
import chapter14.project.entity.ticket.RegularTicket;
import chapter14.project.entity.ticket.SeasonTicket;
import chapter14.project.entity.ticket.Ticket;
import chapter14.project.entity.ticket.TicketType;
import chapter14.project.entity.ticket.Visitor;
import chapter14.project.entity.vehicle.Car;
import chapter14.project.entity.vehicle.Helicopter;
import chapter14.project.entity.vehicle.Motorcycle;
import chapter14.project.entity.vehicle.Truck;
import chapter14.project.entity.vehicle.Vehicle;
import chapter14.project.exception.AppException;
import chapter14.project.service.DinosaurCareSystemService;
import chapter14.project.service.DinosaurService;
import chapter14.project.service.EmployeeService;
import chapter14.project.service.EnclosureService;
import chapter14.project.service.SpecialEventsService;
import chapter14.project.service.TicketService;
import chapter14.project.service.VehicleService;

/**
 * Main application class for managing Mesozoic Eden Park. It handles the initialization of services,
 * controllers, and the main application loop.  It provides the main menu and handles user interactions.
 * It also manages the park's activities, special events, and visitor interactions, coordinates between
 * different controllers and services to ensure smooth park operations.
 */
public class App {
  
  public static final int MAX_DAILY_VISITORS = 300;
  public static final int MAX_DINOSAURS = 50;
  public static final int MAX_EMPLOYEES = 50;
  public static final int MAX_ENCLOSURES = 20;
  public static final int MAX_VEHICLES = 40;
  public static final int MAX_DAILY_SPECIAL_EVENTS = 5;
  
  private final DinosaurCareSystemController dinosaurCareSystemController;
  private final DinosaurController dinosaurController;
  private final EmployeeController employeeController;
  private final TicketController ticketController;
  private final EnclosureController enclosureController;
  private final SpecialEventsController specialEventsController;
  private final VehicleController vehicleController;
  private final Park park;
  // Use scanner for reading input from the user
  private final Scanner sc;
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Constructs the main application, initializing services, controllers, and the park. It sets up the necessary
   * components for managing Mesozoic Eden Park.
   */
  public App() {
    sc = new Scanner(System.in);
    
    // creation of Services
    DinosaurCareSystemService dinosaurCareSystemService = new DinosaurCareSystemService();
    DinosaurService dinosaurService = new DinosaurService(createDinosaurs());
    EmployeeService employeeService = new EmployeeService(createEmployees());
    EnclosureService enclosureService = new EnclosureService(createEnclosures(dinosaurService, employeeService));
    TicketService ticketService = new TicketService(createTickets());
    SpecialEventsService eventsService = new SpecialEventsService();
    VehicleService vehicleService = new VehicleService(createVehicles());
    // creation of controllers
    dinosaurCareSystemController = new DinosaurCareSystemController(sc, dinosaurCareSystemService);
    dinosaurController = new DinosaurController(sc, dinosaurService, enclosureService, dinosaurCareSystemService);
    employeeController = new EmployeeController(sc, employeeService, enclosureService);
    ticketController = new TicketController(sc, ticketService);
    enclosureController = new EnclosureController(sc, enclosureService, dinosaurCareSystemService);
    specialEventsController = new SpecialEventsController(sc, eventsService, ticketService);
    vehicleController = new VehicleController(sc, vehicleService);
    
    // populate Dinosaur Care System
    Consumer<Dinosaur> addDinosaur = d -> dinosaurCareSystemService.addDinosaurs(d);
    dinosaurService.getAllDinosaurs().forEach(addDinosaur);
    Consumer<Enclosure> addEnclosure = e -> dinosaurCareSystemService.addEnclosures(e);
    enclosureService.getAllEnclosures().forEach(addEnclosure);
    
    park = new Park();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * The main entry point of the application. It creates an instance of the App class and starts the application.
   * @param args command-line arguments passed to the application
   */
  public static void main(String[] args) {
    App app = new App();
    app.start();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Starts the main loop of the application, displaying the menu and handling user input. This loop continues until
   * the user chooses to exit the application.
   */
  public void start() {
    // this is the main loop of the application. It will keep running until the user decides to exit
    while (true) {
      try {
        displayMenu();
        int choice = sc.nextInt();
        sc.nextLine();
        handleMenuChoice(choice);
      } catch (InputMismatchException e) {
        invalidInput("Enter an integer number between 1 and 8.", true);
        sc.nextLine();
      } catch (NoSuchElementException | AppException e) {
        error(
            "Error while managing Mesozoic Eden Park: %s.\nApp is terminating with errors.".formatted(e.getMessage()),
            false
        );
        System.exit(1);
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Displays the main menu of the application, showing the available options to the user. The user can then make a
   * selection by entering the corresponding number.
   */
  public void displayMenu() {
    System.out.print("""
      
      Welcome to Mesozoic Eden Park Manager
      1. Manage Dinosaurs
      2. Manage Park Employees
      3. Manage Tickets
      4. Manage Enclosures
      5. Manage Vehicles
      6. Handle Special Events
      7. Dinosaur Care System
      8. Park Information
      9. Exit
      Enter your choice:\t"""
    );
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Handles the user's menu choice by invoking the appropriate controller method based on the selected option.
   * @param choice the menu option selected by the user
   */
  public void handleMenuChoice(int choice) {
    switch (choice) {
      case 1 -> dinosaurController.manageDinosaurs();
      case 2 -> employeeController.manageEmployees();
      case 3 -> ticketController.manageTickets();
      case 4 -> enclosureController.manageEnclosures();
      case 5 -> vehicleController.manageVehicles();
      case 6 -> specialEventsController.handleSpecialEvents();
      case 7 -> dinosaurCareSystemController.manageDinosaurCareSystem();
      case 8 -> displayParkInformation();
      case 9 -> {
        System.out.println("App is terminating.");
        System.exit(0);
      }
      default -> invalidChoice("", true);
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Objects initialization
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Creates and returns a set of sample dinosaurs for the application.
   * @return a set of sample dinosaurs.
   */
  private static Set<Dinosaur> createDinosaurs() {
    Set<Dinosaur> dinosaurs = new HashSet<>();
    Consumer<Dinosaur> addDinosaur = d -> dinosaurs.add(d);
    
    Arrays.asList(
        new TerrestrialDinosaur(
            "Claire",
            LocalDate.of(2020, 5, 15),
            DinosaurType.CARNIVORE,
            DinosaurSpecies.VELOCIRAPTOR,
            DinosaurSize.MEDIUM,
            68,
            217,
            65
        ),
        new TerrestrialDinosaur(
            "Jago",
            LocalDate.of(1996, 10, 9),
            DinosaurType.CARNIVORE,
            DinosaurSpecies.TYRANNOSAURUS,
            DinosaurSize.BIG,
            77,
            412,
            48
        ),
        new TerrestrialDinosaur(
            "Margot",
            LocalDate.of(1999, 4, 23),
            DinosaurType.HERBIVORE,
            DinosaurSpecies.BRACHIOSAURUS,
            DinosaurSize.BIG,
            67,
            408,
            35
        ),
        new TerrestrialDinosaur(
            "Hermes",
            LocalDate.of(2021, 3, 30),
            DinosaurType.HERBIVORE,
            DinosaurSpecies.STEGOSAURUS,
            DinosaurSize.BIG,
            51,
            334,
            27
        )
    ).forEach(addDinosaur);

    return dinosaurs;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Creates and returns a set of sample enclosures for the application.
   * @param dinosaurService the service used to retrieve dinosaurs for the enclosures.
   * @param employeeService the service used to retrieve employees for the enclosures.
   * @return a set of sample enclosures.
   */
  private Set<Enclosure> createEnclosures(DinosaurService dinosaurService, EmployeeService employeeService) {
    Set<Enclosure> enclosures = new HashSet<>();
    Consumer<Enclosure> addEnclosure = e -> enclosures.add(e);
    
    Arrays.asList(
        new Enclosure(
            EnclosureType.RAPTORS_PARK,
            SafetyLevel.HIGH,
            getDinosaursByEnclosure(dinosaurService, EnclosureType.RAPTORS_PARK),
            getEmployeesByEnclosure(employeeService, EnclosureType.RAPTORS_PARK),
            98
        ),
        new Enclosure(
            EnclosureType.FREE_PARK,
            SafetyLevel.MEDIUM,
            getDinosaursByEnclosure(dinosaurService, EnclosureType.FREE_PARK),
            getEmployeesByEnclosure(employeeService, EnclosureType.FREE_PARK),
            95
        ),
        new Enclosure(
            EnclosureType.CENTRAL_BUILDING,
            SafetyLevel.LOW,
            getDinosaursByEnclosure(dinosaurService, EnclosureType.CENTRAL_BUILDING),
            getEmployeesByEnclosure(employeeService, EnclosureType.CENTRAL_BUILDING),
            90
        ),
        new Enclosure(
            EnclosureType.TICKETS_KIOSK,
            SafetyLevel.LOW,
            getDinosaursByEnclosure(dinosaurService, EnclosureType.TICKETS_KIOSK),
            getEmployeesByEnclosure(employeeService, EnclosureType.TICKETS_KIOSK),
            85
        ),
        new Enclosure(
            EnclosureType.VET_CENTER,
            SafetyLevel.MEDIUM,
            getDinosaursByEnclosure(dinosaurService, EnclosureType.VET_CENTER),
            getEmployeesByEnclosure(employeeService, EnclosureType.VET_CENTER),
            92
        ),
        new Enclosure(
            EnclosureType.FOOD_STORE,
            SafetyLevel.MEDIUM,
            getDinosaursByEnclosure(dinosaurService, EnclosureType.FOOD_STORE),
            getEmployeesByEnclosure(employeeService, EnclosureType.FOOD_STORE),
            85
        ),
        new Enclosure(
            EnclosureType.PARKING_LOT,
            SafetyLevel.LOW,
            getDinosaursByEnclosure(dinosaurService, EnclosureType.PARKING_LOT),
            getEmployeesByEnclosure(employeeService, EnclosureType.PARKING_LOT),
            80
        ),
        new Enclosure(
            EnclosureType.SURVEILLANCE_BUILDING,
            SafetyLevel.MEDIUM,
            getDinosaursByEnclosure(dinosaurService, EnclosureType.SURVEILLANCE_BUILDING),
            getEmployeesByEnclosure(employeeService, EnclosureType.SURVEILLANCE_BUILDING),
            90
        )
    ).forEach(addEnclosure);
    
    return enclosures;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Creates and returns a set of sample employees for the application.
   * @return a set of sample employees.
   */
  private Set<Employee> createEmployees() {
    Set<Employee> employees = new HashSet<>();
    Consumer<Employee> addEmployee = e -> employees.add(e);
    
    Arrays.asList(
        new Employee(
            "Mike",
            JobTitle.ZOOLOGIST,
            7,
            LocalDate.of(1986, 1, 10)
        ),
        new Employee("Elsa",
            JobTitle.ZOOLOGIST,
            17,
            LocalDate.of(1979, 10, 17)
        ),
        new Employee("Laura",
            JobTitle.CURATOR,
            2,
            LocalDate.of(1999, 5, 19)
        ),
        new Employee(
            "Loren",
            JobTitle.CURATOR,
            2,
            LocalDate.of(2001, 5, 3)
        ),
        new Employee(
            "Maria",
            JobTitle.CURATOR,
            7,
            LocalDate.of(1998, 2, 25)
        ),
        new Employee(
            "Mathew",
            JobTitle.CURATOR,
            10,
            LocalDate.of(1992, 8, 31)
        ),
        new Employee(
            "Juan",
            JobTitle.VETERINARIAN,
            9,
            LocalDate.of(1990, 11, 12)
        ),
        new Employee(
            "Jessie",
            JobTitle.VETERINARIAN,
            12,
            LocalDate.of(1990, 4, 21)
        ),
        new Employee(
            "Oscar",
            JobTitle.VETERINARY_TECHNICIAN,
            8,
            LocalDate.of(1992, 12, 1)
        ),
        new Employee(
            "Philip",
            JobTitle.GENERAL_DIRECTOR,
            11,
            LocalDate.of(1986, 7, 10)
        ),
        new Employee(
            "Lisa",
            JobTitle.EVENTS_MANAGER,
            12,
            LocalDate.of(1995, 11, 11)
        ),
        new Employee(
            "David",
            JobTitle.HR_MANAGER,
            15,
            LocalDate.of(1986, 9, 29)
        ),
        new Employee(
            "Jimmy",
            JobTitle.HR_ASSISTANT,
            3,
            LocalDate.of(1997, 7, 6)
        ),
        new Employee(
            "Antony",
            JobTitle.FINANCE_MANAGER,
            17,
            LocalDate.of(1988, 9, 20)
        ),
        new Employee(
            "Larry",
            JobTitle.SECURITY_MANAGER,
            24,
            LocalDate.of(1980, 2, 11)
        ),
        new Employee(
            "James",
            JobTitle.SECURITY_OFFICER,
            12,
            LocalDate.of(1991, 1, 1)
        ),
        new Employee(
            "Nina",
            JobTitle.SECURITY_OFFICER,
            9,
            LocalDate.of(1994, 8, 25)
        ),
        new Employee(
            "Henry",
            JobTitle.PARK_MANAGER,
            7,
            LocalDate.of(1999, 12, 5)
        ),
        new Employee(
            "Sophie",
            JobTitle.TICKETS_MANAGER,
            4,
            LocalDate.of(2002, 6, 7)
        ),
        new Employee(
            "Sousan",
            JobTitle.TICKETS_MANAGER,
            8,
            LocalDate.of(2000, 3, 3)
        ),
        new Employee(
            "Paula",
            JobTitle.CLEANING_STAFF,
            12,
            LocalDate.of(1989, 6, 16)
        ),
        new Employee(
            "Laura",
            JobTitle.CLEANING_STAFF,
            10,
            LocalDate.of(1992, 4, 22)
        ),
        new Employee(
            "Fenia",
            JobTitle.CLEANING_STAFF,
            5,
            LocalDate.of(1998, 10, 30)
        ),
        new Employee(
            "Robert",
            JobTitle.MAINTENANCE_STAFF,
            6,
            LocalDate.of(1995, 5, 9)
        ),
        new Employee(
            "Howard",
            JobTitle.MAINTENANCE_STAFF,
            17,
            LocalDate.of(1983, 11, 19)
        )
    ).forEach(addEmployee);
    
    return employees;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Creates and returns a set of sample tickets for the application.
   * @return a set of sample tickets.
   */
  private Set<Ticket> createTickets() {
    Set<Ticket> tickets = new HashSet<>();
    Consumer<Ticket> addTicket = t -> tickets.add(t);
    
    Arrays.asList(
        new RegularTicket(
            TicketType.CHILD,
            new Visitor("Steve", "Cole", "6987898678"),
            true
        ),
        new RegularTicket(
            TicketType.CHILD,
            new Visitor("Moana", "Cole", "6987898678"),
            true
        ),
        new RegularTicket(
            TicketType.ADULT,
            new Visitor("Henry", "Cole", "6987898678"),
            true
        ),
        new Ticket(
            TicketType.ADULT,
            new Visitor("Ariana", "Harris", "6986564123")
        ),
        new RegularTicket(
            TicketType.ELDER,
            new Visitor("Louis", "Farrel", "6944455661"),
            false
        ),
        new SeasonTicket(
            TicketType.SEASON_6,
            new Visitor("Sousan", "Ronald", "6955858578"),
            LocalDate.of(2025, 11, 1)
        )
    ).forEach(addTicket);
    
    return tickets;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Creates and returns a set of sample vehicles for the application.
   * @return a set of sample vehicles.
   */
  private Set<Vehicle> createVehicles() {
    Set<Vehicle> vehicles = new HashSet<>();
    Consumer<Vehicle> addVehicle = v -> vehicles.add(v);
    
    Arrays.asList(
        new Car(
            "Toyota",
            "RAV4",
            2020,
            "White",
            4,
            180
        ),
        new Car(
            "Toyota",
            "RAV4",
            2022,
            "White",
            4, 200
        ),
        new Car(
            "Ford",
            "Raptor",
            2024,
            "White",
            4,
            200
        ),
        new Car(
            "Ford",
            "Raptor",
            2025,
            "White",
            4,
            200
        ),
        new Car(
            "Jeep",
            "Wrangler",
            2021,
            "White",
            4,
            190
        ),
        new Car(
            "Jeep",
            "Wrangler",
            2021,
            "White",
            4,
            190
        ),
        new Truck(
            "Volvo",
            "FMX",
            2021,
            "White",
            6,
            5,
            130,
            15000
        ),
        new Truck(
            "Volvo",
            "FMX",
            2024,
            "White",
            6,
            5,
            130,
            15000
        ),
        new Truck(
            "Volvo",
            "FH 16",
            2023,
            "White",
            6,
            5,
            130,
            20000
        ),
        new Truck(
            "Volvo",
            "FH 16",
            2025,
            "White",
            6,
            5,
            130,
            20000
        ),
        new Motorcycle(
            "Suzuki",
            "V-Strom 600",
            2022,
            "White",
            2,
            180
        ),
        new Motorcycle(
            "Suzuki",
            "V-Strom 600",
            2022,
            "White",
            2,
            180
        ),
        new Helicopter(
            "Agusta",
            "AW109 GrandNew",
            2025,
            "White",
            8,
            283,
            681,
            3050,
            3200
        ),
        new Helicopter(
            "Agusta",
            "AW09",
            2025,
            "White",
            8,
            260,
            800,
            2900,
            1500
        )
    ).forEach(addVehicle);
    
    return vehicles;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Park management
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Checks and prints the current status of the park. It prints whether the park is open or closed and the
   * corresponding opening or closing hours.
   */
  private void checkParkStatus() {
    if (park.getParkStatus()) {
      info("The Park is open until %s.".formatted(Park.CLOSING_HOUR.format(Util.TIME_FORMAT)), false);
    } else {
      info(
          "The Park will welcome its guests tomorrow from %s".formatted(Park.OPENING_HOUR.format(Util.TIME_FORMAT)),
          false
      );
    }
    System.out.println();
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  private void displayParkInformation() {
    checkParkStatus();
    info("""
        
        In the Park there are currently %d dinosaurs, %d employees, %d enclosures, and %d vehicles.
        The Park can accommodate up to %d dinosaurs, %d employees, %d enclosures, and %d vehicles.
        The Park can accommodate up to %d visitors per day.
        The Park can host up to %d special events per day.""".formatted(
            dinosaurController.getDinosaursCount(), employeeController.getEmployeesCount(),
            enclosureController.getEnclosuresCount(), vehicleController.getVehiclesCount(),
            MAX_DINOSAURS, MAX_EMPLOYEES, MAX_ENCLOSURES, MAX_VEHICLES, MAX_DAILY_VISITORS, MAX_DAILY_SPECIAL_EVENTS
          ),
        false
    );
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  // Utility methods
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Retrieves a set of employees assigned to a specific enclosure type.
   * @param employeeService the service used to retrieve employees.
   * @param enclosureType the type of enclosure for which to retrieve employees.
   * @return a set of employees assigned to the specified enclosure type.
   */
  private Set<Employee> getEmployeesByEnclosure(EmployeeService employeeService, EnclosureType enclosureType) {
    Set<Employee> employees = new HashSet<>();
    
    Consumer<JobTitle> addEmployee = j -> employees.addAll(employeeService.getEmployees(j));
    enclosureType.getEmployeeJobTitles().forEach(addEmployee);
    
    return employees;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Retrieves a set of dinosaurs assigned to a specific enclosure type.
   * @param dinosaurService the service used to retrieve dinosaurs.
   * @param enclosureType the type of enclosure for which to retrieve dinosaurs.
   * @return a set of dinosaurs assigned to the specified enclosure type.
   */
  private Set<Dinosaur> getDinosaursByEnclosure(DinosaurService dinosaurService, EnclosureType enclosureType) {
    Set<Dinosaur> dinosaurs = new HashSet<>();
    Consumer<DinosaurSpecies> addDinosaur = d -> dinosaurs.addAll(dinosaurService.getDinosaurs(d));
    enclosureType.getDinosaurSpecies().forEach(addDinosaur);

    return dinosaurs;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
