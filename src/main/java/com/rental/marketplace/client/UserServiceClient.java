package com.rental.marketplace.client;

import com.rental.marketplace.dto.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import com.rental.marketplace.config.FeignConfig;

@FeignClient(name = "user-service-client", url = "${app.user-service.url}",configuration = FeignConfig.class)
public interface UserServiceClient {

    // ✅ Your user-service must have this endpoint
    @GetMapping("/api/users/email/{email}")
    UserResponse getUserByEmail(@PathVariable("email") String email);

    @GetMapping("/api/users/{id}")
    UserResponse getUserById(@PathVariable("id") Long id);
}
