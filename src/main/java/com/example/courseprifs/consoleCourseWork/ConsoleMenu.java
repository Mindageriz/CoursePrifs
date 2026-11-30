package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.Restaurant;
import com.example.courseprifs.model.User;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

abstract class ConsoleMenu {
    protected final Scanner scanner;
    protected final Bolt bolt;

    protected ConsoleMenu(Scanner scanner, Bolt bolt) {
        this.scanner = scanner;
        this.bolt = bolt;
    }

    public final void run() {
        int cmd = 0;
        while (cmd != exitCommand()) {
            System.out.println(menuText());
            cmd = scanner.nextInt();
            scanner.nextLine();
            handle(cmd);
        }
    }

    protected abstract String menuText();

    protected abstract int exitCommand();

    protected abstract void handle(int cmd);

    protected String ask(String prompt) {
        System.out.println(prompt);
        return scanner.nextLine();
    }

    protected String[] askFields(String prompt) {
        return ask(prompt).split(";");
    }

    protected static void print(Object line) {
        System.out.println(line);
    }

    protected static void printAll(Collection<?> items) {
        items.forEach(System.out::println);
    }

    protected Restaurant findRestaurant(String login) {
        Optional<User> user = bolt.findUserByLogin(login);
        if (user.isPresent() && !(user.get() instanceof Restaurant)) {
            print("Is Not a Restaurant");
        }
        return user.filter(Restaurant.class::isInstance).map(Restaurant.class::cast).orElse(null);
    }

    protected static <T> void removeOrReport(List<T> list, Optional<T> item, String removedMessage, String missingMessage) {
        item.ifPresentOrElse(found -> {
            list.remove(found);
            print(removedMessage);
        }, () -> print(missingMessage));
    }
}
