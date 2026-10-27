package com.javatechie.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    @Id
    private String orderId;
    private String userId;
    private String userName;
    
    @ElementCollection
    private List<String> items;
    
    private double totalAmount;
    private String status; // Confirmed, Preparing, Ready, On the way, Delivered, Cancelled
    private String time;
    private String date;
    
    @com.fasterxml.jackson.annotation.JsonProperty("from")
    private String fromSource; // changed from 'from' as it's a reserved keyword in SQL
    
    private String address;
    private String phone;
    private String riderId;
    private String riderName;
    private String riderPhone;
    @ElementCollection
    private List<Integer> quantities;
    
    @ElementCollection
    private List<Double> prices;
    
    private double subtotal;
    private double deliveryCharge;
    private double tax;
    private String deliveredTime;
    private String timestamp;
    private int foodRating;
    private int riderRating;
    private String paymentMethod;
    private String paymentStatus;
}
