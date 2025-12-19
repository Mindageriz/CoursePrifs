package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.*;

import java.time.LocalDate;
import java.util.*;

public class MenuControl {
    public static void generateUserMenu(Scanner scanner, Bolt bolt) {
        var cmd = 0;
        while (cmd != 6) {
            System.out.println("""
                    Choose and option:
                    1 - create user
                    2 - view all users
                    3 - view user
                    4 - update user
                    5 - delete user
                    6 - return to main menu
                    """);
            cmd = scanner.nextInt();
            scanner.nextLine();
            var userInput = "";

            switch (cmd) {
                case 1:
                    System.out.println("""
                    Choose a user type:
                    U  - User
                    BU - Basic User
                    D  - Driver
                    R  - Restaurant
                    """);
                    var userType = scanner.nextLine();
                    if(userType.equals("U")) {
                        System.out.println("Enter User data (User class): login;password;name;surname;phoneNumber");
                        var input = scanner.nextLine();
                        String[] info = input.split(";");
                        User user = new User(info[0], info[1], info[2], info[3], info[4]);
                        bolt.getAllSystemUsers().add(user);
                    }
                    if(userType.equals("BU")) {
                        System.out.println("Enter Basic User data (BasicUser class): login;password;name;surname;phoneNumber;address");
                        var input = scanner.nextLine();
                        String[] info = input.split(";");
                        BasicUser basicUser = new BasicUser(info[0], info[1], info[2], info[3], info[4], info[5]);
                        bolt.getAllSystemUsers().add(basicUser);
                    }
                    if(userType.equals("D")) {
                        System.out.println("Enter Driver data (Driver class): login;password;name;surname;phoneNumber;address;licence;bDate;vehicle(CAR,SCOOTER,BIKE,BY_FOOT)");
                        var input = scanner.nextLine();
                        String[] info = input.split(";");
                        Driver driver = new Driver(info[0], info[1], info[2], info[3], info[4], info[5], info[6], LocalDate.parse(info[7]), VehicleType.valueOf(info[8]));
                        bolt.getAllSystemUsers().add(driver);
                    }
                    if(userType.equals("R")) {
                        System.out.println("Enter Restaurant data (Restaurant class): login;password;name;surname;phoneNumber;address");
                        var input = scanner.nextLine();
                        String[] info = input.split(";");
                        Restaurant restaurant = new Restaurant(info[0], info[1], info[2], info[3], info[4], info[5]);
                        bolt.getAllSystemUsers().add(restaurant);
                    }
                    break;
                case 2:
                    for(User u : bolt.getAllSystemUsers()) {
                        System.out.println(u);
                    }
                    break;
                case 3:
                    System.out.println("enter login");
                    userInput = scanner.nextLine();
                    User toManage = null;
                    for(User u : bolt.getAllSystemUsers()) {
                        if(u.getLogin().equals(userInput)) {
                            System.out.println(u);
                            toManage = u;
                        }
                    }
                    break;
                case 4:
                    System.out.println("enter login");
                    userInput = scanner.nextLine();
                    for(User u : bolt.getAllSystemUsers()) {
                        if(u.getLogin().equals(userInput)) {
                            System.out.println(u);
                            if(u instanceof Driver) {
                                System.out.println("Enter new data for: login;password;name;surname;phoneNumber;address;licence;bDate;vehicle(CAR,SCOOTER,BIKE,BY_FOOT)");
                                String[] infoForUpdate = scanner.nextLine().split(";");
                                u.setLogin(infoForUpdate[0]);
                                u.setPassword(infoForUpdate[1]);
                                u.setName(infoForUpdate[2]);
                                u.setSurname(infoForUpdate[3]);
                                u.setPhoneNumber(infoForUpdate[4]);
                                ((Driver) u).setAddress(infoForUpdate[5]);
                                ((Driver) u).setLicence(infoForUpdate[6]);
                                ((Driver) u).setBDate(LocalDate.parse(infoForUpdate[7]));
                                ((Driver) u).setVehicleType(VehicleType.valueOf(infoForUpdate[8]));
                            }else if(u instanceof Restaurant) {
                                System.out.println("Enter new data for: login;password;name;surname;phoneNumber;address");
                                String[] infoForUpdate = scanner.nextLine().split(";");
                                u.setLogin(infoForUpdate[0]);
                                u.setPassword(infoForUpdate[1]);
                                u.setName(infoForUpdate[2]);
                                u.setSurname(infoForUpdate[3]);
                                u.setPhoneNumber(infoForUpdate[4]);
                                ((Restaurant) u).setAddress(infoForUpdate[5]);
                            }else if(u instanceof BasicUser) {
                                System.out.println("Enter new data for: login;password;name;surname;phoneNumber;address");
                                String[] infoForUpdate = scanner.nextLine().split(";");
                                u.setLogin(infoForUpdate[0]);
                                u.setPassword(infoForUpdate[1]);
                                u.setName(infoForUpdate[2]);
                                u.setSurname(infoForUpdate[3]);
                                u.setPhoneNumber(infoForUpdate[4]);
                                ((BasicUser) u).setAddress(infoForUpdate[5]);
                            }
                        }
                    }
                    break;
                case 5:
                    System.out.println("enter login");
                    userInput = scanner.nextLine();
                    User toRemove = null;
                    for (User u : bolt.getAllSystemUsers()) {
                        if (u.getLogin().equals(userInput)) {
                            toRemove = u;
                            break;
                        }
                    }
                    if (toRemove != null) {
                        bolt.getAllSystemUsers().remove(toRemove);
                        System.out.println("user removed");
                    }else System.out.println("no such user");
                    break;
                case 6:
                    break;
                default:
                    System.out.println();
            }
        }
    }

