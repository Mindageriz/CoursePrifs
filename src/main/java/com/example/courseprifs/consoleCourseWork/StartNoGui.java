package com.example.courseprifs.consoleCourseWork;

import java.util.Scanner;

public class StartNoGui {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);


        Bolt bolt = Utils.readBoltFromFile();
        if(bolt == null){
            bolt = new Bolt();
        }
        var cmd = "";
        while (!cmd.equals("q")) {
            System.out.println("""
                    Choose and option:
                    u - work with users
                    o - work with orders
                    c - work with cuisines
                    r - work with reviews
                    q - quit (writes to file)
                    """);

            cmd = scanner.nextLine();

            switch (cmd) {
                case "u":
                    MenuControl.generateUserMenu(scanner, bolt);
                    break;
                case "o":
                    MenuControl.generateOrderMenu(scanner, bolt);
                    break;
                case "c":
                    MenuControl.generateCuisineMenu(scanner, bolt);
                    break;
                case "r":
                    MenuControl.generateReviewMenu(scanner, bolt);
                    break;
                case "q":
                    Utils.writeBoltToFile(bolt);
                    System.out.println("Get lost");
                    break;
                default:
                    System.out.println("Learn to read");
            }
        }
    }
}
