/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "LoadCardData", urlPatterns = {"/LoadCardData"})
public class LoadCardData extends HttpServlet {

    
@Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession ses = request.getSession();

        if (ses != null && ses.getAttribute("user") != null) {
            User user = (User) ses.getAttribute("user");
            JsonObject responsJsonObject = new JsonObject();

            responsJsonObject.addProperty("firstName", user.getFirst_name());
            responsJsonObject.addProperty("lastName", user.getLast_name());
            responsJsonObject.addProperty("mobile", user.getMobile());
            responsJsonObject.addProperty("email", user.getEmail());

            String since = new SimpleDateFormat("MMM yyyy").format(user.getCreated_at());
            responsJsonObject.addProperty("since", since);

            Gson gson = new Gson();
            Session s = HibernateUtil.getSessionFactory().openSession();
            Criteria c = s.createCriteria(Address.class);
            c.add(Restrictions.eq("user", user));

            if (!c.list().isEmpty()) {
                List<Address> addressList = c.list();
                responsJsonObject.add("addressList", gson.toJsonTree(addressList));
            }

            String toJson = gson.toJson(responsJsonObject);
            response.setContentType("application/json");
            response.getWriter().write(toJson);
        }else{
            
        response.sendRedirect(request.getContextPath() + "user-login.html");
        
        }

    }
    
}
