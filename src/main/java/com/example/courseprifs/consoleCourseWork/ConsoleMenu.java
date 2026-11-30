package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.Restaurant;
import com.example.courseprifs.model.User;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Bendras konsolinio meniu karkasas (Template Method šablonas).
 * Ciklą "rodyk meniu -> skaityk komandą -> vykdyk" turi tik ši klasė; konkretūs meniu
 * aprašo tik savo tekstą, išėjimo komandą ir komandų apdorojimą.
 */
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

    /** Atspausdina klausimą ir grąžina atsakymo eilutę. */
    protected String ask(String prompt) {
        System.out.println(prompt);
        return scanner.nextLine();
    }

    /** Atspausdina klausimą ir grąžina ";" atskirtus laukus. */
    protected String[] askFields(String prompt) {
        return ask(prompt).split(";");
    }

    protected static void print(Object line) {
        System.out.println(line);
    }

    protected static void printAll(Collection<?> items) {
        items.forEach(System.out::println);
    }

    /** Randa restoraną pagal login; jei login priklauso kitam naudotojo tipui, apie tai praneša. */
    protected Restaurant findRestaurant(String login) {
        Optional<User> user = bolt.findUserByLogin(login);
        if (user.isPresent() && !(user.get() instanceof Restaurant)) {
            print("Is Not a Restaurant");
        }
        return user.filter(Restaurant.class::isInstance).map(Restaurant.class::cast).orElse(null);
    }

    /** Bendras visų "delete" komandų veiksmas: pašalina rastą elementą arba praneša, kad jo nėra. */
    protected static <T> void removeOrReport(List<T> list, Optional<T> item, String removedMessage, String missingMessage) {
        item.ifPresentOrElse(found -> {
            list.remove(found);
            print(removedMessage);
        }, () -> print(missingMessage));
    }
}
