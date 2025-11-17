package com.example.courseprifs.hibernateControl;

import com.example.courseprifs.fxControllers.FxUtils;
import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaQuery;
import javafx.scene.control.Alert;
import java.util.ArrayList;
import java.util.List;

public class GenericHibernate {
    protected EntityManagerFactory entityManagerFactory;
    protected EntityManager entityManager;

    public GenericHibernate(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    public <T> void create(T entity) {
        try{
            entityManager = entityManagerFactory.createEntityManager();
            entityManager.getTransaction().begin();
            entityManager.persist(entity);
            entityManager.getTransaction().commit();
        } catch (Exception e){
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during CREATE", e);
        } finally {
            if (entityManager != null) entityManager.close();
        }
    }

    public <T> void update(T entity) {
        try{
            entityManager = entityManagerFactory.createEntityManager();
            entityManager.getTransaction().begin();
            entityManager.merge(entity);
            entityManager.getTransaction().commit();
        } catch (Exception e){
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during UPDATE", e);
        } finally {
            if (entityManager != null) entityManager.close();
        }
    }

    public <T> void delete(Class<T> entityClass, int id) {
        try {
            entityManager = entityManagerFactory.createEntityManager();
            entityManager.getTransaction().begin();
            T entity = entityManager.find(entityClass, id);
            if (entity != null) {
                entityManager.remove(entity);
            }
            entityManager.getTransaction().commit();
        }  catch (Exception e){
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during DELETE", e);
        } finally {
            if (entityManager != null) entityManager.close();
        }
    }




    public <T> List<T> getAllRecords(Class<T> entityClass) {
        List<T> list = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            entityManager.getTransaction().begin();
            CriteriaQuery query = entityManager.getCriteriaBuilder().createQuery();
            query.select(query.from(entityClass));
            Query q = entityManager.createQuery(query);
            list = q.getResultList();
            entityManager.getTransaction().commit();
        } catch (Exception e){
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during GET ALL", e);
        } finally {
            if (entityManager != null) entityManager.close();
        }
        return list;
    }

    public <T> T getEntityById(Class<T> entityClass, int id) {
        T entity = null;
        try {
            entityManager = entityManagerFactory.createEntityManager();
            entityManager.getTransaction().begin();
            entity = entityManager.find(entityClass, id);
            entityManager.getTransaction().commit();
        } catch (Exception e){
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during GET by ID", e);
        } finally {
            if (entityManager != null) entityManager.close();
        }
        return entity;
    }
}
