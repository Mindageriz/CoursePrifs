package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.BasicUser;
import com.example.courseprifs.model.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.example.courseprifs.consoleCourseWork.ConsoleTestSupport.count;
import static com.example.courseprifs.consoleCourseWork.ConsoleTestSupport.runMenu;
import static org.junit.jupiter.api.Assertions.*;

/** Charakterizaciniai testai MenuControl.generateReviewMenu (CC 25, kognityvinis 57). */
class ReviewMenuTest {

    private Bolt bolt;
    private BasicUser same;
    private BasicUser other;

    @BeforeEach
    void setUp() {
        bolt = new Bolt();
        same = new BasicUser("tas", "pw", "Tas", "Pats", "1", "a");
        other = new BasicUser("kitas", "pw", "Kitas", "K", "2", "b");
        bolt.getAllSystemUsers().add(same);
        bolt.getAllSystemUsers().add(other);
    }

    private String run(String... lines) {
        return runMenu(MenuControl::generateReviewMenu, bolt, lines);
    }

    /** Peržiūra / atnaujinimas / šalinimas lygina ABU login su visa įvesta eilute – randa tik "pats sau" atsiliepimus. */
    private Review review(BasicUser owner, BasicUser feedback, int rating, String text) {
        Review r = new Review();
        r.setCommentOwner(owner);
        r.setFeedbackUser(feedback);
        r.setRating(rating);
        r.setReviewText(text);
        bolt.getAllReviews().add(r);
        return r;
    }

    @Test
    void create_readsTwoLines_andNeverCreatesReview() {
        String out = run("1", "ignoruojama", "5;Puiku;tas;kitas", "6");

        assertTrue(bolt.getAllReviews().isEmpty());
        assertFalse(out.contains("no such"));
    }

    @Test
    void create_unknownCommentOwner() {
        String out = run("1", "", "5;Puiku;nera;kitas", "6");

        assertTrue(out.contains("no such commentOwner"));
    }

    @Test
    void create_unknownFeedbackUser() {
        String out = run("1", "", "5;Puiku;tas;nera", "6");

        assertTrue(out.contains("no such feedbackUser"));
    }

    @Test
    void viewAll_printsEveryReview() {
        Review a = review(same, other, 5, "A");
        Review b = review(other, same, 3, "B");

        String out = run("2", "6");

        assertTrue(out.contains(a.toString()));
        assertTrue(out.contains(b.toString()));
    }

    @Test
    void view_matchesOnlyWhenBothLoginsEqualInput() {
        Review self = review(same, same, 4, "Sau");
        Review notSelf = review(same, other, 2, "Kitam");

        String out = run("3", "tas", "6");

        assertTrue(out.contains(self.toString()));
        assertFalse(out.contains(notSelf.toString()));
    }

    @Test
    void update_changesRatingAndText() {
        Review self = review(same, same, 4, "Sau");

        run("4", "tas", "1;Blogai", "6");

        assertEquals(1, self.getRating());
        assertEquals("Blogai", self.getReviewText());
    }

    @Test
    void update_noMatch_changesNothing() {
        Review r = review(same, other, 4, "Kitam");

        run("4", "tas;kitas", "6");

        assertEquals(4, r.getRating());
    }

    @Test
    void delete_existing() {
        review(same, same, 4, "Sau");

        String out = run("5", "tas", "6");

        assertTrue(bolt.getAllReviews().isEmpty());
        assertTrue(out.contains("review removed"));
    }

    @Test
    void delete_missing() {
        String out = run("5", "tas", "6");

        assertTrue(out.contains("no such review"));
    }

    @Test
    void unknownCommand_continues() {
        String out = run("0", "6");

        assertEquals(2, count(out, "6 - return to main menu"));
    }
}
