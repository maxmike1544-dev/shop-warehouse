package com.warehouse.shop_warehouse.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class VariantRequest {

    @NotBlank(message = "Nama variant tidak boleh kosong")
    private String name;

    private String sku;

    @NotNull(message = "Price wajib diisi")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price tidak boleh negatif")
    private BigDecimal price;

    @NotNull(message = "Stock wajib diisi")
    @Min(value = 0, message = "Stock tidak boleh negatif")
    private Integer stock;
}