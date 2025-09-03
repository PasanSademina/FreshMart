/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Categories;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Stock;
import hibernate.Type;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Session;
import org.hibernate.criterion.Order;

/**
 *
 * @author cnn
 */
@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/AdminDashboardServlet"})
public class AdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Set response headers for CORS and JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");

        JsonObject responseObject = new JsonObject();
        Session session = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();

            // Load Users with proper mapping
            Criteria usersCriteria = session.createCriteria(User.class);
            usersCriteria.addOrder(Order.desc("created_at"));
            List<User> usersList = usersCriteria.list();

            JsonArray usersArray = new JsonArray();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            for (User user : usersList) {
                JsonObject userObj = new JsonObject();
                userObj.addProperty("id", user.getId());
                userObj.addProperty("first_name", user.getFirst_name());
                userObj.addProperty("last_name", user.getLast_name());
                userObj.addProperty("mobile", user.getMobile());
                userObj.addProperty("email", user.getEmail());
                userObj.addProperty("created_at", dateFormat.format(user.getCreated_at()));
                userObj.addProperty("is_active", user.getIs_active());
                usersArray.add(userObj);
            }

            // Load Products with relationships
            Criteria productsCriteria = session.createCriteria(Product.class);
            productsCriteria.setFetchMode("categories", FetchMode.JOIN);
            productsCriteria.setFetchMode("brand", FetchMode.JOIN);
            productsCriteria.setFetchMode("type", FetchMode.JOIN);
            List<Product> productsList = productsCriteria.list();

            JsonArray productsArray = new JsonArray();
            for (Product product : productsList) {
                JsonObject productObj = new JsonObject();
                productObj.addProperty("product_id", product.getProduct_id());
                productObj.addProperty("product_name", product.getProduct_name());
                productObj.addProperty("description", product.getDescription());
                productObj.addProperty("category", product.getCategories() != null
                        ? product.getCategories().getCategory_name() : "N/A");
                productObj.addProperty("brand", product.getBrand() != null
                        ? product.getBrand().getBrand_name() : "N/A");
                productObj.addProperty("type", product.getType() != null
                        ? product.getType().getName() : "N/A");
                productsArray.add(productObj);
            }

            // Load Categories
            Criteria categoriesCriteria = session.createCriteria(Categories.class);
            categoriesCriteria.addOrder(Order.asc("category_name"));
            List<Categories> categoriesList = categoriesCriteria.list();

            JsonArray categoriesArray = new JsonArray();
            for (Categories category : categoriesList) {
                JsonObject categoryObj = new JsonObject();
                categoryObj.addProperty("id", category.getCategory_id());
                categoryObj.addProperty("name", category.getCategory_name());
                categoriesArray.add(categoryObj);
            }

            // Load Brands
            Criteria brandsCriteria = session.createCriteria(Brand.class);
            brandsCriteria.addOrder(Order.asc("brand_name"));
            List<Brand> brandsList = brandsCriteria.list();

            JsonArray brandsArray = new JsonArray();
            for (Brand brand : brandsList) {
                JsonObject brandObj = new JsonObject();
                brandObj.addProperty("id", brand.getBrand_id());
                brandObj.addProperty("name", brand.getBrand_name());
                brandsArray.add(brandObj);
            }

            // Load Types
            Criteria typesCriteria = session.createCriteria(Type.class);
            typesCriteria.addOrder(Order.asc("name"));
            List<Type> typesList = typesCriteria.list();

            JsonArray typesArray = new JsonArray();
            for (Type type : typesList) {
                JsonObject typeObj = new JsonObject();
                typeObj.addProperty("id", type.getId());
                typeObj.addProperty("name", type.getName());
                typesArray.add(typeObj);
            }

            // Load Stock with relationships
            Criteria stockCriteria = session.createCriteria(Stock.class);
            stockCriteria.setFetchMode("product", FetchMode.JOIN);
            stockCriteria.setFetchMode("units", FetchMode.JOIN);
            stockCriteria.addOrder(Order.asc("exp"));
            List<Stock> stockList = stockCriteria.list();

            JsonArray stockArray = new JsonArray();
            for (Stock stock : stockList) {
                JsonObject stockObj = new JsonObject();
                stockObj.addProperty("id", stock.getStockId());
                stockObj.addProperty("qty", stock.getQty());
                stockObj.addProperty("mfd", dateFormat.format(stock.getMfd()));
                stockObj.addProperty("exp", dateFormat.format(stock.getExp()));
                stockObj.addProperty("price", stock.getPrice());
                stockObj.addProperty("product", stock.getProduct() != null
                        ? stock.getProduct().getProduct_name() : "N/A");
                stockObj.addProperty("unit", stock.getUnits() != null
                        ? stock.getUnits().getName() : "N/A"); // Assuming Units has getName() method
                stockArray.add(stockObj);
            }

            // Build response
            responseObject.addProperty("status", true);
            responseObject.add("users", usersArray);
            responseObject.add("products", productsArray);
            responseObject.add("categories", categoriesArray);
            responseObject.add("brands", brandsArray);
            responseObject.add("types", typesArray);
            responseObject.add("stock", stockArray);

        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Error loading dashboard data: " + e.getMessage());
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }

        response.getWriter().write(responseObject.toString());
    }

}
