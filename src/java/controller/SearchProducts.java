/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Stock;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.ProjectionList;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "SearchProducts", urlPatterns = {"/SearchProducts"})
public class SearchProducts extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Gson gson = new Gson();
        JsonObject jsonResponse = new JsonObject();

        try {
            // Read JSON from request body
            StringBuilder jsonBuffer = new StringBuilder();
            String line;

            try (BufferedReader reader = request.getReader()) {
                while ((line = reader.readLine()) != null) {
                    jsonBuffer.append(line);
                }
            }

            String jsonString = jsonBuffer.toString();
            System.out.println("Received filter data: " + jsonString);

            if (jsonString != null && !jsonString.trim().isEmpty()) {
                // Parse the filter JSON
                JsonObject filterData = gson.fromJson(jsonString, JsonObject.class);

                // Extract filter arrays
                List<Integer> brandIds = new ArrayList<>();
                List<Integer> categoryIds = new ArrayList<>();
                List<Integer> typeIds = new ArrayList<>();

                // Extract brand filters
                if (filterData.has("brandFilters") && filterData.get("brandFilters").isJsonObject()) {
                    JsonObject brandFilters = filterData.getAsJsonObject("brandFilters");
                    if (brandFilters.has("brandIds") && brandFilters.get("brandIds").isJsonArray()) {
                        JsonArray brandArray = brandFilters.getAsJsonArray("brandIds");
                        for (JsonElement element : brandArray) {
                            try {
                                brandIds.add(Integer.parseInt(element.getAsString()));
                            } catch (NumberFormatException e) {
                                System.err.println("Invalid brand ID: " + element.getAsString());
                            }
                        }
                    }
                }

                if (filterData.has("categoryFilters") && filterData.get("categoryFilters").isJsonObject()) {
                    JsonObject categoryFilters = filterData.getAsJsonObject("categoryFilters");
                    if (categoryFilters.has("categoryIds") && categoryFilters.get("categoryIds").isJsonArray()) {
                        JsonArray categoryArray = categoryFilters.getAsJsonArray("categoryIds");
                        for (JsonElement element : categoryArray) {
                            try {
                                categoryIds.add(Integer.parseInt(element.getAsString()));
                            } catch (NumberFormatException e) {
                                System.err.println("Invalid category ID: " + element.getAsString());
                            }
                        }
                    }
                }

                // Extract type filters
                if (filterData.has("typeFilters") && filterData.get("typeFilters").isJsonObject()) {
                    JsonObject typeFilters = filterData.getAsJsonObject("typeFilters");
                    if (typeFilters.has("typeIds") && typeFilters.get("typeIds").isJsonArray()) {
                        JsonArray typeArray = typeFilters.getAsJsonArray("typeIds");
                        for (JsonElement element : typeArray) {
                            try {
                                typeIds.add(Integer.parseInt(element.getAsString()));
                            } catch (NumberFormatException e) {
                                System.err.println("Invalid type ID: " + element.getAsString());
                            }
                        }
                    }
                }

                System.out.println("Brand IDs: " + brandIds);
                System.out.println("Category IDs: " + categoryIds);
                System.out.println("Type IDs: " + typeIds);

                Session session = HibernateUtil.getSessionFactory().openSession();

                try {

                    Criteria criteria = session.createCriteria(Stock.class, "stock");

                    // Join with Product
                    criteria.createAlias("stock.product", "product");

                    // Join with Brand
                    criteria.createAlias("product.brand", "brand");

                    // Join with Categories
                    criteria.createAlias("product.categories", "category");

                    // Join with Type
                    criteria.createAlias("product.type", "type");

                    // Add brand filter if provided
                    if (!brandIds.isEmpty()) {
                        criteria.add(Restrictions.in("brand.brand_id", brandIds));
                    }

                    // Add category filter if provided
                    if (!categoryIds.isEmpty()) {
                        criteria.add(Restrictions.in("category.category_id", categoryIds));
                    } 
                    // Add type filter if provided
                    if (!typeIds.isEmpty()) {
                        criteria.add(Restrictions.in("type.id", typeIds));
                    } 

                    // Add stock availability filter
                    criteria.add(Restrictions.gt("stock.qty", 0));

                    // Set projection to get specific fields
                    ProjectionList projectionList = Projections.projectionList();
                    projectionList.add(Projections.property("product.product_id"), "productId");
                    projectionList.add(Projections.property("product.product_name"), "productName");
                    projectionList.add(Projections.property("stock.price"), "price");
                    projectionList.add(Projections.property("product.description"), "description");
                    projectionList.add(Projections.property("brand.brand_id"), "brandId");
                    projectionList.add(Projections.property("brand.brand_name"), "brandName");
                    projectionList.add(Projections.property("category.category_id"), "categoryId");
                    projectionList.add(Projections.property("category.category_name"), "categoryName");
                    projectionList.add(Projections.property("type.id"), "typeId");
                    projectionList.add(Projections.property("type.name"), "typeName");
                    projectionList.add(Projections.property("stock.stockId"), "stockId");
                    projectionList.add(Projections.property("stock.qty"), "qty");
                    projectionList.add(Projections.property("stock.mfd"), "mfd");
                    projectionList.add(Projections.property("stock.exp"), "exp");

                    criteria.setProjection(projectionList);

                    // Add ordering
                    criteria.addOrder(Order.asc("product.product_name"));

                    // Execute query
                    List<Object[]> results = criteria.list();

                    if (results != null && !results.isEmpty()) {
                        // Build response JSON
                        JsonArray productsArray = new JsonArray();

                        for (Object[] row : results) {
                            JsonObject productObj = new JsonObject();

                            // Basic product info
                            if (row[0] != null) {
                                productObj.addProperty("productId", (Integer) row[0]);
                            }
                            if (row[1] != null) {
                                productObj.addProperty("productName", (String) row[1]);
                            }
                            if (row[2] != null) {
                                productObj.addProperty("price", (Double) row[2]);
                            }
                            if (row[3] != null) {
                                productObj.addProperty("description", (String) row[3]);
                            }

                            // Brand info
                            JsonObject brandObj = new JsonObject();
                            if (row[4] != null) {
                                brandObj.addProperty("brand_id", (Integer) row[4]);
                            }
                            if (row[5] != null) {
                                brandObj.addProperty("brand_name", (String) row[5]);
                            }
                            productObj.add("brand", brandObj);

                            // Category info
                            JsonObject categoryObj = new JsonObject();
                            if (row[6] != null) {
                                categoryObj.addProperty("category_id", (Integer) row[6]);
                            }
                            if (row[7] != null) {
                                categoryObj.addProperty("category_name", (String) row[7]);
                            }
                            productObj.add("categories", categoryObj);

                            // Type info
                            JsonObject typeObj = new JsonObject();
                            if (row[8] != null) {
                                typeObj.addProperty("id", (Integer) row[8]);
                            }
                            if (row[9] != null) {
                                typeObj.addProperty("name", (String) row[9]);
                            }
                            productObj.add("type", typeObj);

                            // Stock info
                            JsonObject stockObj = new JsonObject();
                            if (row[10] != null) {
                                stockObj.addProperty("stockId", (Integer) row[10]);
                            }
                            if (row[11] != null) {
                                stockObj.addProperty("qty", (Integer) row[11]);
                            }
                            if (row[12] != null) {
                                stockObj.addProperty("mfd", row[12].toString());
                            }
                            if (row[13] != null) {
                                stockObj.addProperty("exp", row[13].toString());
                            }
                            productObj.add("stock", stockObj);

                            productsArray.add(productObj);
                        }

                        // Build successful response
                        jsonResponse.addProperty("status", true);
                        jsonResponse.addProperty("message", "Products found successfully");
                        jsonResponse.add("products", productsArray);
                        jsonResponse.addProperty("totalCount", results.size());

                        // Add applied filters info
                        JsonObject appliedFiltersObj = new JsonObject();
                        appliedFiltersObj.add("brandIds", gson.toJsonTree(brandIds));
                        appliedFiltersObj.add("categoryIds", gson.toJsonTree(categoryIds));
                        appliedFiltersObj.add("typeIds", gson.toJsonTree(typeIds));
                        jsonResponse.add("appliedFilters", appliedFiltersObj);

                        System.out.println("Found " + results.size() + " products");

                    } else {
                        // No products found
                        jsonResponse.addProperty("status", true);
                        jsonResponse.addProperty("message", "No products found matching the filters");
                        jsonResponse.add("products", new JsonArray());
                        jsonResponse.addProperty("totalCount", 0);

                        JsonObject appliedFiltersObj = new JsonObject();
                        appliedFiltersObj.add("brandIds", gson.toJsonTree(brandIds));
                        appliedFiltersObj.add("categoryIds", gson.toJsonTree(categoryIds));
                        appliedFiltersObj.add("typeIds", gson.toJsonTree(typeIds));
                        jsonResponse.add("appliedFilters", appliedFiltersObj);

                        System.out.println("No products found with applied filters");
                    }

                } catch (HibernateException he) {
                    he.printStackTrace();
                    jsonResponse.addProperty("status", false);
                    jsonResponse.addProperty("message", "Database error: " + he.getMessage());
                    jsonResponse.add("products", new JsonArray());
                    jsonResponse.addProperty("totalCount", 0);

                } catch (Exception e) {
                    e.printStackTrace();
                    jsonResponse.addProperty("status", false);
                    jsonResponse.addProperty("message", "Unexpected error: " + e.getMessage());
                    jsonResponse.add("products", new JsonArray());
                    jsonResponse.addProperty("totalCount", 0);

                } finally {
                    if (session != null && session.isOpen()) {
                        session.close();
                    }
                }

            } else {
                // Empty or null request body
                jsonResponse.addProperty("status", false);
                jsonResponse.addProperty("message", "Empty request body");
                jsonResponse.add("products", new JsonArray());
                jsonResponse.addProperty("totalCount", 0);
            }

        } catch (JsonSyntaxException jse) {
            jse.printStackTrace();
            jsonResponse.addProperty("status", false);
            jsonResponse.addProperty("message", "Invalid JSON format: " + jse.getMessage());
            jsonResponse.add("products", new JsonArray());
            jsonResponse.addProperty("totalCount", 0);

        } catch (IOException ioe) {
            ioe.printStackTrace();
            jsonResponse.addProperty("status", false);
            jsonResponse.addProperty("message", "Error reading request: " + ioe.getMessage());
            jsonResponse.add("products", new JsonArray());
            jsonResponse.addProperty("totalCount", 0);

        } catch (Exception e) {
            e.printStackTrace();
            jsonResponse.addProperty("status", false);
            jsonResponse.addProperty("message", "Error processing request: " + e.getMessage());
            jsonResponse.add("products", new JsonArray());
            jsonResponse.addProperty("totalCount", 0);
        }

        // Send response
        try (PrintWriter out = response.getWriter()) {
            out.print(jsonResponse.toString());
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
