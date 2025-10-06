package com.example.demo.repository;

import com.example.demo.model.WishlistItem;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByRecipient(User recipient);
}
