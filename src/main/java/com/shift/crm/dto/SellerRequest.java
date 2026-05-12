package com.shift.crm.dto;

import jakarta.validation.constraints.NotBlank;

public record SellerRequest(@NotBlank String name, @NotBlank String contactInfo){}