package restaurant.processor;
import restaurant.common.*;
import restaurant.data.*;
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

    public List<RestaurantSummary> getBestRestaurantsByCuisineInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");
        List<RestaurantSummary> results = getRestauarantsInNeighborhoodList(neighborhood);

        // return empty list if no restaurants for that neighborhood are found
        if (results.isEmpty()) {
            return results;
        }

        //sort by cuisine and rating
        results.sort((a, b) -> {
            int cmp = a.cuisine.compareToIgnoreCase(b.cuisine);
            if (cmp != 0) {
                return cmp;
            }
            // if they are the same cuisine, sort by rating using string comparison, highest to lowest
            return -1 * a.rating.compareToIgnoreCase(b.rating);
        });

        //find highest rated restaurant for each cuisine
        List<RestaurantSummary> finalList = new ArrayList<>();

        for (RestaurantSummary r : results) {
            //first check that the rating is a number, because there are some errors in the data
            if ( Character.isLetter(r.rating.charAt(0))){
                continue;
            }
            //add it to the final list if it is the first restaurant of that cuisine type, since they are in descending order
            if (finalList.isEmpty() || !r.cuisine.equalsIgnoreCase(finalList.getLast().cuisine)) {
                finalList.add(r);
            } else if (r.rating.equalsIgnoreCase(finalList.getLast().rating)) {
                //if there are more than 1 restaurants of the same cuisine with the highest rating include all of them
                finalList.add(r);
            }
        }
        return finalList;
    }

    private List<RestaurantSummary> getRestauarantsInNeighborhoodList(String neighborhood) {
        Set<String> zipsInNeighborhood = new HashSet<>();
        for (ZipCode z : zipCodes) {
            // System.out.println(z.neighborhood);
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

    public List<RestaurantSummary> getRestaurantsInNeighborhoodByPriceLevel(String neighborhood, String priceLevelTarget) {
        List<RestaurantSummary> neighborhoodRestaurants = getRestauarantsInNeighborhoodList(neighborhood);

        // return empty list if no restaurants for that neighborhood are found
        if (neighborhoodRestaurants.isEmpty()) {
            return neighborhoodRestaurants;
        }

        // sort restaurants by ascending price level
        neighborhoodRestaurants.sort( (a,b) -> -1 * a.priceLevel.compareToIgnoreCase(b.priceLevel));

        // only take restaurants that are at or below the given price level
        List<RestaurantSummary> finalList = new ArrayList<>();
        boolean atLevel = false;
        for (RestaurantSummary r : neighborhoodRestaurants) {
            //first check that the price level is a number, because there are some errors in the data
            if ( Character.isLetter(r.rating.charAt(0))){
                continue;
            }

            // since they are sorted by decreasing level, once we get to the specified level we can stop comparing
            if (!atLevel){
                if (r.priceLevel.compareTo(priceLevelTarget) <= 0) {
                    atLevel = true;
                    finalList.add(r);
                }else{
                    continue;
                }
            }
            finalList.add(r);
        }

        return finalList;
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
