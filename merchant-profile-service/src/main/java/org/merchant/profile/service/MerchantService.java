
package org.merchant.profile.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import io.quarkus.hibernate.orm.panache.PanacheQuery;

import org.jboss.logging.Logger;

import org.merchant.profile.exception.DuplicateMerchantException;
import org.merchant.profile.exception.MerchantNotFoundException;
import org.merchant.profile.mapper.MerchantMapper;
import org.merchant.profile.model.dto.CreateMerchantRequest;
import org.merchant.profile.model.dto.MerchantResponse;
import org.merchant.profile.model.dto.PageResponse;
import org.merchant.profile.model.dto.UpdateMerchantRequest;
import org.merchant.profile.model.entity.MerchantEntity;
import org.merchant.profile.model.enums.MerchantStatus;
import org.merchant.profile.repository.MerchantRepository;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class MerchantService {

    private static final Logger LOG = Logger.getLogger(MerchantService.class);
    
    private final MerchantRepository merchantRepository;
    private final MerchantMapper merchantMapper;

    public MerchantService(MerchantRepository merchantRepository, MerchantMapper merchantMapper) {
        this.merchantRepository = merchantRepository;
        this.merchantMapper = merchantMapper;
    }

    @ConfigProperty(name = "merchant.pagination.default-size", defaultValue = "20")
    int defaultPageSize;

    @ConfigProperty(name = "merchant.pagination.max-size", defaultValue = "100")
    int maxPageSize;

    private MerchantEntity findEntityOrThrow(UUID id) {
        return merchantRepository.findByIdOptional(id)
                .orElseThrow(() -> new MerchantNotFoundException("Merchant not found with id: " + id));
    }

    @Transactional
    public PageResponse<MerchantResponse> listMerchants(MerchantStatus status, Integer page, Integer size) {
        int pageIndex = (page != null) ? page : 0;
        int pageSize = (size != null) ? size : defaultPageSize;

        if (pageIndex < 0) {
            throw new IllegalArgumentException("Query parameter 'page' must be >= 0");
        }
        if (pageSize < 1 || pageSize > maxPageSize) {
            throw new IllegalArgumentException(
                    "Query parameter 'size' must be between 1 and " + maxPageSize
            );
        }

        PanacheQuery<MerchantEntity> query = merchantRepository.findPaginated(status, pageIndex, pageSize);
        List<MerchantResponse> items = query.list().stream()
                .map(merchantMapper::toResponse)
                .toList();

        return new PageResponse<>(items, pageIndex, pageSize, query.count(), query.pageCount());
    }

    @Transactional
    public MerchantResponse getMerchantById(UUID id) {
        MerchantEntity entity = findEntityOrThrow(id);
        return merchantMapper.toResponse(entity);
    }

    @Transactional
    public MerchantResponse createMerchant(CreateMerchantRequest request) {
        String email = request.email();
        if (merchantRepository.existsByEmail(email)) {
            throw new DuplicateMerchantException(
                    "A merchant with email " + email + " already exists"
            );
        }

        MerchantEntity entity = merchantMapper.toEntity(request);
        try {
            merchantRepository.persistAndFlush(entity);
        } catch (PersistenceException e) {
            // Handles race condition where two concurrent requests pass existsByEmail simultaneously
            throw new DuplicateMerchantException(
                    "A merchant with email " + email + " already exists"
            );
        }

        LOG.infof("Merchant %s created with status %s", entity.getId(), entity.getStatus());
        return merchantMapper.toResponse(entity);
    }

    @Transactional
    public MerchantResponse updateMerchant(UUID id, UpdateMerchantRequest request) {
        MerchantEntity entity = findEntityOrThrow(id);

        if (entity.getVersion() != request.version()) {
            throw new IllegalStateException(
                    "Version mismatch for merchant " + id + ": expected " + entity.getVersion()
                            + " but got " + request.version()
            );
        }

        String email = request.email();
        if (merchantRepository.existsByEmailForOtherMerchant(email, id)) {
            throw new DuplicateMerchantException(
                    "A merchant with email " + email + " already exists"
            );
        }

        merchantMapper.updateEntity(entity, request);
        try {
            merchantRepository.flush();
        } catch (PersistenceException e) {
            throw new DuplicateMerchantException(
                    "A merchant with email " + email + " already exists"
            );
        }

        LOG.infof("Merchant %s updated to version %d", entity.getId(), entity.getVersion());
        return merchantMapper.toResponse(entity);
    }

    @Transactional
    public void deleteMerchant(UUID id) {
        MerchantEntity entity = findEntityOrThrow(id);

        if (entity.getStatus() == MerchantStatus.CLOSED) {
            throw new IllegalStateException("Merchant " + id + " is already CLOSED");
        }

        entity.setStatus(MerchantStatus.CLOSED);
        LOG.infof("Merchant %s soft-deleted (status set to CLOSED)", id);
    }

}