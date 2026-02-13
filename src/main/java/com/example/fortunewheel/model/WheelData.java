package com.example.fortunewheel.model;

import lombok.Data;
import java.util.List;

@Data
public class WheelData {
    private List <Prize> prizes;
    private int rotationDegree;
    private int selectedPrizeIndex;

    public WheelData() {
        this.rotationDegree = 25;
        this.selectedPrizeIndex = -1;
    }
}