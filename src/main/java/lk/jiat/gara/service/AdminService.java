package lk.jiat.gara.service;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.core.Context;
import lk.jiat.gara.dto.AdminDTO;
import lk.jiat.gara.entity.Admin;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.HibernateUtil;
import lk.jiat.gara.validation.Validator;
import org.hibernate.Session;

public class AdminService {

    public String userLogin(AdminDTO userDTO, @Context HttpServletRequest request) {
        JsonObject responseObject = new JsonObject();
        boolean status = false;
        String message = "";

        /// login handling code | admin authentication part-start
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
        /// login handling code | admin authentication part-end

        responseObject.addProperty("status", status);
        responseObject.addProperty("message", message);
        return AppUtil.GSON.toJson(responseObject);
    }
}
