package com.example.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.vault.core.VaultOperations;
import org.springframework.vault.core.VaultTemplate;

@Configuration
public class VaultConfig {

    @Autowired
    private VaultOperations vaultOperations; // Auto-configured by Spring Cloud Vault

    /**
     * Extract VaultTemplate from the auto-configured VaultOperations
     * Spring Cloud Vault creates a VaultTemplate internally
     */
    @Bean("customVaultTemplate")
    public VaultTemplate vaultTemplate() {
        // The auto-configured VaultOperations is actually a VaultTemplate instance
        return (VaultTemplate) vaultOperations;
    }
}