package com.signaltracker.repository;

import com.signaltracker.entity.Signal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SignalRepository extends JpaRepository<Signal, Long> {

    List<Signal> findAllByOrderByCreatedAtDesc();
}
