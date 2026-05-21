package com.example.customercrudapi.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class CustomerCacheService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerCacheService.class);

    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private static final String CACHE_PREFIX = "customer-crud-api:v3:";
    private static final String ALL_CUSTOMERS_KEY = CACHE_PREFIX + "customers:all";
    private static final String CUSTOMER_BY_ID_KEY_PREFIX = CACHE_PREFIX + "customer:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public CustomerCacheService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Optional<List<CustomerResponse>> getAllCustomers() {
        try {
            String cachedValue = redisTemplate.opsForValue().get(ALL_CUSTOMERS_KEY);

            if (cachedValue == null) {
                return Optional.empty();
            }

            JavaType listType = objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, CustomerResponse.class);
            return Optional.of(objectMapper.readValue(cachedValue, listType));
        } catch (Exception exception) {
            LOGGER.warn("Could not read all customers from Redis cache", exception);
            return Optional.empty();
        }
    }

    public void putAllCustomers(List<CustomerResponse> customers) {
        try {
            redisTemplate.opsForValue().set(
                    ALL_CUSTOMERS_KEY,
                    objectMapper.writeValueAsString(customers),
                    CACHE_TTL
            );
        } catch (Exception exception) {
            LOGGER.warn("Could not write all customers to Redis cache", exception);
        }
    }

    public Optional<CustomerResponse> getCustomerById(Long id) {
        try {
            String cachedValue = redisTemplate.opsForValue().get(customerByIdKey(id));

            if (cachedValue == null) {
                return Optional.empty();
            }

            return Optional.of(objectMapper.readValue(cachedValue, CustomerResponse.class));
        } catch (Exception exception) {
            LOGGER.warn("Could not read customer {} from Redis cache", id, exception);
            return Optional.empty();
        }
    }

    public void putCustomerById(CustomerResponse customer) {
        try {
            redisTemplate.opsForValue().set(
                    customerByIdKey(customer.id()),
                    objectMapper.writeValueAsString(customer),
                    CACHE_TTL
            );
        } catch (Exception exception) {
            LOGGER.warn("Could not write customer {} to Redis cache", customer.id(), exception);
        }
    }

    public void evictCustomerCaches() {
        try {
            redisTemplate.delete(ALL_CUSTOMERS_KEY);

            Set<String> customerKeys = redisTemplate.keys(CUSTOMER_BY_ID_KEY_PREFIX + "*");
            if (customerKeys != null && !customerKeys.isEmpty()) {
                redisTemplate.delete(customerKeys);
            }
        } catch (Exception exception) {
            LOGGER.warn("Could not evict customer Redis caches", exception);
        }
    }

    private String customerByIdKey(Long id) {
        return CUSTOMER_BY_ID_KEY_PREFIX + id;
    }
}
