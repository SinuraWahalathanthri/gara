package lk.jiat.gara.service;

import lk.jiat.gara.entity.*;
import lk.jiat.gara.util.HibernateUtil;
import lk.jiat.gara.validation.Validator;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Set;

public class OrderService {
    public void completeOrder(String orderId) {

        int oid = Integer.parseInt(orderId.replaceAll(Validator.NON_DIGIT_PATTERN, ""));

        try (Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = hibernateSession.beginTransaction();

            try {
                Order order = hibernateSession.find(Order.class, oid);
                if (order == null) {
                    throw new RuntimeException("Order not found for ID: " + oid);
                }

                // 🔥 IMPORTANT: Fetch order items explicitly
                List<OrderItem> orderItems = hibernateSession.createQuery(
                                "FROM OrderItem oi WHERE oi.order = :order", OrderItem.class)
                        .setParameter("order", order)
                        .getResultList();

                for (OrderItem orderItem : orderItems) {
                    Stock stock = orderItem.getStock();

                    if (stock == null) continue;

                    int updatedQty = stock.getQty() - orderItem.getQty();

                    if (updatedQty < 0) {
                        throw new RuntimeException(
                                "Insufficient stock for product: " +
                                        stock.getProduct().getTitle()
                        );
                    }

                    stock.setQty(updatedQty);
                    hibernateSession.merge(stock);
                }

                // update order status
                Status completedStatus = hibernateSession
                        .createNamedQuery("Status.findByValue", Status.class)
                        .setParameter("value", String.valueOf(Status.Type.COMPLETED))
                        .getSingleResult();

                order.setStatus(completedStatus);
                hibernateSession.merge(order);

                // clear cart
                List<Cart> cartList = hibernateSession.createQuery(
                                "FROM Cart c WHERE c.user = :user", Cart.class)
                        .setParameter("user", order.getUser())
                        .getResultList();

                for (Cart cart : cartList) {
                    hibernateSession.remove(cart);
                }

                transaction.commit();

            } catch (Exception e) {
                transaction.rollback();
                throw new RuntimeException("Failed to complete order: " + e.getMessage(), e);
            }
        }
    }

    public void failOrder(String orderId) {
        int oid = Integer.parseInt(orderId.replaceAll(Validator.NON_DIGIT_PATTERN, ""));

        try (Session hibernateSession = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = hibernateSession.beginTransaction();
            try {
                Order order = hibernateSession.find(Order.class, oid);
                if (order == null) {
                    throw new RuntimeException("Order not found for ID: " + oid);
                }

                Status rejectedStatus = hibernateSession.createNamedQuery("Status.findByValue", Status.class)
                        .setParameter("value", String.valueOf(Status.Type.REJECTED))
                        .getSingleResult();
                order.setStatus(rejectedStatus);
                hibernateSession.merge(order);

                transaction.commit();
            } catch (Exception e) {
                transaction.rollback();
                throw new RuntimeException("Failed to reject order: " + e.getMessage(), e);
            }
        }
    }
}
