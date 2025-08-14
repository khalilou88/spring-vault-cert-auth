setup:
	@echo "Setting up Vault with certificate authentication..."
	@mkdir -p vault-config init-scripts certs
	@chmod +x certs/generate-certs.sh init-scripts/init-vault.sh
	@./certs/generate-certs.sh
	@echo "Starting Vault with Docker Compose..."
	@docker compose up -d

clean:
	@echo "Cleaning up..."
	@docker compose down -v
	@docker system prune -f
	@rm -rf certs/* vault-data

logs:
	@docker compose logs -f vault

status:
	@docker compose ps
	@echo ""
	@echo "Vault status:"
	@docker exec vault-server vault status 2>/dev/null || echo "Vault not ready"

.PHONY: setup clean logs status