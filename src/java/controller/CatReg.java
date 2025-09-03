/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Categories;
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

@WebServlet(name = "CatReg", urlPatterns = {"/CatReg"})
public class CatReg extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject cat = gson.fromJson(request.getReader(), JsonObject.class);

        String cat_name = cat.get("cat_name").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        if (cat_name.isEmpty()) {

            responseObject.addProperty("message", "Category name can not be empty ! ");

        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = s.createCriteria(Categories.class);
            criteria.add(Restrictions.eq("category_name", cat_name));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "Category already exists!!");
            } else {
                Categories c = new Categories();
                c.setCategory_name(cat_name);

                s.save(c);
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
