import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import java.util.*;

import restaurant.common.*;
import restaurant.data.*;
import restaurant.processor.*;

class GetNeighborhoodReportTest {

    private Rating rating(String name, String cuisine,
                          String rating, String price) {
        return new Rating(name, "10027", cuisine, rating, price);
    }

    private Inspection inspection(String name, String score) {
        return new Inspection(name, "MANHATTAN", "Broadway",
                "10027", "some violation", "Y",
                score, "A", "2025-01-01");
    }

    private RestaurantProcessor createProcessor(
            List<Rating> ratings, List<Inspection> inspections) {

        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return ratings;
            }
        };

        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return inspections;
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
    void correctAveragesTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", "Pizza", "4", "1"),
                        rating("B", "Pizza", "2", "3"),
                        rating("C", "Japanese", "3", "2"),
                        new Rating("Outside", "10001", "Pizza", "1", "4")
                ),
                Arrays.asList(
                        inspection("A", "10"),
                        inspection("B", "20"),
                        inspection("C", "30")
                )
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertNotNull(report);
        assertEquals(3, report.restaurantCount);
        assertEquals(3.0, report.averageRating, 0.001);
        assertEquals(20.0, report.averageInspectionScore, 0.001);
        assertEquals(2.0, report.averagePriceLevel, 0.001);
    }

    @Test
    void mostCommonCuisineTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", "Pizza", "4", "2"),
                        rating("B", "Pizza", "3", "2"),
                        rating("C", "Japanese", "4", "2")
                ),
                Collections.emptyList()
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertEquals(1, report.mostCommonCuisines.size());
        assertTrue(report.mostCommonCuisines.contains("Pizza"));
    }

    @Test
    void tiedCuisinesTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", "Pizza", "4", "2"),
                        rating("B", "pizza", "4", "2"),
                        rating("C", "Japanese", "4", "2"),
                        rating("D", "Japanese", "4", "2"),
                        rating("E", "French", "4", "2")
                ),
                Collections.emptyList()
        );

        NeighborhoodReport report =
                p.getNeighborhoodReport("  hArLeM  ");

        assertNotNull(report);
        assertEquals(2, report.mostCommonCuisines.size());
        assertTrue(report.mostCommonCuisines.contains("Pizza"));
        assertTrue(report.mostCommonCuisines.contains("Japanese"));
    }

    @Test
    void invalidNumericalValuesTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", "Pizza", "4", "2"),
                        rating("B", "Pizza", "N/A", "N/A"),
                        rating("C", "Japanese", "2", "4"),
                        rating("D", "Pizza", "NaN", "3")
                ),
                Arrays.asList(
                        inspection("A", "10"),
                        inspection("B", "20"),
                        inspection("C", "N/A"),
                        inspection("D", "Infinity")
                )
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertEquals(4, report.restaurantCount);
        assertEquals(3.0, report.averageRating, 0.001);
        assertEquals(15.0, report.averageInspectionScore, 0.001);
        assertEquals(3.0, report.averagePriceLevel, 0.001);
    }

    @Test
    void missingNumericalValuesTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", "Pizza", null, null),
                        rating("B", "Pizza", "4", "2")
                ),
                Collections.singletonList(
                        inspection("B", "10")
                )
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertEquals(2, report.restaurantCount);
        assertEquals(4.0, report.averageRating, 0.001);
        assertEquals(10.0, report.averageInspectionScore, 0.001);
        assertEquals(2.0, report.averagePriceLevel, 0.001);
    }

    @Test
    void noValidNumericalValuesTest() {
        RestaurantProcessor p = createProcessor(
                Collections.singletonList(
                        rating("A", "Pizza", "N/A", "N/A")
                ),
                Collections.emptyList()
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertEquals(1, report.restaurantCount);
        assertTrue(Double.isNaN(report.averageRating));
        assertTrue(Double.isNaN(report.averageInspectionScore));
        assertTrue(Double.isNaN(report.averagePriceLevel));
    }

    @Test
    void invalidPriceLevelsTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", "Pizza", "4", "0"),
                        rating("B", "Pizza", "4", "5"),
                        rating("C", "Pizza", "4", "2.5"),
                        rating("D", "Pizza", "4", "3")
                ),
                Collections.emptyList()
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertEquals(3.0, report.averagePriceLevel, 0.001);
    }

    @Test
    void ignoresNullCuisineTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", null, "4", "2"),
                        rating("B", "Pizza", "3", "2")
                ),
                Collections.emptyList()
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertEquals(2, report.restaurantCount);
        assertEquals(List.of("Pizza"), report.mostCommonCuisines);
    }

    @Test
    void ignoresBlankCuisineTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", "", "4", "2"),
                        rating("B", "   ", "3", "2"),
                        rating("C", "Pizza", "4", "2")
                ),
                Collections.emptyList()
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertEquals(3, report.restaurantCount);
        assertEquals(List.of("Pizza"), report.mostCommonCuisines);
    }

    @Test
    void ignoresNullInspectionScoreTest() {
        RestaurantProcessor p = createProcessor(
                Arrays.asList(
                        rating("A", "Pizza", "4", "2"),
                        rating("B", "Pizza", "3", "2")
                ),
                Arrays.asList(
                        inspection("A", null),
                        inspection("B", "10")
                )
        );

        NeighborhoodReport report = p.getNeighborhoodReport("Harlem");

        assertEquals(2, report.restaurantCount);
        assertEquals(10.0, report.averageInspectionScore, 0.001);
    }

    @Test
    void emptyNeighborhoodTest() {
        RestaurantProcessor p = createProcessor(
                Collections.singletonList(
                        rating("A", "Pizza", "4", "2")
                ),
                Collections.emptyList()
        );

        assertNull(p.getNeighborhoodReport("Chelsea"));
    }

    @Test
    void nullNeighborhoodTest() {
        RestaurantProcessor p = createProcessor(
                Collections.emptyList(),
                Collections.emptyList()
        );

        assertThrows(IllegalArgumentException.class,
                () -> p.getNeighborhoodReport(null));
    }

    @Test
    void blankNeighborhoodTest() {
        RestaurantProcessor p = createProcessor(
                Collections.emptyList(),
                Collections.emptyList()
        );

        assertThrows(IllegalArgumentException.class,
                () -> p.getNeighborhoodReport(" "));
    }
}