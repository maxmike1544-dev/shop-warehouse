package com.warehouse.shop_warehouse.controller;

import com.warehouse.shop_warehouse.dto.SellRequest;
import com.warehouse.shop_warehouse.dto.VariantRequest;
import com.warehouse.shop_warehouse.dto.VariantResponse;
import com.warehouse.shop_warehouse.service.VariantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class VariantController {

    private final VariantService variantService;

    public VariantController(VariantService variantService) {
        this.variantService = variantService;
    }

    @PostMapping("/items/{itemId}/variants")
    public ResponseEntity<VariantResponse> createVariant(
            @PathVariable Long itemId,
            @Valid @RequestBody VariantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(variantService.createVariant(itemId, request));
    }

    @GetMapping("/items/{itemId}/variants")
    public ResponseEntity<List<VariantResponse>> getVariantsByItem(@PathVariable Long itemId) {
        return ResponseEntity.ok(variantService.getVariantsByItem(itemId));
    }

    @GetMapping("/variants/{id}")
    public ResponseEntity<VariantResponse> getVariantById(@PathVariable Long id) {
        return ResponseEntity.ok(variantService.getVariantById(id));
    }

    @PutMapping("/variants/{id}")
    public ResponseEntity<VariantResponse> updateVariant(
            @PathVariable Long id,
            @Valid @RequestBody VariantRequest request) {
        return ResponseEntity.ok(variantService.updateVariant(id, request));
    }

    @DeleteMapping("/variants/{id}")
    public ResponseEntity<Void> deleteVariant(@PathVariable Long id) {
        variantService.deleteVariant(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/variants/{id}/sell")
    public ResponseEntity<VariantResponse> sellVariant(
            @PathVariable Long id,
            @Valid @RequestBody SellRequest request) {
        return ResponseEntity.ok(variantService.sellVariant(id, request.getQuantity()));
    }
}