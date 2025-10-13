package com.example.courseprifs.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Review {
    private int id;
    private int rate;
    private String text;

    public Review(int id, int rate, String text) {
        this.id = id;
        this.rate = rate;
        this.text = text;
    }
}
