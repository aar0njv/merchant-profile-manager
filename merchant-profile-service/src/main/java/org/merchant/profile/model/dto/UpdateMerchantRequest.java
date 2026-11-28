package org.merchant.profile.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.merchant.profile.model.enums.BusinessType;

public record UpdateMerchantRequest(
        @NotBlank(message = "Legal name is required")
        @Size(max = 200, message = "Legal name must not exceed 200 characters")
        String legalName,

        @NotBlank(message = "Display name is required")
        @Size(max = 100, message = "Display name must not exceed 100 characters")
        String displayName,

        @NotNull(message = "Business type is required")
        BusinessType businessType,

        @NotBlank(message = "MCC is required")
        @Pattern(regexp = "^\\d{4}$", message = "MCC must be exactly 4 digits")
        String mcc,

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        @Size(max = 254, message = "Email must not exceed 254 characters")
        String email,

        @NotBlank(message = "Phone is required")
        @Size(max = 20, message = "Phone must not exceed 20 characters")
        String phone,

        @NotBlank(message = "Address line 1 is required")
        @Size(max = 200, message = "Address line 1 must not exceed 200 characters")
        String addressLine1,

        @Size(max = 200, message = "Address line 2 must not exceed 200 characters")
        String addressLine2,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @NotBlank(message = "State is required")
        @Size(max = 100, message = "State must not exceed 100 characters")
        String state,

        @NotBlank(message = "Postal code is required")
        @Size(max = 10, message = "Postal code must not exceed 10 characters")
        String postalCode,

        @NotBlank(message = "Country is required")
        @Pattern(regexp = "^[A-Z]{2}$", message = "Country must be a 2-letter uppercase ISO code")
        String country,

        @NotNull(message = "Version is required")
        @Min(value = 0, message = "Version must be >= 0")
        Long version
) {}