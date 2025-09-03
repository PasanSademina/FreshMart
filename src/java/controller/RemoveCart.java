/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.BufferedReader;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "RemoveCart", urlPatterns = {"/RemoveCart"})
public class RemoveCart extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String prId = request.getParameter("productId");

        // If parameter is not found, try reading from JSON body
        if (prId == null) {
            try {
                BufferedReader reader = request.getReader();
                StringBuilder jsonString = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonString.append(line);
                }

                if (jsonString.length() > 0) {
                    Gson gson = new Gson();
                    JsonObject jsonObject = gson.fromJson(jsonString.toString(), JsonObject.class);
                    if (jsonObject.has("productId")) {
                        prId = jsonObject.get("productId").getAsString();
                    }
                }
            } catch (Exception e) {
                System.out.println("Error reading JSON body: " + e.getMessage());
            }
        }

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (prId == null || !Util.isInteger(prId)) {
            responseObject.addProperty("message", "Invalid product Id!");
        } else {

            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            Transaction tr = s.beginTransaction();

            try {
                Product product = (Product) s.get(Product.class, Integer.valueOf(prId));
                if (product == null) {
                    responseObject.addProperty("message", "Product not found");
                } else {
                    User user = (User) request.getSession().getAttribute("user");
                    if (user != null) {
                        // Find the cart item to remove
                        Criteria c1 = s.createCriteria(Cart.class);
                        c1.add(Restrictions.eq("user", user));
                        c1.add(Restrictions.eq("product", product));

                        Cart cart = (Cart) c1.uniqueResult();

                        if (cart != null) {
                            // Remove the cart item
                            s.delete(cart);
                            tr.commit();
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Item removed successfully");
                        } else {
                            responseObject.addProperty("message", "Item not found in cart");
                        }
                    } else {
                        responseObject.addProperty("message", "User not logged in");
                    }
                }
            } catch (Exception e) {
                tr.rollback();
                responseObject.addProperty("message", "Error removing item: ");
                e.printStackTrace();
            } finally {
                s.close();
            }
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        String jsonResponse = gson.toJson(responseObject);
        response.getWriter().write(jsonResponse);
    }
}
