package com.example.courseprifs.consoleCourseWork;

import java.util.Scanner;

/**
 * Fasadas StartNoGui klasei. Kiekvienas meniu dabar yra atskira klasė su viena atsakomybe (SRP):
 * UserMenu, OrderMenu, CuisineMenu, ReviewMenu; bendras ciklas – ConsoleMenu.
 */
public final class MenuControl {

    private MenuControl() {
    }

    public static void generateUserMenu(Scanner scanner, Bolt bolt) {
        new UserMenu(scanner, bolt).run();
    }

    public static void generateOrderMenu(Scanner scanner, Bolt bolt) {
        new OrderMenu(scanner, bolt).run();
    }

    public static void generateCuisineMenu(Scanner scanner, Bolt bolt) {
        new CuisineMenu(scanner, bolt).run();
    }

    public static void generateReviewMenu(Scanner scanner, Bolt bolt) {
        new ReviewMenu(scanner, bolt).run();
    }
}
