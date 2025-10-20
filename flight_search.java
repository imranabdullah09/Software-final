package flight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.List;

public class FlightSearch {
   private String  departureDate;
   private String  departureAirportCode;
   private boolean emergencyRowSeating;
   private String  returnDate;
   private String  destinationAirportCode; 
   private String  seatingClass;
   private int     adultPassengerCount;
   private int     childPassengerCount;
   private int     infantPassengerCount;

   // Valid airports list (Condition 11)
   private static final List<String> VALID_AIRPORTS = Arrays.asList(
      "syd", "mel", "lax", "cdg", "del", "pvg", "doh"
   );
   
   // Valid seating classes (Condition 9)
   private static final List<String> VALID_SEATING_CLASSES = Arrays.asList(
      "economy", "premium economy", "business", "first"
   );

   /**
    * Validates flight search parameters and initializes class attributes if valid.
    * @return true if all parameters are valid, false otherwise
    */
   public boolean runFlightSearch(String departureDate,    String departureAirportCode,   boolean emergencyRowSeating, 
                                  String returnDate,       String destinationAirportCode, String seatingClass, 
                                  int adultPassengerCount, int childPassengerCount,       int infantPassengerCount) {
      
      // Condition 1: Total passengers must be at least 1 and cannot exceed 9
      int totalPassengers = adultPassengerCount + childPassengerCount + infantPassengerCount;
      if (totalPassengers < 1 || totalPassengers > 9) {
         return false;
      }

      // Condition 2: Children cannot be seated in emergency row seating or first class
      if (childPassengerCount > 0) {
         if (emergencyRowSeating || "first".equals(seatingClass)) {
            return false;
         }
      }

      // Condition 3: Infants cannot be seated in emergency row seating or business class
      if (infantPassengerCount > 0) {
         if (emergencyRowSeating || "business".equals(seatingClass)) {
            return false;
         }
      }

      // Condition 4: Children must be seated next to at least one adult (up to 2 children per adult)
      if (childPassengerCount > adultPassengerCount * 2) {
         return false;
      }

      // Condition 5: Each infant must be seated on an adult's lap (one infant per adult)
      if (infantPassengerCount > adultPassengerCount) {
         return false;
      }

      // Condition 6: Departure date cannot be in the past
      // Condition 7: Dates must be in DD/MM/YYYY format with STRICT validation
      LocalDate departureDateParsed = parseDate(departureDate);
      if (departureDateParsed == null) {
         return false;
      }
      
      LocalDate currentDate = LocalDate.now();
      if (departureDateParsed.isBefore(currentDate)) {
         return false;
      }

      // Condition 8: All flights are two way (return date required) and return date cannot be before departure
      if (returnDate == null || returnDate.trim().isEmpty()) {
         return false;
      }
      
      LocalDate returnDateParsed = parseDate(returnDate);
      if (returnDateParsed == null) {
         return false;
      }
      
      if (returnDateParsed.isBefore(departureDateParsed)) {
         return false;
      }

      // Condition 9: Seating class must be one of the valid options
      if (seatingClass == null || !VALID_SEATING_CLASSES.contains(seatingClass.toLowerCase())) {
         return false;
      }

      // Condition 10: Only economy class can have emergency row seating
      if (emergencyRowSeating && !"economy".equals(seatingClass)) {
         return false;
      }

      // Condition 11: Airports must be valid and different
      if (departureAirportCode == null || !VALID_AIRPORTS.contains(departureAirportCode.toLowerCase())) {
         return false;
      }
      
      if (destinationAirportCode == null || !VALID_AIRPORTS.contains(destinationAirportCode.toLowerCase())) {
         return false;
      }
      
      if (departureAirportCode.equalsIgnoreCase(destinationAirportCode)) {
         return false;
      }

      // All validations passed - initialize class attributes
      this.departureDate = departureDate;
      this.departureAirportCode = departureAirportCode;
      this.emergencyRowSeating = emergencyRowSeating;
      this.returnDate = returnDate;
      this.destinationAirportCode = destinationAirportCode;
      this.seatingClass = seatingClass;
      this.adultPassengerCount = adultPassengerCount;
      this.childPassengerCount = childPassengerCount;
      this.infantPassengerCount = infantPassengerCount;

      return true;
   }

   /**
    * Parses and validates a date string in DD/MM/YYYY format with STRICT validation.
    * @param dateStr the date string to parse
    * @return LocalDate object if valid, null otherwise
    */
   private LocalDate parseDate(String dateStr) {
      if (dateStr == null || dateStr.trim().isEmpty()) {
         return null;
      }

      try {
         // Use STRICT resolver style to enforce valid dates (e.g., no 29/02 in non-leap years)
         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                                                        .withResolverStyle(ResolverStyle.STRICT);
         return LocalDate.parse(dateStr, formatter);
      } catch (DateTimeParseException e) {
         return null;
      }
   }

   // Getters for testing purposes
   public String getDepartureDate() { return departureDate; }
   public String getDepartureAirportCode() { return departureAirportCode; }
   public boolean isEmergencyRowSeating() { return emergencyRowSeating; }
   public String getReturnDate() { return returnDate; }
   public String getDestinationAirportCode() { return destinationAirportCode; }
   public String getSeatingClass() { return seatingClass; }
   public int getAdultPassengerCount() { return adultPassengerCount; }
   public int getChildPassengerCount() { return childPassengerCount; }
   public int getInfantPassengerCount() { return infantPassengerCount; }
}