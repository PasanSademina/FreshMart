package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Categories;

import hibernate.HibernateUtil;

import hibernate.Product;

import hibernate.Type;
import hibernate.User;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Util;
import org.hibernate.Session;

@MultipartConfig
@WebServlet(name = "SaveProduct", urlPatterns = {"/SaveProduct"})
public class SaveProduct extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String brand_id = request.getParameter("brand_id");
        String category_id = request.getParameter("category_id");
        String type_id = request.getParameter("type_id");
        String description = request.getParameter("description");
        String product_name = request.getParameter("product_name");

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", Boolean.FALSE);

        Gson gson = new Gson();
        response.setContentType("application/json");

        
        if (brand_id == null || brand_id.trim().isEmpty()) {
            responseObject.addProperty("message", "Please Select Brand");
            response.getWriter().write(gson.toJson(responseObject));
            return;
        }
        if (category_id == null || category_id.trim().isEmpty()) {
            responseObject.addProperty("message", "Please Select Category");
            response.getWriter().write(gson.toJson(responseObject));
            return;
        }
        if (type_id == null || type_id.trim().isEmpty()) {
            responseObject.addProperty("message", "Please Select Type");
            response.getWriter().write(gson.toJson(responseObject));
            return;
        }
        if (description == null || description.trim().isEmpty()) {
            responseObject.addProperty("message", "Please Add Description");
            response.getWriter().write(gson.toJson(responseObject));
            return;
        }
        if (product_name == null || product_name.trim().isEmpty()) {
            responseObject.addProperty("message", "Please Add Product name");
            response.getWriter().write(gson.toJson(responseObject));
            return;
        }

        
        Part[] imageParts = new Part[5];
        for (int i = 0; i < 5; i++) {
            imageParts[i] = request.getPart("image" + (i + 1));
            if (imageParts[i] == null || imageParts[i].getSize() == 0) {
                responseObject.addProperty("message", "Image " + (i + 1) + " is required");
                response.getWriter().write(gson.toJson(responseObject));
                return;
            }
        }

       
        Session s = HibernateUtil.getSessionFactory().openSession();
        Brand brand = (Brand) s.load(Brand.class, Integer.parseInt(brand_id));
        Categories cat = (Categories) s.load(Categories.class, Integer.parseInt(category_id));
        Type type = (Type) s.load(Type.class, Integer.parseInt(type_id));
        Product product = new Product();
        product.setBrand(brand);
        product.setType(type);
        product.setDescription(description);
        product.setCategories(cat);
        product.setProduct_name(product_name);
        int pid = (int) s.save(product);
        s.beginTransaction().commit();
        s.close();

        
        String appPath = getServletContext().getRealPath("");
        String newPath = appPath.replace("build\\web", "web\\product-images");
        File productFolder = new File(newPath, String.valueOf(pid));
        productFolder.mkdir();

        for (int i = 0; i < 5; i++) {
            File file = new File(productFolder, (i + 1) + ".jpg");
            Files.copy(imageParts[i].getInputStream(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
       
        responseObject.addProperty("status", true);
        response.getWriter().write(gson.toJson(responseObject));
    }

}
