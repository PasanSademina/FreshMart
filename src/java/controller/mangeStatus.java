/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderStatuses;
import hibernate.Orders;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "mangeStatus", urlPatterns = {"/mangeStatus"})
public class mangeStatus extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        Gson gson = new Gson();
        JsonObject order = gson.fromJson(request.getReader(), JsonObject.class);
        
        String orderIdStr = order.get("order").getAsString();
        String statusIdStr = order.get("updatadetState").getAsString();

        JsonObject respJsonObject = new JsonObject();
        respJsonObject.addProperty("status", Boolean.FALSE);

        Session session = null;
        Transaction transaction = null;

        try {
            if (Util.isInteger(orderIdStr) && Util.isInteger(statusIdStr)) {
                Integer orderId = Integer.parseInt(orderIdStr);
                Integer statusId = Integer.parseInt(statusIdStr);

                session = HibernateUtil.getSessionFactory().openSession();
                transaction = session.beginTransaction();

                OrderStatuses orderStatus = (OrderStatuses) session.get(OrderStatuses.class, statusId);

                if (orderStatus != null) {
                    Criteria orderCriteria = session.createCriteria(Orders.class);
                    orderCriteria.add(Restrictions.eq("orderid", orderId));
                    List<Orders> ordersList = orderCriteria.list();

                    if (!ordersList.isEmpty()) {

                        Orders order1 = ordersList.get(0);
                        order1.setOrderStatus(orderStatus);

                        session.saveOrUpdate(order1);

                        transaction.commit();

                        respJsonObject.addProperty("status", Boolean.TRUE);
                        respJsonObject.addProperty("message", "Order status updated successfully");

                    } else {

                        respJsonObject.addProperty("message", "Order not found");
                    }
                } else {

                    respJsonObject.addProperty("message", "Order status not found");
                }
            } else {

                respJsonObject.addProperty("message", "Invalid ID format");
            }
        } catch (NumberFormatException e) {

            respJsonObject.addProperty("message", "Invalid ID format");
            if (transaction != null) {
                transaction.rollback();
            }
        } catch (Exception e) {

            e.printStackTrace();
            respJsonObject.addProperty("message", "Error updating order status");
            if (transaction != null) {
                transaction.rollback();
            }
        } finally {
            if (session != null) {
                session.close();
            }
        }
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(respJsonObject.toString());
    }

}
