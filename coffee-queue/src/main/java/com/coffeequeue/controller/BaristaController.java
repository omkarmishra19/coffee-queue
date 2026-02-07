package com.coffeequeue.controller;

import com.coffeequeue.model.Barista;
import com.coffeequeue.repository.BaristaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/baristas")
@RequiredArgsConstructor
@CrossOrigin
public class BaristaController {

    private final BaristaRepository baristaRepository;

    @GetMapping
    public List<Barista> getAllBaristas() {
        return baristaRepository.findAll();
    }
}
