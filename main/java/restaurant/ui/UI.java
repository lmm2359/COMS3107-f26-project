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

    public void showMenu(){
        System.out.println("""
                1: Show inspection for restaurant
                2: Show restaurant info
                3: Get restaurants in neighborhood
                4: Get best restaurants by cuisine in neighborhood
                5: Get restaurants in neighborhood at a given price level or lower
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
            int option = Integer.parseInt(scanner.nextLine().trim());
            if (option == 1){
                doInspectionForRestaurant(scanner);
            } else if (option == 2){
                doRestaurantInfo(scanner);
            } else if (option == 3) {
                doRestaurantsInNeighborhood(scanner);
            } else if (option == 4) {
                doBestRestaurantsByCuisineInNeighborhood(scanner);
            } else if (option == 5) {
                doRestaurantsInNeighborhoodByPriceLevel(scanner);
            } else if (option == 0){
                break;
            }else{
                System.out.println("Invalid selection");
            }
        }
    }
}

