/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Stock;
import hibernate.Units;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.crypto.Data;
import org.hibernate.Session;

@MultipartConfig
@WebServlet(name = "SaveStock", urlPatterns = {"/SaveStock"})
public class SaveStock extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        JsonObject responJsonObject = new JsonObject();
        responJsonObject.addProperty("status", false);

        String pId = request.getParameter("pId");
        String mfd = request.getParameter("mfd");
        String exp = request.getParameter("exp");
        String price = request.getParameter("price");
        String qty = request.getParameter("qty");
        String SUnit = request.getParameter("SUnit");

        // Validate null or empty
        if (pId == null || pId.isEmpty()
                || mfd == null || mfd.isEmpty()
                || exp == null || exp.isEmpty()
                || price == null || price.isEmpty()
                || qty == null || qty.isEmpty()
                || SUnit == null || SUnit.isEmpty()) {

            responJsonObject.addProperty("message", "All fields are required.");
            response.getWriter().print(responJsonObject.toString());
            return;
        }

       Session s = HibernateUtil.getSessionFactory().openSession();
            // Parse numbers safely
            int productId;
            int unitId;
            int quantity;
            double unitPrice;

            try {
                productId = Integer.parseInt(pId);
                unitId = Integer.parseInt(SUnit);
                quantity = Integer.parseInt(qty);
                unitPrice = Double.parseDouble(price);
            } catch (NumberFormatException e) {
                responJsonObject.addProperty("message", "Invalid number format in price, quantity, or IDs.");
                response.getWriter().print(responJsonObject.toString());
                return;
            }

            // Date parsing
            SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
            Date mfdDate;
            Date expDate;

            try {
                mfdDate = sf.parse(mfd);
                expDate = sf.parse(exp);
            } catch (ParseException e) {
                responJsonObject.addProperty("message", "Invalid date format. Use yyyy-MM-dd.");
                response.getWriter().print(responJsonObject.toString());
                return;
            }

            // Check date logic
            if (expDate.before(mfdDate)) {
                responJsonObject.addProperty("message", "Expiry date cannot be before manufactured date.");
                response.getWriter().print(responJsonObject.toString());
                return;
            }

            // Check DB entities
            Units unit = (Units) s.get(Units.class, unitId);
            Product product = (Product) s.get(Product.class, productId);

            if (unit == null || product == null) {
                responJsonObject.addProperty("message", "Product or Unit not found in database.");
                response.getWriter().print(responJsonObject.toString());
                return;
            }

            // All validated — Save to DB
            Stock stock = new Stock();
            stock.setProduct(product);
            stock.setUnits(unit);
            stock.setQty(quantity);
            stock.setPrice(unitPrice);
            stock.setMfd(mfdDate);
            stock.setExp(expDate);

            s.beginTransaction();
            s.save(stock);
            s.getTransaction().commit();

            responJsonObject.addProperty("status", true);
            responJsonObject.addProperty("message", "Stock saved successfully.");
        

        response.getWriter().print(responJsonObject.toString());
    }

}
