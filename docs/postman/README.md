# Postman - SOL API

Arquivos:

- `SOL_API_Automated.postman_collection.json`: collection com testes e variaveis automaticas.
- `SOL_API_Automated.postman_environment.json`: environment local para Docker.

Como usar no Postman:

1. Importe a collection e o environment.
2. Selecione o environment `SOL API - Local Docker`.
3. Rode a collection a partir de `00 - Reset automated data`.

Como usar com Newman:

```bash
newman run docs/postman/SOL_API_Automated.postman_collection.json \
  -e docs/postman/SOL_API_Automated.postman_environment.json
```

Admin de desenvolvimento:

As migrations `V4__seed_development_admin.sql` e `V5__upsert_development_admin_password.sql` criam/corrigem um admin para teste:

```text
Email: admin@sol.test
Senha: password123
```

Se o banco Docker ja estava rodando antes dessas migrations, suba o backend novamente com build para o Flyway aplicar a `V4`/`V5`:

```bash
sudo docker compose up --build -d
```
