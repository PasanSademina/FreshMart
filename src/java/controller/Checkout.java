/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.DeliveryType;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.OrderStatuses;
import hibernate.Orders;
import hibernate.Stock;
import hibernate.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import model.PayHere;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "Checkout", urlPatterns = {"/Checkout"})
public class Checkout extends HttpServlet {


    private static final int ORDER_PENDING = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        System.out.println("okcheck");
        Gson gson = new Gson();
        JsonObject requJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

        String firstname = requJsonObject.get("firstname").getAsString();
        String lastname = requJsonObject.get("lastname").getAsString();
        String email = requJsonObject.get("email").getAsString();
        String mobile = requJsonObject.get("mobile").getAsString();
        String addressLine = requJsonObject.get("address").getAsString();
        String state = requJsonObject.get("state").getAsString();
        String zipCode = requJsonObject.get("zipCode").getAsString();
        String cityId = requJsonObject.get("city").getAsString();
        String deliveryTypeId = requJsonObject.get("delivery").getAsString();
        double subtotal = requJsonObject.get("subtotal").getAsDouble();
        double total = requJsonObject.get("total").getAsDouble();

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        Transaction tr = s.beginTransaction();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        User user = (User) request.getSession().getAttribute("user");

        if (user != null) {
            try {
                // Get or create address
                Address userAddress = null;

                // Check if user has existing address
                Criteria c1 = s.createCriteria(Address.class);
                c1.add(Restrictions.eq("user", user));
                c1.addOrder(Order.desc("id"));

                if (!c1.list().isEmpty()) {
                    userAddress = (Address) c1.list().get(0);
                } else {
                    tr.rollback();
                    responseObject.addProperty("message", "Address not found. Please add an address first.");
                    response.setContentType("application/json");
                    response.getWriter().write(gson.toJson(responseObject));
                    return;
                }

                // Get delivery type
                DeliveryType deliveryType = null;
                if (!deliveryTypeId.isEmpty()) {
                    deliveryType = (DeliveryType) s.get(DeliveryType.class, Integer.parseInt(deliveryTypeId));
                }

                // Get order status
                OrderStatuses orderStatus = (OrderStatuses) s.get(OrderStatuses.class, ORDER_PENDING);

                // Check if cart is not empty
                Criteria cartCriteria = s.createCriteria(Cart.class);
                cartCriteria.add(Restrictions.eq("user", user));
                List<Cart> cartList = cartCriteria.list();

                if (cartList.isEmpty()) {
                    tr.rollback();
                    responseObject.addProperty("message", "Your cart is empty");
                } else {
                    // Process checkout preparation ONLY (no stock update or cart clearing yet)
                    prepareCheckout(s, tr, user, userAddress, deliveryType, subtotal, total, orderStatus, cartList, responseObject);
                }

            } catch (Exception e) {
                tr.rollback();
                responseObject.addProperty("message", "Checkout failed: " + e.getMessage());
                e.printStackTrace();
            } finally {
                if (s != null) {
                    s.close();
                }
            }
        } else {
            tr.rollback();
            responseObject.addProperty("message", "Session expired! Please log in again");
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

// This method only prepares the order and payment, doesn't update stock or clear cart
    private void prepareCheckout(Session s,
            Transaction tr,
            User user,
            Address address,
            DeliveryType deliveryType,
            Double subTotal,
            Double total,
            OrderStatuses orderStatus,
            List<Cart> cartList,
            JsonObject responseObject) {

        try {
            // First, validate stock availability for all items
            for (Cart cart : cartList) {
                Stock stock = cart.getStock();
                if (stock.getQty() < cart.getQuantity()) {
                    throw new RuntimeException("Insufficient stock for product: " + cart.getProduct().getProduct_name()
                            + ". Available: " + stock.getQty() + ", Required: " + cart.getQuantity());
                }
            }

            // Create order record but don't process stock updates or cart clearing yet
            Orders orders = new Orders();
            orders.setUser(user);
            orders.setAddress(address);
            orders.setOrderStatus(orderStatus);
            orders.setDeliveryType(deliveryType);
            orders.setSubtotal(subTotal);
            orders.setTotalamount(total);
            orders.setOrderdate(new Date());

            // Set delivery fee from delivery type
            if (deliveryType != null) {
                orders.setDeliveryfee(deliveryType.getDevFee());
            } else {
                orders.setDeliveryfee(0.0);
            }

            int orderId = (int) s.save(orders);

            String items = "";
            double calculatedAmount = 0;

            // Create order items but don't update stock yet
            for (Cart cart : cartList) {
                Stock stock = cart.getStock();
                double itemPrice = stock.getPrice();
                int itemQty = cart.getQuantity();
                double itemTotal = itemPrice * itemQty;

                calculatedAmount += itemTotal;

                // Create order item
                OrderItems orderItems = new OrderItems();
                orderItems.setOrders(orders);
                orderItems.setProduct(cart.getProduct());
                orderItems.setQty(itemQty);
                orderItems.setUnitprice(itemPrice);
                orderItems.setTotalprice(itemTotal);

                s.save(orderItems);

                // Build items list for payment
                items += cart.getProduct().getProduct_name() + " x " + itemQty + ", ";
            }

            // Add delivery fee to calculated amount
            if (deliveryType != null) {
                calculatedAmount += deliveryType.getDevFee();
            }

            // Commit transaction to save order (but stock and cart remain unchanged)
            tr.commit();

            // PayHere payment process
            String merchantID = "1226881"; // Replace with actual merchant ID
            String merchantSecret = "NjEzMDk5NTExMjcwMDQ2NzE1OTgzNzcxMzU1MjE3MzU2MTE4NTc="; // Replace with actual secret
            String orderID = "#000" + orderId;
            String currency = "LKR";
            String formattedAmount = new DecimalFormat("0.00").format(total);
            String merchantSecretMD5 = PayHere.generateMd5(merchantSecret);

            String hash = PayHere.generateMd5(merchantID + orderID + formattedAmount + currency + merchantSecretMD5);

            // Create PayHere JSON object
            JsonObject payHereJson = new JsonObject();
            payHereJson.addProperty("sandbox", true);
            payHereJson.addProperty("merchant_id", merchantID);
            payHereJson.addProperty("return_url", "");
            payHereJson.addProperty("cancel_url", "");
            payHereJson.addProperty("notify_url", "https://f7a620051a5e.ngrok-free.app/FreshMart/VerifyPayments");

            payHereJson.addProperty("order_id", orderID);
            payHereJson.addProperty("items", items.replaceAll(", $", ""));
            payHereJson.addProperty("amount", formattedAmount);
            payHereJson.addProperty("currency", currency);
            payHereJson.addProperty("hash", hash);

            // Customer details
            payHereJson.addProperty("first_name", user.getFirst_name());
            payHereJson.addProperty("last_name", user.getLast_name());
            payHereJson.addProperty("email", user.getEmail());
            payHereJson.addProperty("phone", user.getMobile());

            // Address details
            String fullAddress = address.getStreet_address() + address.getState() + address.getPostalCode();
            payHereJson.addProperty("address", fullAddress);
            payHereJson.addProperty("city", address.getCity().getName());
            payHereJson.addProperty("country", "Sri Lanka");

            // Success response
            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Checkout prepared successfully");
            responseObject.add("payhereJson", new Gson().toJsonTree(payHereJson));
            responseObject.addProperty("orderId", orderId);

        } catch (Exception e) {
            tr.rollback();
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Checkout preparation failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
