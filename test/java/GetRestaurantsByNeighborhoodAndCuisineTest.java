import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import java.util.*;

import restaurant.common.*;
import restaurant.data.*;
import restaurant.processor.*;

class GetRestaurantsByNeighborhoodAndCuisineTest {

    private RestaurantProcessor createProcessor() {

        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return Arrays.asList(
                        new Rating("Zebra Pizza", "10027", "Pizza", "4.5", "2"),
                        new Rating("Apple Pizza", "10027", "Pizza", "4.0", "1"),
                        new Rating("Sushi House", "10027", "Japanese", "4.2", "3"),
                        new Rating("Chelsea Pizza", "10001", "Pizza", "4.0", "2")
                );
            }
        };

        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return Collections.emptyList();
            }
        };

        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return Arrays.asList(
                        new ZipCode("Manhattan", "Harlem", "10027"),
                        new ZipCode("Manhattan", "Chelsea", "10001")
                );
            }
        };

        return new RestaurantProcessor(
                ratingReader, inspectionReader, zipCodeReader);
    }

    @Test
    void getRestaurantsByNeighborhoodAndCuisineTest() {
        RestaurantProcessor p = createProcessor();

        List<RestaurantSummary> results =
                p.getRestaurantsByNeighborhoodAndCuisine("Harlem", "Pizza");

        assertEquals(2, results.size());

        for (RestaurantSummary r : results) {
            assertEquals("Pizza", r.cuisine);
            assertEquals("10027", r.zip);
        }
    }

    @Test
    void alphabeticalOrderTest() {
        RestaurantProcessor p = createProcessor();

        List<RestaurantSummary> results =
                p.getRestaurantsByNeighborhoodAndCuisine("Harlem", "Pizza");

        assertEquals(2, results.size());
        assertEquals("Apple Pizza", results.get(0).restaurant);
        assertEquals("Zebra Pizza", results.get(1).restaurant);
    }

    @Test
    void ignoresCaseAndWhitespaceTest() {
        RestaurantProcessor p = createProcessor();

        List<RestaurantSummary> results =
                p.getRestaurantsByNeighborhoodAndCuisine("  hArLeM  ", "  pIzZa  ");

        assertEquals(2, results.size());
    }

    @Test
    void unknownCuisineTest() {
        RestaurantProcessor p = createProcessor();

        assertTrue(
                p.getRestaurantsByNeighborhoodAndCuisine("Harlem", "French").isEmpty()
        );
    }

    @Test
    void unknownNeighborhoodTest() {
        RestaurantProcessor p = createProcessor();

        assertTrue(
                p.getRestaurantsByNeighborhoodAndCuisine("Atlantis", "Pizza").isEmpty()
        );
    }

    @Test
    void nullNeighborhoodTest() {
        RestaurantProcessor p = createProcessor();

        assertThrows(IllegalArgumentException.class,
                () -> p.getRestaurantsByNeighborhoodAndCuisine(null, "Pizza"));
    }

    @Test
    void blankNeighborhoodTest() {
        RestaurantProcessor p = createProcessor();

        assertThrows(IllegalArgumentException.class,
                () -> p.getRestaurantsByNeighborhoodAndCuisine(" ", "Pizza"));
    }

    @Test
    void nullCuisineTest() {
        RestaurantProcessor p = createProcessor();

        assertThrows(IllegalArgumentException.class,
                () -> p.getRestaurantsByNeighborhoodAndCuisine("Harlem", null));
    }

    @Test
    void blankCuisineTest() {
        RestaurantProcessor p = createProcessor();

        assertThrows(IllegalArgumentException.class,
                () -> p.getRestaurantsByNeighborhoodAndCuisine("Harlem", " "));
    }
}