    public static void generateOrderMenu(Scanner scanner, Bolt bolt) {
        var cmd = 0;
        while (cmd != 6) {
            System.out.println("""
                    Choose and option:
                    1 - create order (only Basic Users)
                    2 - view all orders
                    3 - view order
                    4 - update order
                    5 - delete order
                    6 - add chat to order
                    7 - return to main menu
            """);
            cmd = scanner.nextInt();
            scanner.nextLine();
            var userInput = "";

            switch (cmd) {
                case 1:
                    System.out.println("Enter buyer (Basic User): login;password");
                    userInput = scanner.nextLine();
                    BasicUser toOrder = null;
                    for (User u : bolt.getAllSystemUsers()) {
                        if (u.getLogin().equals(userInput) && u.getPassword().equals(userInput)) {
                            if (u instanceof BasicUser) {
                                toOrder = (BasicUser) u;
                            } else {
                                System.out.println(u + " Is Not a Basic User");
                            }
                        }
                    }
                    Restaurant r = null;
                    if (toOrder != null) {
                        System.out.println("enter Restaurant login");
                        userInput = scanner.nextLine();
                        r = null;
                        for (User u : bolt.getAllSystemUsers()) {
                            if (u.getLogin().equals(userInput)) {
                                if (u instanceof Restaurant) {
                                    r = (Restaurant) u;
                                } else System.out.println("Is Not a Restaurant");
                            }
                        }
                    } else System.out.println("no such user");
                    if (r != null) {
                        System.out.println("Choose from menu (enter name)");
                        for (Cuisine c : r.getMenu()) {
                            System.out.println(c);
                        }
                        userInput = scanner.nextLine();
                        for (Cuisine c : r.getMenu()) {
                            if (c.getName().equals(userInput)) {
                                List<Cuisine> selectedCuisine = new ArrayList<>();
                                selectedCuisine.add(c);
                                System.out.println("Enter data for order: name");
                                userInput = scanner.nextLine();
                                FoodOrder order = new FoodOrder(userInput,r,selectedCuisine,toOrder,c.getPrice());
                                bolt.getAllOrders().add(order);
                                r.getFoodOrders().add(order);
                                System.out.println("Order Created");
                            }
                        }
                    }
                    break;
                case 2:
                    for (FoodOrder fo : bolt.getAllOrders()) {
                        System.out.println(fo);
                    }
                    break;
                case 3:
                    System.out.println("enter order name");
                    userInput = scanner.nextLine();
                    for (FoodOrder fo : bolt.getAllOrders()) {
                        if (fo.getName().equals(userInput)) {
                            System.out.println(fo);
                        }
                    }
                    break;
                case 4:
                    System.out.println("enter order name");
                    userInput = scanner.nextLine();
                    for (FoodOrder fo : bolt.getAllOrders()) {
                        if (fo.getName().equals(userInput)) {
                            System.out.println("Enter new data for: name;price");
                            String[] infoForUpdate = scanner.nextLine().split(";");
                            fo.setName(infoForUpdate[0]);
                            fo.setPrice(Double.parseDouble(infoForUpdate[1]));
                            System.out.println("Change cuisine list? (y/n)");
                            if (scanner.nextLine().equalsIgnoreCase("y")) {
                                List<Cuisine> newCuisines = new ArrayList<>();
                                System.out.println("Enter cuisine names (type 'done' to finish):");
                                while (true) {
                                    userInput = scanner.nextLine();
                                    if (userInput.equalsIgnoreCase("done")) break;
                                    for (Cuisine c : fo.getRestaurant().getMenu()) {
                                        if (c.getName().equals(userInput)) {
                                            newCuisines.add(c);
                                            System.out.println("Added " + c.getName());
                                            break;
                                        }
                                    }
                                }
                                fo.setCuisineList(newCuisines);
                            }
                            System.out.println("Order updated successfully!");
                        }
                    }
                    break;
                case 5:
                    System.out.println("enter order name");
                    userInput = scanner.nextLine();
                    FoodOrder toRemove = null;
                    for (FoodOrder fo : bolt.getAllOrders()) {
                        if (fo.getName().equals(userInput)) {
                            toRemove = fo;
                            break;
                        }
                    }
                    if (toRemove != null) {
                        bolt.getAllOrders().remove(toRemove);
                        System.out.println("order removed");
                    } else System.out.println("no such order");
                    break;
                case 6:
                    break;
                default:
                    System.out.println();
            }
        }
    }

