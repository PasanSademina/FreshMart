/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Mail;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "Fogetpass", urlPatterns = {"/Fogetpass"})
public class Fogetpass extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject user = gson.fromJson(request.getReader(), JsonObject.class);
        String email = user.get("email").getAsString();
        System.out.println(email);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (email.isEmpty()) {
            responseObject.addProperty("message", "Email can not be empty!");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please enter a valid email!");
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            Criteria criteria = s.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            if (!criteria.list().isEmpty()) {
                User existingUser = (User) criteria.list().get(0);
                final String verificationCode = Util.genarateCode();
                existingUser.setForgetPassCode(verificationCode);

                new Thread(() -> {
                    Mail.sendMail(email, "Fresh Mart Forget Password Code", "<h1>" + verificationCode + "</h1>");
                }).start();

                HttpSession ses = request.getSession();
                ses.setAttribute("email", email);

                s.beginTransaction();
                s.update(existingUser);
                s.getTransaction().commit();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Verification code sent to your email.");
            } else {
                responseObject.addProperty("message", "No user found with this email!");
            }
            s.close();
        }

        response.setContentType("application/json");
        response.getWriter().write(responseObject.toString());
    }
}
