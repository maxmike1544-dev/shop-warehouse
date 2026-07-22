package com.warehouse.shop_warehouse.service;

import com.warehouse.shop_warehouse.dto.ItemRequest;
import com.warehouse.shop_warehouse.dto.ItemResponse;
import com.warehouse.shop_warehouse.dto.VariantResponse;
import com.warehouse.shop_warehouse.exception.ResourceNotFoundException;
import com.warehouse.shop_warehouse.model.Item;
import com.warehouse.shop_warehouse.repository.ItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public ItemResponse createItem(ItemRequest request) {
        Item item = new Item();
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        Item saved = itemRepository.save(item);
        return toResponse(saved);
    }

    public List<ItemResponse> getAllItems() {
        return itemRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ItemResponse getItemById(Long id) {
        return toResponse(findItemOrThrow(id));
    }

    public ItemResponse updateItem(Long id, ItemRequest request) {
        Item item = findItemOrThrow(id);
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        return toResponse(itemRepository.save(item));
    }

    public void deleteItem(Long id) {
        itemRepository.delete(findItemOrThrow(id));
    }

    // Shared across ItemService and VariantService to avoid duplicating lookup logic.
    public Item findItemOrThrow(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item dengan id " + id + " tidak ditemukan"));
    }

    private ItemResponse toResponse(Item item) {
        List<VariantResponse> variantResponses = item.getVariants().stream()
                .map(v -> new VariantResponse(v.getId(), v.getName(), v.getSku(), v.getPrice(), v.getStock()))
                .collect(Collectors.toList());

        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getCreatedAt(),
                variantResponses
        );
    }
}