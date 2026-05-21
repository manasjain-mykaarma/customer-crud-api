package com.example.customercrudapi.customer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CustomerDataSeeder implements CommandLineRunner {

    private static final int TOTAL_DUMMY_CUSTOMERS = 1000;
    private static final String DUMMY_EMAIL_PATTERN = "dummy.customer.%d@example.com";

    private final CustomerRepository customerRepository;

    public CustomerDataSeeder(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        List<Customer> customersToCreate = new ArrayList<>();

        for (int index = 1; index <= TOTAL_DUMMY_CUSTOMERS; index++) {
            String email = DUMMY_EMAIL_PATTERN.formatted(index);

            if (!customerRepository.existsByEmailIgnoreCase(email)) {
                customersToCreate.add(new Customer(
                        "Customer" + index,
                        "Demo",
                        email,
                        "900000" + String.format("%04d", index),
                        "Demo Address " + index
                ));
            }
        }

        if (!customersToCreate.isEmpty()) {
            customerRepository.saveAll(customersToCreate);
        }
    }
}
