package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.Chat;
import com.example.courseprifs.model.FoodOrder;
import jakarta.persistence.EntityManagerFactory;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

public class ChatForm {

    @FXML
    private TextField nameField;
    @FXML
    private Label dateLabel;
    @FXML
    private TextArea textArea;

    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;

    private FoodOrder order;
    private Chat chat;
    private boolean isForUpdate;

    public void setData(EntityManagerFactory entityManagerFactory, FoodOrder order, Chat chat, boolean isForUpdate) {
        this.entityManagerFactory = entityManagerFactory;
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        this.order = order;
        this.chat = chat;
        this.isForUpdate = isForUpdate;
        if (isForUpdate && chat != null) {
            nameField.setText(chat.getName());
            textArea.setText(chat.getChatText());
            if (chat.getDateCreated() != null) {
                dateLabel.setText(chat.getDateCreated().toString());
            }
        } else {
            LocalDate today = LocalDate.now();
            dateLabel.setText(today.toString());
        }
    }

    @FXML
    public void saveChat() {
        if (order == null) {
            Stage stage = (Stage) nameField.getScene().getWindow();
            stage.close();
            return;
        }
        FoodOrder managedOrder = customHibernate.getEntityById(FoodOrder.class, order.getId());
        String chatName = nameField.getText();
        String chatText = textArea.getText();
        LocalDate date = LocalDate.parse(dateLabel.getText());
        if (!isForUpdate || chat == null) {
            Chat newChat = new Chat();
            newChat.setName(chatName);
            newChat.setChatText(chatText);
            newChat.setDateCreated(date);
            newChat.setFoodOrder(managedOrder);
            managedOrder.setChat(newChat);
            customHibernate.update(managedOrder);
        } else {
            chat.setName(chatName);
            chat.setChatText(chatText);
            customHibernate.update(chat);
        }
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }




}

