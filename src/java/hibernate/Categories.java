/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hibernate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "categories")
public class Categories {

    
    public int getCategory_id() {
        return category_id;
    }

    
    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    
    public String getCategory_name() {
        return category_name;
    }

    
    public void setCategory_name(String category_name) {
        this.category_name = category_name;
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private int category_id;
    
    @Column(name = "category_name",length=20,nullable = false)
    private String category_name;
    
}
