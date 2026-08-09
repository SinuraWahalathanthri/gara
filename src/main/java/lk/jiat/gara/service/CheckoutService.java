package lk.jiat.gara.service;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import lk.jiat.gara.dto.*;
import lk.jiat.gara.entity.*;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.Env;
import lk.jiat.gara.util.HibernateUtil;
import lk.jiat.gara.util.PayHereUtil;
import lk.jiat.gara.validation.Validator;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.DecimalFormat;
import java.util.List;
import java.util.stream.Collectors;

public class CheckoutService {

    public String loadCheckoutData(HttpServletRequest request) {
        System.out.println("load checkout work");
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        User sessionUser = (User) request.getSession().getAttribute("user");
        if (sessionUser == null) {
            responseObject.addProperty("message", "Unauthorized");
            return AppUtil.GSON.toJson(responseObject);
        }

        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        try {
            CheckoutDTO dto = new CheckoutDTO();

            Address address = hibernateSession.createQuery(
                            "SELECT a FROM Address a WHERE a.user = :user ORDER BY a.id DESC", Address.class)
                    .setParameter("user", sessionUser)
                    .setMaxResults(1)
                    .uniqueResult();

            if (address != null) {
                UserAddressDTO addrDto = new UserAddressDTO();
                addrDto.setId(address.getId());
                addrDto.setLineOne(address.getLineOne());
                addrDto.setLineTwo(address.getLineTwo());
                addrDto.setPostalCode(address.getPostalCode());
                addrDto.setMobile(address.getMobile());
                addrDto.setPrimary(address.isPrimary());

                CityDTO cityDto = new CityDTO();
                cityDto.setId(address.getCity().getId());
                cityDto.setName(address.getCity().getName());
                addrDto.setCity(cityDto);

                UserDTO userDto = new UserDTO();
                userDto.setFirstName(address.getUser().getFirstName());
                userDto.setLastName(address.getUser().getLastName());
                addrDto.setUser(userDto);

                dto.setUserAddress(addrDto);
                dto.setStatus(true);
            } else {
                message = "Your account details are incomplete. Please fill your shipping address.";
            }

            List<City> cityList = hibernateSession.createQuery("SELECT c FROM City c ORDER BY c.name ASC", City.class).list();
            List<CityDTO> cityDtos = cityList.stream()
                    .map(c -> {
                        CityDTO cd = new CityDTO();
                        cd.setId(c.getId());
                        cd.setName(c.getName());
                        return cd;
                    })
                    .collect(Collectors.toList());
            dto.setCityList(cityDtos);

            List<Cart> cartList = hibernateSession.createQuery(
                            "SELECT c FROM Cart c WHERE c.user = :user", Cart.class)
                    .setParameter("user", sessionUser)
                    .list();

            if (cartList.isEmpty()) {
                dto.setMessage("empty-cart");
            } else {
                List<CartDTO> cartDtos = cartList.stream()
                        .map(cart -> {
                            CartDTO cdto = new CartDTO();
                            cdto.setCartId(cart.getId());
                            cdto.setQty(cart.getQty());

                            Stock stock = cart.getStock();
                            cdto.setStockId(stock.getId());
                            cdto.setPrice(stock.getPrice());
                            cdto.setAvailableQty(stock.getQty());
                            cdto.setDiscount(stock.getDiscount() != null ? stock.getDiscount().getValue() : 0.0);
                            cdto.setStatus(stock.getStatus() != null ? stock.getStatus().getValue() : "Unknown");

                            Product product = stock.getProduct();
                            cdto.setProductId(product.getId());
                            cdto.setTitle(product.getTitle());
                            cdto.setDescription(product.getDescription());
                            cdto.setImages(product.getImages());

                            return cdto;
                        })
                        .collect(Collectors.toList());

                dto.setCartList(cartDtos);

                List<DeliveryType> deliveryTypes = hibernateSession.createQuery("SELECT d FROM DeliveryType d", DeliveryType.class).list();
                List<DeliveryTypeDTO> deliveryDtos = deliveryTypes.stream()
                        .map(dt -> {
                            DeliveryTypeDTO dtd = new DeliveryTypeDTO();
                            dtd.setId(dt.getId());
                            dtd.setName(dt.getName());
                            dtd.setPrice(dt.getPrice());
                            return dtd;
                        })
                        .collect(Collectors.toList());

                dto.setDeliveryTypes(deliveryDtos);
                dto.setStatus(true);
            }

            if (dto.getUserAddress() != null || !dto.getCityList().isEmpty()) {
                dto.setStatus(true);
            }
            status = true;
            responseObject.add("checkoutData", AppUtil.GSON.toJsonTree(dto));

        } catch (Exception e) {
            e.printStackTrace();
            message = "Something went wrong while loading checkout data.";
        } finally {
            hibernateSession.close();

        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    private final OrderService orderService = new OrderService();
    private static final DecimalFormat DF = new DecimalFormat("0.00");

    public String processCheckout(CheckoutRequestDTO dto, HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            User sessionUser = (User) request.getSession().getAttribute("user");
            if (sessionUser == null) {
                message = "Session expired! Please login again";
            } else {
                User user = hibernateSession.find(User.class, sessionUser.getId());
                transaction = hibernateSession.beginTransaction();

                Address deliveryAddress = null;

                if (dto.isCurrentAddress()) {
                    deliveryAddress = hibernateSession.createQuery("FROM Address a WHERE a.user=:user AND a.isPrimary=:primary", Address.class)
                            .setParameter("user", user)
                            .setParameter("primary", true)
                            .getSingleResultOrNull();
                    if (deliveryAddress == null) {
                        message = "Address not found. Please enter address again!";
                    }
                } else {
                    if (dto.getFirstName().isBlank()) {
                        message = "First name is required!";
                    } else if (dto.getLastName().isBlank()) {
                        message = "Last name is required!";
                    } else if (dto.getMobile().isBlank()) {
                        message = "Mobile number is required!";
                    } else if (!dto.getMobile().matches(Validator.MOBILE_VALIDATION)) {
                        message = "Enter valid mobile number!";
                    } else if (!dto.getCitySelect().matches(Validator.IS_INTEGER) || Integer.parseInt(dto.getCitySelect()) == AppUtil.DEFAULT_SELECTOR_VALUE) {
                        message = "Invalid city. Please select correct city!";
                    } else if (dto.getLineOne().isBlank()) {
                        message = "Address line one is required!";
                    } else if (dto.getPostalCode().isBlank()) {
                        message = "Postal code is required!";
                    } else if (!dto.getPostalCode().matches(Validator.POSTAL_CODE_VALIDATION)) {
                        message = "Enter correct postal code!";
                    } else {
                        City city = hibernateSession.find(City.class, Integer.parseInt(dto.getCitySelect()));
                        if (city == null) {
                            message = "City not found. Please check correct city!";
                        } else {
                            List<Address> existingPrimaryList = hibernateSession.createQuery("FROM Address a WHERE a.isPrimary=:primary AND a.user=:user", Address.class)
                                    .setParameter("primary", true)
                                    .setParameter("user", user)
                                    .getResultList();
                            for (Address existingPrimary : existingPrimaryList) {
                                existingPrimary.setPrimary(false);
                                hibernateSession.merge(existingPrimary);
                            }

                            deliveryAddress = new Address();
                            deliveryAddress.setUser(user);
                            deliveryAddress.setPrimary(true);
                            deliveryAddress.setLineOne(dto.getLineOne());
                            deliveryAddress.setLineTwo(dto.getLineTwo());
                            deliveryAddress.setPostalCode(dto.getPostalCode());
                            deliveryAddress.setCity(city);
                            deliveryAddress.setMobile(dto.getMobile());
                            hibernateSession.persist(deliveryAddress);
                        }
                    }
                }

                if (deliveryAddress != null && message.isBlank()) {
                    Order pendingOrder = orderService.createPendingOrder(user, hibernateSession);
                    assignDeliveryPricing(hibernateSession, pendingOrder, deliveryAddress);

                    PayHereDTO paymentDetails = createPaymentDetails(hibernateSession, pendingOrder, deliveryAddress);
                    responseObject.add("PayHere", AppUtil.GSON.toJsonTree(paymentDetails));
                    status = true;
                    transaction.commit();
                } else if (transaction != null && transaction.isActive()) {
                    transaction.rollback();
                }
            }
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) transaction.rollback();
            e.printStackTrace();
            message = "An error occurred during system check execution: " + e.getMessage();
        } finally {
            hibernateSession.close();
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    private void assignDeliveryPricing(Session session, Order order, Address userAddress) {
        DeliveryType withinCity = session.createNamedQuery("DeliveryType.findByName", DeliveryType.class)
                .setParameter("name", DeliveryType.Value.WITHIN_CITY.toString()).getSingleResult();

        DeliveryType outOfCity = session.createNamedQuery("DeliveryType.findByName", DeliveryType.class)
                .setParameter("name", DeliveryType.Value.OUT_OF_CITY.toString()).getSingleResult();

        if (userAddress.getCity().getName().equalsIgnoreCase("Colombo")) {
            order.setDeliveryType(withinCity);
        } else {
            order.setDeliveryType(outOfCity);
        }
        session.merge(order);
    }

    private PayHereDTO createPaymentDetails(Session hibernateSession, Order order, Address address) {
        final double TAX_RATE = 0.1;

        String order_id = "000" + order.getId();
        String return_url = Env.get("app.public.url") + "/api/payments/return";
        String cancel_url = Env.get("app.public.url") + "/api/payments/cancel";
        String notify_url = Env.get("app.public.url") + "/api/payments/notify";

        User user = order.getUser();

        String userAddress = address.getLineOne();
        if (address.getLineTwo() != null && !address.getLineTwo().isBlank()) {
            userAddress += ", " + address.getLineTwo();
        }

        StringBuilder stringBuilder = new StringBuilder();
        double subtotal = 0;
        List<OrderItem> orderItemList = hibernateSession.createQuery("FROM OrderItem oi WHERE oi.order=:order", OrderItem.class)
                .setParameter("order", order)
                .getResultList();

        for (OrderItem oi : orderItemList) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(", ");
            }
            stringBuilder.append(oi.getStock().getProduct().getTitle())
                    .append(" x ")
                    .append(oi.getQty());

            subtotal += oi.getQty() * oi.getStock().getPrice();
        }

        double shipping = (order.getDeliveryType() != null) ? order.getDeliveryType().getPrice() : 0.0;
        double taxAmount = subtotal * TAX_RATE;
        double totalAmount = subtotal + shipping + taxAmount;

        String formattedAmount = DF.format(totalAmount);
        double safeFinalAmount = Double.parseDouble(formattedAmount);

        String hash = PayHereUtil.generateHash(order_id, safeFinalAmount, AppUtil.MAIN_APP_CURRENCY);

        PayHereDTO payHereDTO = new PayHereDTO();
        payHereDTO.setSandbox(true);
        payHereDTO.setMerchantId(PayHereUtil.getMerchantId());
        payHereDTO.setReturnURL(return_url);
        payHereDTO.setCancelURL(cancel_url);
        payHereDTO.setNotifyURL(notify_url);
        payHereDTO.setOrderId(order_id);
        payHereDTO.setItems(stringBuilder.toString());
        payHereDTO.setAmount(formattedAmount);
        payHereDTO.setCurrency(AppUtil.MAIN_APP_CURRENCY);
        payHereDTO.setHash(hash);
        payHereDTO.setFirstName(user.getFirstName());
        payHereDTO.setLastName(user.getLastName());
        payHereDTO.setEmail(user.getEmail());
        payHereDTO.setPhone("0766133230");
        payHereDTO.setAddress(userAddress);
        payHereDTO.setCity(address.getCity().getName());
        payHereDTO.setCountry(AppUtil.APP_COUNTRY);

        return payHereDTO;
    }
}
