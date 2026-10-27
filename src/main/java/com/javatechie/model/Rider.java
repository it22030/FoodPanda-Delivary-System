package com.javatechie.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "riders")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rider {
    @Id
    private String id;
    private String name;
    private String phone;
    private String vehicle;
    private double rating;
    private String status; // available, busy, offline
    private int deliveryCount;
    private String currentOrderId;
    private LocalDateTime lastActive;
    
    private String email;
    private String vehicleNo;
    private double totalEarnings;
    private double todayEarnings;
    private String joinDate;
    private String password;
    
    private String approvalStatus; // pending, approved, rejected
    private String rejectReason;
}
