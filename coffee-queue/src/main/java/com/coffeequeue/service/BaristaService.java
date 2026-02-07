package com.coffeequeue.service;

import com.coffeequeue.model.Barista;
import com.coffeequeue.repository.BaristaRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BaristaService {

    private final BaristaRepository baristaRepository;

    @PostConstruct
    public void initBaristas() {
        if (baristaRepository.count() == 0) {

            for (int i = 1; i <= 3; i++) {
                Barista b = new Barista();
                b.setId(i);
                b.setName("Barista-" + i);
                b.setBusy(false);
                b.setCurrentOrderId(null);
                baristaRepository.save(b);
            }
        } else {
            for (Barista b : baristaRepository.findAll()) {
                if (b.isBusy() || b.getCurrentOrderId() != null) {
                    b.setBusy(false);
                    b.setCurrentOrderId(null);
                    baristaRepository.save(b);
                }
            }
        }
    }
}
