package com.example.courseprifs.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.io.Serializable;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(
        name = "review",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_review_order_type", columnNames = {"food_order_id", "type"})
        }
)
public class Review implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int rating;

    @Column(name = "reviewText", length = 2000)
    private String reviewText;

    @CreationTimestamp
    @Column(name = "dateCreated", updatable = false)
    private LocalDate dateCreated;

    @Enumerated(EnumType.STRING)
    private ReviewType type;

    @ManyToOne(optional = false)
    private BasicUser commentOwner;

    @ManyToOne(optional = false)
    private BasicUser feedbackUser;

    @ManyToOne(optional = false)
    @JoinColumn(name = "food_order_id")
    private FoodOrder foodOrder;

    @Override
    public String toString() {
        return "Review{" +
                "rating=" + rating +
                ", reviewText='" + reviewText + '\'' +
                ", dateCreated=" + dateCreated +
                ", type=" + type +
                ", commentOwnerId=" + (commentOwner != null ? commentOwner.getId() : null) +
                ", feedbackUserId=" + (feedbackUser != null ? feedbackUser.getId() : null) +
                ", foodOrderId=" + (foodOrder != null ? foodOrder.getId() : null) +
                '}';
    }

}
