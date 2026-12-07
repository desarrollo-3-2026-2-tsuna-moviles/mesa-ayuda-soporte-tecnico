#!/usr/bin/env bash
# SCRUM-48 (RQ-03): Guion de las 16 peticiones de la matriz de autorización + 401 + auditoría.
# Uso: bash docs/mediciones/rq03-seguridad.sh
set -euo pipefail

KEYCLOAK_URL="${KEYCLOAK_URL:-http://localhost:8080}"
TIQUETES_URL="${TIQUETES_URL:-http://localhost:8081}"
PLAZOS_URL="${PLAZOS_URL:-http://localhost:8082}"

obtener_token() {
  local usuario="$1"
  local clave="$2"
  curl -sS -X POST "${KEYCLOAK_URL}/realms/mesa-ayuda/protocol/openid-connect/token" \
    -H "Content-Type: application/x-www-form-urlencoded" \
    -d "client_id=mesa-ayuda-web" \
    -d "grant_type=password" \
    -d "username=${usuario}" \
    -d "password=${clave}" | python3 -c "import sys,json; print(json.load(sys.stdin)['access_token'])"
}

echo "Obteniendo tokens de Keycloak..."
TOK_SOL1=$(obtener_token solicitante1 solicitante1)
TOK_SOL2=$(obtener_token solicitante2 solicitante2)
TOK_AGE1=$(obtener_token agente1 agente1)

FALLOS=0
verificar() {
  local op="$1" rol="$2" esperado="$3" metodo="$4" url="$5" token="$6" body="${7:-}"
  local resp codigo cuerpo
  if [[ -n "$body" ]]; then
    resp=$(curl -sS -w "\n%{http_code}" -X "$metodo" "$url" \
      ${token:+-H "Authorization: Bearer $token"} \
      -H "Content-Type: application/json" -d "$body")
  else
    resp=$(curl -sS -w "\n%{http_code}" -X "$metodo" "$url" \
      ${token:+-H "Authorization: Bearer $token"})
  fi
  codigo=$(echo "$resp" | tail -n1)
  cuerpo=$(echo "$resp" | sed '$d')

  local ok="OK"
  if [[ "$codigo" != "$esperado" ]]; then
    ok="FALLO"
    FALLOS=$((FALLOS + 1))
  fi
  printf "| %-28s | %-11s | %-8s | %-8s | %-5s |\n" "$op" "$rol" "$esperado" "$codigo" "$ok"
}

