package com.algaworks.algashop.ordering.core.ports.in.customer;

import java.util.UUID;

public interface ForManagingCustomers {

    UUID create(UUID customerUserId, CustomerInput input);

    void update(UUID customerId, CustomerUpdateInput input);

    void archive(UUID customerId);

    CustomerOutput findById(UUID customerId);

    void changeEmail(UUID customerId, String newEmail);
}
