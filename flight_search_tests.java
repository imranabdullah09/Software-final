package flight;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * JUnit 5 test class for FlightSearch.runFlightSearch() method.
 * Tests all 11 conditions with boundary value analysis.
 */
public class FlightSearchTest {
   
   private FlightSearch flightSearch;
   private String validDepartureDate;
   private String validReturnDate;
   
   @BeforeEach
   public void setUp() {
      flightSearch = new FlightSearch();
      
      // Set up valid dates (tomorrow and day after for return)
      LocalDate tomorrow = LocalDate.now().plusDays(1);
      LocalDate dayAfter = LocalDate.now().plusDays(2);
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
      validDepartureDate = tomorrow.format(formatter);
      validReturnDate = dayAfter.format(formatter);
   }

   // ===== Test Case 1: Total passengers (Condition 1) =====
   
   /**
    * Test Case 1.1: Boundary - Total passengers = 0 (below minimum)
    * Expected: Should return false and not initialize attributes
    */
   @Test
   public void testTotalPassengers_Zero() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "economy", 0, 0, 0
      );
      
      assertFalse(result, "Should return false when total passengers is 0");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 1.2: Boundary - Total passengers = 10 (above maximum)
    * Expected: Should return false and not initialize attributes
    */
   @Test
   public void testTotalPassengers_ExceedsMaximum() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "economy", 5, 3, 2
      );
      
      assertFalse(result, "Should return false when total passengers exceeds 9");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }

   // ===== Test Case 2: Children restrictions (Condition 2) =====
   
   /**
    * Test Case 2.1: Children with emergency row seating
    * Expected: Should return false and not initialize attributes
    */
   @Test
   public void testChildren_EmergencyRowSeating() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", true, validReturnDate, "mel", 
         "economy", 2, 1, 0
      );
      
      assertFalse(result, "Should return false when children with emergency row");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 2.2: Children with first class
    * Expected: Should return false and not initialize attributes
    */
   @Test
   public void testChildren_FirstClass() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "first", 2, 1, 0
      );
      
      assertFalse(result, "Should return false when children with first class");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }

   // ===== Test Case 3: Infant restrictions (Condition 3) =====
   
   /**
    * Test Case 3.1: Infants with emergency row seating
    * Expected: Should return false and not initialize attributes
    */
   @Test
   public void testInfants_EmergencyRowSeating() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", true, validReturnDate, "mel", 
         "economy", 2, 0, 1
      );
      
      assertFalse(result, "Should return false when infants with emergency row");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 3.2: Infants with business class
    * Expected: Should return false and not initialize attributes
    */
   @Test
   public void testInfants_BusinessClass() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "business", 2, 0, 1
      );
      
      assertFalse(result, "Should return false when infants with business class");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }

   // ===== Test Case 4: Children per adult ratio (Condition 4) =====
   
   /**
    * Test Case 4.1: Boundary - Exactly 2 children per adult (valid)
    * Expected: Should return true when children = adults * 2
    */
   @Test
   public void testChildrenRatio_Exactly2PerAdult() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "economy", 2, 4, 0
      );
      
      assertTrue(result, "Should return true when children = adults * 2");
      assertEquals(2, flightSearch.getAdultPassengerCount(), "Attributes should be initialized");
   }
   
   /**
    * Test Case 4.2: Boundary - More than 2 children per adult (invalid)
    * Expected: Should return false when children > adults * 2
    */
   @Test
   public void testChildrenRatio_ExceedsRatio() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "economy", 2, 5, 0
      );
      
      assertFalse(result, "Should return false when children > adults * 2");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }

   // ===== Test Case 5: Infant per adult ratio (Condition 5) =====
   
   /**
    * Test Case 5.1: Boundary - Exactly 1 infant per adult (valid)
    * Expected: Should return true when infants = adults
    */
   @Test
   public void testInfantRatio_Exactly1PerAdult() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "economy", 2, 0, 2
      );
      
      assertTrue(result, "Should return true when infants = adults");
      assertEquals(2, flightSearch.getInfantPassengerCount(), "Attributes should be initialized");
   }
   
   /**
    * Test Case 5.2: Boundary - More than 1 infant per adult (invalid)
    * Expected: Should return false when infants > adults
    */
   @Test
   public void testInfantRatio_ExceedsRatio() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "economy", 2, 0, 3
      );
      
      assertFalse(result, "Should return false when infants > adults");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }

   // ===== Test Case 6: Departure date not in past (Condition 6) =====
   
   /**
    * Test Case 6.1: Boundary - Departure date is yesterday (invalid)
    * Expected: Should return false when departure is in the past
    */
   @Test
   public void testDepartureDate_InPast() {
      LocalDate yesterday = LocalDate.now().minusDays(1);
      String pastDate = yesterday.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
      
      boolean result = flightSearch.runFlightSearch(
         pastDate, "syd", false, validReturnDate, "mel", 
         "economy", 2, 0, 0
      );
      
      assertFalse(result, "Should return false when departure date is in past");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 6.2: Boundary - Departure date is today (valid)
    * Expected: Should return true when departure is today
    */
   @Test
   public void testDepartureDate_Today() {
      LocalDate today = LocalDate.now();
      String todayDate = today.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
      String tomorrowDate = today.plusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
      
      boolean result = flightSearch.runFlightSearch(
         todayDate, "syd", false, tomorrowDate, "mel", 
         "economy", 2, 0, 0
      );
      
      assertTrue(result, "Should return true when departure date is today");
      assertEquals(todayDate, flightSearch.getDepartureDate(), "Attributes should be initialized");
   }

   // ===== Test Case 7: Date format validation (Condition 7) =====
   
   /**
    * Test Case 7.1: Invalid date format
    * Expected: Should return false for incorrect format
    */
   @Test
   public void testDateFormat_Invalid() {
      boolean result = flightSearch.runFlightSearch(
         "2025-11-23", "syd", false, validReturnDate, "mel", 
         "economy", 2, 0, 0
      );
      
      assertFalse(result, "Should return false for invalid date format");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 7.2: Invalid date - non-existent date (29/02 in non-leap year)
    * Expected: Should return false for invalid date combination
    */
   @Test
   public void testDateFormat_InvalidLeapYear() {
      boolean result = flightSearch.runFlightSearch(
         "29/02/2026", "syd", false, "01/03/2026", "mel", 
         "economy", 2, 0, 0
      );
      
      assertFalse(result, "Should return false for 29/02 in non-leap year");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }

   // ===== Test Case 8: Return date validation (Condition 8) =====
   
   /**
    * Test Case 8.1: Return date is before departure date (invalid)
    * Expected: Should return false when return is before departure
    */
   @Test
   public void testReturnDate_BeforeDeparture() {
      LocalDate tomorrow = LocalDate.now().plusDays(1);
      String tomorrowDate = tomorrow.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
      String todayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
      
      boolean result = flightSearch.runFlightSearch(
         tomorrowDate, "syd", false, todayDate, "mel", 
         "economy", 2, 0, 0
      );
      
      assertFalse(result, "Should return false when return date is before departure");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 8.2: Missing return date (invalid - all flights must be two-way)
    * Expected: Should return false when return date is null
    */
   @Test
   public void testReturnDate_Missing() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, null, "mel", 
         "economy", 2, 0, 0
      );
      
      assertFalse(result, "Should return false when return date is null");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }

   // ===== Test Case 9: Seating class validation (Condition 9) =====
   
   /**
    * Test Case 9.1: Invalid seating class
    * Expected: Should return false for invalid seating class
    */
   @Test
   public void testSeatingClass_Invalid() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "super economy", 2, 0, 0
      );
      
      assertFalse(result, "Should return false for invalid seating class");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 9.2: Valid seating class - premium economy
    * Expected: Should return true for valid seating class
    */
   @Test
   public void testSeatingClass_ValidPremiumEconomy() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "premium economy", 2, 0, 0
      );
      
      assertTrue(result, "Should return true for valid premium economy class");
      assertEquals("premium economy", flightSearch.getSeatingClass(), "Attributes should be initialized");
   }

   // ===== Test Case 10: Emergency row restrictions (Condition 10) =====
   
   /**
    * Test Case 10.1: Emergency row with non-economy class (invalid)
    * Expected: Should return false when emergency row with business class
    */
   @Test
   public void testEmergencyRow_NonEconomyClass() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", true, validReturnDate, "mel", 
         "business", 2, 0, 0
      );
      
      assertFalse(result, "Should return false for emergency row with non-economy");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 10.2: Emergency row with economy class (valid)
    * Expected: Should return true when emergency row with economy
    */
   @Test
   public void testEmergencyRow_EconomyClass() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", true, validReturnDate, "mel", 
         "economy", 2, 0, 0
      );
      
      assertTrue(result, "Should return true for emergency row with economy");
      assertTrue(flightSearch.isEmergencyRowSeating(), "Attributes should be initialized");
   }

   // ===== Test Case 11: Airport validation (Condition 11) =====
   
   /**
    * Test Case 11.1: Invalid departure airport code
    * Expected: Should return false for invalid airport code
    */
   @Test
   public void testAirport_InvalidDepartureCode() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "xyz", false, validReturnDate, "mel", 
         "economy", 2, 0, 0
      );
      
      assertFalse(result, "Should return false for invalid departure airport");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }
   
   /**
    * Test Case 11.2: Same departure and destination airports (invalid)
    * Expected: Should return false when departure equals destination
    */
   @Test
   public void testAirport_SameDepartureAndDestination() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "syd", 
         "economy", 2, 0, 0
      );
      
      assertFalse(result, "Should return false when departure equals destination");
      assertNull(flightSearch.getDepartureDate(), "Attributes should not be initialized");
   }

   // ===== Test Case 12: All valid inputs (multiple scenarios) =====
   
   /**
    * Test Case 12.1: All valid - Economy with no emergency row
    * Expected: Should return true and initialize all attributes
    */
   @Test
   public void testAllValid_EconomyNoEmergency() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "syd", false, validReturnDate, "mel", 
         "economy", 2, 1, 1
      );
      
      assertTrue(result, "Should return true for all valid inputs");
      assertEquals(validDepartureDate, flightSearch.getDepartureDate());
      assertEquals("syd", flightSearch.getDepartureAirportCode());
      assertFalse(flightSearch.isEmergencyRowSeating());
      assertEquals(validReturnDate, flightSearch.getReturnDate());
      assertEquals("mel", flightSearch.getDestinationAirportCode());
      assertEquals("economy", flightSearch.getSeatingClass());
      assertEquals(2, flightSearch.getAdultPassengerCount());
      assertEquals(1, flightSearch.getChildPassengerCount());
      assertEquals(1, flightSearch.getInfantPassengerCount());
   }
   
   /**
    * Test Case 12.2: All valid - Business class
    * Expected: Should return true and initialize all attributes
    */
   @Test
   public void testAllValid_BusinessClass() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "lax", false, validReturnDate, "cdg", 
         "business", 3, 2, 0
      );
      
      assertTrue(result, "Should return true for all valid inputs");
      assertEquals("lax", flightSearch.getDepartureAirportCode());
      assertEquals("cdg", flightSearch.getDestinationAirportCode());
      assertEquals("business", flightSearch.getSeatingClass());
      assertEquals(3, flightSearch.getAdultPassengerCount());
   }
   
   /**
    * Test Case 12.3: All valid - First class
    * Expected: Should return true and initialize all attributes
    */
   @Test
   public void testAllValid_FirstClass() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "del", false, validReturnDate, "doh", 
         "first", 2, 0, 0
      );
      
      assertTrue(result, "Should return true for all valid inputs");
      assertEquals("del", flightSearch.getDepartureAirportCode());
      assertEquals("doh", flightSearch.getDestinationAirportCode());
      assertEquals("first", flightSearch.getSeatingClass());
   }
   
   /**
    * Test Case 12.4: All valid - Maximum passengers (9)
    * Expected: Should return true and initialize all attributes
    */
   @Test
   public void testAllValid_MaximumPassengers() {
      boolean result = flightSearch.runFlightSearch(
         validDepartureDate, "pvg", false, validReturnDate, "syd", 
         "economy", 5, 2, 2
      );
      
      assertTrue(result, "Should return true for maximum valid passengers");
      assertEquals(5, flightSearch.getAdultPassengerCount());
      assertEquals(2, flightSearch.getChildPassengerCount());
      assertEquals(2, flightSearch.getInfantPassengerCount());
   }
}