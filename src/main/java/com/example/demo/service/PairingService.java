package com.example.demo.service;

import com.example.demo.model.Pairing;
import com.example.demo.model.User;
import com.example.demo.repository.PairingRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PairingService {

    private final UserRepository userRepository;
    private final PairingRepository pairingRepository;
    private final Random random = new Random();

    public PairingService(UserRepository userRepository, PairingRepository pairingRepository) {
        this.userRepository = userRepository;
        this.pairingRepository = pairingRepository;
    }

    @Transactional
    public PairingResult generatePairs(String generationId) {
        List<User> users = userRepository.findAll();
        int n = users.size();
        PairingResult result = new PairingResult();
        result.setGenerationId(generationId);

        if (n == 0) return result;

        if (n == 1) {
            result.getLeftovers().add(users.get(0));
            return result;
        }

        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < n; i++) idx.add(i);

        boolean success = false;
        int attempts = 0;
        final int MAX_ATTEMPTS = 2000;
        while (attempts < MAX_ATTEMPTS) {
            Collections.shuffle(idx, random);
            boolean ok = true;
            for (int i = 0; i < n; i++) {
                if (idx.get(i) == i) { ok = false; break; }
            }
            if (ok) { success = true; break; }
            attempts++;
        }

        if (success) {
            List<Pairing> saved = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                User giver = users.get(i);
                User receiver = users.get(idx.get(i));
                Pairing p = new Pairing();
                p.setGiver(giver);
                p.setReceiver(receiver);
                p.setCreatedAt(LocalDateTime.now());
                p.setGenerationId(generationId);
                saved.add(pairingRepository.save(p));
            }
            result.setPairs(saved);
            return result;
        } else {
            List<User> receivers = new ArrayList<>(users);
            Collections.shuffle(receivers, random);
            Set<Long> usedReceiverIds = new HashSet<>();
            List<Pairing> saved = new ArrayList<>();
            for (User giver : users) {
                User chosen = null;
                for (User r : receivers) {
                    if (!usedReceiverIds.contains(r.getId()) && !r.getId().equals(giver.getId())) {
                        chosen = r;
                        break;
                    }
                }
                if (chosen != null) {
                    Pairing p = new Pairing();
                    p.setGiver(giver);
                    p.setReceiver(chosen);
                    p.setCreatedAt(LocalDateTime.now());
                    p.setGenerationId(generationId);
                    saved.add(pairingRepository.save(p));
                    usedReceiverIds.add(chosen.getId());
                } else {
                    result.getLeftovers().add(giver);
                }
            }
            result.setPairs(saved);
            return result;
        }
    }

    public static class PairingResult {
        private String generationId;
        private List<Pairing> pairs = new ArrayList<>();
        private List<User> leftovers = new ArrayList<>();

        public String getGenerationId() { return generationId; }
        public void setGenerationId(String generationId) { this.generationId = generationId; }

        public List<Pairing> getPairs() { return pairs; }
        public void setPairs(List<Pairing> pairs) { this.pairs = pairs; }

        public List<User> getLeftovers() { return leftovers; }
        public void setLeftovers(List<User> leftovers) { this.leftovers = leftovers; }
    }
}
