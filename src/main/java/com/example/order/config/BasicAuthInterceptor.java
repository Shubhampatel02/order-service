package com.example.order.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;

import java.util.Base64;

@Configuration
public class BasicAuthInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {

        String username = "Shubham@gmail.com";
        String password = "12345";

        String auth = username + ":" + password;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

        template.header("Authorization", "Basic " + encodedAuth);
    }
}