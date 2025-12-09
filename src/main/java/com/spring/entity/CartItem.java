package com.spring.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CartItem {
private int productId;
private String name;
private String image;
private double price;
private String description;
private Integer qty;

}
