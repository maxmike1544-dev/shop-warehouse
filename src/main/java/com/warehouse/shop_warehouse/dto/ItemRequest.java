package com.warehouse.shop_warehouse.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemRequest {

    @NotBlank(message = "Nama item tidak boleh kosong")
    private String name;

    private String description;
}