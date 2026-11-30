package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.Review;
import com.example.courseprifs.model.User;

import java.util.Optional;
import java.util.Scanner;

/** Atsiliepimų meniu. Anksčiau – MenuControl.generateReviewMenu (CC 25, kognityvinis 57). */
class ReviewMenu extends ConsoleMenu {

    private static final String MENU = """
            Choose and option:
            1 - create review
            2 - view all reviews
            3 - view review
            4 - update review
            5 - delete review
            6 - return to main menu
            """;

    private static final String KEY_PROMPT = "enter review commentOwnerLogin;feedbackUserLogin";

    ReviewMenu(Scanner scanner, Bolt bolt) {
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
            case 1 -> validateNewReview();
            case 2 -> printAll(bolt.getAllReviews());
            case 3 -> {
                String key = ask(KEY_PROMPT);
                printAll(bolt.findReviews(key, key));
            }
            case 4 -> {
                String key = ask(KEY_PROMPT);
                bolt.findReviews(key, key).forEach(this::updateReview);
            }
            case 5 -> {
                String key = ask(KEY_PROMPT);
                removeOrReport(bolt.getAllReviews(), bolt.findReview(key, key), "review removed", "no such review");
            }
            case 6 -> { }
            default -> print("");
        }
    }

    /**
     * Kaip ir prieš pertvarkymą: perskaitomos dvi eilutės (pirmoji ignoruojama), patikrinami naudotojai,
     * bet atsiliepimas nesukuriamas (kūrimo eilutė originale užkomentuota). Peržiūra / keitimas lygina abu
     * login su ta pačia eilute. Abi keistenybės palikti tolimesniam darbui – pertvarkymas funkcionalumo nekeičia.
     */
    private void validateNewReview() {
        ask("Enter Review data: rating;content;commentOwnerLogin;feedbackUserLogin");
        String[] f = scanner.nextLine().split(";");
        Optional<User> commentOwner = bolt.findUserByLogin(f[2]);
        Optional<User> feedbackUser = bolt.findUserByLogin(f[3]);
        if (commentOwner.isEmpty()) {
            print("no such commentOwner");
        } else if (feedbackUser.isEmpty()) {
            print("no such feedbackUser");
        }
    }

    private void updateReview(Review review) {
        String[] f = askFields("Enter new data for: rating;reviewText");
        review.setRating(Integer.parseInt(f[0]));
        review.setReviewText(f[1]);
    }
}
