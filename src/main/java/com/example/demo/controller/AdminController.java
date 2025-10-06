package com.example.demo.controller;

import com.example.demo.model.Pairing;
import com.example.demo.model.User;
import com.example.demo.model.WishlistItem;
import com.example.demo.repository.PairingRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WishlistItemRepository;
import com.example.demo.service.PairingService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final PairingService pairingService;
    private final UserRepository userRepository;
    private final PairingRepository pairingRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(PairingService pairingService,
                           UserRepository userRepository,
                           PairingRepository pairingRepository,
                           WishlistItemRepository wishlistItemRepository,
                           PasswordEncoder passwordEncoder) {
        this.pairingService = pairingService;
        this.userRepository = userRepository;
        this.pairingRepository = pairingRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String adminHome(Model model, Principal principal) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        model.addAttribute("username", principal.getName());

        Map<Long, List<WishlistItem>> wishlists = users.stream()
                .collect(Collectors.toMap(User::getId, u -> wishlistItemRepository.findByRecipient(u)));
        model.addAttribute("wishlists", wishlists);

        return "admin/home";
    }

    @PostMapping("/generate")
    public String generate(Model model, Principal principal) {
        pairingRepository.deleteAll();

        String generationId = java.util.UUID.randomUUID().toString();
        PairingService.PairingResult result = pairingService.generatePairs(generationId);

        List<User> allUsers = userRepository.findAll();

        model.addAttribute("pairs", result.getPairs());
        model.addAttribute("users", allUsers);
        model.addAttribute("username", principal.getName());

        Map<Long, List<WishlistItem>> wishlists = allUsers.stream()
                .collect(Collectors.toMap(User::getId, u -> wishlistItemRepository.findByRecipient(u)));
        model.addAttribute("wishlists", wishlists);

        model.addAttribute("leftovers", result.getLeftovers());

        return "admin/home";
    }

    @PostMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable Long id) {
        userRepository.findById(id).ifPresent(user -> {
            if (!user.getRoles().contains("ROLE_ADMIN")) {
                pairingRepository.deleteAll(pairingRepository.findByGiverId(user.getId()));
                pairingRepository.deleteAll(pairingRepository.findByReceiverId(user.getId()));
                wishlistItemRepository.deleteAll(wishlistItemRepository.findByRecipient(user));
                userRepository.deleteById(user.getId());
            }
        });
        return "redirect:/admin";
    }

    @GetMapping("/add-user")
    public String addUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/add-user";
    }

    @PostMapping("/add-user")
    public String addUserSubmit(@ModelAttribute("user") User user, Model model) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "Username already exists!");
            return "admin/add-user";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoles(Collections.singleton("ROLE_EMPLOYEE"));
        userRepository.save(user);

        return "redirect:/admin";
    }
}
