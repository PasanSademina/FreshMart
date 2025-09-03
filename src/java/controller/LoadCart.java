/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Stock;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import static model.Util.createCartItemJson;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "LoadCart", urlPatterns = {"/LoadCart"})
public class LoadCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("LoadCart servlet called");

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("status", false);

        User user = (User) request.getSession().getAttribute("user");

        if (user != null) {
            Session s = HibernateUtil.getSessionFactory().openSession();
            try {
                System.out.println("Loading cart for user: " + user.getId());

                Criteria c1 = s.createCriteria(Cart.class);
                c1.add(Restrictions.eq("user", user));
                List<Cart> cartList = c1.list();

                System.out.println("Found " + (cartList != null ? cartList.size() : 0) + " cart items");

                if (cartList == null || cartList.isEmpty()) {
                    jsonObject.addProperty("message", "Empty Cart");
                } else {
                    // Create JSON array manually to avoid Gson serialization issues
                    JsonArray cartItemsArray = new JsonArray();

                    for (Cart cart : cartList) {
                        try {
                            JsonObject cartItemJson = createCartItemJson(cart);
                            cartItemsArray.add(cartItemJson);
                        } catch (Exception e) {
                            System.err.println("Error processing cart item: " + e.getMessage());
                            e.printStackTrace();
                        }
                    }

                    jsonObject.addProperty("status", true);
                    jsonObject.addProperty("message", "Cart items retrieved successfully");
                    jsonObject.add("cartItems", cartItemsArray);
                }

            } catch (Exception e) {
                System.err.println("Error in LoadCart servlet: " + e.getMessage());
                e.printStackTrace();
                jsonObject.addProperty("message", "Error loading cart: " + e.getMessage());
            } finally {
                if (s != null && s.isOpen()) {
                    s.close();
                }
            }
        } else {
            System.out.println("No user in session, checking session cart");
            // Handle session cart
            ArrayList<Cart> sesCart = (ArrayList<Cart>) request.getSession().getAttribute("sessionCart");

            if (sesCart != null && !sesCart.isEmpty()) {
                JsonArray cartItemsArray = new JsonArray();

                for (Cart cart : sesCart) {
                    try {
                        JsonObject cartItemJson = createCartItemJson(cart);
                        cartItemsArray.add(cartItemJson);
                    } catch (Exception e) {
                        System.err.println("Error processing session cart item: " + e.getMessage());
                    }
                }

                jsonObject.addProperty("status", true);
                jsonObject.addProperty("message", "Cart items retrieved successfully");
                jsonObject.add("cartItems", cartItemsArray);
            } else {
                jsonObject.addProperty("message", "Empty Cart");
            }
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Gson gson = new Gson();
        String jsonResponse = gson.toJson(jsonObject);
        System.out.println("Response: " + jsonResponse);
        response.getWriter().write(jsonResponse);
    }

}
