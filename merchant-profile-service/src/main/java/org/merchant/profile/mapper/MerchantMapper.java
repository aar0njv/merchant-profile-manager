package org.merchant.profile.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import org.merchant.profile.model.dto.CreateMerchantRequest;
import org.merchant.profile.model.dto.MerchantResponse;
import org.merchant.profile.model.dto.UpdateMerchantRequest;
import org.merchant.profile.model.entity.MerchantEntity;

@ApplicationScoped
public class MerchantMapper {

    public MerchantEntity toEntity(CreateMerchantRequest request) {
        MerchantEntity entity = new MerchantEntity();
        entity.setLegalName(request.legalName().trim());
        entity.setDisplayName(request.displayName().trim());
        entity.setBusinessType(request.businessType());
        entity.setMcc(request.mcc().trim());
        entity.setEmail(request.email());
        entity.setPhone(request.phone().trim());
        entity.setAddressLine1(request.addressLine1().trim());
        entity.setAddressLine2(request.addressLine2() != null ? request.addressLine2().trim() : null);
        entity.setCity(request.city().trim());
        entity.setState(request.state().trim());
        entity.setPostalCode(request.postalCode().trim());
        entity.setCountry(request.country().trim());
        return entity;
    }

    public void updateEntity(MerchantEntity entity, UpdateMerchantRequest request) {
        entity.setLegalName(request.legalName().trim());
        entity.setDisplayName(request.displayName().trim());
        entity.setBusinessType(request.businessType());
        entity.setMcc(request.mcc().trim());
        entity.setEmail((request.email()));
        entity.setPhone(request.phone().trim());
        entity.setAddressLine1(request.addressLine1().trim());
        entity.setAddressLine2(request.addressLine2() != null ? request.addressLine2().trim() : null);
        entity.setCity(request.city().trim());
        entity.setState(request.state().trim());
        entity.setPostalCode(request.postalCode().trim());
        entity.setCountry(request.country().trim());
    }

    public MerchantResponse toResponse(MerchantEntity entity) {
        return new MerchantResponse(
                entity.getId(),
                entity.getLegalName(),
                entity.getDisplayName(),
                entity.getBusinessType(),
                entity.getMcc(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getAddressLine1(),
                entity.getAddressLine2(),
                entity.getCity(),
                entity.getState(),
                entity.getPostalCode(),
                entity.getCountry(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getVersion()
        );
    }
}