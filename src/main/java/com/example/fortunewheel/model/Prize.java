package com.example.fortunewheel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prize {
    private String text;
    private String color;
    private double probability;
    private boolean selected;
}