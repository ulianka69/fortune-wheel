package com.example.fortunewheel.service;

import com.example.fortunewheel.model.Prize;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class WheelService {

    private final Random random = new Random();

    public List<Prize> getDefaultPrizes() {
        List<Prize> prizes = new ArrayList<>();

        prizes.add(new Prize("100 ₽", "#FF6B6B", 0.20, false));
        prizes.add(new Prize("200 ₽", "#4ECDC4", 0.15, false));
        prizes.add(new Prize("500 ₽", "#45B7D1", 0.10, false));
        prizes.add(new Prize("Билет", "#96CEB4", 0.20, false));
        prizes.add(new Prize("Скидка 10%", "#FFEAA7", 0.15, false));
        prizes.add(new Prize("Скидка 20%", "#DDA0DD", 0.10, false));
        prizes.add(new Prize("Попробуй ещё", "#F08080", 0.05, false));
        prizes.add(new Prize("Джекпот!", "#FFD700", 0.05, false));

        return prizes;
    }

    public int spinWheel(List<Prize> prizes) {
        // Сбрасываем выделение у всех призов
        for (Prize prize : prizes) {
            prize.setSelected(false);
        }

        // Проверяем сумму вероятностей
        double totalProbability = 0;
        for (Prize prize : prizes) {
            totalProbability += prize.getProbability();
        }

        // Если сумма вероятностей не равна 1, нормализуем
        if (Math.abs(totalProbability - 1.0) > 0.01) {
            for (Prize prize : prizes) {
                double newProb = prize.getProbability() / totalProbability;
                prize.setProbability(newProb);
            }
        }

        // Выбираем случайный приз с учетом вероятностей
        double randomValue = random.nextDouble();
        double cumulativeProbability = 0.0;
        int selectedIndex = 0;

        for (int i = 0; i < prizes.size(); i++) {
            cumulativeProbability += prizes.get(i).getProbability();
            if (randomValue <= cumulativeProbability) {
                selectedIndex = i;
                break;
            }
        }

        // Отмечаем выбранный приз
        prizes.get(selectedIndex).setSelected(true);

        // Рассчитываем угол поворота
        int segmentAngle = 360 / prizes.size();
        int targetRotation = 360 - (selectedIndex * segmentAngle) + (segmentAngle / 2);
        int extraSpins = 360 * 5; // 5 полных оборотов

        return targetRotation + extraSpins;
    }
}