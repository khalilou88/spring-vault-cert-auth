#!/bin/bash

echo "Starting Vault initialization..."

# Wait for Vault to be responsive
until vault status >/dev/null 2>&1; do
  echo "Waiting for Vault to be ready..."
  sleep 2
done

echo "Vault is ready. Configuring certificate authentication..."

# Enable cert auth method
vault auth enable cert

# Upload CA certificate and configure cert auth
vault write auth/cert/certs/web-client \
    display_name=web-client \
    policies=web-policy \
    certificate=@/vault/certs/ca.crt \
    ttl=3600

# Create policy for cert-authenticated clients
vault policy write web-policy - <<EOF
path "secret/*" {
  capabilities = ["create", "read", "update", "delete", "list"]
}

path "secret/data/*" {
  capabilities = ["create", "read", "update", "delete"]
}

path "secret/metadata/*" {
  capabilities = ["list", "read", "delete"]
}
EOF

# Enable KV v2 secrets engine
vault secrets enable -path=secret kv-v2

# Create some test secrets
vault kv put secret/app/config \
    database.url=jdbc:postgresql://localhost/mydb \
    database.username=dbuser \
    database.password=dbpass123

vault kv put secret/app/api-keys \
    external.api.key=abc123xyz789 \
    payment.gateway.key=pay_key_456

echo "Vault configuration completed successfully!"
echo "Root token: root-token"
echo "Vault UI available at: https://localhost:8200"