# Crear reporte base de solicitante1 para probar operaciones
T1_JSON=$(curl -sS -X POST "${TIQUETES_URL}/api/tiquetes" \
  -H "Authorization: Bearer ${TOK_SOL1}" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Reporte RQ03 secreto","descripcion":"Dato confidencial","categoria":"RED","prioridad":"ALTA"}')
T1_ID=$(echo "$T1_JSON" | python3 -c "import sys,json; print(json.load(sys.stdin)['numero'])")

# Crear reporte base de solicitante2 para probar cierre propio
T2_JSON=$(curl -sS -X POST "${TIQUETES_URL}/api/tiquetes" \
  -H "Authorization: Bearer ${TOK_SOL2}" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Reporte Sol2","descripcion":"Para cierre","categoria":"RED","prioridad":"MEDIA"}')
T2_ID=$(echo "$T2_JSON" | python3 -c "import sys,json; print(json.load(sys.stdin)['numero'])")
curl -sS -o /dev/null -X PUT "${TIQUETES_URL}/api/tiquetes/${T2_ID}/asignacion" -H "Authorization: Bearer ${TOK_AGE1}" -H "Content-Type: application/json" -d '{"agente":"agente1","realizadoPor":"agente1"}'
curl -sS -o /dev/null -X PUT "${TIQUETES_URL}/api/tiquetes/${T2_ID}/estado" -H "Authorization: Bearer ${TOK_AGE1}" -H "Content-Type: application/json" -d '{"estado":"EN_PROGRESO"}'
curl -sS -o /dev/null -X PUT "${TIQUETES_URL}/api/tiquetes/${T2_ID}/estado" -H "Authorization: Bearer ${TOK_AGE1}" -H "Content-Type: application/json" -d '{"estado":"RESUELTO"}'

echo "| Operación                    | Rol         | Esperado | Obtenido | Estado |"
echo "|------------------------------|-------------|----------|----------|--------|"

# 1-2. Registrar un reporte
verificar "1. Registrar reporte" "solicitante" "201" POST "${TIQUETES_URL}/api/tiquetes" "$TOK_SOL1" '{"titulo":"Prueba Sol","descripcion":"Detalle","categoria":"RED","prioridad":"BAJA"}'
verificar "2. Registrar reporte" "agente"      "201" POST "${TIQUETES_URL}/api/tiquetes" "$TOK_AGE1" '{"titulo":"Prueba Age","descripcion":"Detalle","categoria":"RED","prioridad":"BAJA"}'

# 3-4. Ver un reporte propio
verificar "3. Ver reporte propio" "solicitante" "200" GET "${TIQUETES_URL}/api/tiquetes/${T1_ID}" "$TOK_SOL1"
verificar "4. Ver reporte propio" "agente"      "200" GET "${TIQUETES_URL}/api/tiquetes/${T1_ID}" "$TOK_AGE1"

# 5-6. Ver un reporte ajeno
verificar "5. Ver reporte ajeno" "solicitante" "403" GET "${TIQUETES_URL}/api/tiquetes/${T1_ID}" "$TOK_SOL2"
verificar "6. Ver reporte ajeno" "agente"      "200" GET "${TIQUETES_URL}/api/tiquetes/${T1_ID}" "$TOK_AGE1"

# 7-8. Asignar o reasignar
verificar "7. Asignar/reasignar" "solicitante" "403" PUT "${TIQUETES_URL}/api/tiquetes/${T1_ID}/asignacion" "$TOK_SOL1" '{"agente":"agente1","realizadoPor":"solicitante1"}'
verificar "8. Asignar/reasignar" "agente"      "200" PUT "${TIQUETES_URL}/api/tiquetes/${T1_ID}/asignacion" "$TOK_AGE1" '{"agente":"agente1","realizadoPor":"agente1"}'

# 9-10. Cambiar el estado
verificar "9. Cambiar estado"  "solicitante" "403" PUT "${TIQUETES_URL}/api/tiquetes/${T1_ID}/estado" "$TOK_SOL1" '{"estado":"EN_PROGRESO"}'
verificar "10. Cambiar estado" "agente"      "200" PUT "${TIQUETES_URL}/api/tiquetes/${T1_ID}/estado" "$TOK_AGE1" '{"estado":"EN_PROGRESO"}'

# 11-12. Cerrar un reporte (solicitante solo el propio si está RESUELTO)
verificar "11. Cerrar propio (RESUELTO)" "solicitante" "200" PUT "${TIQUETES_URL}/api/tiquetes/${T2_ID}/estado" "$TOK_SOL2" '{"estado":"CERRADO"}'
curl -sS -o /dev/null -X PUT "${TIQUETES_URL}/api/tiquetes/${T1_ID}/estado" -H "Authorization: Bearer ${TOK_AGE1}" -H "Content-Type: application/json" -d '{"estado":"RESUELTO"}'
verificar "12. Cerrar (RESUELTO)"        "agente"      "200" PUT "${TIQUETES_URL}/api/tiquetes/${T1_ID}/estado" "$TOK_AGE1" '{"estado":"CERRADO"}'

# 13-14. Editar tabla de compromisos
verificar "13. Editar compromisos" "solicitante" "403" PUT "${PLAZOS_URL}/api/compromisos/1" "$TOK_SOL1" '{"horasRespuesta":4}'
verificar "14. Editar compromisos" "agente"      "200" PUT "${PLAZOS_URL}/api/compromisos/1" "$TOK_AGE1" '{"horasRespuesta":4}'

# 15-16. Ver tablero de vencimientos
verificar "15. Ver tablero" "solicitante" "403" GET "${PLAZOS_URL}/api/tablero" "$TOK_SOL1"
verificar "16. Ver tablero" "agente"      "200" GET "${PLAZOS_URL}/api/tablero" "$TOK_AGE1"

# Petición sin token -> 401
verificar "17. Sin token (401)" "anónimo" "401" GET "${TIQUETES_URL}/api/tiquetes" ""

echo ""
echo "Auditoría de rechazos en tiquetes-service:"
curl -sS "${TIQUETES_URL}/api/auditoria/rechazos" -H "Authorization: Bearer ${TOK_AGE1}" | head -c 500
echo ""
echo "Auditoría de rechazos en plazos-service:"
curl -sS "${PLAZOS_URL}/api/auditoria/rechazos" -H "Authorization: Bearer ${TOK_AGE1}" | head -c 500
echo ""

exit $FALLOS
