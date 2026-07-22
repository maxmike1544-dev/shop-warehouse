package com.warehouse.shop_warehouse.service;

import com.warehouse.shop_warehouse.dto.VariantRequest;
import com.warehouse.shop_warehouse.dto.VariantResponse;
import com.warehouse.shop_warehouse.exception.InsufficientStockException;
import com.warehouse.shop_warehouse.exception.ResourceNotFoundException;
import com.warehouse.shop_warehouse.model.Item;
import com.warehouse.shop_warehouse.model.Variant;
import com.warehouse.shop_warehouse.repository.VariantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VariantService {

    private final VariantRepository variantRepository;
    private final ItemService itemService;

    public VariantService(VariantRepository variantRepository, ItemService itemService) {
        this.variantRepository = variantRepository;
        this.itemService = itemService;
    }

    public VariantResponse createVariant(Long itemId, VariantRequest request) {
        Item item = itemService.findItemOrThrow(itemId);

        Variant variant = new Variant();
        variant.setName(request.getName());
        variant.setSku(request.getSku());
        variant.setPrice(request.getPrice());
        variant.setStock(request.getStock());
        variant.setItem(item);

        return toResponse(variantRepository.save(variant));
    }

    public List<VariantResponse> getVariantsByItem(Long itemId) {
        itemService.findItemOrThrow(itemId);
        return variantRepository.findByItemId(itemId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public VariantResponse getVariantById(Long id) {
        return toResponse(findVariantOrThrow(id));
    }

    public VariantResponse updateVariant(Long id, VariantRequest request) {
        Variant variant = findVariantOrThrow(id);
        variant.setName(request.getName());
        variant.setSku(request.getSku());
        variant.setPrice(request.getPrice());
        variant.setStock(request.getStock());
        return toResponse(variantRepository.save(variant));
    }

    public void deleteVariant(Long id) {
        variantRepository.delete(findVariantOrThrow(id));
    }

    public VariantResponse sellVariant(Long id, int quantity) {
        Variant variant = findVariantOrThrow(id);

        if (variant.getStock() < quantity) {
            throw new InsufficientStockException(
                    "Stock tidak cukup untuk variant '" + variant.getName() +
                    "'. Tersedia: " + variant.getStock() + ", diminta: " + quantity
            );
        }

        variant.setStock(variant.getStock() - quantity);
        return toResponse(variantRepository.save(variant));
    }

    private Variant findVariantOrThrow(Long id) {
        return variantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Variant dengan id " + id + " tidak ditemukan"));
    }

    private VariantResponse toResponse(Variant variant) {
        return new VariantResponse(
                variant.getId(),
                variant.getName(),
                variant.getSku(),
                variant.getPrice(),
                variant.getStock()
        );
    }
}