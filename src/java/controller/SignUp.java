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
import java.util.Date;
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
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author cnn
 */
@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject user = gson.fromJson(request.getReader(), JsonObject.class);
//       
        String firstName = user.get("first_name").getAsString();
        String lastName = user.get("last_name").getAsString();
        String mobile = user.get("mobile").getAsString();
        final String email = user.get("email").getAsString();
        String password = user.get("password").getAsString();

        System.out.println(firstName);
        System.out.println(lastName);
        System.out.println(mobile);
        System.out.println(email);
        System.out.println(password);
        //
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (firstName.isEmpty()) {

            responseObject.addProperty("message", "First Name can not be empty ! ");

        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Last Name can not be empty ! ");
        } else if (email.isEmpty()) {
            responseObject.addProperty("message", "Email can not be empty!");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please enter a valid email ! ");
        } else if (!Util.isSriLankanMobileValid(mobile)) {
            responseObject.addProperty("message", "mobile Number can not be empty!");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "password can not be empty!");
        } else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("message", "Password must contain a-A * 123");
        } else {
            //hibernate save
            Session s = HibernateUtil.getSessionFactory().openSession();

            Criteria criteria = s.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            if (!criteria.list().isEmpty()) {

                responseObject.addProperty("message", "User with this Email already exists!!");

            } else {

                User u = new User();

                u.setFirst_name(firstName);
                u.setLast_name(lastName);
                u.setMobile(mobile);
                u.setEmail(email);
                u.setPassword(password);

                //genrate verification code
                final String verificationCode = Util.genarateCode();
                u.setVerification(verificationCode);
                u.setCreated_at(new Date());

                s.save(u);
                s.beginTransaction().commit();

                //send email
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        Mail.sendMail(email, "Fresh Mart - Verification", "<h1>" + verificationCode + "</h1>");
                    }
                }).start();
                //create session
                HttpSession ses = request.getSession();
                ses.setAttribute("email", email);

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Registration Success.Please check your email");

            }

            s.close();
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }

}
