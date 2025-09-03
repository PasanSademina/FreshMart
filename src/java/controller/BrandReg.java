/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.HibernateUtil;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;


@WebServlet(name = "BrandReg", urlPatterns = {"/BrandReg"})
public class BrandReg extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject brand = gson.fromJson(request.getReader(), JsonObject.class);
        
         String brand_name = brand.get("brand_name").getAsString();
         
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
         if (brand_name.isEmpty()) {

            responseObject.addProperty("message", "Brand name can not be empty ! ");

        }else{
             Session s = HibernateUtil.getSessionFactory().openSession();
             
             Criteria criteria = s.createCriteria(Brand.class);
             criteria.add(Restrictions.eq("brand_name", brand_name));
             
             if (!criteria.list().isEmpty()) {
                 responseObject.addProperty("message", "Brand already exists!!");
             }else{
                 Brand b = new Brand();
                 b.setBrand_name(brand_name);
                 
                s.save(b);
                s.beginTransaction().commit();
                 
                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Registration Success.");
                
                 
             }
             s.close();
         
         }
         
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
       
    }

   
}
