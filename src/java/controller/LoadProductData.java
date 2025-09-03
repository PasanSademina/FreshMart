/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Categories;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Stock;
import hibernate.Type;
import hibernate.Units;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Session;

@WebServlet(name = "LoadProductData", urlPatterns = {"/LoadProductData"})
public class LoadProductData extends HttpServlet {

   @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        //System.out.println("ok ");
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Session s = HibernateUtil.getSessionFactory().openSession();

    
        Criteria c1 = s.createCriteria(Brand.class);
        List<Brand> brandList = c1.list();

//        for (Brand brand : brandList) {
//            System.out.println(brandList);
//        }
      
     
        Criteria c2 = s.createCriteria(Categories.class);
        List<Categories> categoriesList = c2.list();

        
        Criteria c3 = s.createCriteria(Type.class);
        List<Type> typeList = c3.list();

        Criteria c4 = s.createCriteria(City.class);
        List<City> cityList = c4.list();
        
        Criteria c5 = s.createCriteria(Units.class);
        List<Units> unitList = c5.list();
        
        Criteria c6 = s.createCriteria(Product.class);
        List<Product> prductList = c6.list();
        
        
        
//        for (City city : cityList) {
//            System.out.println(city);
//        }
        Gson gson = new Gson();

        responseObject.addProperty("status", true);

        responseObject.add("brandList", gson.toJsonTree(brandList));
        responseObject.add("typeList", gson.toJsonTree(typeList));
        responseObject.add("categoriesList", gson.toJsonTree(categoriesList));
        responseObject.add("cityList", gson.toJsonTree(cityList));
        responseObject.add("unitList", gson.toJsonTree(unitList));
        responseObject.add("prductList", gson.toJsonTree(prductList));

        response.setContentType("application/java");
        response.getWriter().write(gson.toJson(responseObject));

    }

}
