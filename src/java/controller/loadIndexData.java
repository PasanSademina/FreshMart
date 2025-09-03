/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Stock;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "loadIndexData", urlPatterns = {"/loadIndexData"})
public class loadIndexData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
       

        // Set response content type
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JsonObject mainJsonObject = new JsonObject();
        JsonArray productList = new JsonArray();

        Session s = null;
        try {
            s = HibernateUtil.getSessionFactory().openSession();

            Criteria c1 = s.createCriteria(Product.class);
            List<Product> products = c1.list();

            for (Product product : products) {
                // Create a new JsonObject for each product
                JsonObject productJson = new JsonObject();

                productJson.addProperty("productId", product.getProduct_id());
                productJson.addProperty("productName", product.getProduct_name());
                productJson.addProperty("productDescription", product.getDescription());

                String imagePath = "product-images/" + product.getProduct_id() + "/1.jpg";
                productJson.addProperty("productImage", imagePath);

                // Get stock information
                Criteria c2 = s.createCriteria(Stock.class);
                c2.add(Restrictions.eq("product", product));
                c2.setMaxResults(1);
                List<Stock> stockList = c2.list();

                if (!stockList.isEmpty()) {
                    Stock stock = stockList.get(0);
                    int stockQty = stock.getQty();

                    // Check if stock is available (qty > 0)
                    if (stockQty > 0) {
                        productJson.addProperty("productPrice", stock.getPrice());
                        productJson.addProperty("productQty", stockQty);
                        productJson.addProperty("inStock", true);
                    }
                } else {
                    // No stock record found
                    productJson.addProperty("productPrice", 0.0);
                    productJson.addProperty("productQty", 0);
                    productJson.addProperty("inStock", false);
                }

                // Add this product to the product list
                productList.add(productJson);
            }

            // Set success status and add product list
            mainJsonObject.addProperty("status", true);
            mainJsonObject.add("products", productList);
            mainJsonObject.addProperty("message", "Products loaded successfully");
            
            for (Product product : products) {
                System.out.println(product.getProduct_id());
            }

        } catch (Exception e) {
            // Handle errors
            e.printStackTrace();
            mainJsonObject.addProperty("status", false);
            mainJsonObject.addProperty("message", "Error loading products: " + e.getMessage());

        } finally {
            // Close session
            if (s != null) {
                s.close();
            }
        }

        // Send JSON response
        PrintWriter out = response.getWriter();
        out.print(mainJsonObject.toString());
        out.flush();
    }

}
