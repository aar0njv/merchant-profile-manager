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
import org.merchant.profile.model.dto.PageResponse;
import org.merchant.profile.model.dto.UpdateMerchantRequest;
import org.merchant.profile.model.enums.BusinessType;
import org.merchant.profile.model.enums.MerchantStatus;
import org.merchant.profile.repository.MerchantRepository;

import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    private UpdateMerchantRequest updateRequest(String email, String displayName, long version) {
        return new UpdateMerchantRequest(
                displayName + " Updated Pvt Ltd",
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
                "IN",
                version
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

        UpdateMerchantRequest updateReq = updateRequest("svc@sunrise.in", "Service Shop Updated", created.version());

        MerchantResponse updated = merchantService.updateMerchant(created.id(), updateReq);
        assertEquals(1L, updated.version());
        assertTrue(Math.abs(ChronoUnit.MICROS.between(created.createdAt(), updated.createdAt())) <= 1);
        assertFalse(updated.updatedAt().isBefore(created.updatedAt().truncatedTo(ChronoUnit.MICROS)));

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
        UUID unknownId = UUID.randomUUID();
        assertThrows(MerchantNotFoundException.class,
                () -> merchantService.getMerchantById(unknownId));
        assertThrows(MerchantNotFoundException.class,
                () -> merchantService.updateMerchant(unknownId, updateRequest("missing@sunrise.in", "Missing", 0L)));
        assertThrows(MerchantNotFoundException.class,
                () -> merchantService.deleteMerchant(unknownId));
    }

    @Test
    void updateMerchant_duplicateEmailForOtherMerchant_throwsDuplicateMerchantException() {
        merchantService.createMerchant(createRequest("first-svc@sunrise.in", "First"));
        MerchantResponse second = merchantService.createMerchant(createRequest("second-svc@sunrise.in", "Second"));

        assertThrows(DuplicateMerchantException.class,
                () -> merchantService.updateMerchant(
                        second.id(),
                        updateRequest("first-svc@sunrise.in", "Second", second.version())));
    }

    @Test
    void listMerchants_filtersByStatusAndValidatesBounds() {
        MerchantResponse first = merchantService.createMerchant(createRequest("list1@sunrise.in", "List One"));
        merchantService.createMerchant(createRequest("list2@sunrise.in", "List Two"));
        merchantService.deleteMerchant(first.id());

        PageResponse<MerchantResponse> pending = merchantService.listMerchants(MerchantStatus.PENDING, 0, 10);
        assertEquals(1L, pending.totalElements());
        assertEquals(1, pending.items().size());

        PageResponse<MerchantResponse> closed = merchantService.listMerchants(MerchantStatus.CLOSED, 0, 10);
        assertEquals(1L, closed.totalElements());
        assertEquals(first.id(), closed.items().getFirst().id());

        assertThrows(IllegalArgumentException.class, () -> merchantService.listMerchants(null, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> merchantService.listMerchants(null, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> merchantService.listMerchants(null, 0, 101));
    }

    @Test
    void deleteMerchant_softDeletesAndRejectsSecondDelete() {
        MerchantResponse created = merchantService.createMerchant(createRequest("del-svc@sunrise.in", "Delete Me"));

        merchantService.deleteMerchant(created.id());

        MerchantResponse closed = merchantService.getMerchantById(created.id());
        assertEquals(MerchantStatus.CLOSED, closed.status());

        assertThrows(IllegalStateException.class, () -> merchantService.deleteMerchant(created.id()));
    }
}
