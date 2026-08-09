package lk.jiat.gara.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.core.Context;
import lk.jiat.gara.util.HibernateUtil;
import lk.jiat.gara.dto.ProductDTO;
import lk.jiat.gara.dto.StockDTO;
import lk.jiat.gara.entity.*;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.time.format.DateTimeFormatter;
import java.util.*;

public class ProductService {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy MMMM dd");
    private static final int MAX_RESULT = 6;

    public Product getProductById(int id) {
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        Product product = hibernateSession.find(Product.class, id);
        hibernateSession.close();
        return product;
    }

    public String addNewProduct(ProductDTO productDTO, @Context HttpServletRequest request) {

        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        if (productDTO.getCategoryId() <= 0) {
            message = "Please select a valid jewelry category!";
        } else if (productDTO.getTypeId() <= 0) {
            message = "Please select a valid jewelry type!";
        } else if (productDTO.getTitle() == null || productDTO.getTitle().isBlank()) {
            message = "Jewelry title is required!";
        } else if (productDTO.getDescription() == null || productDTO.getDescription().isBlank()) {
            message = "Jewelry description is required!";
        } else if (productDTO.getMetalTypeId() <= 0) {
            message = "Please select a valid metal type!";
        } else if (productDTO.getKaratId() <= 0) {
            message = "Please select a valid karat!";
        } else if (productDTO.getStoneTypeId() < 0) {
            message = "Invalid stone type!";
        } else if (productDTO.getConditionId() <= 0) {
            message = "Please select a valid condition!";
        } else if (productDTO.getWeight() <= 0) {
            message = "Weight must be greater than 0!";
        } else if (productDTO.getPrice() <= 0) {
            message = "Price must be greater than 0!";
        } else if (productDTO.getQty() <= 0) {
            message = "Quantity must be greater than 0!";
        } else {

            HttpSession httpSession = request.getSession(false);

            if (httpSession == null || httpSession.getAttribute("admin") == null) {
                message = "Admin session expired. Please login again!";
            } else {

                Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
                Transaction transaction = hibernateSession.beginTransaction();

                try {
                    Category category = hibernateSession.find(Category.class, productDTO.getCategoryId());
                    Type type = hibernateSession.find(Type.class, productDTO.getTypeId());
                    MetalType metalType = hibernateSession.find(MetalType.class, productDTO.getMetalTypeId());
                    Karat karat = hibernateSession.find(Karat.class, productDTO.getKaratId());
                    StoneType stoneType = hibernateSession.find(StoneType.class, productDTO.getStoneTypeId());
                    Condition condition = hibernateSession.find(Condition.class, productDTO.getConditionId());

                    if (category == null || type == null || metalType == null ||
                            karat == null || condition == null) {

                        message = "Invalid master data found. Please refresh and try again!";

                    } else {
                        Product product = new Product();
                        product.setTitle(productDTO.getTitle());
                        product.setDescription(productDTO.getDescription());
                        product.setCategory(category);
                        product.setType(type);
                        product.setMetalType(metalType);
                        product.setKarat(karat);
                        product.setStoneType(stoneType);
                        product.setCondition(condition);
                        product.setWeight(productDTO.getWeight());

                        Stock stock = new Stock();
                        stock.setProduct(product);
                        stock.setPrice(productDTO.getPrice());
                        stock.setQty(productDTO.getQty());

                        Status activeStatus = hibernateSession
                                .createNamedQuery("Status.findByValue", Status.class)
                                .setParameter("value", String.valueOf(Status.Type.ACTIVE))
                                .getSingleResult();

                        stock.setStatus(activeStatus);

                        try {
                            hibernateSession.persist(product);
                            hibernateSession.persist(stock);

                            transaction.commit();
                            status = true;
                            responseObject.addProperty("productId", product.getId());
                        } catch (HibernateException e) {
                            transaction.rollback();
                        }
                    }

                } catch (Exception e) {
                    transaction.rollback();
                    message = "Server error while adding jewelry item!";
                    e.printStackTrace();
                } finally {
                    hibernateSession.close();
                }
            }
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadProductForEdit(int id) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        Stock stock = session.createQuery(
                        "SELECT s FROM Stock s " +
                                "JOIN FETCH s.product p " +
                                "LEFT JOIN FETCH p.images " +
                                "WHERE p.id = :id",
                        Stock.class
                ).setParameter("id", id)
                .getSingleResultOrNull();

        JsonObject response = new JsonObject();

        if (stock == null) {
            response.addProperty("status", false);
            response.addProperty("message", "Product not found");
            session.close();
            return AppUtil.GSON.toJson(response);
        }

        Product p = stock.getProduct();

        JsonObject obj = new JsonObject();
        obj.addProperty("productId", p.getId());
        obj.addProperty("stockId", stock.getId());
        obj.addProperty("title", p.getTitle());
        obj.addProperty("description", p.getDescription());
        obj.addProperty("weight", p.getWeight());
        obj.addProperty("price", stock.getPrice());
        obj.addProperty("qty", stock.getQty());
        obj.addProperty("categoryId", p.getCategory() != null ? p.getCategory().getId() : 0);
        obj.addProperty("typeId", p.getType() != null ? p.getType().getId() : 0);
        obj.addProperty("metalTypeId", p.getMetalType() != null ? p.getMetalType().getId() : 0);
        obj.addProperty("karatId", p.getKarat() != null ? p.getKarat().getId() : 0);
        obj.addProperty("stoneTypeId", p.getStoneType() != null ? p.getStoneType().getId() : 0);
        obj.addProperty("conditionId", p.getCondition() != null ? p.getCondition().getId() : 0);

        JsonArray images = new JsonArray();
        if (p.getImages() != null) {
            p.getImages().forEach(images::add);
        }
        obj.add("images", images);

        response.addProperty("status", true);
        response.add("product", obj);

        session.close();
        return AppUtil.GSON.toJson(response);
    }

    public String updateProductDetails(int productId, ProductDTO productDTO, HttpServletRequest request) {

        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        HttpSession httpSession = request.getSession(false);

        if (httpSession == null || httpSession.getAttribute("admin") == null) {
            message = "Admin session expired. Please login again!";
        } else if (productDTO.getCategoryId() <= 0) {
            message = "Please select a valid jewelry category!";
        } else if (productDTO.getTypeId() <= 0) {
            message = "Please select a valid jewelry type!";
        } else if (productDTO.getTitle() == null || productDTO.getTitle().isBlank()) {
            message = "Jewelry title is required!";
        } else if (productDTO.getDescription() == null || productDTO.getDescription().isBlank()) {
            message = "Jewelry description is required!";
        } else if (productDTO.getMetalTypeId() <= 0) {
            message = "Please select a valid metal type!";
        } else if (productDTO.getKaratId() <= 0) {
            message = "Please select a valid karat!";
        } else if (productDTO.getStoneTypeId() < 0) {
            message = "Invalid stone type!";
        } else if (productDTO.getConditionId() <= 0) {
            message = "Please select a valid condition!";
        } else if (productDTO.getWeight() <= 0) {
            message = "Weight must be greater than 0!";
        } else if (productDTO.getPrice() <= 0) {
            message = "Price must be greater than 0!";
        } else if (productDTO.getQty() < 0) {
            message = "Quantity can not be negative!";
        } else {

            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            Transaction transaction = hibernateSession.beginTransaction();

            try {
                Product product = hibernateSession.find(Product.class, productId);
                Stock stock = hibernateSession.createQuery(
                                "FROM Stock s WHERE s.product.id = :productId", Stock.class)
                        .setParameter("productId", productId)
                        .getSingleResultOrNull();

                Category category = hibernateSession.find(Category.class, productDTO.getCategoryId());
                Type type = hibernateSession.find(Type.class, productDTO.getTypeId());
                MetalType metalType = hibernateSession.find(MetalType.class, productDTO.getMetalTypeId());
                Karat karat = hibernateSession.find(Karat.class, productDTO.getKaratId());
                StoneType stoneType = hibernateSession.find(StoneType.class, productDTO.getStoneTypeId());
                Condition condition = hibernateSession.find(Condition.class, productDTO.getConditionId());

                if (product == null || stock == null) {
                    message = "Product not found";
                } else if (category == null || type == null || metalType == null ||
                        karat == null || condition == null) {
                    message = "Invalid master data found. Please refresh and try again!";
                } else {
                    product.setTitle(productDTO.getTitle());
                    product.setDescription(productDTO.getDescription());
                    product.setCategory(category);
                    product.setType(type);
                    product.setMetalType(metalType);
                    product.setKarat(karat);
                    product.setStoneType(stoneType);
                    product.setCondition(condition);
                    product.setWeight(productDTO.getWeight());

                    stock.setPrice(productDTO.getPrice());
                    stock.setQty(productDTO.getQty());

                    hibernateSession.merge(product);
                    hibernateSession.merge(stock);

                    transaction.commit();
                    status = true;
                    message = "Product updated successfully";
                }

                if (!status) {
                    transaction.rollback();
                }
            } catch (HibernateException e) {
                transaction.rollback();
                message = "Server error while updating jewelry item!";
                e.printStackTrace();
            } finally {
                hibernateSession.close();
            }
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String deleteProduct(int productId, HttpServletRequest request) {

        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        HttpSession httpSession = request.getSession(false);

        if (httpSession == null || httpSession.getAttribute("admin") == null) {
            message = "Admin session expired. Please login again!";
        } else {

            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            Transaction transaction = hibernateSession.beginTransaction();

            try {
                Product product = hibernateSession.find(Product.class, productId);

                if (product == null) {
                    message = "Product not found";
                    transaction.rollback();
                } else {
                    hibernateSession.remove(product);
                    transaction.commit();
                    status = true;
                    message = "Product deleted successfully";
                }
            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                message = "This product can not be deleted because it is part of existing orders!";
            } finally {
                hibernateSession.close();
            }
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String updateProduct(Product product) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = hibernateSession.beginTransaction();
        try {
            hibernateSession.merge(product);
            transaction.commit();
            status = true;
            message = "Product images uploading successful";
        } catch (HibernateException e) {
            transaction.rollback();
            message = "Product image uploading failed!";
        }
        hibernateSession.close();
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String loadAllProductsForAdmin() {
        Session session = HibernateUtil.getSessionFactory().openSession();

        List<Stock> list = session.createQuery(
                "SELECT s FROM Stock s " +
                        "JOIN FETCH s.product p " +
                        "LEFT JOIN FETCH p.images " +
                        "JOIN FETCH p.category " +
                        "JOIN FETCH p.metalType " +
                        "ORDER BY s.id DESC",
                Stock.class
        ).getResultList();

        JsonObject response = new JsonObject();
        List<JsonObject> products = new ArrayList<>();

        for (Stock s : list) {
            Product p = s.getProduct();

            JsonObject obj = new JsonObject();
            obj.addProperty("productId", p.getId());
            obj.addProperty("title", p.getTitle());
            obj.addProperty("category", p.getCategory().getValue());
            obj.addProperty("metal", p.getMetalType().getValue());
            obj.addProperty("weight", p.getWeight());
            obj.addProperty("qty", s.getQty());
            obj.addProperty("price", s.getPrice());

            if (p.getImages() != null && !p.getImages().isEmpty()) {
                obj.addProperty("image", p.getImages().get(0));
            } else {
                obj.addProperty("image", "");
            }

            products.add(obj);
        }

        response.add("products", AppUtil.GSON.toJsonTree(products));
        response.addProperty("total", products.size());

        session.close();
        return AppUtil.GSON.toJson(response);
    }

    public String loadAllProductsForUsers() {

        Session session = HibernateUtil.getSessionFactory().openSession();

        List<Stock> stocks = session.createQuery(
                        "SELECT s FROM Stock s " +
                                "JOIN FETCH s.product p " +
                                "LEFT JOIN FETCH p.images " +
                                "JOIN FETCH p.category " +
                                "WHERE s.qty > 0 " +
                                "ORDER BY s.id DESC",
                        Stock.class
                ).setMaxResults(12)
                .getResultList();

        JsonArray productArray = new JsonArray();

        for (Stock s : stocks) {
            Product p = s.getProduct();

            JsonObject obj = new JsonObject();
            obj.addProperty("productId", p.getId());
            obj.addProperty("stockId", s.getId());
            obj.addProperty("title", p.getTitle());
            obj.addProperty("category", p.getCategory().getValue());
            obj.addProperty("price", s.getPrice());

            if (p.getImages() != null && !p.getImages().isEmpty()) {
                obj.addProperty("image", p.getImages().get(0));
            } else {
                obj.addProperty("image", "");
            }

            productArray.add(obj);
        }

        JsonObject response = new JsonObject();
        response.addProperty("status", true);
        response.add("products", productArray);

        session.close();
        return AppUtil.GSON.toJson(response);
    }

    public String loadSingleProduct(int id) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        Stock stock = session.createQuery(
                        "SELECT s FROM Stock s " +
                                "JOIN FETCH s.product p " +
                                "LEFT JOIN FETCH p.images " +
                                "JOIN FETCH p.category " +
                                "JOIN FETCH p.metalType " +
                                "JOIN FETCH p.karat " +
                                "JOIN FETCH p.stoneType " +
                                "JOIN FETCH p.condition " +
                                "WHERE p.id = :id",
                        Stock.class
                ).setParameter("id", id)
                .getSingleResult();

        Product p = stock.getProduct();

        JsonObject obj = new JsonObject();
        obj.addProperty("productId", p.getId());

        obj.addProperty("stockId", stock.getId());
        obj.addProperty("qty", stock.getQty());

        obj.addProperty("title", p.getTitle());
        obj.addProperty("description", p.getDescription());
        obj.addProperty("price", stock.getPrice());
        obj.addProperty("weight", p.getWeight());


        obj.addProperty("category", p.getCategory().getValue());
        obj.addProperty("metalType", p.getMetalType().getValue());
        obj.addProperty("karat", p.getKarat().getValue());
        obj.addProperty("stoneType", p.getStoneType().getValue());
        obj.addProperty("condition", p.getCondition().getValue());

        JsonArray images = new JsonArray();
        if (p.getImages() != null) {
            p.getImages().forEach(images::add);
        }
        obj.add("images", images);

        JsonObject response = new JsonObject();
        response.addProperty("status", true);
        response.add("product", obj);

        session.close();
        return AppUtil.GSON.toJson(response);
    }

    public String searchProductsByTitle(String keyword) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        List<Stock> stocks = session.createQuery(
                        "SELECT s FROM Stock s " +
                                "JOIN FETCH s.product p " +
                                "LEFT JOIN FETCH p.images " +
                                "JOIN FETCH p.category " +
                                "WHERE s.qty > 0 AND LOWER(p.title) LIKE :keyword " +
                                "ORDER BY s.id DESC",
                        Stock.class
                ).setParameter("keyword", "%" + keyword.toLowerCase() + "%")
                .getResultList();

        JsonArray productArray = new JsonArray();

        for (Stock s : stocks) {
            Product p = s.getProduct();

            JsonObject obj = new JsonObject();
            obj.addProperty("productId", p.getId());
            obj.addProperty("stockId", s.getId());
            obj.addProperty("title", p.getTitle());
            obj.addProperty("category", p.getCategory().getValue());
            obj.addProperty("price", s.getPrice());

            if (p.getImages() != null && !p.getImages().isEmpty()) {
                obj.addProperty("image", p.getImages().get(0));
            } else {
                obj.addProperty("image", "");
            }

            productArray.add(obj);
        }

        JsonObject response = new JsonObject();
        response.addProperty("status", true);
        response.add("products", productArray);

        session.close();
        return AppUtil.GSON.toJson(response);
    }

    public String advancedSearch(
            String q,
            Integer categoryId,
            Integer metalTypeId,
            Integer stoneTypeId,
            Integer karatId,
            Double minPrice,
            Double maxPrice
    ) {
        Session session = HibernateUtil.getSessionFactory().openSession();

        StringBuilder hql = new StringBuilder(
                "SELECT s FROM Stock s JOIN s.product p WHERE s.qty > 0 "
        );

        if (q != null && !q.isBlank()) {
            hql.append("AND LOWER(p.title) LIKE :q ");
        }
        if (categoryId != null && categoryId > 0) {
            hql.append("AND p.category.id = :categoryId ");
        }
        if (metalTypeId != null && metalTypeId > 0) {
            hql.append("AND p.metalType.id = :metalTypeId ");
        }
        if (stoneTypeId != null && stoneTypeId > 0) {
            hql.append("AND p.stoneType.id = :stoneTypeId ");
        }
        if (karatId != null && karatId > 0) {
            hql.append("AND p.karat.id = :karatId ");
        }
        if (minPrice != null) {
            hql.append("AND s.price >= :minPrice ");
        }
        if (maxPrice != null) {
            hql.append("AND s.price <= :maxPrice ");
        }

        Query<Stock> query = session.createQuery(hql.toString(), Stock.class);

        if (q != null && !q.isBlank()) query.setParameter("q", "%" + q.toLowerCase() + "%");
        if (categoryId != null && categoryId > 0) query.setParameter("categoryId", categoryId);
        if (metalTypeId != null && metalTypeId > 0) query.setParameter("metalTypeId", metalTypeId);
        if (stoneTypeId != null && stoneTypeId > 0) query.setParameter("stoneTypeId", stoneTypeId);
        if (karatId != null && karatId > 0) query.setParameter("karatId", karatId);
        if (minPrice != null) query.setParameter("minPrice", minPrice);
        if (maxPrice != null) query.setParameter("maxPrice", maxPrice);

        List<Stock> list = query.getResultList();

        JsonArray arr = new JsonArray();
        for (Stock s : list) {
            Product p = s.getProduct();
            JsonObject obj = new JsonObject();
            obj.addProperty("productId", p.getId());
            obj.addProperty("stockId", s.getId());
            obj.addProperty("title", p.getTitle());
            obj.addProperty("category", p.getCategory().getValue());
            obj.addProperty("price", s.getPrice());
            obj.addProperty("image", p.getImages() != null && !p.getImages().isEmpty() ? p.getImages().get(0) : "");
            arr.add(obj);
        }

        JsonObject res = new JsonObject();
        res.add("products", arr);

        session.close();
        return AppUtil.GSON.toJson(res);
    }

}