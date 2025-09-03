/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hibernate;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;


@Entity
@Table(name = "deliverytype")
public class DeliveryType implements  Serializable{

    public DeliveryType() {
    }

    public DeliveryType(int id, String name, Double devFee) {
        this.id = id;
        this.name = name;
        this.devFee = devFee;
    }

    
    /**
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the devFee
     */
    public Double getDevFee() {
        return devFee;
    }

    /**
     * @param devFee the devFee to set
     */
    public void setDevFee(Double devFee) {
        this.devFee = devFee;
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    
    @Column(name = "name",length=50,nullable = false)
    private String name;
    
    @Column(name = "devFee",length=50,nullable = false)
    private Double devFee;
    
}
