package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.ChatMessage;
import com.example.courseprifs.model.ChatRoom;
import com.example.courseprifs.model.FoodOrder;
import com.example.courseprifs.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class ChatForm {

    @FXML private TextField roomNameField;
    @FXML private Label orderLabel;
    @FXML private ListView<String> messagesList;
    @FXML private TextField messageField;
    @FXML private Button sendButton;

    private Timeline refreshTimeline;

    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;

    private FoodOrder order;
    private User currentUser;
    private ChatRoom chatRoom;

    public void setData(EntityManagerFactory entityManagerFactory, FoodOrder order, User currentUser) {
        this.entityManagerFactory = entityManagerFactory;
        this.customHibernate = new CustomHibernate(entityManagerFactory);

        this.order = order;
        this.currentUser = currentUser;

        if (order == null) {
            closeWindow();
            return;
        }

        FoodOrder managedOrder = customHibernate.getEntityById(FoodOrder.class, order.getId());
        if (managedOrder == null) {
            closeWindow();
            return;
        }

        orderLabel.setText("Order #" + managedOrder.getId() + " — " + Optional.ofNullable(managedOrder.getName()).orElse(""));


        ChatRoom room = loadChatRoomWithMessagesByOrderId(managedOrder.getId());
        if (room == null) {
            room = createChatRoomForOrder(managedOrder.getId());
        }
        this.chatRoom = room;

        roomNameField.setText(Optional.ofNullable(chatRoom.getName()).orElse(""));

        boolean canSend = (currentUser != null && currentUser.getId() > 0);
        sendButton.setDisable(!canSend);
        messageField.setDisable(!canSend);

        refreshMessages();
        startAutoRefresh();

    }

    private void startAutoRefresh() {
        stopAutoRefresh();

        refreshTimeline = new Timeline(
                new KeyFrame(Duration.seconds(2), e -> refreshMessages())
        );
        refreshTimeline.setCycleCount(Timeline.INDEFINITE);
        refreshTimeline.play();
    }
    private void stopAutoRefresh() {
        if (refreshTimeline != null) {
            refreshTimeline.stop();
            refreshTimeline = null;
        }
    }



    @FXML
    public void saveRoomName() {
        if (chatRoom == null) return;

        String newName = roomNameField.getText();
        if (newName == null) newName = "";

        EntityManager em = null;
        try {
            em = entityManagerFactory.createEntityManager();
            em.getTransaction().begin();

            ChatRoom managed = em.find(ChatRoom.class, chatRoom.getId());
            if (managed != null) {
                managed.setName(newName);
            }

            em.getTransaction().commit();
            chatRoom.setName(newName);
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
        }
    }

    @FXML
    public void sendMessage() {
        if (chatRoom == null || order == null) return;
        if (currentUser == null || currentUser.getId() <= 0) return;

        String text = messageField.getText();
        if (text == null || text.trim().isEmpty()) return;
        text = text.trim();

        EntityManager em = null;
        try {
            em = entityManagerFactory.createEntityManager();
            em.getTransaction().begin();

            User senderRef = em.getReference(User.class, currentUser.getId());
            ChatRoom roomRef = em.getReference(ChatRoom.class, chatRoom.getId());

            ChatMessage msg = new ChatMessage();
            msg.setText(text);
            msg.setSender(senderRef);
            msg.setChatRoom(roomRef);

            em.persist(msg);

            em.getTransaction().commit();

            messageField.clear();
            refreshMessages();

        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
        }
    }

    @FXML
    public void close() {
        closeWindow();
        stopAutoRefresh();
    }

    private void refreshMessages() {
        if (chatRoom == null) {
            messagesList.setItems(FXCollections.observableArrayList());
            return;
        }

        ChatRoom loaded = loadChatRoomByIdWithMessages(chatRoom.getId());
        if (loaded == null) {
            messagesList.setItems(FXCollections.observableArrayList());
            return;
        }

        List<ChatMessage> msgs = new ArrayList<>();
        if (loaded.getMessages() != null) {
            msgs.addAll(loaded.getMessages());
        }

        var items = msgs.stream()
                .sorted(Comparator.comparingInt(ChatMessage::getId))
                .map(m -> {
                    String senderName = (m.getSender() != null)
                            ? Optional.ofNullable(m.getSender().getName()).orElse("User#" + m.getSender().getId())
                            : "Unknown";
                    return senderName + ": " + Optional.ofNullable(m.getText()).orElse("");
                })
                .toList();

        messagesList.setItems(FXCollections.observableArrayList(items));
        if (!items.isEmpty()) messagesList.scrollTo(items.size() - 1);

        this.chatRoom = loaded;
        roomNameField.setText(Optional.ofNullable(chatRoom.getName()).orElse(""));
    }



    private ChatRoom loadChatRoomWithMessagesByOrderId(int orderId) {
        EntityManager em = null;
        try {
            em = entityManagerFactory.createEntityManager();
            List<ChatRoom> rooms = em.createQuery(
                            "SELECT DISTINCT cr " +
                                    "FROM ChatRoom cr " +
                                    "LEFT JOIN FETCH cr.messages m " +
                                    "LEFT JOIN FETCH m.sender s " +
                                    "WHERE cr.foodOrder.id = :oid",
                            ChatRoom.class)
                    .setParameter("oid", orderId)
                    .getResultList();

            if (rooms == null || rooms.isEmpty()) return null;
            return rooms.get(0);
        } finally {
            if (em != null) em.close();
        }
    }

    private ChatRoom loadChatRoomByIdWithMessages(int roomId) {
        EntityManager em = null;
        try {
            em = entityManagerFactory.createEntityManager();
            List<ChatRoom> rooms = em.createQuery(
                            "SELECT DISTINCT cr " +
                                    "FROM ChatRoom cr " +
                                    "LEFT JOIN FETCH cr.messages m " +
                                    "LEFT JOIN FETCH m.sender s " +
                                    "WHERE cr.id = :rid",
                            ChatRoom.class)
                    .setParameter("rid", roomId)
                    .getResultList();

            if (rooms == null || rooms.isEmpty()) return null;
            return rooms.get(0);
        } finally {
            if (em != null) em.close();
        }
    }

    private ChatRoom createChatRoomForOrder(int orderId) {
        EntityManager em = null;
        try {
            em = entityManagerFactory.createEntityManager();
            em.getTransaction().begin();

            FoodOrder orderRef = em.find(FoodOrder.class, orderId);
            if (orderRef == null) {
                em.getTransaction().rollback();
                return null;
            }

            if (orderRef.getChatRoom() != null) {
                em.getTransaction().commit();
                return loadChatRoomWithMessagesByOrderId(orderId);
            }

            ChatRoom newRoom = new ChatRoom();
            newRoom.setName("Order #" + orderId);
            newRoom.setFoodOrder(orderRef);

            em.persist(newRoom);

            orderRef.setChatRoom(newRoom);

            em.getTransaction().commit();

            return loadChatRoomWithMessagesByOrderId(orderId);
        } catch (Exception e) {
            if (em != null && em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            return null;
        } finally {
            if (em != null) em.close();
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) roomNameField.getScene().getWindow();
        stage.close();
    }



}
