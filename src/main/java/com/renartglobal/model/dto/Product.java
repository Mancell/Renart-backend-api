package com.renartglobal.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Product {
    private String name;
    private double popularityScore;
    private double weight;
    private Images images;
    private double price;
}
