package com.bustracking.repository;

import com.bustracking.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {
    List<Bus> findByIsActiveTrue();
    List<Bus> findByStatus(String status);
}
