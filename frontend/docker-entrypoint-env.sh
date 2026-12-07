#!/bin/sh
set -e
cat <<EOF > /usr/share/nginx/html/env.js
window.__APP_CONFIG__ = {
  keycloakUrl: "${KEYCLOAK_URL:-http://localhost:8080}",
  tiquetesApiUrl: "${TIQUETES_API_URL:-http://localhost:8081}",
  plazosApiUrl: "${PLAZOS_API_URL:-http://localhost:8082}"
};
EOF
