package lk.jiat.gara.service;

import com.google.gson.JsonObject;
import lk.jiat.gara.dto.InvoiceDTO;
import lk.jiat.gara.dto.InvoiceDTO1;
import lk.jiat.gara.dto.InvoiceItemDTO;
import lk.jiat.gara.dto.InvoiceItemDTO1;
import lk.jiat.gara.entity.*;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.HibernateUtil;
import lk.jiat.gara.validation.Validator;
import org.hibernate.Session;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InvoiceService {
    private static final String INVOICE_PAID_STATUS = "PAID";
    private static final double TAX_RATE = 0.10;

    public String getInvoiceData(String orderId) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        int oId = Integer.parseInt(orderId.replaceAll(Validator.NON_DIGIT_PATTERN, ""));
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();

        try {
            Order order = hibernateSession.find(Order.class, oId);
            if (order == null) {
                message = "Incorrect order details. Please check credentials!";
            } else {
                if (order.getStatus().getValue().equals(String.valueOf(Status.Type.COMPLETED))) {
                    InvoiceDTO invoiceDTO = new InvoiceDTO();
                    invoiceDTO.setInvoiceNo("000" + order.getId());

                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
                    invoiceDTO.setInvoiceDate(order.getCreatedAt() != null ? formatter.format(order.getCreatedAt()) : "N/A");

                    User user = order.getUser();
                    invoiceDTO.setCustomerName(user.getFirstName() + " " + user.getLastName());
                    invoiceDTO.setEmail(user.getEmail());

                    Address address = hibernateSession.createQuery("FROM Address a WHERE a.user=:user AND a.isPrimary=true", Address.class)
                            .setParameter("user", user)
                            .uniqueResult();

                    if (address != null) {
                        invoiceDTO.setAddress(address.getLineOne() +
                                (address.getLineTwo() != null && !address.getLineTwo().isBlank() ? ", " + address.getLineTwo() : ""));
                        invoiceDTO.setCityName(address.getCity().getName());
                    } else {
                        invoiceDTO.setAddress("No Primary Address Specified");
                        invoiceDTO.setCityName("N/A");
                    }
                    invoiceDTO.setCountryName("Sri Lanka");

                    double subtotal = 0;
                    List<InvoiceItemDTO> itemDTOS = new ArrayList<>();

                    if (order.getOrderItems() != null) {
                        for (OrderItem orderItem : order.getOrderItems()) {
                            InvoiceItemDTO itemDTO = new InvoiceItemDTO();

                            Stock stock = orderItem.getStock();

                            itemDTO.setItemName(stock.getProduct().getTitle());
                            itemDTO.setItemQty(orderItem.getQty());
                            itemDTO.setItemPrice(stock.getPrice());
                            itemDTOS.add(itemDTO);

                            subtotal += (stock.getPrice() * orderItem.getQty());
                        }
                    }
                    invoiceDTO.setInvoiceItemDTOList(itemDTOS);

                    double shippingCharges = (order.getDeliveryType() != null) ? order.getDeliveryType().getPrice() : 0.0;
                    double tax = subtotal * TAX_RATE;
                    double total = subtotal + tax + shippingCharges;

                    invoiceDTO.setSubtotal(subtotal);
                    invoiceDTO.setTax(tax);
                    invoiceDTO.setShippingCharges(shippingCharges);
                    invoiceDTO.setTotal(total);
                    invoiceDTO.setInvoiceStatus(INVOICE_PAID_STATUS);

                    status = true;
                    responseObject.add("invoiceData", AppUtil.GSON.toJsonTree(invoiceDTO));
                } else {
                    message = "Order processing is pending or rejected.";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            message = "Error loading invoice: " + e.getMessage();
        } finally {
            hibernateSession.close();
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }
}