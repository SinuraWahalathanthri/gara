package lk.jiat.gara.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.core.Context;
import lk.jiat.gara.dto.AdminDTO;
import lk.jiat.gara.entity.Admin;
import lk.jiat.gara.entity.Order;
import lk.jiat.gara.entity.OrderItem;
import lk.jiat.gara.entity.Status;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.HibernateUtil;
import lk.jiat.gara.validation.Validator;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class AdminService {

    public String userLogin(AdminDTO userDTO, @Context HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        if (userDTO.getEmail() == null) {
            message = "Email is required!";
        } else if (userDTO.getEmail().isBlank()) {
            message = "Email address can not be empty!";
        } else if (!userDTO.getEmail().matches(Validator.EMAIL_VALIDATION)) {
            message = "Please provide valid email address!";
        } else if (userDTO.getPassword() == null) {
            message = "Password is required!";
        } else if (userDTO.getPassword().isBlank()) {
            message = "Password can not be empty!";
        } else if (!userDTO.getPassword().matches(Validator.PASSWORD_VALIDATION)) {
            message = "Please provide valid password. \n " +
                    "The password must be at least 8 characters long and include at least one uppercase letter, " +
                    "one lowercase letter, one digit, and one special character";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();

            Admin singleUser = hibernateSession
                    .createNamedQuery("Admin.getByEmail", Admin.class)
                    .setParameter("email", userDTO.getEmail())
                    .getSingleResultOrNull();

            if (singleUser == null) {
                message = "Account not found!";
            } else if (!singleUser.getPassword().equals(userDTO.getPassword())) {
                message = "Something went wrong. Please check your login credentials!";
            } else {
                HttpSession httpSession = request.getSession();
                httpSession.setAttribute("admin", singleUser);
                status = true;
                message = "Login successful";
            }

            hibernateSession.close();
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String updateOrderStatus(int orderId, String status, HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean statusFlag = false;
        String message = "";

        if (request.getSession().getAttribute("admin") == null) {
            message = "Unauthorized access";
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", message);
            return AppUtil.GSON.toJson(responseObject);
        }

        if (status == null || status.isBlank()) {
            message = "Status is required!";
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", message);
            return AppUtil.GSON.toJson(responseObject);
        }

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {
            Status newStatus = session.createNamedQuery("Status.findByValue", Status.class)
                    .setParameter("value", status)
                    .getSingleResultOrNull();

            if (newStatus == null) {
                message = "Invalid status value";
            } else {
                Order order = session.find(Order.class, orderId);

                if (order == null) {
                    message = "Order not found";
                } else {
                    Transaction transaction = session.beginTransaction();
                    order.setStatus(newStatus);
                    session.merge(order);
                    transaction.commit();

                    statusFlag = true;
                    message = "Order status updated successfully";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            message = "Error updating order status";
        } finally {
            session.close();
        }

        responseObject.addProperty("status", statusFlag);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String getAllOrders(HttpServletRequest request) {

        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {

            if (request.getSession().getAttribute("admin") == null) {
                message = "Unauthorized access";
                responseObject.addProperty("status", false);
                responseObject.addProperty("message", message);
                return AppUtil.GSON.toJson(responseObject);
            }

            List<Order> orderList = session.createQuery(
                    "FROM Order o ORDER BY o.id DESC", Order.class
            ).getResultList();

            JsonArray orderArray = new JsonArray();

            for (Order order : orderList) {

                JsonObject orderJson = new JsonObject();

                orderJson.addProperty("orderId", order.getId());
                orderJson.addProperty("status", order.getStatus().getValue());
                orderJson.addProperty("createdAt", order.getCreatedAt().toString());

                String customerName = order.getUser().getFirstName() + " " + order.getUser().getLastName();
                orderJson.addProperty("customer", customerName);

                double subtotal = 0;
                JsonArray itemsArray = new JsonArray();

                for (OrderItem item : order.getOrderItems()) {

                    JsonObject itemJson = new JsonObject();

                    itemJson.addProperty("title", item.getStock().getProduct().getTitle());
                    itemJson.addProperty("qty", item.getQty());
                    itemJson.addProperty("price", item.getStock().getPrice());

                    double itemTotal = item.getQty() * item.getStock().getPrice();
                    subtotal += itemTotal;

                    String image = "assets/placeholder.png";
                    if (item.getStock().getProduct().getImages() != null &&
                            !item.getStock().getProduct().getImages().isEmpty()) {

                        image = item.getStock().getProduct().getImages().get(0);
                    }

                    itemJson.addProperty("image", image);

                    itemsArray.add(itemJson);
                }

                double shipping = (order.getDeliveryType() != null)
                        ? order.getDeliveryType().getPrice()
                        : 0;

                double tax = subtotal * 0.10;
                double total = subtotal + tax + shipping;

                orderJson.add("items", itemsArray);
                orderJson.addProperty("subtotal", subtotal);
                orderJson.addProperty("tax", tax);
                orderJson.addProperty("shipping", shipping);
                orderJson.addProperty("total", total);

                orderArray.add(orderJson);
            }

            responseObject.add("orders", orderArray);
            status = true;
            message = "Orders loaded successfully";

        } catch (Exception e) {
            e.printStackTrace();
            message = "Error loading orders";
        } finally {
            session.close();
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);

        return AppUtil.GSON.toJson(responseObject);
    }
}
