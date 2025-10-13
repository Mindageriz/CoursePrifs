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
                    o - with orders
                    w - write to file
                    q -quit
                    """);

            cmd = scanner.nextLine();

            switch (cmd) {
                case "u":
                    MenuControl.generateUserMenu(scanner, bolt);
                    break;
                case "o":
                    break;
                case "w":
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
