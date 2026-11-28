package org.merchant.profile.model.dto;

import org.merchant.profile.model.enums.BusinessType;
import org.merchant.profile.model.enums.MerchantStatus;

import java.time.Instant;
import java.util.UUID;

public record MerchantResponse(
        UUID id,
        String legalName,
        String displayName,
        BusinessType businessType,
        String mcc,
        String email,
        String phone,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String country,
        MerchantStatus status,
        Instant createdAt,
        Instant updatedAt,
        long version
) {}