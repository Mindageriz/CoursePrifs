package com.example.courseprifs.hibernateControl;

import com.example.courseprifs.fxControllers.FxUtils;
import com.example.courseprifs.model.ChatRoom;
import com.example.courseprifs.model.FoodOrder;
import com.example.courseprifs.model.Restaurant;
import com.example.courseprifs.model.User;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;

public class CustomHibernate extends GenericHibernate{
    public CustomHibernate(EntityManagerFactory entityManagerFactory) {
        super(entityManagerFactory);
    }


    public User getUserByCredentials(String login, String password) {

        entityManager = null;
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<User> query = cb.createQuery(User.class);
            Root<User> root = query.from(User.class);
            query.select(root).where(
                    cb.equal(root.get("login"), login),
                    cb.equal(root.get("password"), password)
            );
            TypedQuery<User> q = entityManager.createQuery(query);
            List<User> results = q.getResultList();
            if (results.isEmpty()) {
                return null;
            } else {
                return results.get(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during GET by CREDENTIALS", e);
            return null;
        } finally {
            if (entityManager != null && entityManager.isOpen())  {
                entityManager.close();
            }
        }
    }



    public List<FoodOrder> getRestaurantOrders(Restaurant restaurant) {
        List<FoodOrder> orders = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<FoodOrder> query = cb.createQuery(FoodOrder.class);
            Root<FoodOrder> root = query.from(FoodOrder.class);

            query.select(root).where(cb.equal(root.get("restaurant"), restaurant));
            Query q = entityManager.createQuery(query);
            orders = q.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during GET RESTAURANT ORDERS", e);
        }
        return orders;
    }

    /*
    public void debugPrintAllUsers() {
        List<User> users = getAllRecords(User.class);

        if (users.isEmpty()) {
            System.out.println("DEBUG: Duomenų bazėje nėra nė vieno vartotojo.");
        } else {
            System.out.println("DEBUG: Rasti vartotojai duomenų bazėje:");
            for (User u : users) {
                System.out.println("ID: " + u.getId()
                        + ", login: " + u.getLogin()
                        + ", password: " + u.getPassword()
                        + ", name: " + u.getName()
                        + ", phone: " + u.getPhoneNumber());
            }
        }
    }
    */


    public void deleteFoodOrder(int id) {
        try {
            entityManager = entityManagerFactory.createEntityManager();
            entityManager.getTransaction().begin();

            FoodOrder order = entityManager.find(FoodOrder.class, id);

            Integer chatRoomId = null;
            if (order != null && order.getChatRoom() != null) {
                chatRoomId = order.getChatRoom().getId();
            }

            entityManager.createQuery("DELETE FROM FoodOrder fo WHERE fo.id = :id")
                    .setParameter("id", id)
                    .executeUpdate();

            if (chatRoomId != null) {
                entityManager.createQuery("DELETE FROM ChatRoom cr WHERE cr.id = :chatRoomId")
                        .setParameter("chatRoomId", chatRoomId)
                        .executeUpdate();
            }

            entityManager.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (entityManager != null && entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during FoodOrder DELETE", e);
        } finally {
            if (entityManager != null) entityManager.close();
        }
    }

    public <T> List<T> queryList(String jpql, Class<T> clazz, String paramName, Object paramValue) {
        var em = entityManagerFactory.createEntityManager();
        try {
            var q = em.createQuery(jpql, clazz);
            q.setParameter(paramName, paramValue);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public FoodOrder getFoodOrderWithChatRoomAndMessages(int orderId) {
        entityManager = null;
        try {
            entityManager = entityManagerFactory.createEntityManager();

            return entityManager.createQuery(
                            "SELECT fo " +
                                    "FROM FoodOrder fo " +
                                    "LEFT JOIN FETCH fo.chatRoom cr " +
                                    "LEFT JOIN FETCH cr.messages msg " +
                                    "LEFT JOIN FETCH msg.sender s " +
                                    "WHERE fo.id = :id",
                            FoodOrder.class
                    )
                    .setParameter("id", orderId)
                    .getSingleResult();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (entityManager != null) entityManager.close();
        }
    }

    public ChatRoom getChatRoomWithMessagesByOrderId(int orderId) {
        entityManager = null;
        try {
            entityManager = entityManagerFactory.createEntityManager();

            Integer roomId = entityManager.createQuery(
                            "SELECT cr.id FROM ChatRoom cr WHERE cr.foodOrder.id = :oid",
                            Integer.class
                    )
                    .setParameter("oid", orderId)
                    .getSingleResult();

            if (roomId == null) return null;


            return entityManager.createQuery(
                            "SELECT DISTINCT cr " +
                                    "FROM ChatRoom cr " +
                                    "LEFT JOIN FETCH cr.messages m " +
                                    "LEFT JOIN FETCH m.sender s " +
                                    "WHERE cr.id = :rid",
                            ChatRoom.class
                    )
                    .setParameter("rid", roomId)
                    .getSingleResult();

        } catch (Exception e) {

            return null;
        } finally {
            if (entityManager != null) entityManager.close();
        }
    }











}
