package restaurant.processor;
import restaurant.common.*;
import restaurant.data.*;

import javax.print.DocFlavor;
import java.util.*;


public class RestaurantProcessor {

    protected final List<Rating> ratings;
    protected final List<Inspection> inspections;
    protected final List<ZipCode> zipCodes;

    public RestaurantProcessor(RatingReader ratingReader,
                               InspectionReader inspectionReader,
                               ZipCodeReader zipCodeReader) {
        Objects.requireNonNull(ratingReader, "ratingReader must not be null");
        Objects.requireNonNull(inspectionReader, "inspectionReader must not be null");
        Objects.requireNonNull(zipCodeReader, "zipCodeReader must not be null");

        // Load each file once; unmodifiable so callers can't change our data.
        this.ratings = Collections.unmodifiableList(ratingReader.readRatings());
        this.inspections = Collections.unmodifiableList(inspectionReader.readInspections());
        this.zipCodes = Collections.unmodifiableList(zipCodeReader.readZipCodes());
    }



    public Optional<Inspection> getInspectionForRestaurant(String dba) {
        requireNonBlank(dba, "Restaurant name");
        for (Inspection inspection : inspections) {
            if (sameText(inspection.restaurant, dba)) {
                return Optional.of(inspection);
            }
        }
        return Optional.empty();
    }


