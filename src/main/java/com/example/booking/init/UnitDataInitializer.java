package com.example.booking.init;

import com.example.booking.entity.Unit;
import com.example.booking.entity.enums.UnitType;
import com.example.booking.repository.UnitRepository;
import com.example.booking.service.UnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class UnitDataInitializer {

    private final UnitRepository unitRepository;
    private final UnitService unitService;

    @EventListener(ApplicationReadyEvent.class)
    public void generateRandomUnits() {
        long existingUnits = unitRepository.count();
        if (existingUnits >= 100) {
            return;
        }

        Random random = new Random();
        int unitsToGenerate = 100 - (int) existingUnits;

        for (int i = 0; i < unitsToGenerate; i++) {
            Unit unit = new Unit();
            unit.setNumberOfRooms(random.nextInt(5) + 1);
            unit.setType(randomUnitType());
            unit.setFloor(random.nextInt(20) + 1);
            BigDecimal baseCost = BigDecimal.valueOf(50 + random.nextInt(200));
            unit.setCost(baseCost.multiply(BigDecimal.valueOf(1.15)));
            unit.setDescription("Generated unit " + (i + 1));
            unit.setAvailable(true);

            unitRepository.save(unit);

            int availableCount = (int) unitRepository.findAll().stream()
                    .filter(u -> unitService.isUnitAvailableById(u.getId(), LocalDateTime.now(), LocalDateTime.now()))
                    .count();
            unitService.setCache(availableCount);
        }
    }

    private UnitType randomUnitType() {
        UnitType[] types = UnitType.values();
        return types[new Random().nextInt(types.length)];
    }
}
