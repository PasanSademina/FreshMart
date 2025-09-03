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
@WebServlet(name = "loadAdvanceProductData", urlPatterns = {"/loadAdvanceProductData"})
public class loadAdvanceProductData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        Session s = HibernateUtil.getSessionFactory().openSession();
    
        Criteria c1 = s.createCriteria(Brand.class);
        List<Brand> brandList = c1.list();
     
        Criteria c2 = s.createCriteria(Categories.class);
        List<Categories> categoryList = c2.list();
       
        Criteria c3 = s.createCriteria(Type.class);
        List<Type> typeList = c3.list();

        Criteria c4 = s.createCriteria(City.class);
        List<City> cityList = c4.list();
        
        Criteria c5 = s.createCriteria(Units.class);
        List<Units> unitList = c5.list();
        
        Criteria c6 = s.createCriteria(Product.class);
        List<Product> prductList = c6.list();
        
        Criteria c7 = s.createCriteria(Stock.class);
        List<Stock> stockList = c7.list();

        Gson gson = new Gson();
        responseObject.addProperty("status", true);

        responseObject.add("brandList", gson.toJsonTree(brandList));
        responseObject.add("typeList", gson.toJsonTree(typeList));
        responseObject.add("categoryList", gson.toJsonTree(categoryList));
        responseObject.add("cityList", gson.toJsonTree(cityList));
        responseObject.add("unitList", gson.toJsonTree(unitList));
        responseObject.add("prductList", gson.toJsonTree(prductList));
        responseObject.add("stockList", gson.toJsonTree(stockList));
        
        
        response.setContentType("application/java");
        response.getWriter().write(gson.toJson(responseObject));
    }
}
