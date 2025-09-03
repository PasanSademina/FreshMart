/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.OrderStatuses;
import hibernate.Orders;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;

/**
 *
 * @author cnn
 */
@WebServlet(name = "loadOrderData", urlPatterns = {"/loadOrderData"})
public class loadOrderData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        JsonObject resJsonObject = new JsonObject();
        resJsonObject.addProperty("status", false);
        Session s = HibernateUtil.getSessionFactory().openSession();
        
        Criteria c1 = s.createCriteria(Orders.class);
        List<Orders> orderList = c1.list();
        
        for (Orders orders : orderList) {
            orders.getUser().setPassword(null);
            orders.getUser().setForgetPassCode(null);
            orders.getUser().setVerification(null);
            orders.getUser().setCreated_at(null);
        }
        
        
        Criteria c2 = s.createCriteria(OrderStatuses.class);
        List<OrderStatuses> orderStatuses = c2.list();
        
        Criteria c3 = s.createCriteria(OrderItems.class);
        List<OrderItems> orderItems = c3.list();
        
        Gson gson = new Gson();
        resJsonObject.addProperty("status", true);
        
        resJsonObject.add("orderList", gson.toJsonTree(orderList));
        resJsonObject.add("orderStatuses", gson.toJsonTree(orderStatuses));
        resJsonObject.add("orderItems", gson.toJsonTree(orderItems));
        
        response.setContentType("application/java");
        response.getWriter().write(gson.toJson(resJsonObject));
        
    }

}
