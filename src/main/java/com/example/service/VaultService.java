package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultOperations;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;
import org.springframework.vault.support.VaultResponseSupport;

import java.util.Map;

@Service
public class VaultService {

    // Option 1: Use the custom VaultTemplate bean
    @Autowired
    @Qualifier("customVaultTemplate")
    private VaultTemplate vaultTemplate;

    // Option 2: Cast VaultOperations to VaultTemplate (alternative)
    // @Autowired
    // private VaultOperations vaultOperations;

    public String getSecret(String path, String key) {
        VaultResponse response = vaultTemplate.read(path);
        if (response != null && response.getData() != null) {
            return (String) response.getData().get(key);
        }
        return null;
    }

    public void writeSecret(String path, Map<String, Object> data) {
        vaultTemplate.write(path, data);
    }

    public void deleteSecret(String path) {
        vaultTemplate.delete(path);
    }

    // For KV v2 secrets engine
    public String getKvV2Secret(String path, String key) {
        VaultResponse response = vaultTemplate.read("secret/data/" + path);
        if (response != null && response.getData() != null) {
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.getData().get("data");
            return data != null ? (String) data.get(key) : null;
        }
        return null;
    }

    // Using VaultTemplate for more advanced operations
    public <T> T readSecretAsObject(String path, Class<T> responseType) {
        VaultResponseSupport<T> response = vaultTemplate.read(path, responseType);
        return response != null ? response.getData() : null;
    }

    // Access VaultTemplate methods directly
    public boolean isSecretExists(String path) {
        try {
            VaultResponse response = vaultTemplate.read(path);
            return response != null;
        } catch (Exception e) {
            return false;
        }
    }

    // Example of using VaultTemplate for token operations
    public void revokeToken(String token) {
        vaultTemplate.opsForToken().revoke(token);
    }

    // Alternative method using VaultOperations casting
    /*
    private VaultTemplate getVaultTemplate() {
        return (VaultTemplate) vaultOperations;
    }
    */
}