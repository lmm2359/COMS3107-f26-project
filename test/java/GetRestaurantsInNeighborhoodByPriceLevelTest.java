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

public class GetRestaurantsInNeighborhoodByPriceLevelTest {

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
        assertNull(processor.getRestaurantsInNeighborhoodByPriceLevel("abcdefg", 2));
    }

    @Test
    void noRestaurantsWithValidPriceLevelTest(){
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "hello"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        assertEquals(List.of(), processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4));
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
        List<RestaurantSummary> result = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);

        //check that the result contains only 1 restaurant and it is the expected one
        assertEquals(1, result.size());
        assertEquals("Carbone", result.getFirst().restaurant);
    }

    @Test
    void ignoresEntriesWithZipCodesOutsideNeighborhoodTest() {

        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Bar Veloce", "10022", "Bar", "4.8", "3"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        List<RestaurantSummary> result = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);

        //make sure that it ignored the restaurant outside the neighborhood
        assertEquals(1, result.size());
        assertEquals("Carbone", result.getFirst().restaurant);
    }

    @Test
    void ignoresRestaurantsWithInvalidIntegerPriceLevels() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "6"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        assertEquals(List.of(),processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4));
    }

    @Test
    void ignoresRestaurantsWithNegativeIntegerPriceLevels() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "-2"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        assertEquals(List.of(),processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4));
    }

    @Test
    void requireNonEmptyNeighborhoodTest() {
        RestaurantProcessor processor = getEmptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsInNeighborhoodByPriceLevel("", 4));
    }

    @Test
    void rejectsTargetPriceLevelBelowOneTest() {
        RestaurantProcessor processor = getEmptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 0));
    }

    @Test
    void rejectsTargetPriceLevelAboveFourTest() {
        RestaurantProcessor processor = getEmptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 5));
    }

    @Test
    void findsValidPriceLevelsEnteredAsDoubles() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4.0"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);

        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);
        assertEquals(1,resultList.size());

        RestaurantSummary result = resultList.getFirst();
        assertEquals("Carbone",result.restaurant);
        assertEquals("4.0",result.priceLevel);
    }

    @Test
    void ignoresInvalidPriceLevelsEnteredAsDoubles() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "3.8"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);

        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);
        assertEquals(0,resultList.size());
    }

    @Test
    void returnsSortedDecreasingPriceLevelListTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Arturo's", "10012", "Pizza", "4.8", "1"),
                        new Rating("Bar Veloce", "10012", "Bar", "4.8", "3"),
                        new Rating("Bar Pitti", "10012", "Italian", "4.8", "2"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);

        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);
        assertEquals(4, resultList.size());
        assertEquals("Carbone", resultList.get(0).restaurant);
        assertEquals("Bar Veloce", resultList.get(1).restaurant);
        assertEquals("Bar Pitti", resultList.get(2).restaurant);
        assertEquals("Arturo's", resultList.get(3).restaurant);
    }


    @Test
    void requireNonNullNeighborhoodTest() {
        RestaurantProcessor processor = getEmptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsInNeighborhoodByPriceLevel(null, 4));
    }

    @Test
    void requireNonBlankNeighborhoodTest() {
        RestaurantProcessor processor = getEmptyProcessor();
        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsInNeighborhoodByPriceLevel("   ", 4));
    }

    @Test
    void onlyIncludesRestaurantsAtOrBelowTargetPriceLevelTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Arturo's", "10012", "Italian", "4.8", "1"),
                        new Rating("Bar Veloce", "10012", "Italian", "4.8", "3"),
                        new Rating("Bar Pitti", "10012", "Italian", "4.8", "2"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 2);

        assertEquals(2, resultList.size());
        assertEquals("Bar Pitti", resultList.get(0).restaurant);
        assertEquals("Arturo's", resultList.get(1).restaurant);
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
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("gReEnWiCh ViLlAgE", 4);

        assertEquals(1, resultList.size());
        assertEquals("Carbone", resultList.getFirst().restaurant);
    }

    @Test
    void ignoresNaNPriceLevelTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "NaN"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);

        assertEquals(List.of(), resultList);
    }

    @Test
    void ignoresInfinitePriceLevelTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "Infinity"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);

        assertEquals(List.of(), resultList);
    }

    @Test
    void ignoresZeroPriceLevelTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "0"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);

        assertEquals(List.of(), resultList);
    }

    @Test
    void includesAllRestaurantsWithSamePriceLevelTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "2"),
                        new Rating("Bar Pitti", "10012", "Italian", "4.8", "2"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 2);

        assertEquals(2, resultList.size());
        Set<String> restaurantNames = new HashSet<>();
        for (RestaurantSummary rs : resultList) {
            restaurantNames.add(rs.restaurant);
        }
        assertEquals(Set.of("Carbone", "Bar Pitti"), restaurantNames);
    }

    @Test
    void returnsEmptyListWhenAllPricesAboveTargetTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"),
                        new Rating("Bar Pitti", "10012", "Italian", "4.8", "3"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 2);

        assertEquals(List.of(), resultList);
    }

    @Test
    void includesRestaurantsFromAllZipCodesInNeighborhoodTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "2"),
                        new Rating("Bar Pitti", "10014", "Italian", "4.5", "1"),
                        new Rating("Bar Veloce", "10022", "Bar", "4.0", "2"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"),
                        new ZipCode("Manhattan","Greenwich Village","10014"),
                        new ZipCode("Manhattan","Midtown","10022"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,getEmptyInspectionReader(),zcr);
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 2);

        assertEquals(2, resultList.size());
        assertEquals("Carbone", resultList.get(0).restaurant);
        assertEquals("10012", resultList.get(0).zip);
        assertEquals("Bar Pitti", resultList.get(1).restaurant);
        assertEquals("10014", resultList.get(1).zip);
    }

    @Test
    void returnsCorrectRestaurantSummaryFieldsTest() {
        RatingReader rr = new RatingReader("unused.csv"){
            @Override
            public List<Rating> readRatings(){
                return List.of(new Rating("Carbone", "10012", "Italian", "4.8", "4"));
            }
        };

        InspectionReader ir = new InspectionReader("unused.csv"){
            @Override
            public List<Inspection> readInspections(){
                return List.of(new Inspection("Carbone", "Manhattan", "THOMPSON STREET", "10012",
                        "some violation", "Critical", "9", "A", "08/24/2026"));
            }
        };

        ZipCodeReader zcr = new ZipCodeReader("unused.csv"){
            @Override
            public List<ZipCode> readZipCodes(){
                return List.of(new ZipCode("Manhattan","Greenwich Village","10012"));
            }
        };

        RestaurantProcessor processor = new RestaurantProcessor(rr,ir,zcr);
        List<RestaurantSummary> resultList = processor.getRestaurantsInNeighborhoodByPriceLevel("Greenwich Village", 4);

        assertEquals(1, resultList.size());
        RestaurantSummary result = resultList.getFirst();
        assertEquals("Carbone", result.restaurant);
        assertEquals("THOMPSON STREET", result.street);
        assertEquals("10012", result.zip);
        assertEquals("Italian", result.cuisine);
        assertEquals("4.8", result.rating);
        assertEquals("4", result.priceLevel);
        assertEquals("A", result.inspectionGrade);
        assertEquals("9", result.inspectionScore);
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
