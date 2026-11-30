package chapter14.project.collections;

import chapter14.project.entity.vehicle.Vehicle;
import chapter14.project.entity.vehicle.VehicleType;

import java.util.Comparator;

/**
 * Comparator for Vehicle objects based on make, model, production year, color, and vehicle type. VehicleComparator
 * implements the Comparator interface for Vehicle objects.
 */
public class VehicleComparator implements Comparator<Vehicle> {
  
  private static final Comparator<VehicleType> VEHICLE_TYPE_BY_NAME =
      Comparator.comparing(VehicleType::getDescription, String::compareToIgnoreCase);
  public static final Comparator<Vehicle> BY_MAKE = Comparator.comparing(Vehicle::getMake, String::compareToIgnoreCase);
  public static final Comparator<Vehicle> BY_MODEL =
      Comparator.comparing(Vehicle::getModel, String::compareToIgnoreCase);
  public static final Comparator<Vehicle> BY_PRODUCTION_YEAR = Comparator.comparingInt(Vehicle::getProductionYear);
  public static final Comparator<Vehicle> BY_COLOR =
      Comparator.comparing(Vehicle::getColor, String::compareToIgnoreCase);
  public static final Comparator<Vehicle> BY_NUMBER_OF_WHEELS = Comparator.comparingInt(Vehicle::getNumberOfWheels);
  public static final Comparator<Vehicle> BY_NUMBER_OF_PASSENGERS =
      Comparator.comparingInt(Vehicle::getNumberOfPassengers);
  public static final Comparator<Vehicle> BY_MAX_SPEED = Comparator.comparingDouble(Vehicle::getMaxSpeed);
  public static final Comparator<Vehicle> BY_CAN_FLY = Comparator.comparing(Vehicle::getCanFly);
  public static final Comparator<Vehicle> BY_VEHICLE_TYPE =
      Comparator.comparing(Vehicle::getVehicleType, VEHICLE_TYPE_BY_NAME);
  public static final Comparator<Vehicle> DEFAULT = Comparator.nullsFirst(
      Comparator.comparing(Vehicle::getMake, String::compareToIgnoreCase)
          .thenComparing(Vehicle::getModel, String::compareToIgnoreCase)
          .thenComparingInt(Vehicle::getProductionYear)
          .thenComparing(Vehicle::getColor, String::compareToIgnoreCase)
          .thenComparing(Vehicle::getVehicleType, VEHICLE_TYPE_BY_NAME)
  );
  
  
  //-------------------------------------------------------------------------------------------------------------------
  
  @Override
    public int compare(Vehicle v1, Vehicle v2) {
      if (v1 == null && v2 == null) return 0;
      if (v1 == null) return -1;
      if (v2 == null) return 1;
      
      // compare by make
      int cmp = v1.getMake().compareTo(v2.getMake());
      if (cmp != 0) {
        return cmp;
      }

      // compare by model
      cmp = v1.getModel().compareTo(v2.getModel());
      if (cmp != 0) {
        return cmp;
      }
      
      // compare by production year
      cmp = Integer.compare(v1.getProductionYear(), v2.getProductionYear());
      if (cmp != 0) {
        return cmp;
      }
      
      // compare by color
      cmp = v1.getColor().compareTo(v2.getColor());
      if (cmp != 0) {
        return cmp;
      }
      
      // compare by vehicle type
      return v1.getVehicleType().compareTo(v2.getVehicleType());
    }

    //-------------------------------------------------------------------------------------------------------------------
  
}
