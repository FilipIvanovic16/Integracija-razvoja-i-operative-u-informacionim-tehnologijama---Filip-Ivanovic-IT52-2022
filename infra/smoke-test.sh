#!/usr/bin/env bash
# Post-deploy smoke test: every service must answer its health endpoint with 200.
set -uo pipefail

ENDPOINTS=(
  "http://localhost:8080/actuator/health"
  "http://localhost:8081/actuator/health"
  "http://localhost:8082/actuator/health"
  "http://localhost:8083/actuator/health"
  "http://localhost:8084/actuator/health"
  "http://localhost:8085/actuator/health"
  "http://localhost:5173/"
)

failed=0
for url in "${ENDPOINTS[@]}"; do
  status=$(curl -s -o /dev/null -w "%{http_code}" --max-time 10 "$url")
  if [ "$status" = "200" ]; then
    echo "OK   $url"
  else
    echo "FAIL $url -> $status"
    failed=1
  fi
done

exit $failed
