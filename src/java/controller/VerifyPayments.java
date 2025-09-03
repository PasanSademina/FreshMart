/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.OrderStatuses;
import hibernate.Orders;
import hibernate.Stock;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Dilhara
 */
@WebServlet(name = "VerifyPayments", urlPatterns = {"/VerifyPayments"})
public class VerifyPayments extends HttpServlet {

    private static final int ORDER_PAID = 2; // Assuming this is your "paid" order status ID
    private static final int ORDER_CANCELLED = 6; // Assuming this is your "cancelled" order status ID

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get PayHere notification parameters
        String merchantId = request.getParameter("merchant_id");
        String orderId = request.getParameter("order_id");
        String paymentId = request.getParameter("payment_id");
        String amount = request.getParameter("amount");
        String currency = request.getParameter("currency");
        String status = request.getParameter("status_code");
        String hash = request.getParameter("md5sig");

        System.out.println("Payment notification received:");
        System.out.println("Order ID: " + orderId);
        System.out.println("Status: " + status);
        System.out.println("Amount: " + amount);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();

        try {
           
            int orderIdInt = Integer.parseInt(orderId.replace("#000", ""));

            // Get the order
            Orders order = (Orders) s.get(Orders.class, orderIdInt);

            if (order != null) {
                if ("2".equals(status)) { // PayHere success status code
                    // Payment successful - now update stock and clear cart
                    processSuccessfulPayment(s, tr, order);

                    // Update order status to paid
                    OrderStatuses paidStatus = (OrderStatuses) s.get(OrderStatuses.class, ORDER_PAID);
                    order.setOrderStatus(paidStatus);
                    s.update(order);

                    tr.commit();
                    System.out.println("Payment processed successfully for order: " + orderIdInt);

                } else if ("0".equals(status) || "-1".equals(status) || "-2".equals(status)) {
                    // Payment failed or cancelled - optionally update order status
                    OrderStatuses cancelledStatus = (OrderStatuses) s.get(OrderStatuses.class, ORDER_CANCELLED);
                    order.setOrderStatus(cancelledStatus);
                    s.update(order);
                    tr.commit();
                    System.out.println("Payment cancelled/failed for order: " + orderIdInt);
                }
            } else {
                System.out.println("Order not found: " + orderIdInt);
                tr.rollback();
            }
            
        } catch (Exception e) {
            tr.rollback();
            e.printStackTrace();
            System.out.println("Error processing payment notification: " + e.getMessage());
        } finally {
            if (s != null) {
                s.close();
            }
        }

        // Send success response to PayHere
        response.setStatus(200);
        response.getWriter().write("OK");
    }

    private void processSuccessfulPayment(Session s, Transaction tr, Orders order) {
        try {
            // Get all order items for this order
            Criteria orderItemsCriteria = s.createCriteria(OrderItems.class);
            orderItemsCriteria.add(Restrictions.eq("orders", order));
            List<OrderItems> orderItemsList = orderItemsCriteria.list();

            // Update stock for each item
            for (OrderItems orderItem : orderItemsList) {
                // Find the stock for this product
                Criteria stockCriteria = s.createCriteria(Stock.class);
                stockCriteria.add(Restrictions.eq("product", orderItem.getProduct()));
                Stock stock = (Stock) stockCriteria.uniqueResult();

                if (stock != null) {
                    // Update stock quantity
                    int newQty = stock.getQty() - orderItem.getQty();
                    stock.setQty(newQty);
                    s.update(stock);
                    System.out.println("Updated stock for product: " + orderItem.getProduct().getProduct_name()
                            + " - New quantity: " + newQty);
                }
            }

            // Clear cart for this user
            Criteria cartCriteria = s.createCriteria(Cart.class);
            cartCriteria.add(Restrictions.eq("user", order.getUser()));
            List<Cart> cartList = cartCriteria.list();

            for (Cart cart : cartList) {
                s.delete(cart);
            }

            System.out.println("Cart cleared for user: " + order.getUser().getEmail());

        } catch (Exception e) {
            throw new RuntimeException("Error processing successful payment: " + e.getMessage(), e);
        }
    }

}
