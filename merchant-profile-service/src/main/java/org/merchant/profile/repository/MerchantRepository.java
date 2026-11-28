package org.merchant.profile.repository;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import org.merchant.profile.model.entity.MerchantEntity;
import org.merchant.profile.model.enums.MerchantStatus;

import java.util.Optional;
import java.util.Map;
import java.util.UUID;

@ApplicationScoped
public class MerchantRepository implements PanacheRepositoryBase<MerchantEntity, UUID> {
    
    public Optional<MerchantEntity> findByEmail(String email) {
        return find(MerchantQueries.BY_EMAIL,
                Map.of(MerchantQueries.P_EMAIL, email))
                .firstResultOptional();
    }

    public boolean existsByEmail(String email) {
        return count(MerchantQueries.BY_EMAIL,
                Map.of(MerchantQueries.P_EMAIL, email)) > 0;
    }

    public boolean existsByEmailForOtherMerchant(String email, UUID excludeId) {
        return count(MerchantQueries.BY_EMAIL_AND_NOT_ID,
                Map.of(
                    MerchantQueries.P_EMAIL, email,
                    MerchantQueries.P_ID, excludeId
                )) > 0;
    }

    public PanacheQuery<MerchantEntity> findPaginated(MerchantStatus status, int pageIndex, int pageSize) {
        PanacheQuery<MerchantEntity> query = (status != null)
                ? find(MerchantQueries.BY_STATUS, MerchantQueries.DEFAULT_SORT,
                        Map.of(MerchantQueries.P_STATUS, status))
                : findAll(MerchantQueries.DEFAULT_SORT);

        return query.page(Page.of(pageIndex, pageSize));
    }
 }