    public static void generateCuisineMenu(Scanner scanner, Bolt bolt) {
        var cmd = 0;
        while (cmd != 6) {
            System.out.println("""
                    Choose and option:
                    1 - create cuisine
                    2 - view all cuisines
                    3 - view cuisine
                    4 - update cuisine
                    5 - delete cuisine
                    6 - add cuisine to restaurant menu
                    7 - return to main menu
            """);
            cmd = scanner.nextInt();
            scanner.nextLine();
            var userInput = "";
            switch (cmd) {
                case 1:
                    System.out.println("Enter Cuisine data: name;ingredients(,);price;isSpicy?;isVegan?");
                    String[] info = scanner.nextLine().split(";");
                    List<String> ingredients1 = Arrays.asList(info[1].split(","));
                    Cuisine cuisine = new Cuisine(info[0], ingredients1, Double.parseDouble(info[2]), Boolean.parseBoolean(info[3]), Boolean.parseBoolean(info[4]));
                    bolt.getAllCuisines().add(cuisine);
                    break;
                case 2:
                    for(Cuisine c : bolt.getAllCuisines()) {
                        System.out.println(c);
                    }
                    break;
                case 3:
                    System.out.println("enter cuisine name");
                    userInput = scanner.nextLine();
                    for(Cuisine c : bolt.getAllCuisines()) {
                        if(c.getName().equals(userInput)) {
                            System.out.println(c);
                        }
                    }
                    break;
                case 4:
                    System.out.println("enter cuisine name");
                    userInput = scanner.nextLine();
                    for(Cuisine c : bolt.getAllCuisines()) {
                        if(c.getName().equals(userInput)) {
                            System.out.println("Enter new data for: name;ingredients(,);price;isSpicy?;isVegan?");
                            String[] infoForUpdate = scanner.nextLine().split(";");
                            List<String> ingredients2 = Arrays.asList(infoForUpdate[1].split(","));
                            c.setName(infoForUpdate[0]);
                            c.setIngredients(ingredients2);
                            c.setPrice(Double.parseDouble(infoForUpdate[2]));
                            c.setSpicy(Boolean.parseBoolean(infoForUpdate[3]));
                            c.setVegan(Boolean.parseBoolean(infoForUpdate[4]));
                        }
                    }
                    break;
                case 5:
                    System.out.println("enter cuisine name");
                    userInput = scanner.nextLine();
                    Cuisine toRemove = null;
                    for (Cuisine c : bolt.getAllCuisines()) {
                        if(c.getName().equals(userInput)) {
                            toRemove = c;
                            break;
                        }
                    }
                    if (toRemove != null) {
                        bolt.getAllCuisines().remove(toRemove);
                        System.out.println("cuisine removed");
                    }else System.out.println("no such cuisine");
                    break;
                case 6:
                    System.out.println("enter Restaurant login");
                    userInput = scanner.nextLine();
                    Restaurant r = null;
                    for (User u : bolt.getAllSystemUsers()) {
                        if (u.getLogin().equals(userInput)) {
                            if (u instanceof Restaurant) {
                                r = (Restaurant) u;
                            } else {
                                System.out.println("Is Not a Restaurant");
                            }
                            break;
                        }
                    }
                    if (r == null) {
                        System.out.println("no such Restaurant");
                    } else {
                        System.out.println("enter Cuisine name");
                        userInput = scanner.nextLine();
                        for (Cuisine c : bolt.getAllCuisines()) {
                            if (c.getName().equals(userInput)) {
                                if (r.getMenu() == null) r.setMenu(new ArrayList<>());
                                r.getMenu().add(c);
                                System.out.println("Cuisine added to menu");
                                break;
                            }
                        }
                    }
                    break;
                case 7:
                    break;
                default:
                    System.out.println();
            }
        }
    }

