package org.merchant.profile.service;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.merchant.profile.exception.DuplicateMerchantException;
import org.merchant.profile.exception.MerchantNotFoundException;
import org.merchant.profile.model.dto.CreateMerchantRequest;
import org.merchant.profile.model.dto.MerchantResponse;
import org.merchant.profile.model.dto.UpdateMerchantRequest;
import org.merchant.profile.model.enums.BusinessType;
import org.merchant.profile.model.enums.MerchantStatus;
import org.merchant.profile.repository.MerchantRepository;

import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class MerchantServiceTest {

    @Inject
    MerchantService merchantService;

    @Inject
    MerchantRepository merchantRepository;

    @BeforeEach
    void cleanDatabase() {
        QuarkusTransaction.requiringNew().run(() -> merchantRepository.deleteAll());
    }

    private CreateMerchantRequest createRequest(String email, String displayName) {
        return new CreateMerchantRequest(
                displayName + " Pvt Ltd",
                displayName,
                BusinessType.PRIVATE_LIMITED,
                "5411",
                email,
                "+919876543210",
                "42 MG Road",
                null,
                "Bengaluru",
                "Karnataka",
                "560038",
                "IN"
        );
    }

    @Test
    void createAndUpdate_managesUuidTimestampsAndOptimisticLocking() {
        MerchantResponse created = merchantService.createMerchant(
                createRequest("svc@sunrise.in", "Service Shop")
        );

        assertNotNull(created.id());
        assertEquals(MerchantStatus.PENDING, created.status());
        assertEquals(0L, created.version());
        assertNotNull(created.createdAt());
        assertNotNull(created.updatedAt());

        UpdateMerchantRequest updateReq = new UpdateMerchantRequest(
                "Service Shop Updated Pvt Ltd",
                "Service Shop Updated",
                BusinessType.PRIVATE_LIMITED,
                "5411",
                "svc@sunrise.in",
                "+919876543210",
                "42 MG Road",
                null,
                "Bengaluru",
                "Karnataka",
                "560038",
                "IN",
                created.version()
        );

        MerchantResponse updated = merchantService.updateMerchant(created.id(), updateReq);
        assertEquals(1L, updated.version());
        assertTrue(Math.abs(ChronoUnit.MICROS.between(created.createdAt(), updated.createdAt())) <= 1);
        assertTrue(!updated.updatedAt().isBefore(created.updatedAt().truncatedTo(ChronoUnit.MICROS)));

        assertThrows(IllegalStateException.class,
                () -> merchantService.updateMerchant(created.id(), updateReq));
    }

    @Test
    void duplicateEmail_throwsDuplicateMerchantException() {
        merchantService.createMerchant(createRequest("dup-svc@sunrise.in", "Shop A"));

        assertThrows(DuplicateMerchantException.class,
                () -> merchantService.createMerchant(createRequest("dup-svc@sunrise.in", "Shop B")));
    }

    @Test
    void unknownId_throwsMerchantNotFoundException() {
        assertThrows(MerchantNotFoundException.class,
                () -> merchantService.getMerchantById(UUID.randomUUID()));
    }
}
