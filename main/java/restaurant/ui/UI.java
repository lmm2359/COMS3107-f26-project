package restaurant.ui;

import restaurant.common.*;
import restaurant.processor.RestaurantProcessor;

import java.util.*;

public class UI {
    private RestaurantProcessor processor;

    public UI(RestaurantProcessor rp){
        this.processor = rp;
    }

    public void doInspectionForRestaurant(Scanner scanner){
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        Optional<Inspection> inspection = processor.getInspectionForRestaurant(name.toUpperCase());
        if (inspection.isEmpty()){
            showNoDataFound();
            return;
        }
        System.out.println(inspection.get());
    }

    public void doRestaurantInfo(Scanner scanner){
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        Optional<RestaurantSummary> summary = processor.getRestaurantInfo(name.toUpperCase());
        if (summary.isEmpty()){
            showNoDataFound();
            return;
        }
        System.out.println(summary.get());
    }

    public void doRestaurantsInNeighborhood(Scanner scanner){
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        List<RestaurantSummary> list = processor.getRestaurantsInNeighborhood(name.toUpperCase());
        if (list.isEmpty()){
            showNoDataFound();
            return;
        }
        list.forEach(r -> System.out.println(r));
    }

    public void doBestRestaurantsByCuisineInNeighborhood(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        Map<String, Set<RestaurantSummary>> result = processor.getBestRestaurantsByCuisineInNeighborhood(name.toUpperCase());
        if (result == null || result.isEmpty()){
            System.out.println("No restaurants found");
            return;
        }
        result.forEach((key, value) -> {
                    for (RestaurantSummary rs : value) {
                        System.out.println(rs);
                    }
        });
    }

    public void doRestaurantsInNeighborhoodByPriceLevel(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        boolean validPriceLevel = false;
        int level = 0;

        //continue prompting user until they input a valid price level
        while (!validPriceLevel) {
            System.out.println("Enter a price level (an integer 1 to 4): ");
            String priceLevel = scanner.nextLine().trim();
            try{
                level = Integer.parseInt(priceLevel);
                if (level > 0 && level < 5) {
                    validPriceLevel = true;
                }else{
                    System.out.println("Invalid selection");
                }
            }catch(NumberFormatException e){
                System.out.println("Invalid selection");
            }
        }
        List<RestaurantSummary> list = processor.getRestaurantsInNeighborhoodByPriceLevel(name, level);

        //if no restaurants for that neighborhood were found or none had valid price levels, print message
        if (list == null || list.isEmpty()){
            System.out.println("No restaurants found");
            return;
        }
        list.forEach(r -> System.out.println(r));

    }
    public void doRestaurantsByNeighborhoodAndCuisine(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String neighborhood = scanner.nextLine().trim();

        System.out.println("Enter a cuisine type: ");
        String cuisine = scanner.nextLine().trim();

        try {
            List<RestaurantSummary> results = processor.getRestaurantsByNeighborhoodAndCuisine(neighborhood, cuisine);

            if (results.isEmpty()) {
                System.out.println("No restaurants found");
                return;
            }

            results.forEach(r -> System.out.println(r));

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void doNeighborhoodReport(Scanner scanner) {
        System.out.println("Enter a neighborhood name: ");
        String neighborhood = scanner.nextLine().trim();

        try {
            NeighborhoodReport report = processor.getNeighborhoodReport(neighborhood);

            if (report == null) {
                System.out.println("No restaurants found");
                return;
            }

            System.out.println(report);

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void showMenu(){
        System.out.println("""
                1: Show inspection for restaurant
                2: Show restaurant info
                3: Get restaurants in neighborhood
                4: Get best restaurants by cuisine in neighborhood
                5: Get restaurants in neighborhood at a given price level or lower
                6: Get restaurants in neighborhood by cuisine
                7: Get Neighborhood report
                0: Exit""");
    }

    public void showNoDataFound(){
        System.out.println("No data found");
    }

    public void start() {

        Scanner scanner = new Scanner(System.in);
        while (true){
            showMenu();
            System.out.println("Hello! Please select an option: ");
            int option;
            try {
                option = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid selection");
                continue;
            }
            try {
                if (option == 1) {
                    doInspectionForRestaurant(scanner);
                } else if (option == 2) {
                    doRestaurantInfo(scanner);
                } else if (option == 3) {
                    doRestaurantsInNeighborhood(scanner);
                } else if (option == 4) {
                    doBestRestaurantsByCuisineInNeighborhood(scanner);
                } else if (option == 5) {
                    doRestaurantsInNeighborhoodByPriceLevel(scanner);
                } else if (option == 6) {
                    doRestaurantsByNeighborhoodAndCuisine(scanner);
                } else if (option == 7) {
                    doNeighborhoodReport(scanner);
                } else if (option == 0) {
                    break;
                } else {
                    System.out.println("Invalid selection");
                }
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}

