package com.example.courseprifs.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Chat implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String chatText;
    private LocalDate dateCreated;
    @OneToOne(mappedBy = "chat")
    private FoodOrder foodOrder;

    @Override
    public String toString() {
        String date = (dateCreated != null) ? dateCreated.toString() : "";
        return name + " | " + date;
    }
}
