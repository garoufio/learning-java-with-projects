package chapter14.project.entity.park;

/**
 * Represents different types of notifications that can be sent within the park. Each notification type has a
 * notification level and a description of the notification.
 */
public enum ParkNotification {
  
  ERROR("[Internal error] ", " Please try again or return to the Main Menu."),
  ATTENTION("[Attention] ",  " Immediate action is required."),
  WARNING("[Warning] ", " Please monitor the situation closely."),
  INFO("[Information] ",  " No immediate action is required."),
  INVALID_INPUT("[Invalid input] ", " Please try again."),
  INVALID_CHOICE("[Invalid choice] ", " Please select a valid option from the menu.");
  
  //-------------------------------------------------------------------------------------------------------------------
  
  private String level;
  private String description;
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Constructor for the ParkNotification enum.
   * @param level the notification level, e.g., "Attention", "Warning", "Information", etc.
   * @param description the description of the notification, providing additional context or instructions.
   */
  ParkNotification(String level, String description) {
    this.level = level;
    this.description = description;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Returns the notification level associated with the ParkNotification.
   * @return the notification level as a String.
   */
  public String getLevel() {
    return level;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
  /**
   * Returns the description associated with the ParkNotification.
   * @return the description as a String.
   */
  public String getDescription() {
    return description;
  }
  
  //-------------------------------------------------------------------------------------------------------------------
  
}
