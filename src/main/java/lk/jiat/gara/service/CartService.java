package lk.jiat.gara.service;


import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lk.jiat.gara.dto.CartDTO;
import lk.jiat.gara.entity.Cart;
import lk.jiat.gara.entity.Stock;
import lk.jiat.gara.entity.User;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.HibernateUtil;
import lk.jiat.gara.validation.Validator;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class CartService {

    public String deleteCartItem(String cartId, HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        if (cartId == null || cartId.isBlank()) {
            message = "Invalid ID format!";
        } else if (!cartId.matches(Validator.IS_INTEGER)) {
            message = "Invalid ID format!";
        } else {
            int cId = Integer.parseInt(cartId);
            HttpSession httpSession = request.getSession();
            User sessionUser = (User) httpSession.getAttribute("user");
            if (sessionUser == null) {

                List<Cart> sessionCart = getSessionAttribute(httpSession);
                if (sessionCart != null && !sessionCart.isEmpty()) {
                    sessionCart.removeIf(cart -> cart.getId() == cId);
                    httpSession.setAttribute("sessionCart", sessionCart);
                    status = true;
                    message = "Cart item deleted";
                }
            } else {

                Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
                Cart existingCart = hibernateSession.createQuery("FROM Cart c WHERE c.id=:cartId AND c.user.id=:userId", Cart.class)
                        .setParameter("cartId", cId)
                        .setParameter("userId", sessionUser.getId())
                        .getSingleResultOrNull();
                if (existingCart == null) {
                    message = "Cart item not found!";
                } else {
                    Transaction transaction = hibernateSession.beginTransaction();
                    try {
                        hibernateSession.remove(existingCart);
                        transaction.commit();
                        status = true;
                        message = "Cart item deleted";
                    } catch (HibernateException e) {
                        transaction.rollback();
                    }
                }
                hibernateSession.close();
            }
        }
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    public String getAllUserCarts(HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";
        HttpSession httpSession = request.getSession();
        User sessionUser = (User) httpSession.getAttribute("user");
        if (sessionUser == null) {
            List<Cart> sessionCart = getSessionAttribute(httpSession);
            if (sessionCart == null) {
                message = "Your cart is empty!";
            } else if (sessionCart.isEmpty()) {
                message = "Your cart is empty!";
            } else {
                List<CartDTO> cartDTOList = generateCartDTOs(sessionCart);
                responseObject.add("cartItems", AppUtil.GSON.toJsonTree(cartDTOList));
                status = true;
                message = "Cart items loading success";
            }
        } else {
            Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
            List<Cart> cartList = hibernateSession.createQuery("FROM Cart c WHERE c.user.id=:id", Cart.class)
                    .setParameter("id", sessionUser.getId())
                    .getResultList();
            if (cartList.isEmpty()) {
                message = "Your cart is empty";
            } else {
                List<CartDTO> cartDTOList = generateCartDTOs(cartList);
                responseObject.add("cartItems", AppUtil.GSON.toJsonTree(cartDTOList));
                status = true;
                message = "Cart items loading success";
            }
            hibernateSession.close();
        }
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    private List<CartDTO> generateCartDTOs(List<Cart> cartList) {
        List<CartDTO> cartDTOList = new ArrayList<>();
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        try {
            for (Cart cart : cartList) {
                Stock stock = hibernateSession.find(Stock.class, cart.getStock().getId());

                if (stock != null) {
                    CartDTO cartDTO = new CartDTO();
                    cartDTO.setCartId(cart.getId());
                    cartDTO.setStockId(stock.getId());
                    cartDTO.setProductId(stock.getProduct().getId());
                    cartDTO.setTitle(stock.getProduct().getTitle());
                    cartDTO.setImages(stock.getProduct().getImages());
                    cartDTO.setQty(cart.getQty());
                    cartDTO.setPrice(stock.getPrice());
                    cartDTOList.add(cartDTO);
                }
            }
        } finally {
            hibernateSession.close();
        }
        return cartDTOList;
    }
    public void mergeUserCarts(HttpServletRequest request) {
        HttpSession httpSession = request.getSession();
        User sessionUser = (User) httpSession.getAttribute("user");
        if (sessionUser != null) {
            List<Cart> sessionCart = getSessionAttribute(httpSession);
            if (sessionCart != null && !sessionCart.isEmpty()) {
                Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
                User dbUser = hibernateSession.find(User.class, sessionUser.getId());
                Transaction transaction = hibernateSession.beginTransaction();
                for (Cart cart : sessionCart) {
                    Stock stock = hibernateSession.find(Stock.class, cart.getStock().getId());
                    Cart existingCart = hibernateSession.createQuery("FROM Cart c WHERE c.user=:user AND c.stock=:stock", Cart.class)
                            .setParameter("user", dbUser)
                            .setParameter("stock", stock)
                            .getSingleResultOrNull();
                    if (existingCart == null) {
                        existingCart = new Cart();
                        existingCart.setQty(cart.getQty());
                        existingCart.setUser(dbUser);
                        existingCart.setStock(stock);
                        hibernateSession.persist(existingCart);
                    } else {
                        int newQty = existingCart.getQty() + cart.getQty();
                        if (newQty <= stock.getQty()) {
                            existingCart.setQty(newQty);
                            hibernateSession.merge(existingCart);
                        }
                    }
                }
                transaction.commit();
                hibernateSession.close();
            }
            httpSession.setAttribute("sessionCart", null);
        }
    }

    public String setCartQty(String sId, String qty, HttpServletRequest request) {
        JsonObject res = new JsonObject();

        int stockId = Integer.parseInt(sId);
        int newQty = Integer.parseInt(qty);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Stock stock = session.find(Stock.class, stockId);

        if (stock == null) {
            session.close();
            res.addProperty("status", false);
            res.addProperty("message", "Product not found");
            return AppUtil.GSON.toJson(res);
        }

        if (newQty > stock.getQty()) {
            session.close();
            res.addProperty("status", false);
            res.addProperty("message", "Only " + stock.getQty() + " in stock");
            return AppUtil.GSON.toJson(res);
        }

        HttpSession httpSession = request.getSession();
        User user = (User) httpSession.getAttribute("user");

        if (user == null) {
            session.close();
            List<Cart> sessionCart = getSessionAttribute(httpSession);
            if (sessionCart == null) {
                return guestUserFirstTime(stock, newQty, httpSession);
            } else {
                return guestUserSecondTime(stock, newQty, httpSession);
            }
        }

        Transaction tx = session.beginTransaction();
        try {
            Cart cart = session.createQuery("FROM Cart c WHERE c.user=:u AND c.stock=:s", Cart.class)
                    .setParameter("u", user)
                    .setParameter("s", stock)
                    .getSingleResultOrNull();

            if (cart == null) {
                cart = new Cart();
                cart.setUser(user);
                cart.setStock(stock);
                cart.setQty(newQty);
                session.persist(cart);
            } else {
                cart.setQty(newQty);
                session.merge(cart);
            }
            tx.commit();

            res.addProperty("status", true);
            res.addProperty("message", "Cart updated");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            res.addProperty("status", false);
            res.addProperty("message", "Database error updating cart");
        } finally {
            session.close();
        }

        return AppUtil.GSON.toJson(res);
    }

    public String updateCartQty(String cartId, String change, HttpServletRequest request) {

        JsonObject res = new JsonObject();

        int id = Integer.parseInt(cartId);
        int diff = Integer.parseInt(change);

        HttpSession httpSession = request.getSession();
        User user = (User) httpSession.getAttribute("user");

        if (user == null) {

            List<Cart> sessionCart = getSessionAttribute(httpSession);

            if (sessionCart == null || sessionCart.isEmpty()) {
                res.addProperty("status", false);
                res.addProperty("message", "Cart is empty");
                return AppUtil.GSON.toJson(res);
            }

            for (Cart cart : sessionCart) {

                if (cart.getId() == id) {
                    int newQty = cart.getQty() + diff;

                    if (newQty < 1) {
                        newQty = 1;
                    }

                    if (newQty > cart.getStock().getQty()) {
                        res.addProperty("status", false);
                        res.addProperty("message", "Stock limit reached");
                        return AppUtil.GSON.toJson(res);
                    }

                    cart.setQty(newQty);

                    httpSession.setAttribute("sessionCart", sessionCart);

                    res.addProperty("status", true);
                    res.addProperty("message", "Quantity updated");
                    return AppUtil.GSON.toJson(res);
                }
            }

            res.addProperty("status", false);
            res.addProperty("message", "Cart item not found");
            return AppUtil.GSON.toJson(res);
        }

        Session session = HibernateUtil.getSessionFactory().openSession();

        try {

            Cart cart = session.find(Cart.class, id);

            if (cart == null) {
                res.addProperty("status", false);
                res.addProperty("message", "Cart item not found");
                return AppUtil.GSON.toJson(res);
            }

            int newQty = cart.getQty() + diff;

            if (newQty < 1) {
                newQty = 1;
            }

            if (newQty > cart.getStock().getQty()) {
                res.addProperty("status", false);
                res.addProperty("message", "Stock limit reached");
                return AppUtil.GSON.toJson(res);
            }

            Transaction tx = session.beginTransaction();

            cart.setQty(newQty);
            session.merge(cart);

            tx.commit();

            res.addProperty("status", true);
            res.addProperty("message", "Quantity updated");

        } catch (Exception e) {

            e.printStackTrace();

            res.addProperty("status", false);
            res.addProperty("message", "Error updating quantity");

        } finally {
            session.close();
        }

        return AppUtil.GSON.toJson(res);
    }

    private String loggedUserCart(Stock stock, int requestQty, HttpSession httpSession, Session hibernateSession) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";
        User sessionUser = (User) httpSession.getAttribute("user");
        if (sessionUser != null) {
            User dbUser = hibernateSession.find(User.class, sessionUser.getId());
            Cart existingCart = hibernateSession.createQuery("FROM Cart c WHERE c.user=:user AND c.stock=:stock", Cart.class)
                    .setParameter("user", dbUser)
                    .setParameter("stock", stock)
                    .getSingleResultOrNull();
            Transaction transaction = hibernateSession.beginTransaction();
            if (existingCart == null) {
                existingCart = new Cart();
                existingCart.setUser(dbUser);
                existingCart.setStock(stock);
                existingCart.setQty(requestQty);
                hibernateSession.persist(existingCart);
                status = true;
                message = "Product add to cart";
            } else {
                int newQty = existingCart.getQty() + requestQty;
                if (newQty > stock.getQty()) {
                    message = "Product quantity exceeded!";
                } else {
                    existingCart.setQty(newQty);
                    hibernateSession.merge(existingCart);
                    status = true;
                    message = "User cart updated";
                }
            }
            transaction.commit();
            hibernateSession.close();
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    private String guestUserSecondTime(Stock stock, int requestQty, HttpSession httpSession) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        List<Cart> sessionCart = getSessionAttribute(httpSession);
        boolean found = false;
        Cart cart = null;
        for (Cart c : sessionCart) {
            if (c.getStock().getId() == stock.getId()) {
                found = true;
                cart = c;
                break;
            }
        }
        if (found) {
            int newQty = cart.getQty() + requestQty;
            if (newQty > stock.getQty()) {
                message = "Product quantity exceeded!";
            } else {
                cart.setQty(newQty);
                status = true;
                message = "User cart updated!";
            }
        } else {
            cart = new Cart();
            cart.setId(sessionCart.size() + 1);
            cart.setStock(stock);
            cart.setQty(requestQty);
            cart.setUser(null);
            sessionCart.add(cart);
            httpSession.setAttribute("sessionCart", sessionCart);
            status = true;
            message = "Product add to the cart";
        }

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }

    private String guestUserFirstTime(Stock stock, int requestQty, HttpSession httpSession) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";
        if (requestQty > stock.getQty()) {
            message = "Product quantity exceeded!";
        } else {
            List<Cart> cartList = new ArrayList<>();
            Cart cart = new Cart();
            cart.setId(1);
            cart.setStock(stock);
            cart.setQty(requestQty);
            cart.setUser(null);
            cartList.add(cart);
            httpSession.setAttribute("sessionCart", cartList);
            status = true;
            message = "Product add to the cart";
        }
        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }



    @SuppressWarnings("unchecked")
    private <T> T getSessionAttribute(HttpSession httpSession) {
        return (T) httpSession.getAttribute("sessionCart");
    }
}