    public List<RestaurantSummary> getRestaurantsInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        List<RestaurantSummary> results = getRestauarantsInNeighborhoodList(neighborhood);
        results.sort((a, b) ->a.restaurant.compareToIgnoreCase(b.restaurant));
        return results;
    }

    public Map<String,Set<RestaurantSummary>> getBestRestaurantsByCuisineInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");
        List<RestaurantSummary> results = getRestauarantsInNeighborhoodList(neighborhood);

        // return null if no restaurants for that neighborhood are found
        if (results.isEmpty()) {
            return null;
        }

        //creating a map where the type of cuisine is the key and the value is a set containing the restaurant(s) with the highest rating
        Map<String, Set<RestaurantSummary>> resultMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (RestaurantSummary r : results) {
            double currentRating;
            //first check that the rating is a number, because there are some errors in the data
            try {
                currentRating = Double.parseDouble(r.rating);
                if (!Double.isFinite(currentRating)) {
                    continue;
                }
            } catch (NumberFormatException e) {
                continue;
            }

            String currentCuisine = r.cuisine.trim();
            //if the cuisine type is already in the map, compare this restaurant with its set, otherwise add to map
            if (resultMap.containsKey(currentCuisine)) {

                //convert the rating of the first item in the value set to double for comparisons
                //this should never throw an exception because it is checked before object is added to map
                double mappedRating = Double.parseDouble(resultMap.get(currentCuisine).iterator().next().rating);
                //if the current restaurant has a higher rating than the rating stored in the map, replace it with a new set containing the current restaurant
                int comparison = Double.compare(currentRating,mappedRating);
                if (comparison > 0) {
                    Set<RestaurantSummary> newSet = new HashSet<>();
                    newSet.add(r);
                    resultMap.put(currentCuisine,newSet);
                }else if (comparison == 0){
                    //if the current rating is the same as that of the existing restaurant(s) add to set
                    resultMap.get(currentCuisine).add(r);
                }

            }else{
                Set<RestaurantSummary> newSet = new HashSet<>();
                newSet.add(r);
                resultMap.put(currentCuisine,newSet);
            }
        }
        return resultMap;
    }

    public List<RestaurantSummary> getRestaurantsInNeighborhoodByPriceLevel(String neighborhood, int priceLevelTarget) {

        requireNonBlank(neighborhood, "Neighborhood");
        if (priceLevelTarget < 1 || priceLevelTarget > 4) {
            throw new IllegalArgumentException("Price level must be between 1 and 4.");
        }
        List<RestaurantSummary> neighborhoodRestaurants = getRestauarantsInNeighborhoodList(neighborhood);
        // return empty list if no restaurants for that neighborhood are found
        if (neighborhoodRestaurants.isEmpty()) {
            return null;
        }

        //creating a hashmap of restaurants and their price levels as integers as to not modify the actual data's type
        Map<RestaurantSummary,Integer> validRestaurants = new HashMap<>();

        for (RestaurantSummary rs : neighborhoodRestaurants) {
            try {
                double value = Double.parseDouble(rs.priceLevel);

                if (!Double.isFinite(value) || value != Math.floor(value)) {
                    continue; // Skip invalid price level data
                }
                int level = (int)value;
                if (level <= priceLevelTarget && level > 0) {
                    validRestaurants.put(rs,level);
                }
            } catch (NumberFormatException e) {
                continue;
            }
        }

        // sort restaurants by ascending price level
        List<RestaurantSummary> finalList = new ArrayList<>(validRestaurants.keySet());
        finalList.sort( (a,b) -> Integer.compare(validRestaurants.get(b), validRestaurants.get(a)));

        return finalList;
    }

    private List<RestaurantSummary> getRestauarantsInNeighborhoodList(String neighborhood) {
        Set<String> zipsInNeighborhood = new HashSet<>();
        for (ZipCode z : zipCodes) {
            if (sameText(z.neighborhood, neighborhood)) {
                zipsInNeighborhood.add(z.zip.trim());
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (Rating r : ratings) {
            if (r.zip != null && zipsInNeighborhood.contains(r.zip.trim())) {
                results.add(buildSummary(r));
            }
        }

        return results;
    }

    public List<RestaurantSummary> getRestaurantsByNeighborhoodAndCuisine(String neighborhood, String cuisine){
        requireNonBlank(neighborhood, "Neighborhood");
        requireNonBlank(cuisine, "Cuisine");

        List<RestaurantSummary> neighborhoodRestaurants = getRestaurantsInNeighborhood(neighborhood);
        List<RestaurantSummary> results = new ArrayList<>();

        for(RestaurantSummary r : neighborhoodRestaurants){
            if(sameText(r.cuisine, cuisine)){
                results.add(r);
            }
        }
        return results;
    }

    public NeighborhoodReport getNeighborhoodReport(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        List<RestaurantSummary> neighborhoodRestaurants =
                getRestaurantsInNeighborhood(neighborhood);
        if (neighborhoodRestaurants.isEmpty()) {
            return null;
        }

        int restaurantCount = neighborhoodRestaurants.size();
        double averageRating = 0;
        int validRatingCount = 0;
        double averageInspectionScore = 0;
        int validScoreCount = 0;
        double averagePriceLevel = 0;
        int validPriceCount = 0;

        List<String> mostCommonCuisines = new ArrayList<>();
        Map<String, Integer> cuisineCounts =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (RestaurantSummary r : neighborhoodRestaurants) {
            try {
                if (r.rating != null) {
                    double rating = Double.parseDouble(r.rating);
                    if (Double.isFinite(rating)) {
                        averageRating += rating;
                        validRatingCount++;
                    }
                }
            } catch (NumberFormatException e) {
                // Ignore invalid ratings
            }
            try {
                if (r.inspectionScore != null) {
                    double score = Double.parseDouble(r.inspectionScore);
                    if (Double.isFinite(score)) {
                        averageInspectionScore += score;
                        validScoreCount++;
                    }
                }
            } catch (NumberFormatException e) {
                // Ignore invalid inspection scores
            }
            try {
                if (r.priceLevel != null) {
                    double price = Double.parseDouble(r.priceLevel);
                    if (price >= 1 && price <= 4 && price == (int) price) {
                        averagePriceLevel += price;
                        validPriceCount++;
                    }
                }
            } catch (NumberFormatException e) {
                // Ignore invalid price levels
            }
            if (r.cuisine != null && !r.cuisine.isBlank()) {
                String cuisine = r.cuisine.trim();
                if (cuisineCounts.containsKey(cuisine)) {
                    cuisineCounts.put(cuisine, cuisineCounts.get(cuisine) + 1);
                } else {
                    cuisineCounts.put(cuisine, 1);
                }
            }
        }

        if (validRatingCount > 0) {
            averageRating = averageRating / validRatingCount;
        } else {
            averageRating = Double.NaN;
        }

        if (validScoreCount > 0) {
            averageInspectionScore = averageInspectionScore / validScoreCount;
        } else {
            averageInspectionScore = Double.NaN;
        }

        if (validPriceCount > 0) {
            averagePriceLevel = averagePriceLevel / validPriceCount;
        } else {
            averagePriceLevel = Double.NaN;
        }

        int maxCount = 0;
        for (int count : cuisineCounts.values()) {
            if (count > maxCount) {
                maxCount = count;
            }
        }

        for (String cuisine : cuisineCounts.keySet()) {
            if (cuisineCounts.get(cuisine) == maxCount) {
                mostCommonCuisines.add(cuisine);
            }
        }

        NeighborhoodReport report = new NeighborhoodReport(
                restaurantCount,
                averageRating,
                averageInspectionScore,
                averagePriceLevel,
                mostCommonCuisines
        );
        return report;
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Joins a rating with its inspection (matched by restaurant name). */
    RestaurantSummary buildSummary(Rating r) {
        Optional<Inspection> inspection = Optional.empty();//findInspection(r.restaurant);
        for (Inspection in : inspections) {
            if (sameText(in.restaurant, r.restaurant)) {
                inspection = Optional.of(in);
                break;
            }
        }

        // A restaurant in ratings.csv might still be missing from inspections.csv.
        String street = inspection.map(i -> i.street).orElse("N/A");
        String grade = inspection.map(i -> i.grade).orElse("N/A");
        String score = inspection.map(i -> i.score).orElse("N/A");

        return new RestaurantSummary(
                r.restaurant, street, r.zip, r.cuisine, r.rating, r.priceLevel, grade, score);
    }

    static boolean sameText(String a, String b) {
        return a != null && b != null && a.replace(" ","").equalsIgnoreCase(b.replace(" ",""));
    }

    private static void requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be empty.");
        }
    }

    public Optional<RestaurantSummary> getRestaurantInfo(String name){
        requireNonBlank(name, "Restaurant Name");
        for(Rating r : ratings){
            if(sameText(r.restaurant, name)){
                return Optional.of(buildSummary(r));
            }
        }
        return Optional.empty();
    }
}
