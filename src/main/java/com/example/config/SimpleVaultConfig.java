package com.example.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.vault.authentication.ClientAuthentication;
import org.springframework.vault.authentication.ClientCertificateAuthentication;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.config.AbstractVaultConfiguration;
import org.springframework.vault.support.SslConfiguration;

@Configuration
public class SimpleVaultConfig extends AbstractVaultConfiguration {

    @Override
    public VaultEndpoint vaultEndpoint() {
        return VaultEndpoint.create("your-vault-server", 8200);
    }

    @Override
    public ClientAuthentication clientAuthentication() {
        return new ClientCertificateAuthentication();
    }

    @Override
    @Bean
    @ConfigurationProperties("vault.ssl")
    public SslConfiguration sslConfiguration() {
        return SslConfiguration.unconfigured();
    }}