    public static void generateReviewMenu(Scanner scanner, Bolt bolt) {
        var cmd = 0;
        while (cmd != 6) {
            System.out.println("""
                    Choose and option:
                    1 - create review
                    2 - view all reviews
                    3 - view review
                    4 - update review
                    5 - delete review
                    6 - return to main menu
                    """);
            cmd = scanner.nextInt();
            scanner.nextLine();
            var userInput = "";

            switch (cmd) {
                case 1:
                    System.out.println("Enter Review data: rating;content;commentOwnerLogin;feedbackUserLogin");
                    var input = scanner.nextLine();
                    String[] info = scanner.nextLine().split(";");
                    User commentOwner = null;
                    for(User u : bolt.getAllSystemUsers()){
                        if(u.getLogin().equals(info[2])) {
                            commentOwner = u;
                        }
                    }
                    User feedbackUser = null;
                    for(User u : bolt.getAllSystemUsers()){
                        if(u.getLogin().equals(info[3])) {
                            feedbackUser = u;
                        }
                    }
                    if(commentOwner != null) {
                        if(feedbackUser != null) {
                            //Review review = new Review(Integer.parseInt(info[0]), (BasicUser) commentOwner, (BasicUser) feedbackUser, info[1]);
                        }else System.out.println("no such feedbackUser");
                    }else System.out.println("no such commentOwner");
                    break;
                case 2:
                    for(Review r : bolt.getAllReviews()) {
                        System.out.println(r);
                    }
                    break;
                case 3:
                    System.out.println("enter review commentOwnerLogin;feedbackUserLogin");
                    userInput = scanner.nextLine();
                    for(Review r : bolt.getAllReviews()) {
                        if (r.getCommentOwner().getLogin().equals(userInput) && r.getFeedbackUser().getLogin().equals(userInput)){
                            System.out.println(r);
                        }
                    }
                    break;
                case 4:
                    System.out.println("enter review commentOwnerLogin;feedbackUserLogin");
                    userInput = scanner.nextLine();
                    for(Review r : bolt.getAllReviews()) {
                        if (r.getCommentOwner().getLogin().equals(userInput) && r.getFeedbackUser().getLogin().equals(userInput)){
                            System.out.println("Enter new data for: rating;reviewText");
                            String[] infoForUpdate = scanner.nextLine().split(";");
                            r.setRating(Integer.parseInt(infoForUpdate[0]));
                            r.setReviewText(infoForUpdate[1]);
                        }
                    }
                    break;
                case 5:
                    System.out.println("enter review commentOwnerLogin;feedbackUserLogin");
                    userInput = scanner.nextLine();
                    Review toRemove = null;
                    for(Review r : bolt.getAllReviews()) {
                        if (r.getCommentOwner().getLogin().equals(userInput) && r.getFeedbackUser().getLogin().equals(userInput)){
                            toRemove = r;
                            break;
                        }
                    }
                    if (toRemove != null) {
                        bolt.getAllReviews().remove(toRemove);
                        System.out.println("review removed");
                    }else System.out.println("no such review");
                    break;
                case 6:
                    break;
                default:
                    System.out.println();
            }
        }
    }

}
