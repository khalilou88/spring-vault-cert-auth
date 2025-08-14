#!/bin/bash

CERTS_DIR="./certs"
mkdir -p $CERTS_DIR
cd $CERTS_DIR

echo "Generating certificates for Vault..."

# Generate CA private key
openssl genrsa -out ca.key 4096

# Generate CA certificate
openssl req -new -x509 -days 365 -key ca.key -out ca.crt -subj "/C=US/ST=CA/L=SF/O=MyOrg/OU=IT/CN=Vault-CA"

# Generate Vault server private key
openssl genrsa -out vault.key 4096

# Generate Vault server certificate request
openssl req -new -key vault.key -out vault.csr -subj "/C=US/ST=CA/L=SF/O=MyOrg/OU=IT/CN=vault"

# Create extensions file for Vault server cert
cat > vault.ext <<EOF
authorityKeyIdentifier=keyid,issuer
basicConstraints=CA:FALSE
keyUsage = digitalSignature, nonRepudiation, keyEncipherment, dataEncipherment
subjectAltName = @alt_names

[alt_names]
DNS.1 = vault
DNS.2 = localhost
DNS.3 = vault-server
IP.1 = 127.0.0.1
IP.2 = 0.0.0.0
EOF

# Generate Vault server certificate
openssl x509 -req -in vault.csr -CA ca.crt -CAkey ca.key -CAcreateserial -out vault.crt -days 365 -extensions v3_req -extfile vault.ext

# Generate client private key
openssl genrsa -out client.key 4096

# Generate client certificate request
openssl req -new -key client.key -out client.csr -subj "/C=US/ST=CA/L=SF/O=MyOrg/OU=IT/CN=vault-client"

# Generate client certificate
openssl x509 -req -in client.csr -CA ca.crt -CAkey ca.key -CAcreateserial -out client.crt -days 365

# Create PKCS12 keystore for Java applications
openssl pkcs12 -export -out client-cert.p12 -inkey client.key -in client.crt -certfile ca.crt -password pass:keystore-password

# Create Java truststore
keytool -import -trustcacerts -alias vault-ca -file ca.crt -keystore truststore.jks -storepass truststore-password -noprompt

echo "Certificate generation completed!"
echo "Files created:"
echo "- ca.crt (CA certificate)"
echo "- vault.crt, vault.key (Vault server certificates)"
echo "- client.crt, client.key (Client certificates)"
echo "- client-cert.p12 (Java PKCS12 keystore)"
echo "- truststore.jks (Java truststore)"

# Clean up CSR files
rm -f *.csr vault.ext