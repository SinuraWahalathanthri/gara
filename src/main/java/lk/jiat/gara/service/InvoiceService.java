package lk.jiat.gara.service;

import lk.jiat.gara.dto.InvoiceDTO;
import lk.jiat.gara.dto.InvoiceItemDTO;
import lk.jiat.gara.entity.Address;
import lk.jiat.gara.entity.Order;
import lk.jiat.gara.entity.OrderItem;
import lk.jiat.gara.entity.Status;
import lk.jiat.gara.util.HibernateUtil;
import org.hibernate.Session;

import java.util.ArrayList;
import java.util.List;

public class InvoiceService {

    private static final double TAX_RATE = 0.10;

    public InvoiceDTO loadInvoice(String orderId) {

        String numeric = orderId.replaceAll("\\D", "");

        if (numeric.isBlank()) {
            throw new RuntimeException("Invalid order id");
        }

        int oid = Integer.parseInt(numeric);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Order order = session.find(Order.class, oid);
            if (order == null ||
                    !order.getStatus().getValue().equals(String.valueOf(Status.Type.COMPLETED))) {
                throw new RuntimeException("Invalid or unpaid order");
            }

            List<OrderItem> orderItems = session.createQuery(
                            "FROM OrderItem oi WHERE oi.order=:order", OrderItem.class)
                    .setParameter("order", order)
                    .getResultList();

            double subtotal = 0;
            List<InvoiceItemDTO> items = new ArrayList<>();

            for (OrderItem oi : orderItems) {
                double itemTotal = oi.getQty() * oi.getStock().getPrice();
                subtotal += itemTotal;

                InvoiceItemDTO item = new InvoiceItemDTO();
                item.setProduct(oi.getStock().getProduct().getTitle());
                item.setQty(oi.getQty());
                item.setPrice(oi.getStock().getPrice());
                item.setTotal(itemTotal);
                items.add(item);
            }

            double tax = subtotal * TAX_RATE;
            double shipping = order.getDeliveryType().getPrice();
            double total = subtotal + tax + shipping;

            Address address = session.createQuery(
                            "FROM Address a WHERE a.user=:u AND a.isPrimary=true", Address.class)
                    .setParameter("u", order.getUser())
                    .getSingleResult();

            InvoiceDTO dto = new InvoiceDTO();
            dto.setOrderId(orderId);
            dto.setDate(order.getCreatedAt().toString());
            dto.setCustomerName(
                    order.getUser().getFirstName() + " " + order.getUser().getLastName());
            dto.setAddress(address.getLineOne());
            dto.setSubtotal(subtotal);
            dto.setTax(tax);
            dto.setShipping(shipping);
            dto.setTotal(total);
            dto.setItems(items);

            return dto;
        }
    }

}
