package com.example.fortunewheel.controller;

import com.example.fortunewheel.model.Prize;
import com.example.fortunewheel.model.WheelData;
import com.example.fortunewheel.service.WheelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class WheelController {

    @Autowired
    private WheelService wheelService;

    private List<Prize> currentPrizes;

    @GetMapping("/")
    public String index(Model model) {
        if (currentPrizes == null) {
            currentPrizes = wheelService.getDefaultPrizes();
        }

        WheelData wheelData = new WheelData();
        wheelData.setPrizes(currentPrizes);
        wheelData.setRotationDegree(25);
        wheelData.setSelectedPrizeIndex(-1);

        model.addAttribute("wheelData", wheelData);
        model.addAttribute("prizes", currentPrizes);

        return "index";
    }

    @PostMapping("/spin")
    @ResponseBody
    public WheelData spinWheel() {
        WheelData wheelData = new WheelData();
        int rotation = wheelService.spinWheel(currentPrizes);

        int winningIndex = findSelectedPrizeIndex();

        wheelData.setPrizes(currentPrizes);
        wheelData.setRotationDegree(rotation);
        wheelData.setSelectedPrizeIndex(winningIndex);

        return wheelData;
    }

    @PostMapping("/update-prizes")
    @ResponseBody
    public String updatePrizes(@RequestBody List<Prize> newPrizes) {
        // Нормализуем вероятности (если они есть)
        double totalProbability = newPrizes.stream()
                .mapToDouble(Prize::getProbability)
                .sum();

        // Если вероятности не заданы, устанавливаем равные
        if (totalProbability == 0) {
            double equalProb = 1.0 / newPrizes.size();
            newPrizes.forEach(prize -> prize.setProbability(equalProb));
        } else {
            // Нормализуем сумму до 1
            double finalTotal = totalProbability;
            newPrizes.forEach(prize ->
                prize.setProbability(prize.getProbability() / finalTotal)
            );
        }

        // Сбрасываем выделение
        newPrizes.forEach(prize -> prize.setSelected(false));

        this.currentPrizes = newPrizes;
        return "OK";
    }

    @PostMapping("/reset")
    @ResponseBody
    public List<Prize> resetWheel() {
        currentPrizes = wheelService.getDefaultPrizes();
        return currentPrizes;
    }

    private int findSelectedPrizeIndex() {
        if (currentPrizes == null) return -1;

        for (int i = 0; i < currentPrizes.size(); i++) {
            if (currentPrizes.get(i).isSelected()) {
                return i;
            }
        }
        return 0;
    }
}