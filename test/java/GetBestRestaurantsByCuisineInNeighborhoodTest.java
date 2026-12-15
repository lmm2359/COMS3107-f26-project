import org.junit.jupiter.api.Test;
import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class GetBestRestaurantsByCuisineInNeighborhoodTest {

    @Test
    void neighborhoodNotFoundTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        assertNull(processor.getBestRestaurantsByCuisineInNeighborhood("abcdefg"));
    }

    @Test
    void ignoresEntriesWithNullZipCodesTest() {

        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Bar Veloce", null, "Bar", "4.8", "3"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");
        List<RestaurantSummary> resultList = new ArrayList<>();

        for (Set<RestaurantSummary> restaurants : result.values()) {
            resultList.addAll(restaurants);
        }
        //check that the result contains only 1 restaurant and it is the expected one
        assertEquals(1, resultList.size());
        assertEquals("Carbone", resultList.getFirst().restaurant);
    }

    @Test
    void requireNonNullNeighborhoodTest() {
        RestaurantProcessor processor = getEmptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getBestRestaurantsByCuisineInNeighborhood(null));
    }

    @Test
    void requireNonEmptyNeighborhoodTest() {
        RestaurantProcessor processor = getEmptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getBestRestaurantsByCuisineInNeighborhood(""));
    }

    @Test
    void requireNonBlankNeighborhoodTest() {
        RestaurantProcessor processor = getEmptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getBestRestaurantsByCuisineInNeighborhood("   "));
    }

    @Test
    void findsRestaurantForCuisineTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(1, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
    }

    @Test
    void ignoresEntriesWithZipCodesOutsideNeighborhoodTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Bar Pitti", "10022", "Italian", "4.8", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(1, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
    }

    @Test
    void ignoresCaseInNeighborhoodTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("gReEnWiCh ViLlAgE");

        assertEquals(1, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
    }

    @Test
    void groupsCuisineIgnoringCaseAndSurroundingSpacesTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", " Italian ", "4.8", "4"),
                        new Rating("Bar Pitti", "10012", "italian", "4.0", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(1, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
    }

    @Test
    void ignoresNonNumericReviewRatingsTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Bar Pitti", "10012", "Italian", "hello", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(1, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
    }

    @Test
    void ignoresNonFiniteReviewRatingsTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Bar Pitti", "10012", "Italian", "NaN", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(1, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
    }

    @Test
    void ignoresEmptyReviewRatingsTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Bar Pitti", "10012", "Italian", "", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(1, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
    }

    @Test
    void returnsEmptyMapWhenAllRatingsInvalidTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "hello", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findsBestRestaurantIndependentlyForEachCuisineTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Bar Pitti", "10012", "Italian", "4.0", "4"),
                        new Rating("Arturo's", "10012", "Pizza", "4.5", "4"),
                        new Rating("Other Pizza", "10012", "Pizza", "3.0", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(2, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
        assertEquals(1, result.get("Pizza").size());
        assertEquals("Arturo's", result.get("Pizza").iterator().next().restaurant);
    }

    @Test
    void includesRestaurantsFromAllZipCodesInNeighborhoodTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Arturo's", "10014", "Pizza", "4.8", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"),
                        new ZipCode("Manhattan","Greenwich Village","10014"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(2, result.size());
        assertEquals("Carbone", result.get("Italian").iterator().next().restaurant);
        assertEquals("Arturo's", result.get("Pizza").iterator().next().restaurant);
    }

    @Test
    void returnsCorrectRestaurantSummaryFieldsTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        InspectionReader ir = new InspectionReader("unused.csv"){
            @Override
            public List<Inspection> readInspections(){
                return List.of(new Inspection("Carbone", "Manhattan", "THOMPSON STREET", "10012",
                        "some violation", "Critical", "9", "A", "08/24/2026"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,ir,zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(1, result.size());
        assertEquals(1, result.get("Italian").size());
        RestaurantSummary summary = result.get("Italian").iterator().next();
        assertEquals("Carbone", summary.restaurant);
        assertEquals("THOMPSON STREET", summary.street);
        assertEquals("10012", summary.zip);
        assertEquals("Italian", summary.cuisine);
        assertEquals("4.8", summary.rating);
        assertEquals("4", summary.priceLevel);
        assertEquals("A", summary.inspectionGrade);
        assertEquals("9", summary.inspectionScore);
    }

    @Test
    void replacesEarlierBestAndContinuesProcessingTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone1", "10012", "Italian", "4.8", "4"),
                        new Rating("Carbone2", "10012", "Italian", "4.9", "4"),
                        new Rating("Pinch", "10012", "Chinese", "4.8", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");

        assertEquals(2, result.size());
        assertEquals(1, result.get("Italian").size());
        assertEquals("Carbone2",result.get("Italian").iterator().next().restaurant);
        assertEquals(1, result.get("Chinese").size());
        assertEquals("Pinch",result.get("Chinese").iterator().next().restaurant);
    }

    @Test
    void includesAllHighestRatedTiesTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone1", "10012", "Italian", "4.5", "4"),
                        new Rating("Carbone2", "10012", "Italian", "4.3", "4"),
                        new Rating("Carbone3", "10012", "Italian", "4.50", "4"),
                        new Rating("Carbone4", "10012", "Italian", "4.5", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");
        Set<RestaurantSummary> italianSet = result.get("Italian");
        assertEquals(3, italianSet.size());
        Set<String> names = new HashSet<>();
        for (RestaurantSummary rs : italianSet) {
            names.add(rs.restaurant);
        }
        assertEquals(Set.of("Carbone1", "Carbone3", "Carbone4"),names);
    }

    @Test
    void replacesEntireTiedSetWhenHigherRatingFoundTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone1", "10012", "Italian", "4.5", "4"),
                        new Rating("Carbone2", "10012", "Italian", "4.5", "4"),
                        new Rating("Carbone3", "10012", "Italian", "4.8", "4"),
                        new Rating("Carbone4", "10012", "Italian", "4.8", "4"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood("Greenwich Village");
        Set<RestaurantSummary> italianSet = result.get("Italian");
        assertEquals(2, italianSet.size());
        Set<String> names = new HashSet<>();
        for (RestaurantSummary rs : italianSet) {
            names.add(rs.restaurant);
        }
        assertEquals(Set.of("Carbone3", "Carbone4"),names);
    }

    InspectionReader getEmptyInspectionReader(){
        return new InspectionReader("unused.csv"){
            @Override
            public List<Inspection> readInspections() {
                return List.of();
            }
        };
    }

    ZipCodeReader getEmptyZipCodeReader(){
        return new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of();
            }
        };
    }

    RatingReader getEmptyRatingReader(){
        return new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of();
            }
        };
    }

    RestaurantProcessor getEmptyProcessor() {
        return new RestaurantProcessor(getEmptyRatingReader(),getEmptyInspectionReader(),getEmptyZipCodeReader());
    }
}
