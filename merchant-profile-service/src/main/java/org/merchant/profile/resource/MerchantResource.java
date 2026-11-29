
package org.merchant.profile.resource;

import org.merchant.profile.model.enums.MerchantStatus;
import org.merchant.profile.service.MerchantService;
import org.merchant.profile.model.dto.CreateMerchantRequest;
import org.merchant.profile.model.dto.MerchantResponse;
import org.merchant.profile.model.dto.PageResponse;
import org.merchant.profile.model.dto.UpdateMerchantRequest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.UUID;

@Path("/api/v1/merchants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MerchantResource {

    private final MerchantService merchantService;

    public MerchantResource(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    private MerchantStatus parseStatus(String statusParam) {
        if (statusParam == null || statusParam.isBlank()) {
            return null;
        }
        try {
            return MerchantStatus.valueOf(statusParam.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid merchant status: '" + statusParam + "'");
        }
    }

    private UUID parseUuid(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid UUID format for merchant id: '" + id + "'");
        }
    }

    @GET
    public Response listMerchants(
            @QueryParam("status") String statusParam,
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size
    ) {
        MerchantStatus status = parseStatus(statusParam);
        PageResponse<MerchantResponse> response = merchantService.listMerchants(status, page, size);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{id}")
    public Response getMerchantById(@PathParam("id") String idParam) {
        UUID id = parseUuid(idParam);
        MerchantResponse merchant = merchantService.getMerchantById(id);
        return Response.ok(merchant).build();
    }

    @POST
    public Response createMerchant(@Valid CreateMerchantRequest request, @Context UriInfo uriInfo) {
        MerchantResponse created = merchantService.createMerchant(request);
        URI location = uriInfo.getAbsolutePathBuilder()
                .path(created.id().toString())
                .build();
        return Response.created(location).entity(created).build();
    }

     @PUT
    @Path("/{id}")
    public Response updateMerchant(@PathParam("id") String idParam, @Valid UpdateMerchantRequest request) {
        UUID id = parseUuid(idParam);
        MerchantResponse updated = merchantService.updateMerchant(id, request);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteMerchant(@PathParam("id") String idParam) {
        UUID id = parseUuid(idParam);
        merchantService.deleteMerchant(id);
        return Response.noContent().build();
    }
}