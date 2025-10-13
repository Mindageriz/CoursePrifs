package com.example.courseprifs.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter

public class Chat {
    private int id;
    private List<Review> messages;

    public Chat(int id, List<Review> messages) {
        this.id = id;
        this.messages = messages;
    }
}
