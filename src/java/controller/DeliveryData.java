/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import hibernate.City;
import hibernate.DeliveryType;
import hibernate.HibernateUtil;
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


@WebServlet(name = "DeliveryData", urlPatterns = {"/DeliveryData"})
public class DeliveryData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        System.out.println("ok");
       // JsonObject responseObject = new JsonObject();     
        Session s = HibernateUtil.getSessionFactory().openSession();
        
        Criteria d = s.createCriteria(DeliveryType.class);
        List<DeliveryType> DeliList = d.list();
        
        Gson gson = new Gson();
        String toJson = gson.toJson(DeliList);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();
    }

}
