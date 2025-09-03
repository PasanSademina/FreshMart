/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.json.Json;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "Profile", urlPatterns = {"/Profile"})
public class Profile extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession ses = request.getSession();

        if (ses != null && ses.getAttribute("user") != null) {
            User user = (User) ses.getAttribute("user");
            JsonObject responsJsonObject = new JsonObject();

            responsJsonObject.addProperty("firstName", user.getFirst_name());
            responsJsonObject.addProperty("lastName", user.getLast_name());
            responsJsonObject.addProperty("mobile", user.getMobile());
            responsJsonObject.addProperty("email", user.getEmail());

            String since = new SimpleDateFormat("MMM yyyy").format(user.getCreated_at());
            responsJsonObject.addProperty("since", since);

            Gson gson = new Gson();
            Session s = HibernateUtil.getSessionFactory().openSession();
            Criteria c = s.createCriteria(Address.class);
            c.add(Restrictions.eq("user", user));

            if (!c.list().isEmpty()) {
                List<Address> addressList = c.list();
                responsJsonObject.add("addressList", gson.toJsonTree(addressList));
            }

            String toJson = gson.toJson(responsJsonObject);
            response.setContentType("application/json");
            response.getWriter().write(toJson);
        }else{
            
        response.sendRedirect(request.getContextPath() + "user-login.html");
        
        }

    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject userData = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = userData.get("firstName").getAsString();
        String lastName = userData.get("lastName").getAsString();
        String address = userData.get("address").getAsString();
        String state = userData.get("state").getAsString();
        String zipcode = userData.get("zipcode").getAsString();
        int city = userData.get("city").getAsInt();
        String currentPassword = userData.get("currentPassword").getAsString();
        String newPassword = userData.get("newPassword").getAsString();
        String confirmPassword = userData.get("confirmPassword").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "First Name can not be empty ! ");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Last Name can not be empty ! ");
        } else if (address.isEmpty()) {
            responseObject.addProperty("message", "address can not be empty!");
        } else if (state.isEmpty()) {
            responseObject.addProperty("message", "state can not be empty!");
        } else if (zipcode.isEmpty()) {
            responseObject.addProperty("message", "zipcode can not be empty!");
        } else if (!Util.isCodeValid(zipcode)) { //check is number
            responseObject.addProperty("message", "Postal Code must be a (4-5) long digit");
        } else if (city == 0) {
            responseObject.addProperty("message", "Select a city");
        } else if (currentPassword.isEmpty()) {
            responseObject.addProperty("message", "Enter your current password");
        } else if (!newPassword.isEmpty() && newPassword.length() <= 8) {
            responseObject.addProperty("message", "Password must contain a-A * 123");
        } else if (!newPassword.isEmpty() && newPassword.equals(currentPassword)) {
            responseObject.addProperty("message", "New password can not match current password");
        } else if (!confirmPassword.isEmpty() && confirmPassword.length() <= 8) {
            responseObject.addProperty("message", "Password must contain a-A * 123");
        } else if (!confirmPassword.equals(newPassword)) {
            responseObject.addProperty("message", "Confirm password does not match new password");
        } else {

            HttpSession ses = request.getSession();

            if (ses.getAttribute("user") != null) {
                User u = (User) ses.getAttribute("user");

                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();

                Criteria c = s.createCriteria(User.class);
                c.add(Restrictions.eq("email", u.getEmail()));

                if (!c.list().isEmpty()) {
                    User u1 = (User) c.list().get(0);
                    u1.setFirst_name(firstName);
                    u1.setLast_name(lastName);

                    if (!confirmPassword.isEmpty()) {
                        u1.setPassword(confirmPassword);
                    } else {
                        u1.setPassword(currentPassword);
                    }

                    City city1 = (City) s.load(City.class, city); //primary key search

                    // Check if user already has an address
                    Criteria addressCriteria = s.createCriteria(Address.class);
                    addressCriteria.add(Restrictions.eq("user", u1));

                    Address add;
                    if (!addressCriteria.list().isEmpty()) {
                        // User already has an address - update it
                        add = (Address) addressCriteria.list().get(0);
                        add.setStreet_address(address);
                        add.setPostalCode(zipcode);
                        add.setState(state);
                        add.setCity(city1);
                        // User is already set, no need to set it again

                        s.merge(add); // Update existing address
                    } else {
                        // User doesn't have an address - create new one
                        add = new Address();
                        add.setStreet_address(address);
                        add.setPostalCode(zipcode);
                        add.setState(state);
                        add.setCity(city1);
                        add.setUser(u1);

                        s.save(add); // Save new address
                    }

                    //session-management
                    ses.setAttribute("user", u1);

                    s.merge(u1);
                    s.beginTransaction().commit();
                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "User profile details update successfully");
                    s.close();
                }
            }
        }

        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
    }

}
