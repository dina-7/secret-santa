package com.example.demo.repository;

import com.example.demo.model.Pairing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PairingRepository extends JpaRepository<Pairing, Long> {
    List<Pairing> findByGenerationId(String generationId);
    List<Pairing> findByGiverId(Long giverId);
    List<Pairing> findByReceiverId(Long receiverId);
}
