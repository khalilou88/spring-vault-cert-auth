package com.example.controller;

import com.example.service.VaultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultResponse;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/vault")
public class VaultController {

    @Autowired
    private VaultService vaultService;

    // Direct VaultTemplate injection
    @Autowired
    @Qualifier("customVaultTemplate")
    private VaultTemplate vaultTemplate;

    @GetMapping("/secret/{path}/{key}")
    public String getSecret(@PathVariable String path, @PathVariable String key) {
        return vaultService.getSecret("secret/" + path, key);
    }

    @PostMapping("/secret/{path}")
    public String writeSecret(@PathVariable String path, @RequestBody Map<String, Object> data) {
        vaultService.writeSecret("secret/" + path, data);
        return "Secret written successfully";
    }

    // Direct VaultTemplate usage example
    @GetMapping("/direct/{path}")
    public Map<String, Object> getSecretDirect(@PathVariable String path) {
        VaultResponse response = vaultTemplate.read("secret/" + path);
        return response != null ? response.getData() : new HashMap<>();
    }

    // Using VaultTemplate for metadata operations
    @GetMapping("/metadata/{path}")
    public Map<String, Object> getSecretMetadata(@PathVariable String path) {
        VaultResponse response = vaultTemplate.read("secret/metadata/" + path);
        return response != null ? response.getData() : new HashMap<>();
    }

    // Using VaultTemplate opsFor methods
    @GetMapping("/health")
    public String checkVaultHealth() {
        try {
            // Use VaultTemplate to check health
            vaultTemplate.opsForSys().health();
            return "Vault is healthy";
        } catch (Exception e) {
            return "Vault health check failed: " + e.getMessage();
        }
    }
}