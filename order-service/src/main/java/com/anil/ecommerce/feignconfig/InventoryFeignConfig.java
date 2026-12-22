
package com.anil.ecommerce.feignconfig;

import com.anil.ecommerce.orderservice.security.JwtService;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryFeignConfig {

    @Bean
    public RequestInterceptor inventoryServiceAuthInterceptor(
            JwtService jwtService
    ) {
        return requestTemplate -> {
            String token = jwtService.generateServiceToken();

            requestTemplate.header(
                    "Authorization",
                    "Bearer " + token
            );
        };
    }
}
