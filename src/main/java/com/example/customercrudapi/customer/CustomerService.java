package com.example.customercrudapi.customer;

import com.example.customercrudapi.exception.DuplicateResourceException;
import com.example.customercrudapi.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerCacheService customerCacheService;

    public CustomerService(CustomerRepository customerRepository, CustomerCacheService customerCacheService) {
        this.customerRepository = customerRepository;
        this.customerCacheService = customerCacheService;
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        String email = normalizeEmail(request.email());

        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Customer with email '%s' already exists".formatted(email));
        }

        Customer customer = new Customer(
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                trimToNull(request.phoneNumber()),
                trimToNull(request.address())
        );

        CustomerResponse response = CustomerResponse.from(customerRepository.save(customer));
        customerCacheService.evictCustomerCaches();
        return response;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerCacheService.getAllCustomers()
                .orElseGet(this::fetchAllCustomers);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        return customerCacheService.getCustomerById(id)
                .orElseGet(() -> fetchCustomerById(id));
    }

    public CustomerResponse updateCustomer(CustomerUpdateRequest request) {
        Customer customer = findCustomer(request.id());
        String email = normalizeEmail(request.email());

        customerRepository.findByEmailIgnoreCase(email)
                .filter(existingCustomer -> !existingCustomer.getId().equals(request.id()))
                .ifPresent(existingCustomer -> {
                    throw new DuplicateResourceException("Customer with email '%s' already exists".formatted(email));
                });

        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(email);
        customer.setPhoneNumber(trimToNull(request.phoneNumber()));
        customer.setAddress(trimToNull(request.address()));

        CustomerResponse response = CustomerResponse.from(customer);
        customerCacheService.evictCustomerCaches();
        return response;
    }

    public void deleteCustomer(Long id) {
        Customer customer = findCustomer(id);
        customerRepository.delete(customer);
        customerCacheService.evictCustomerCaches();
    }

    private List<CustomerResponse> fetchAllCustomers() {
        List<CustomerResponse> customers = customerRepository.findAll()
                .stream()
                .map(CustomerResponse::from)
                .toList();

        customerCacheService.putAllCustomers(customers);
        return customers;
    }

    private CustomerResponse fetchCustomerById(Long id) {
        CustomerResponse customer = CustomerResponse.from(findCustomer(id));
        customerCacheService.putCustomerById(customer);
        return customer;
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer with id %d was not found".formatted(id)));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
