package com.example.courseprifs.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class Review implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int rating;
    private String reviewText;
    private LocalDate dateCreated;
    @ManyToOne
    private BasicUser commentOwner;
    @ManyToOne
    private BasicUser feedbackUser;

    public Review(int rating, BasicUser commentOwner, BasicUser feedbackUser, String reviewText) {
        this.rating = rating;
        this.commentOwner = commentOwner;
        this.feedbackUser = feedbackUser;
        this.reviewText = reviewText;
    }

    @Override
    public String toString() {
        return "Review{" +
                "rating=" + rating +
                ", commentOwner=" + (commentOwner != null ? commentOwner.getName() : "null") +
                ", feedbackUser=" + (feedbackUser != null ? feedbackUser.getName() : "null") +
                ", reviewText='" + reviewText + '\'' +
                ", dateCreated=" + dateCreated +
                '}';
    }



}
