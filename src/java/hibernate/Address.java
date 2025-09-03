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
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "addresses")
public class Address  implements Serializable{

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
     * @return the street_address
     */
    public String getStreet_address() {
        return street_address;
    }

    /**
     * @param street_address the street_address to set
     */
    public void setStreet_address(String street_address) {
        this.street_address = street_address;
    }

    /**
     * @return the state
     */
    public String getState() {
        return state;
    }

    /**
     * @param state the state to set
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * @return the is_default
     */
    public int getIs_default() {
        return is_default;
    }

    /**
     * @param is_default the is_default to set
     */
    public void setIs_default(int is_default) {
        this.is_default = is_default;
    }

    /**
     * @return the city
     */
    public City getCity() {
        return city;
    }

    /**
     * @param city the city to set
     */
    public void setCity(City city) {
        this.city = city;
    }

    /**
     * @return the postalCode
     */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * @param postalCode the postalCode to set
     */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    /**
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /**
     * @param user the user to set
     */
    public void setUser(User user) {
        this.user = user;
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="address_id")
    private int id;
    
    @Column(name="street_address",nullable = false)
    private String street_address;
    
    @Column(name="state",nullable = false)
    private String state;
    
    @Column(name="is_default")
    private int is_default;
    
    @ManyToOne
    @JoinColumn(name="city")
    private City city;
    
    @Column(name = "postal_code",length = 10,nullable = false)
    private String postalCode;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
}
