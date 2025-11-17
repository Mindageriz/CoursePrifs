package com.example.courseprifs.hibernateControl;

import com.example.courseprifs.fxControllers.FxUtils;
import com.example.courseprifs.model.Chat;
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
            Integer chatId = null;
            if (order != null && order.getChat() != null) {
                chatId = order.getChat().getId();
            }
            entityManager.createQuery("DELETE FROM FoodOrder fo WHERE fo.id = :id").setParameter("id", id).executeUpdate();
            if (chatId != null) {
                entityManager.createQuery("DELETE FROM Chat c WHERE c.id = :chatId").setParameter("chatId", chatId).executeUpdate();
            }
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (entityManager != null && entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR,"Error during FoodOrder DELETE", e);
        } finally {
            if (entityManager != null) entityManager.close();
        }
    }







}
