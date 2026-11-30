package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.Restaurant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/** Patiekalų meniu. Anksčiau – MenuControl.generateCuisineMenu (CC 24, kognityvinis 63). */
class CuisineMenu extends ConsoleMenu {

    private static final String MENU = """
                    Choose and option:
                    1 - create cuisine
                    2 - view all cuisines
                    3 - view cuisine
                    4 - update cuisine
                    5 - delete cuisine
                    6 - add cuisine to restaurant menu
                    7 - return to main menu
            """;

    private static final String FIELDS = "name;ingredients(,);price;isSpicy?;isVegan?";

    CuisineMenu(Scanner scanner, Bolt bolt) {
        super(scanner, bolt);
    }

    @Override
    protected String menuText() {
        return MENU;
    }

    @Override
    protected int exitCommand() {
        return 6;
    }

    @Override
    protected void handle(int cmd) {
        switch (cmd) {
            case 1 -> bolt.getAllCuisines().add(parseCuisine(askFields("Enter Cuisine data: " + FIELDS)));
            case 2 -> printAll(bolt.getAllCuisines());
            case 3 -> printAll(bolt.findCuisinesByName(ask("enter cuisine name")));
            case 4 -> bolt.findCuisinesByName(ask("enter cuisine name")).forEach(this::updateCuisine);
            case 5 -> removeOrReport(bolt.getAllCuisines(), bolt.findCuisineByName(ask("enter cuisine name")),
                    "cuisine removed", "no such cuisine");
            case 6 -> addToRestaurantMenu();
            case 7 -> { }
            default -> print("");
        }
    }

    private static Cuisine parseCuisine(String[] f) {
        return new Cuisine(f[0], ingredients(f[1]), Double.parseDouble(f[2]),
                Boolean.parseBoolean(f[3]), Boolean.parseBoolean(f[4]));
    }

    private static List<String> ingredients(String commaSeparated) {
        return Arrays.asList(commaSeparated.split(","));
    }

    private void updateCuisine(Cuisine cuisine) {
        Cuisine changed = parseCuisine(askFields("Enter new data for: " + FIELDS));
        cuisine.setName(changed.getName());
        cuisine.setIngredients(changed.getIngredients());
        cuisine.setPrice(changed.getPrice());
        cuisine.setSpicy(changed.isSpicy());
        cuisine.setVegan(changed.isVegan());
    }

    private void addToRestaurantMenu() {
        Restaurant restaurant = findRestaurant(ask("enter Restaurant login"));
        if (restaurant == null) {
            print("no such Restaurant");
            return;
        }
        bolt.findCuisineByName(ask("enter Cuisine name")).ifPresent(cuisine -> {
            if (restaurant.getMenu() == null) {
                restaurant.setMenu(new ArrayList<>());
            }
            restaurant.getMenu().add(cuisine);
            print("Cuisine added to menu");
        });
    }
}
