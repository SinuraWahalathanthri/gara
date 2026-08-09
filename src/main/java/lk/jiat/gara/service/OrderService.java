package lk.jiat.gara.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lk.jiat.gara.entity.*;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.HibernateUtil;
import lk.jiat.gara.validation.Validator;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Set;

public class OrderService {
    public Order createPendingOrder(User user, Session hibernateSession) {
        try {
            Status pendingStatus = hibernateSession.createNamedQuery("Status.findByValue", Status.class)
                    .setParameter("value", String.valueOf(Status.Type.PENDING))
                    .getSingleResult();

            Order order = new Order();
            order.setUser(user);
            order.setStatus(pendingStatus);

            hibernateSession.persist(order);

            List<Cart> cartList = hibernateSession.createQuery("FROM Cart c WHERE c.user=:user", Cart.class)
                    .setParameter("user", user)
                    .getResultList();

            for (Cart cart : cartList) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setQty(cart.getQty());
                orderItem.setRating(AppUtil.DEFAULT_RATING_VALUE);
                orderItem.setStock(cart.getStock());

                hibernateSession.persist(orderItem);
            }

            return order;

        } catch (Exception e) {
            throw new RuntimeException("Failed to create pending order: " + e.getMessage(), e);
        }
    }

    public void completeOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new RuntimeException("Order ID cannot be empty");
        }

        int oId = Integer.parseInt(orderId.replaceAll(Validator.NON_DIGIT_PATTERN, ""));

        try (Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = hibernateSession.beginTransaction();
            try {
                Order order = hibernateSession.find(Order.class, oId);
                if (order == null) {
                    throw new RuntimeException("Order not found for Order ID: " + oId);
                }

                List<OrderItem> orderItems = order.getOrderItems();
                if (orderItems != null && !orderItems.isEmpty()) {
                    for (OrderItem orderItem : orderItems) {
                        Stock stock = orderItem.getStock();
                        int updatedQty = stock.getQty() - orderItem.getQty();
                        if (updatedQty < 0) {
                            throw new RuntimeException("Insufficient stock for product: " + stock.getProduct().getTitle());
                        }
                        stock.setQty(updatedQty);
                        hibernateSession.merge(stock);
                    }
                }

                Status completedStatus = hibernateSession.createNamedQuery("Status.findByValue", Status.class)
                        .setParameter("value", String.valueOf(Status.Type.COMPLETED))
                        .getSingleResult();
                order.setStatus(completedStatus);
                hibernateSession.merge(order);

                List<Cart> cartList = hibernateSession.createQuery("FROM Cart c WHERE c.user=:user", Cart.class)
                        .setParameter("user", order.getUser())
                        .getResultList();
                for (Cart cart : cartList) {
                    hibernateSession.remove(cart);
                }

                transaction.commit();
            } catch (HibernateException e) {
                transaction.rollback();
                throw new RuntimeException("Failed to complete order: " + e.getMessage(), e);
            }
        }
    }

    public void failedOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new RuntimeException("Order ID cannot be empty");
        }

        int oId = Integer.parseInt(orderId.replaceAll(Validator.NON_DIGIT_PATTERN, ""));
        try (Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = hibernateSession.beginTransaction();
            try {
                Order order = hibernateSession.find(Order.class, oId);
                if (order == null) {
                    throw new RuntimeException("Order not found for Order Id: " + oId);
                }

                Status rejectedStatus = hibernateSession.createNamedQuery("Status.findByValue", Status.class)
                        .setParameter("value", String.valueOf(Status.Type.REJECTED))
                        .getSingleResult();
                order.setStatus(rejectedStatus);
                hibernateSession.merge(order);

                transaction.commit();
            } catch (HibernateException e) {
                transaction.rollback();
                throw new RuntimeException("Failed to reject order: " + oId, e);
            }
        }
    }

    public String verifyOrderDetails(String orderId) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";
        int oId = Integer.parseInt(orderId.replaceAll(Validator.NON_DIGIT_PATTERN, ""));
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        Order order = hibernateSession.find(Order.class, oId);
        if (order == null) {
            message = "Incorrect oder details. Please check credentials!";
        } else {
            if (order.getStatus().getValue().equals(String.valueOf(Status.Type.COMPLETED))) {
                status = true;
            }
        }
        hibernateSession.close();
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String getAllOrders(HttpServletRequest request){
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";
        HttpSession httpSession = request.getSession();
        User sessionUser = (User) httpSession.getAttribute("user");

        if (sessionUser == null) {
            message = "Please log in to view orders.";
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            try {
                List<Order> orderList = hibernateSession.createQuery(
                                "FROM Order o WHERE o.user.id = :userId ORDER BY o.id DESC", Order.class)
                        .setParameter("userId", sessionUser.getId())
                        .getResultList();

                if (orderList.isEmpty()) {
                    message = "You haven't placed any orders yet.";
                } else {
                    JsonArray jsonOrderList = new JsonArray();

                    for (Order order : orderList) {
                        JsonObject orderJson = new JsonObject();
                        orderJson.addProperty("orderId", order.getId());
                        orderJson.addProperty("status", order.getStatus().getValue());
                        orderJson.addProperty("deliveryType", order.getDeliveryType().getName());
                        orderJson.addProperty(
                                "createdAt",
                                order.getCreatedAt().toString()
                        );

                        double subtotal = 0;
                        JsonArray itemsArray = new JsonArray();
                        for (OrderItem item : order.getOrderItems()) {
                            JsonObject itemJson = new JsonObject();
                            itemJson.addProperty("itemId", item.getId());
                            itemJson.addProperty("qty", item.getQty());
                            itemJson.addProperty("price", item.getStock().getPrice());
                            itemJson.addProperty("productTitle", item.getStock().getProduct().getTitle());

                            var product = item.getStock().getProduct();
                            itemJson.addProperty("productTitle", product.getTitle());
                            String image = "assets/placeholder.png";
                            if(product.getImages() != null && !product.getImages().isEmpty()){
                                image = product.getImages().get(0);
                            }
                            itemJson.addProperty("productImage", image);
                            subtotal += (item.getStock().getPrice() * item.getQty());
                            itemsArray.add(itemJson);
                        }
                        double shippingCharges = (order.getDeliveryType() != null) ? order.getDeliveryType().getPrice() : 0.0;
                        double tax = subtotal * 0.10;
                        double total = subtotal + tax + shippingCharges;

                        orderJson.addProperty("subtotal", subtotal);
                        orderJson.addProperty("tax", tax);
                        orderJson.addProperty("shippingCharges", shippingCharges);
                        orderJson.addProperty("total", total);
                        orderJson.add("items", itemsArray);
                        jsonOrderList.add(orderJson);
                    }

                    responseObject.add("orders", jsonOrderList);
                    status = true;
                    message = "Orders loaded successfully.";
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "An error occurred while fetching orders.";
            } finally {
                hibernateSession.close();
            }
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);

    }
}
