package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.FoodOrder;
import com.example.courseprifs.model.User;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Bolt implements Serializable {
    private List<User> allSystemUsers;
    private List<FoodOrder> allOrders;

    public Bolt() {
        this.allSystemUsers = new ArrayList<>();
        this.allOrders = new ArrayList<>();
    }
}
