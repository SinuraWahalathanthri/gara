package lk.jiat.gara.service;

import com.google.gson.JsonObject;
import lk.jiat.gara.entity.*;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class ContentService {

    private static List<JsonObject> categoriesToJson(List<Category> categories) {
        List<JsonObject> categoryJson = new ArrayList<>();
        for (Category c : categories) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", c.getId());
            obj.addProperty("name", c.getValue());
            categoryJson.add(obj);
        }
        return categoryJson;
    }

    private static List<JsonObject> metalType(List<MetalType> categories) {
        List<JsonObject> categoryJson = new ArrayList<>();
        for (MetalType c : categories) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", c.getId());
            obj.addProperty("name", c.getValue());
            categoryJson.add(obj);
        }
        return categoryJson;
    }
    private static List<JsonObject> karat(List<Karat> categories) {
        List<JsonObject> categoryJson = new ArrayList<>();
        for (Karat c : categories) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", c.getId());
            obj.addProperty("name", c.getValue());
            categoryJson.add(obj);
        }
        return categoryJson;
    }
    private static List<JsonObject> stoneType(List<StoneType> categories) {
        List<JsonObject> categoryJson = new ArrayList<>();
        for (StoneType c : categories) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", c.getId());
            obj.addProperty("name", c.getValue());
            categoryJson.add(obj);
        }
        return categoryJson;
    }
    private static List<JsonObject> conditions(List<Condition> categories) {
        List<JsonObject> categoryJson = new ArrayList<>();
        for (Condition c : categories) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", c.getId());
            obj.addProperty("name", c.getValue());
            categoryJson.add(obj);
        }
        return categoryJson;
    }

    private static List<JsonObject> models(List<Type> modelList) {
        List<JsonObject> brandJson = new ArrayList<>();
        for (Type b : modelList) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", b.getId());
            obj.addProperty("name", b.getValue());
            brandJson.add(obj);
        }
        return brandJson;
    }

    private static List<JsonObject> statuses(List<Status> statusList) {
        List<JsonObject> statusJson = new ArrayList<>();
        for (Status s : statusList) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", s.getId());
            obj.addProperty("name", s.getValue());
            statusJson.add(obj);
        }
        return statusJson;
    }

    public String loadCategoryDetails() {
        JsonObject responseObject = new JsonObject();
        Session session = null;
        Transaction tx = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            List<Category> categories = session.createQuery("FROM Category c", Category.class).getResultList();
            responseObject.add("categories", AppUtil.GSON.toJsonTree(categoriesToJson(categories)));

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            responseObject.addProperty("error", "Failed to load categories");
        } finally {
            if (session != null) session.close();
        }

        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadMetalType() {
        JsonObject responseObject = new JsonObject();
        Session session = null;
        Transaction tx = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            List<MetalType> categories = session.createQuery("FROM MetalType c", MetalType.class).getResultList();
            responseObject.add("metaltypes", AppUtil.GSON.toJsonTree(metalType(categories)));

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            responseObject.addProperty("error", "Failed to load categories");
        } finally {
            if (session != null) session.close();
        }

        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadKarat() {
        JsonObject responseObject = new JsonObject();
        Session session = null;
        Transaction tx = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            List<Karat> categories = session.createQuery("FROM Karat c", Karat.class).getResultList();
            responseObject.add("karat", AppUtil.GSON.toJsonTree(karat(categories)));

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            responseObject.addProperty("error", "Failed to load categories");
        } finally {
            if (session != null) session.close();
        }

        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadStoneType() {
        JsonObject responseObject = new JsonObject();
        Session session = null;
        Transaction tx = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            List<StoneType> categories = session.createQuery("FROM StoneType c", StoneType.class).getResultList();
            responseObject.add("stonetypes", AppUtil.GSON.toJsonTree(stoneType(categories)));

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            responseObject.addProperty("error", "Failed to load categories");
        } finally {
            if (session != null) session.close();
        }

        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadConditions() {
        JsonObject responseObject = new JsonObject();
        Session session = null;
        Transaction tx = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            List<Condition> categories = session.createQuery("FROM Condition c", Condition.class).getResultList();
            responseObject.add("conditions", AppUtil.GSON.toJsonTree(conditions(categories)));

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            responseObject.addProperty("error", "Failed to load categories");
        } finally {
            if (session != null) session.close();
        }

        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadOrderStatuses() {
        JsonObject responseObject = new JsonObject();
        Session session = null;
        Transaction tx = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            List<Status> statusList = session.createQuery("FROM Status s ORDER BY s.id", Status.class).getResultList();
            responseObject.add("statuses", AppUtil.GSON.toJsonTree(statuses(statusList)));

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            responseObject.addProperty("error", "Failed to load statuses");
        } finally {
            if (session != null) session.close();
        }

        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadTypeDetails(int id) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        if (id<=0){
            message = "Please select a brand";
        }else{
            Session session = HibernateUtil.getSessionFactory().openSession();
            Category category = session.find(Category.class, id);

            if (category == null){
                message = "Category not found";
            }else{
                List<Type> typeList = session.createQuery("FROM Type t WHERE  t.category=:category", Type.class)
                        .setParameter("category", category)
                        .getResultList();

                if (typeList.isEmpty()){
                    message="Types not found";
                }else{
                    responseObject.add("subtypes", AppUtil.GSON.toJsonTree(ContentService.models(typeList)));
                    status = true;
                    message = "Types loaded";
                }
            }
            session.close();
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }


}
