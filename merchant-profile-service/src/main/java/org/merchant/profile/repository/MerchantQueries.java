
package org.merchant.profile.repository;

import io.quarkus.panache.common.Sort;

public final class MerchantQueries {

    public static final String P_EMAIL = "email";
    public static final String P_ID = "id";
    public static final String P_STATUS = "status";

    // query conditions
    public static final String BY_EMAIL = "email = :email";
    public static final String BY_EMAIL_AND_NOT_ID = "email = :email and id <> :id";
    public static final String BY_STATUS = "status = :status";

    public static final Sort DEFAULT_SORT = Sort.by("createdAt").descending()
                                                .and("id").ascending();

    private MerchantQueries() {}
}