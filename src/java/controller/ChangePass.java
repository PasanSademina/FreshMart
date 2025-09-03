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
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "ChangePass", urlPatterns = {"/ChangePass"})
public class ChangePass extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Gson gson = new Gson();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        HttpSession ses = request.getSession();

        if (ses.getAttribute("email") == null) {
            responseObject.addProperty("message", "Email Not Found");
        } else {

            String email = ses.getAttribute("email").toString();
            JsonObject userCode = gson.fromJson(request.getReader(), JsonObject.class);
            String verificationCode = userCode.get("code").getAsString();
            String pass = userCode.get("newPass").getAsString();

            if (pass.isEmpty()) {
                responseObject.addProperty("message", "Password cannot be empty!");
            } else if (pass.length() < 8) {
                responseObject.addProperty("message", "Password must be at least 8 characters!");
            } else if (!pass.matches(".*[0-9].*")) {
                responseObject.addProperty("message", "Password must contain at least one number!");
            } else if (!pass.matches(".*[a-zA-Z].*")) {
                responseObject.addProperty("message", "Password must contain at least one letter!");
            } else {

                Session s = HibernateUtil.getSessionFactory().openSession();

                Criteria c1 = s.createCriteria(User.class);

                Criterion crt1 = Restrictions.eq("email", email);
                Criterion crt2 = Restrictions.eq("ForgetPassCode", verificationCode);

                c1.add(crt1);
                c1.add(crt2);

                if (c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Invalid Verification Code");
                } else {

                    User user = (User) c1.list().get(0);

                    user.setPassword(pass);
                    user.setForgetPassCode(" ");

                    s.update(user);
                    s.beginTransaction().commit();
                    s.close();

                    ses.setAttribute("user", user);

                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Verification Successs !");

                }
            }

        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }

}
