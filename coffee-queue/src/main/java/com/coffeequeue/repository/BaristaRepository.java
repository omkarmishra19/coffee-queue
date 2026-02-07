package com.coffeequeue.repository;

import com.coffeequeue.model.Barista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BaristaRepository extends JpaRepository<Barista, Integer> {

    // 🔍 Find all free baristas
    List<Barista> findByBusyFalse();

    // 🔍 (Optional but useful) find all busy baristas
    List<Barista> findByBusyTrue();
}
