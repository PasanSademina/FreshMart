/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Stock;
import hibernate.Type;
import hibernate.Units;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Session;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "LoadSingleProduct", urlPatterns = {"/LoadSingleProduct"})
public class LoadSingleProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);

        String productId = request.getParameter("id");

        try {
            if (productId == null || productId.trim().isEmpty()) {
                responseObject.addProperty("message", "Product ID is required");
                response.setContentType("application/json");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }

            int id = Integer.parseInt(productId);
            Session session = HibernateUtil.getSessionFactory().openSession();

            try {
                Product product = (Product) session.get(Product.class, id);

                if (product == null) {
                    responseObject.addProperty("message", "Product not found");
                } else {
                    Criteria stockCriteria = session.createCriteria(Stock.class);
                    stockCriteria.add(Restrictions.eq("product", product));
                    List<Stock> stockList = stockCriteria.list();

                    JsonArray productDataList = new JsonArray();

                    if (stockList.isEmpty()) {
                        JsonObject productData = new JsonObject();
                        productData.addProperty("productName", product.getProduct_name());
                        productData.addProperty("productId", productId);
                        productData.addProperty("description", product.getDescription());

                        productData.addProperty("categoryName", product.getCategories() != null ? product.getCategories().getCategory_name() : "N/A");
                        productData.addProperty("brandName", product.getBrand() != null ? product.getBrand().getBrand_name() : "N/A");
                        productData.addProperty("typeName", product.getType() != null ? product.getType().getName() : "N/A");

                        productData.addProperty("stockQty", 0);
                        productData.addProperty("price", 00.00);
                        productData.addProperty("mfd", "N/A");
                        productData.addProperty("exp", "N/A");

                        productDataList.add(productData);
                    } else {
                        for (Stock stock : stockList) {
                            JsonObject productData = new JsonObject();
                            productData.addProperty("productName", product.getProduct_name());
                            productData.addProperty("productI", product.getProduct_id());
                            productData.addProperty("description", product.getDescription());

                            productData.addProperty("categoryName", product.getCategories() != null ? product.getCategories().getCategory_name() : "N/A");
                            productData.addProperty("brandName", product.getBrand() != null ? product.getBrand().getBrand_name() : "N/A");
                            productData.addProperty("typeName", product.getType() != null ? product.getType().getName() : "N/A");
                            

                            
                            productData.addProperty("unitName", stock.getUnits() != null ? stock.getUnits().getName() : "N/A");
                            
                            productData.addProperty("stockQty", stock.getQty());
                            productData.addProperty("price", stock.getPrice());

                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                            productData.addProperty("mfd", dateFormat.format(stock.getMfd()));
                            productData.addProperty("exp", dateFormat.format(stock.getExp()));

                            productDataList.add(productData);
                        }
                    }

                    
                    JsonArray similarProductList = new JsonArray();

                    if (product.getType() != null) {
                        Criteria similarCriteria = session.createCriteria(Product.class);
                        similarCriteria.add(Restrictions.eq("type", product.getType()));
                        similarCriteria.add(Restrictions.ne("product_id", id)); // exclude current product

                        List<Product> similarProducts = similarCriteria.list();

                        for (Product simProduct : similarProducts) {
                            JsonObject simData = new JsonObject();
                            simData.addProperty("productId", simProduct.getProduct_id());
                            simData.addProperty("productName", simProduct.getProduct_name());

                            // Load image path: assuming product-images/{id}/1.jpg
                            String imagePath = "product-images/" + simProduct.getProduct_id() + "/1.jpg";
                            simData.addProperty("image", imagePath);

                            // Get price from stock (first available stock record)
                            Criteria priceCriteria = session.createCriteria(Stock.class);
                            priceCriteria.add(Restrictions.eq("product", simProduct));
                            priceCriteria.setMaxResults(1);
                            List<Stock> simStockList = priceCriteria.list();

                            if (!simStockList.isEmpty()) {
                                simData.addProperty("price", simStockList.get(0).getPrice());
                            } else {
                                simData.addProperty("price", 0.00);
                            }

                            similarProductList.add(simData);
                        }
                    }

                    responseObject.addProperty("status", Boolean.TRUE);
                    responseObject.addProperty("message", "Product data retrieved successfully");
                    responseObject.add("data", gson.toJsonTree(productDataList));
                    responseObject.add("similarProducts", gson.toJsonTree(similarProductList));
                }

            } catch (Exception e) {
                e.printStackTrace();
                responseObject.addProperty("message", "Error retrieving product data: " + e.getMessage());
            } finally {
                session.close();
            }

        } catch (NumberFormatException e) {
            responseObject.addProperty("message", "Invalid product ID format");
        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("message", "Server error: " + e.getMessage());
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(gson.toJson(responseObject));
    }

}
