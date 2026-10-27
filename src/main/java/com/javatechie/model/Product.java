package com.javatechie.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

@Entity
@Table(name = "products")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    @Id
    private String id;
    private String name;
    private double price;
    private String category;
    
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String image;
    
    private int stock;
    private String status; // active, inactive
    private String description;
    private int prepTime;
    private String createdAt;
    private double rating = 4.0;
}
