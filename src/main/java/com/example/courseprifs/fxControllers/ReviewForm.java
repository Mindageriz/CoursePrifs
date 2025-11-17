package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.BasicUser;
import com.example.courseprifs.model.Review;
import jakarta.persistence.EntityManagerFactory;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class ReviewForm {

    @FXML
    public ComboBox<BasicUser> ownerCombo;
    @FXML
    public ComboBox<Integer> ratingCombo;
    @FXML
    public TextArea textArea;

    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;

    private BasicUser commentOwner;
    private Review reviewForUpdate;
    private boolean isForUpdate;

    public void setData(EntityManagerFactory entityManagerFactory, BasicUser commentOwner, Review reviewForUpdate, boolean isForUpdate) {
        this.entityManagerFactory = entityManagerFactory;
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        this.commentOwner = commentOwner;
        this.reviewForUpdate = reviewForUpdate;
        this.isForUpdate = isForUpdate;
        ratingCombo.getItems().clear();
        for (int i = 1; i <= 5; i++) {
            ratingCombo.getItems().add(i);
        }
        ownerCombo.getItems().clear();
        List<BasicUser> users = customHibernate.getAllRecords(BasicUser.class);
        ownerCombo.getItems().addAll(users);

        if (isForUpdate && reviewForUpdate != null) {
            ratingCombo.getSelectionModel().select(Integer.valueOf(reviewForUpdate.getRating()));
            textArea.setText(reviewForUpdate.getReviewText());
            if (reviewForUpdate.getFeedbackUser() != null) {
                ownerCombo.getSelectionModel().select(reviewForUpdate.getFeedbackUser());
            }
        } else {
            ratingCombo.getSelectionModel().select(Integer.valueOf(5));
            textArea.clear();
        }
    }

    @FXML
    public void saveReview() {
        Integer rating = ratingCombo.getSelectionModel().getSelectedItem();
        BasicUser selectedTarget = ownerCombo.getSelectionModel().getSelectedItem();
        String text = textArea.getText();

        if (rating == null || selectedTarget == null) {
            return;
        }

        LocalDate date;
        if (isForUpdate && reviewForUpdate != null && reviewForUpdate.getDateCreated() != null) {
            date = reviewForUpdate.getDateCreated();
        } else {
            date = LocalDate.now();
        }

        BasicUser managedOwner = customHibernate.getEntityById(BasicUser.class, commentOwner.getId());
        BasicUser managedTarget = customHibernate.getEntityById(BasicUser.class, selectedTarget.getId());

        if (!isForUpdate || reviewForUpdate == null) {
            Review r = new Review();
            r.setRating(rating);
            r.setReviewText(text);
            r.setDateCreated(date);
            r.setCommentOwner(managedOwner);
            r.setFeedbackUser(managedTarget);
            customHibernate.create(r);
        } else {
            Review managed = customHibernate.getEntityById(Review.class, reviewForUpdate.getId());
            managed.setRating(rating);
            managed.setReviewText(text);
            managed.setFeedbackUser(managedTarget);
            customHibernate.update(managed);
        }

        Stage stage = (Stage) textArea.getScene().getWindow();
        stage.close();
    }
}

