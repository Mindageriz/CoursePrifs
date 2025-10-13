package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.Driver;
import com.example.courseprifs.model.User;
import com.example.courseprifs.model.VehicleType;

import java.time.LocalDate;
import java.util.Scanner;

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
                    System.out.println("Enter User data (User class):username;password;name;surname;phoneNum;address; licence; bdate;vehicle");
                    var input = scanner.nextLine();
                    String[] info = input.split(";");
                    User user = new User(info[0], info[1], info[2], info[3], info[4]);
                    bolt.getAllSystemUsers().add(user);

                    break;
                case 2:
                    for(User u : bolt.getAllSystemUsers()) {
                        System.out.println(u);
                    }
                    break;
                case 3:
                    System.out.println("enter login");
                    userInput = scanner.nextLine();
                    for(User u : bolt.getAllSystemUsers()) {
                        if(u.getLogin().equals(userInput)) {
                            System.out.println(u);
                        }
                    }
                    break;
                case 4:
                    System.out.println("enter login");
                    userInput = scanner.nextLine();
                    for(User u : bolt.getAllSystemUsers()) {
                        if(u.getLogin().equals(userInput)) {
                            System.out.println("Enter new data for: name;surname");
                            String[] infoForUpdate = scanner.nextLine().split(";");
                            u.setName(infoForUpdate[0]);
                            u.setSurname(infoForUpdate[1]);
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
}
