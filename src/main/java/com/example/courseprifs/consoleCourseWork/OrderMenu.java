package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.BasicUser;
import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.FoodOrder;
import com.example.courseprifs.model.Restaurant;
import com.example.courseprifs.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/** Užsakymų meniu. Anksčiau – vienas MenuControl.generateOrderMenu metodas (CC 33, kognityvinis 114). */
class OrderMenu extends ConsoleMenu {

    private static final String MENU = """
                    Choose and option:
                    1 - create order (only Basic Users)
                    2 - view all orders
                    3 - view order
                    4 - update order
                    5 - delete order
                    6 - add chat to order
                    7 - return to main menu
            """;

    OrderMenu(Scanner scanner, Bolt bolt) {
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
            case 1 -> createOrder();
            case 2 -> printAll(bolt.getAllOrders());
            case 3 -> printAll(bolt.findOrdersByName(ask("enter order name")));
            case 4 -> bolt.findOrdersByName(ask("enter order name")).forEach(this::updateOrder);
            case 5 -> removeOrReport(bolt.getAllOrders(), bolt.findOrderByName(ask("enter order name")),
                    "order removed", "no such order");
            case 6 -> { }
            default -> print("");
        }
    }

    private void createOrder() {
        BasicUser buyer = findBuyer(ask("Enter buyer (Basic User): login;password"));
        if (buyer == null) {
            print("no such user");
            return;
        }
        Restaurant restaurant = findRestaurant(ask("enter Restaurant login"));
        if (restaurant != null) {
            chooseFromMenu(restaurant).ifPresent(cuisine -> placeOrder(buyer, restaurant, cuisine));
        }
    }

    /**
     * Pirkėjas ieškomas lyginant IR login, IR password su visa įvesta eilute.
     * Tai 1 ND rasta keistenybė; pertvarkymas jos sąmoningai nekeičia (išlaikomas funkcionalumas).
     */
    private BasicUser findBuyer(String credentials) {
        BasicUser buyer = null;
        for (User user : bolt.findUsersByLogin(credentials)) {
            if (!user.getPassword().equals(credentials)) {
                continue;
            }
            if (user instanceof BasicUser basicUser) {
                buyer = basicUser;
            } else {
                print(user + " Is Not a Basic User");
            }
        }
        return buyer;
    }

    private Optional<Cuisine> chooseFromMenu(Restaurant restaurant) {
        print("Choose from menu (enter name)");
        printAll(restaurant.getMenu());
        return findInMenu(restaurant, scanner.nextLine());
    }

    private void placeOrder(BasicUser buyer, Restaurant restaurant, Cuisine cuisine) {
        String name = ask("Enter data for order: name");
        List<Cuisine> cuisines = new ArrayList<>(List.of(cuisine));
        FoodOrder order = new FoodOrder(name, restaurant, cuisines, buyer, cuisine.getPrice());
        bolt.getAllOrders().add(order);
        restaurant.getFoodOrders().add(order);
        print("Order Created");
    }

    private void updateOrder(FoodOrder order) {
        String[] fields = askFields("Enter new data for: name;price");
        order.setName(fields[0]);
        order.setPrice(Double.parseDouble(fields[1]));
        if (ask("Change cuisine list? (y/n)").equalsIgnoreCase("y")) {
            order.setCuisineList(askCuisines(order.getRestaurant()));
        }
        print("Order updated successfully!");
    }

    private List<Cuisine> askCuisines(Restaurant restaurant) {
        List<Cuisine> chosen = new ArrayList<>();
        print("Enter cuisine names (type 'done' to finish):");
        for (String name = scanner.nextLine(); !name.equalsIgnoreCase("done"); name = scanner.nextLine()) {
            findInMenu(restaurant, name).ifPresent(cuisine -> {
                chosen.add(cuisine);
                print("Added " + cuisine.getName());
            });
        }
        return chosen;
    }

    private static Optional<Cuisine> findInMenu(Restaurant restaurant, String name) {
        return restaurant.getMenu().stream().filter(c -> c.getName().equals(name)).findFirst();
    }
}
