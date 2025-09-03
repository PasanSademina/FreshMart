/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hibernate;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;


@Entity
@Table(name = "orders")
public class Orders implements Serializable{

    public Orders() {
    }

    public Orders(int orderid, User user, Address Address, OrderStatuses OrderStatus, DeliveryType deliveryType, Double deliveryfee, Double subtotal, Double totalamount, Date orderdate) {
        this.orderid = orderid;
        this.user = user;
        this.Address = Address;
        this.OrderStatus = OrderStatus;
        this.deliveryType = deliveryType;
        this.deliveryfee = deliveryfee;
        this.subtotal = subtotal;
        this.totalamount = totalamount;
        this.orderdate = orderdate;
    }
    
    

    /**
     * @return the orderid
     */
    public int getOrderid() {
        return orderid;
    }

    /**
     * @param orderid the orderid to set
     */
    public void setOrderid(int orderid) {
        this.orderid = orderid;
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

    /**
     * @return the Address
     */
    public Address getAddress() {
        return Address;
    }

    /**
     * @param Address the Address to set
     */
    public void setAddress(Address Address) {
        this.Address = Address;
    }

    /**
     * @return the OrderStatus
     */
    public OrderStatuses getOrderStatus() {
        return OrderStatus;
    }

    /**
     * @param OrderStatus the OrderStatus to set
     */
    public void setOrderStatus(OrderStatuses OrderStatus) {
        this.OrderStatus = OrderStatus;
    }

    /**
     * @return the deliveryType
     */
    public DeliveryType getDeliveryType() {
        return deliveryType;
    }

    /**
     * @param deliveryType the deliveryType to set
     */
    public void setDeliveryType(DeliveryType deliveryType) {
        this.deliveryType = deliveryType;
    }

    /**
     * @return the deliveryfee
     */
    public Double getDeliveryfee() {
        return deliveryfee;
    }

    /**
     * @param deliveryfee the deliveryfee to set
     */
    public void setDeliveryfee(Double deliveryfee) {
        this.deliveryfee = deliveryfee;
    }

    /**
     * @return the subtotal
     */
    public Double getSubtotal() {
        return subtotal;
    }

    /**
     * @param subtotal the subtotal to set
     */
    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    /**
     * @return the totalamount
     */
    public Double getTotalamount() {
        return totalamount;
    }

    /**
     * @param totalamount the totalamount to set
     */
    public void setTotalamount(Double totalamount) {
        this.totalamount = totalamount;
    }

    /**
     * @return the orderdate
     */
    public Date getOrderdate() {
        return orderdate;
    }

    /**
     * @param orderdate the orderdate to set
     */
    public void setOrderdate(Date orderdate) {
        this.orderdate = orderdate;
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="order_id")
    private int orderid;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "address_id")
    private Address Address;
    
    @ManyToOne
    @JoinColumn(name = "order_status_id")
    private OrderStatuses OrderStatus;
    
    @ManyToOne
    @JoinColumn(name = "deliveryType_id")
    private DeliveryType deliveryType;
    
    @Column(name="delivery_fee",nullable = false)
    private Double deliveryfee;
    
    @Column(name="subtotal",nullable = false)
    private Double subtotal;
    
    @Column(name="total_amount",nullable = false)
    private Double totalamount;
    
    @Column(name="order_date")
    private Date orderdate;

    
}
