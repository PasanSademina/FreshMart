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
import hibernate.Stock;
import hibernate.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import model.Util;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "AddToCart", urlPatterns = {"/AddToCart"})
public class AddToCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get parameters
        String prId = request.getParameter("prId");
        String qty = request.getParameter("qty");
        System.out.println(prId);
        System.out.println(qty);
        // Simple validation
        if (!Util.isInteger(prId) || !Util.isInteger(qty)) {
            sendError(response, "Invalid input");
            System.out.println("Invalid input");
            return;
        }

        int productId = Integer.parseInt(prId);
        int requestedQty = Integer.parseInt(qty);

        if (requestedQty <= 0) {
            sendError(response, "Quantity must be positive");
            System.out.println("Quantity must be positive");
            return;
            
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();

        try {
            // Get product and check if exists
            Product product = (Product) session.get(Product.class, productId);
            if (product == null) {
                sendError(response, "Product not found");
                System.out.println("Product not found");
                return;
            }

            // Get stock and check availability
            Stock stock = getStock(session, product);
            if (stock == null || stock.getQty() < requestedQty) {
                sendError(response, "Not enough stock available");
                System.out.println("Not enough stock available");
                return;
            }

            // Check if user is logged in
            User user = (User) request.getSession().getAttribute("user");

            if (user != null) {
                // Handle logged-in user - save to database
                addToUserCart(session, user, product, requestedQty, stock);
                transaction.commit();
            } else {
                // Handle guest user - save to session
                addToSessionCart(request, product, requestedQty, stock);
            }

            sendSuccess(response, "Product added to cart");
            System.out.println("Product added to cart");

        } catch (Exception e) {
            transaction.rollback();
            sendError(response, "Error: " + e.getMessage());
            System.out.println("error" + e.getMessage());
        } finally {
            session.close();
        }
    }

// Get stock for a product
    private Stock getStock(Session session, Product product) {
        return (Stock) session.createCriteria(Stock.class)
                .add(Restrictions.eq("product", product))
                .uniqueResult();
    }

// Add to logged-in user's cart (database)
    private void addToUserCart(Session session, User user, Product product, int qty, Stock stock) {
        Cart existingCart = (Cart) session.createCriteria(Cart.class)
                .add(Restrictions.eq("user", user))
                .add(Restrictions.eq("product", product))
                .uniqueResult();

        if (existingCart == null) {
            // Create new cart item
            Double price = stock.getPrice();
            Cart cart = new Cart();
            cart.setUser(user);
            cart.setStock(stock);
            cart.setProduct(product);
            cart.setQuantity(qty);
            session.save(cart);
        } else {
            // Update existing cart item
            int newQty = existingCart.getQuantity() + qty;
            if (newQty > stock.getQty()) {
                throw new RuntimeException("Not enough stock for total quantity");
            }
            existingCart.setQuantity(newQty);
            session.update(existingCart);
        }
    }

// Add to guest user's cart (session)
    private void addToSessionCart(HttpServletRequest request, Product product, int qty, Stock stock) {
        HttpSession httpSession = request.getSession();
        ArrayList<Cart> sessionCart = (ArrayList<Cart>) httpSession.getAttribute("sessionCart");

        if (sessionCart == null) {
            sessionCart = new ArrayList<>();
            httpSession.setAttribute("sessionCart", sessionCart);
        }

        // Find existing item
        Cart existingCart = null;
        for (Cart cart : sessionCart) {
            if (cart.getProduct().getProduct_id() == product.getProduct_id()) {
                existingCart = cart;
                break;
            }
        }

        if (existingCart == null) {
            // Add new item
            Cart cart = new Cart();
            Double price = stock.getPrice();
            cart.setProduct(product);
            cart.setQuantity(qty);
            cart.setStock(stock);
            sessionCart.add(cart);
        } else {
            // Update existing item
            int newQty = existingCart.getQuantity() + qty;
            if (newQty > stock.getQty()) {
                throw new RuntimeException("Not enough stock for total quantity");
            }
            existingCart.setQuantity(newQty);
        }
    }

// Send success response
    private void sendSuccess(HttpServletResponse response, String message) throws IOException {
        JsonObject json = new JsonObject();
        json.addProperty("status", true);
        json.addProperty("message", message);

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(json));
    }

// Send error response
    private void sendError(HttpServletResponse response, String message) throws IOException {
        JsonObject json = new JsonObject();
        json.addProperty("status", false);
        json.addProperty("message", message);

        response.setContentType("application/json");
        response.getWriter().write(new Gson().toJson(json));
    }

}
