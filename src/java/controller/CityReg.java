/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.City;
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

/**
 *
 * @author cnn
 */
@WebServlet(name = "CityReg", urlPatterns = {"/CityReg"})
public class CityReg extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject brand = gson.fromJson(request.getReader(), JsonObject.class);

        String city_name = brand.get("city_name").getAsString();
        System.out.println(city_name);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        if (city_name.isEmpty()) {

            responseObject.addProperty("message", "City name can not be empty ! ");

        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = s.createCriteria(City.class);
            criteria.add(Restrictions.eq("name", city_name));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "City already exists!!");

            } else {
                City c = new City();
                c.setName(city_name);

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
