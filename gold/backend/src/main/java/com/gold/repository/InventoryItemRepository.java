package com.gold.repository;

import com.gold.model.InventoryItem;
import com.gold.model.ItemType;
import com.gold.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByUserAndType(User user, ItemType type);

    List<InventoryItem> findByUser(User user);

    void deleteByUser(User user);
}
