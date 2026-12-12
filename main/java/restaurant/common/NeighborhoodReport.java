package restaurant.common;

import java.util.List;

public class NeighborhoodReport {

    // Instance variables
    public final int restaurantCount;
    public final double averageRating;
    public final double averageInspectionScore;
    public final double averagePriceLevel;
    public final List<String> mostCommonCuisines;

    // Constructor
    public NeighborhoodReport(int restaurantCount,
                              double averageRating,
                              double averageInspectionScore,
                              double averagePriceLevel,
                              List<String> mostCommonCuisines) {

        this.restaurantCount = restaurantCount;
        this.averageRating = averageRating;
        this.averageInspectionScore = averageInspectionScore;
        this.averagePriceLevel = averagePriceLevel;
        this.mostCommonCuisines = mostCommonCuisines;
    }

    @Override
    public String toString() {
        return "Number of restaurants: " + restaurantCount
                + " \n Average review rating: " + averageRating
                + " \n Average inspection score: " + averageInspectionScore
                + " \n Average price level: " + averagePriceLevel
                + " \n Most common cuisines: " + mostCommonCuisines;
    }
}