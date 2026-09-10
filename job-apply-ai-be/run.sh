#!/usr/bin/env bash
# ./mvnw spring-boot:run sozinho não carrega .env — só o docker-compose faz
# isso pros containers. Sem isso, ANTHROPIC_API_KEY chega vazia no Spring e
# toda chamada à API da Claude falha com 401. Este script só garante que o
# .env do diretório entra no ambiente antes de subir a aplicação.
set -euo pipefail
cd "$(dirname "$0")"

if [ -f .env ]; then
  set -a
  source .env
  set +a
fi

./mvnw spring-boot:run
