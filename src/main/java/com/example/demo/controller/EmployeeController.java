package com.example.demo.controller;

import com.example.demo.model.Pairing;
import com.example.demo.model.User;
import com.example.demo.model.WishlistItem;
import com.example.demo.repository.PairingRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WishlistItemRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Controller
public class EmployeeController {

    private final PairingRepository pairingRepository;
    private final UserRepository userRepository;
    private final WishlistItemRepository wishlistItemRepository;

    public EmployeeController(PairingRepository pairingRepository,
                              UserRepository userRepository,
                              WishlistItemRepository wishlistItemRepository) {
        this.pairingRepository = pairingRepository;
        this.userRepository = userRepository;
        this.wishlistItemRepository = wishlistItemRepository;
    }

    @GetMapping("/employee")
    public String employeeRedirect() {
        return "redirect:/employee/my-target";
    }

    @GetMapping("/employee-dashboard")
    public String employeeDashboardRedirect() {
        return "redirect:/employee/my-target";
    }

    @GetMapping("/employee/my-target")
    public String myTarget(Authentication auth, Model model) {
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow();

        List<Pairing> latestPairs = pairingRepository.findAll();
        Optional<Pairing> targetPair = latestPairs.stream()
                .filter(pairing -> pairing.getGiver().getId().equals(user.getId()))
                .max(Comparator.comparing(Pairing::getCreatedAt));

        User target = targetPair.map(Pairing::getReceiver).orElse(null);
        model.addAttribute("target", target);

        if (target != null) {
            List<WishlistItem> wishlist = wishlistItemRepository.findByRecipient(target);
            model.addAttribute("wishlist", wishlist);
        }

        return "employee/my-target";
    }

    @GetMapping("/employee/wishlist")
    public String viewWishlist(Authentication auth, Model model) {
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        List<WishlistItem> wishlist = wishlistItemRepository.findByRecipient(user);
        model.addAttribute("wishlist", wishlist);
        return "employee/wishlist";
    }

    @PostMapping("/employee/wishlist/add")
    public String addWishlistItem(@RequestParam String description, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        WishlistItem item = new WishlistItem();
        item.setRecipient(user);
        item.setDescription(description);
        wishlistItemRepository.save(item);
        return "redirect:/employee/wishlist";
    }
}
