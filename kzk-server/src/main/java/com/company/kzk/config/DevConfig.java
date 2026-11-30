package com.company.kzk.config;
import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;import org.springframework.context.annotation.Profile;import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
@Configuration @Profile("dev") @EnableMethodSecurity
public class DevConfig {}
