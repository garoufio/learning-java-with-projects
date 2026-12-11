package chapter14.project.api;

import chapter14.project.collections.EmployeeComparator;
import chapter14.project.entity.employee.Employee;
import chapter14.project.entity.employee.JobTitle;
import chapter14.project.entity.enclosure.Enclosure;
import chapter14.project.exception.AppException;
import chapter14.project.exception.InputException;
import chapter14.project.service.EmployeeService;
import chapter14.project.service.EnclosureService;
import static chapter14.project.api.Util.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

/**
 * The EmployeeController class is responsible for managing employees in the DinosaurCase system. It provides methods 
 * to add, edit, remove, and view employees, as well as manage their schedules.
 */
public class EmployeeController {
  
  private EmployeeService employeeService;
  private EnclosureService enclosureService;
  private Scanner sc;
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Constructs an EmployeeController object. It initializes the controller with the Employee and Enclosure services and 
   * a Scanner object for user input.
   * @param sc Scanner for user input.
   * @param employeeService EmployeeService for managing employees.
   * @param enclosureService EnclosureService for managing enclosures.
   */
  public EmployeeController(Scanner sc, EmployeeService employeeService, EnclosureService enclosureService) {
    this.sc = sc;
    this.employeeService = employeeService;
    this.enclosureService = enclosureService;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Manages the main menu for employee-related operations, allowing the user to view, add, find, edit, and remove 
   * employees, as well as manage their schedules.
   */
  public void manageEmployees() {
    for (;;) {
      try {
        System.out.print("""
            
            Employees service:
            1. Show all Employees
            2. Add Employee
            3. Find Employee
            4. Edit Employee
            5. Remove Employee
            6. Employees schedule
            7. Return to main menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> printEmployees();
          case 2 -> addEmployee();
          case 3 -> findEmployee();
          case 4 -> editEmployee();
          case 5 -> removeEmployee();
          case 6 -> manageSchedule();
          case 7 -> {
            System.out.println();
            return;
          }
          default -> invalidChoiceNotification.accept("");
        }
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 7.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      } catch (AppException e) {
        errorNotification.accept("error while managing Employees: " + e.getMessage() + "\n");
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prints the list of employees to the console. If the list is empty or null, it displays a message indicating that 
   * no employees were added.
   * @param employees Collection of Employee objects to be printed.
   */
  private void printEmployees(Collection<Employee> employees) {
    if (employees == null || employees.isEmpty()) {
      infoBriefNotification.accept("No employees were added");
      return;
    }
    employees.stream().filter(e -> e != null).forEach(System.out::println);
  }
 
  //-------------------------------------------------------------------------------------------------------------------
  
  public void printEmployees() {
    for (;;) {
      try {
        System.out.print("""
            
            Employees service - Print employees sorted by
            1. No sorting
            2. Default
            3. Name
            4. Birthdate
            5. Age
            6. Job title
            7. Return to Employee Menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> printEmployees(employeeService.getAllEmployees());
          case 2 -> printEmployees(sortEmployees(employeeService.getAllEmployees(), null));
          case 3 -> printEmployees(sortEmployees(employeeService.getAllEmployees(), EmployeeComparator.BY_NAME));
          case 4 -> printEmployees(sortEmployees(employeeService.getAllEmployees(), EmployeeComparator.BY_BIRTHDATE));
          case 5 -> printEmployees(sortEmployees(employeeService.getAllEmployees(), EmployeeComparator.BY_AGE));
          case 6 -> printEmployees(sortEmployees(employeeService.getAllEmployees(), EmployeeComparator.BY_JOB_TITLE));
          case 7 -> System.out.println();
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 8) break;
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 7.");
        sc.nextLine();
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Adds a new employee by reading the necessary details from the user and assigning the employee to the appropriate 
   * enclosure(s).
   * @throws InputException if there is an error in the input provided by the user.
   */
  private void addEmployee() throws InputException {
    // read name
    String name = readEmployeeName(sc);
    LocalDate birthDate = readEmployeeBirthDate(sc);
    // read years of experience
    int yearsOfExperience = readEmployeeIntField(sc, "employee years of experience: ");
    // read job title
    JobTitle jobTitle = readEmployeeJobTitle(sc);
    Employee employee = new Employee(name, jobTitle, yearsOfExperience, birthDate);
    
    // add employee to all the related enclosures
    Set<Enclosure> enclosures = enclosureService.getAllEnclosures();
    if (enclosures.isEmpty()) {
      infoBriefNotification.accept(
          "no enclosures found for employee job title '%s'. Employee cannot be added.".formatted(jobTitle)
      );
      return;
    }
    enclosures.stream()
        .filter(e -> e.getEnclosureType().getEmployeeJobTitles().contains(jobTitle))
        .forEach(e -> {
          if (e.addEmployee(employee)) {
            infoBriefNotification.accept(
                "employee '%s' added to enclosure '%s'.".formatted(employee, e.getEnclosureType())
            );
          } else {
            infoBriefNotification.accept(
                "employee '%s' could not be added to enclosure '%s'.".formatted(employee, e.getEnclosureType())
            );
          }
        });
    employeeService.addEmployees(employee);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Finds an employee based on user input, allowing searches by name, job title, or detailed criteria.
   * The method interacts with the user through the console and prints the search results.
   */
  private void findEmployee() {
    for (;;) {
      try {
        System.out.printf("""
            
            Employees service - Search by:
            1. Employee name
            2. Employee job title
            3. Detailed search
            4. Return to employee menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine(); // Consume the newline character after nextInt()
        switch (choice) {
          case 1 -> {
            String name = readEmployeeName(sc);
            Set<Employee> employees = employeeService.getEmployee(name);
            if (employees.isEmpty()) infoBriefNotification.accept("employee '%s' not found.".formatted(name));
            else printEmployees(employees);
          }
          case 2 -> {
            JobTitle jobTitle = readEmployeeJobTitle(sc);
            Set<Employee> employees = employeeService.getEmployees(jobTitle);
            if (employees.isEmpty()) infoBriefNotification.accept("no employees(s) found for job title '%s'.".formatted(jobTitle));
            else printEmployees(employees);
          }
          case 3 -> {
            String name = readEmployeeName(sc);
            int yearsOfExperience = readEmployeeIntField(sc, "employee years of experience: ");
            JobTitle jobTitle = readEmployeeJobTitle(sc);
            Employee employee = employeeService.getEmployee(name, jobTitle, yearsOfExperience);
            if (employee == null) infoBriefNotification.accept("employee not found.");
            else infoBriefNotification.accept("employee found: '%s'.".formatted(employee));
          }
          case 4 -> System.out.println();
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 5) break;
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 4.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Edits the details of the given employee by prompting the user for changes to the name, job title, and years of 
   * experience.
   * @param employee the employee whose details are to be edited.
   * @throws InputException if there is an error in the input provided by the user.
   */
  private void editEmployeeDetails(Employee employee) throws InputException {
    // change name
    if (readEditEmployee(sc, null, "name").equals("Y")) {
      String newName = Util.readEmployeeName(sc);
      employee.setName(newName);
    }
    // change jobTitle
    if (readEditEmployee(sc, null, "job title").equals("Y")) {
      JobTitle newJobTitle = Util.readEmployeeJobTitle(sc);
      employee.setJobTitle(newJobTitle);
    }
    // change yearsOfExperience
    if (readEditEmployee(sc, null, "years of experience").equals("Y")) {
      int newYearsOfExperience = Util.readEmployeeIntField(sc, "employee years of experience: ");
      employee.setYearsOfExperience(newYearsOfExperience);
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Allows the user to edit an employee's details by choosing to search by name or using a detailed search.
   * The method interacts with the user through the console and updates the employee's information accordingly.
   */
  private void editEmployee() {
    for (;;) {
      try {
        System.out.print("""
            
            Employees service - Edit by:
            1. Name
            2. Detailed search
            3. Return to employee menu
            System.out.print("Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine(); // Consume the newline character after nextInt()
        switch (choice) {
          case 1 -> {
            String name = readEmployeeName(sc);
            Set<Employee> employees = employeeService.getEmployee(name);
            if (!employees.isEmpty()) {
              infoBriefNotification.accept("'%d' employees found with name '%s'.".formatted(employees.size(), name));
              for (Employee e : employees) {
                if (readEditEmployee(sc, e, null).equals("Y")) editEmployeeDetails(e);
              }
            } else infoBriefNotification.accept("employee with name '%s' not found.".formatted(name));
          }
          case 2 -> {
            String name = readEmployeeName(sc);
            int yearsOfExperience = readEmployeeIntField(sc, "employee years of experience: ");
            JobTitle jobTitle = readEmployeeJobTitle(sc);
            Employee employee = employeeService.getEmployee(name, jobTitle, yearsOfExperience);
            if (employee != null) {
              editEmployeeDetails(employee);
            } else infoBriefNotification.accept("employee not found.");
          }
          case 3 -> {
          }
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 4) break;
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 3.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes the specified employee from the given enclosure. If the enclosure does not exist or the removal fails, 
   * appropriate messages are displayed.
   * @param enclosure the enclosure from which the employee is to be removed.
   * @param employee the employee to be removed from the enclosure.
   */
  private void removeEmployeeFromEnclosure(Enclosure enclosure, Employee employee) {
    if (enclosure == null) {
      infoBriefNotification.accept("the enclosure for employee '%s' does not exist in the park.".formatted(employee.getName()));
    } else {
      if (enclosureService.removeEmployeeFromEnclosure(enclosure, employee)) {
        infoBriefNotification.accept("employee '%s' removed from the enclosure '%s'.".formatted(employee, enclosure.getEnclosureType()));
      } else {
        infoBriefNotification.accept("employee could not be removed from the enclosure.");

      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes the specified employee from the given list of enclosures. If the list is empty or the removal fails, 
   * appropriate messages are displayed.
   * @param enclosures the set of enclosures from which the employee is to be removed.
   * @param employee the employee to be removed from the list of enclosures.
   */
  public void removeEmployeeFromEnclosure(Set<Enclosure> enclosures, Employee employee) {
    if (enclosures == null || enclosures.isEmpty()) {
      infoBriefNotification.accept("the enclosure for employee '%s' does not exist in the park.".formatted(employee.getName()));
    } else {
      enclosures.forEach(e -> removeEmployeeFromEnclosure(e, employee));
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes the employee matching the specified name, job title, and years of experience. If no such employee is found, 
   * an appropriate message is displayed.
   * @param name the name of the employee to be removed.
   * @param jobTitle the job title of the employee to be removed.
   * @param yearsOfExperience the years of experience of the employee to be removed.
   */
  private void removeEmployee(String name, JobTitle jobTitle, int yearsOfExperience) {
    removeEmployee(employeeService.getEmployee(name, jobTitle, yearsOfExperience));
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Removes the specified employee from the DinosaurCare system. If the employee is not found or the removal fails, 
   * appropriate messages are displayed.
   * @param employee the employee to be removed from the system.
   */
  private void removeEmployee(Employee employee) {
    if (employee == null) {
      infoBriefNotification.accept("employee not found.");
      return;
    }
    
    // remove employee from the list
    if (employeeService.removeEmployee(employee)) {
      infoBriefNotification.accept("employee removed.");
      // remove employee from the related enclosure
      removeEmployeeFromEnclosure(enclosureService.getEnclosure(employee), employee);
    }
    else infoBriefNotification.accept("employee '%s' could not be removed.".formatted(employee));
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Prompts the user to remove an employee by various criteria such as name, job title, or detailed search.
   */
  private void removeEmployee() {
    for (;;) {
      try {
        System.out.print("""
            
            Employees service - Remove by:
            1. Employee name
            2. Employee job title
            3. Detailed search
            4. Return to employee menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> {
            String name = readEmployeeName(sc);
            Set<Employee> employees = employeeService.getEmployee(name);
            if (employees.isEmpty()) {
              infoBriefNotification.accept("employee with name '%s' not found.".formatted(name));
            } else {
              employees.forEach(this::removeEmployee);
            }
          }
          case 2 -> {
            JobTitle jobTitle = readEmployeeJobTitle(sc);
            Set<Employee> employees = employeeService.getEmployees(jobTitle);
            if (employees.isEmpty()) {
              infoBriefNotification.accept("no employees(s) found for job title '%s'".formatted(jobTitle));
            } else {
              employees.forEach(this::removeEmployee);
            }
          }
          case 3 -> {
            String name = readEmployeeName(sc);
            int yearsOfExperience = readEmployeeIntField(sc, "employee years of experience: ");
            JobTitle jobTitle = readEmployeeJobTitle(sc);
            removeEmployee(name, jobTitle, yearsOfExperience);
          }
          case 4 -> {
          }
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 5) break;
      } catch (InputMismatchException e) {
        invalidChoiceNotification.accept("select an integer number between 1 and 4.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Manages the schedule of employees, allowing the user to view the weekly schedule and set days off for employees.
   */
  private void manageSchedule() {
    for (;;) {
      try {
        System.out.print("""
            
            Employees service - Employees schedule management:
            1. Show employees schedule
            2. Set day off
            3. Return to employee menu
            Enter your choice:\t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> printEmployeesSchedule();
          case 2 -> setEmployeesDaysOff();
          case 3 -> {
            System.out.println();
            return;
          }
          default -> invalidChoiceNotification.accept("");
        }
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 3.");
        sc.nextLine();
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Displays the weekly schedule of employees based on various criteria such as all employees, employee name, job title, 
   * or detailed search.
   */
  private void printEmployeesSchedule() {
      for (;;) {
        try {
          System.out.print("""
              
              Employees service - Show weekly schedule by:
              1. All employees
              2. Employee name
              3. Employee job title
              4. Detailed search
              5. Return to employee menu
              Enter your choice:\t"""
          );
          int choice = sc.nextInt();
          sc.nextLine(); // Consume the newline character after nextInt()
          switch (choice) {
            case 1 -> employeeService.printEmployeesWorkingSchedule(employeeService.getAllEmployees());
            case 2 -> {
              String name = readEmployeeName(sc);
              Set<Employee> employees = employeeService.getEmployee(name);
              if (employees.isEmpty()) {
                infoBriefNotification.accept("employee with name '%s' not found.".formatted(name));
              } else {
                employeeService.printEmployeesWorkingSchedule(employees);
              }
            }
            case 3 -> {
              JobTitle jobTitle = readEmployeeJobTitle(sc);
              Set<Employee> employees = employeeService.getEmployees(jobTitle);
              if (employees.isEmpty()) {
                infoBriefNotification.accept("no employees(s) found for job title '%s'.".formatted(jobTitle));
              } else {
                employeeService.printEmployeesWorkingSchedule(employees);
              }
            }
            case 4 -> {
              String name = readEmployeeName(sc);
              int yearsOfExperience = readEmployeeIntField(sc, "employee years of experience: ");
              JobTitle jobTitle = readEmployeeJobTitle(sc);
              Employee employee = employeeService.getEmployee(name, jobTitle, yearsOfExperience);
              if (employee == null) {
                infoBriefNotification.accept("employee not found.");
              } else {
                employeeService.printEmployeeWorkingSchedule(employee);
              }
            }
            case 5 -> System.out.println();
            default -> invalidChoiceNotification.accept("");
          }
          if (choice > 0 && choice < 6) break;
        } catch (InputMismatchException e) {
          invalidInputNotification.accept("select an integer number between 1 and 5.");
          sc.nextLine();
        } catch (InputException e) {
          invalidInputNotification.accept(e.getMessage() + "\n");
        }
      }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sets the days off for the specified employee by prompting the user for the day of the week and the number of days off.
   * The calculated days off are then applied to the employee's schedule.
   * @param employee the employee for whom to set the days off.
   * @throws InputException if there is an error in the input provided by the user.
   */
  private void setEmployeeDaysOff(Employee employee) throws InputException {
    DayOfWeek dayOfWeek = Util.readEmployeeDayOfWeek(sc);
    int numberOfDays = Util.readEmployeeIntField(sc, "number of days off: ");
    LocalDate[] daysOff = employee.daysOff(dayOfWeek, numberOfDays); // calculate days off (from -> to)
    employeeService.setDaysOff(employee, daysOff);
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sets the days off for multiple employees based on user input, either by name or detailed search.
   * The user is prompted to select the method of search and then specify the days off for each employee found.
   */
  private void setEmployeesDaysOff() {
    for (;;) {
      try {
        System.out.print("""
            
            Employees service - Set Days Off by:
            1. Name
            2. Detailed search
            3. Return to employee menu
            Enter your choice: \t"""
        );
        int choice = sc.nextInt();
        sc.nextLine();
        switch (choice) {
          case 1 -> {
            String name = readEmployeeName(sc);
            Set<Employee> employees = employeeService.getEmployee(name);
            if (employees.isEmpty()) {
              infoBriefNotification.accept("employee with name '%s' not found.".formatted(name));
            } else {
              infoBriefNotification.accept("'%d' employees found with name '%s'".formatted(employees.size(), name));
              for (Employee e : employees) {
                if (readEditEmployee(sc, e, "schedule").equals("Y")) setEmployeeDaysOff(e);
              }
            }
          }
          case 2 -> {
            String name = readEmployeeName(sc);
            int yearsOfExperience = readEmployeeIntField(sc, "employee years of experience: ");
            JobTitle jobTitle = readEmployeeJobTitle(sc);
            Employee employee = employeeService.getEmployee(name, jobTitle, yearsOfExperience);
            if (employee == null) infoBriefNotification.accept("Employee not found.");
            else setEmployeeDaysOff(employee);
          }
          case 3 -> System.out.println();
          default -> invalidChoiceNotification.accept("");
        }
        if (choice > 0 && choice < 4) break;
      } catch (InputMismatchException e) {
        invalidInputNotification.accept("select an integer number between 1 and 3.");
        sc.nextLine();
      } catch (InputException e) {
        invalidInputNotification.accept(e.getMessage() + "\n");
      }
    }
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Sorts a collection of employees based on the provided comparator. If the comparator is null, the default comparator 
   * defined in the EmployeeComparator class is used. The method returns a sorted list of employees.
   * @param employees the collection of employees to be sorted.
   * @param comparator the comparator used to determine the order of the employees. If null, the default comparator 
   * is used.
   * @return a list of employees sorted according to the specified comparator. If the input collection is null or empty, 
   * an empty list is returned.
   */
  public List<Employee> sortEmployees(Collection<Employee> employees, Comparator<Employee> comparator) {
    if (employees == null || employees.isEmpty()) return List.of();
    
    List<Employee> sortedEmployees = new ArrayList<>(employees);
    Collections.sort(sortedEmployees, comparator == null ? EmployeeComparator.DEFAULT : comparator);
    return sortedEmployees;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
