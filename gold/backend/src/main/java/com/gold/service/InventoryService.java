package com.gold.service;

import com.gold.model.InventoryItem;
import com.gold.model.ItemType;
import com.gold.model.User;
import com.gold.repository.InventoryItemRepository;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
public class InventoryService {

    private final InventoryItemRepository items;

    public InventoryService(InventoryItemRepository items) {
        this.items = items;
    }

    public void add(User user, ItemType type) {
        InventoryItem item = items.findByUserAndType(user, type)
                .orElseGet(() -> new InventoryItem(user, type));
        item.setQuantity(item.getQuantity() + 1);
        items.save(item);
    }

    /** Uses one item, or throws if the player has none. */
    public void consume(User user, ItemType type) {
        InventoryItem item = items.findByUserAndType(user, type)
                .filter(i -> i.getQuantity() > 0)
                .orElseThrow(() -> new GameException("You don't have a " + type + " item"));
        item.setQuantity(item.getQuantity() - 1);
        items.save(item);
    }

    /** Counts for every item type, including zeros, e.g. {DICE_RESET=1, FREE_CASE=0, FREE_CARD=2}. */
    public Map<ItemType, Integer> counts(User user) {
        Map<ItemType, Integer> result = new EnumMap<>(ItemType.class);
        for (ItemType t : ItemType.values()) {
            result.put(t, 0);
        }
        for (InventoryItem i : items.findByUser(user)) {
            result.put(i.getType(), i.getQuantity());
        }
        return result;
    }
}
