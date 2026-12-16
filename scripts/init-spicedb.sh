#!/usr/bin/env sh
set -eu

: "${SPICEDB_TOKEN:?Set SPICEDB_TOKEN before initializing SpiceDB}"
SPICEDB_ENDPOINT="${SPICEDB_ENDPOINT:-http://localhost:8443}"
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
RESOURCE_DIR="$SCRIPT_DIR/../src/main/resources/spicedb"

curl --fail-with-body --silent --show-error \
  --connect-timeout 2 --max-time 10 \
  -H "Authorization: Bearer $SPICEDB_TOKEN" \
  -H 'Content-Type: application/json' \
  --data-binary "@$RESOURCE_DIR/schema.json" \
  "$SPICEDB_ENDPOINT/v1/schema/write"

curl --fail-with-body --silent --show-error \
  --connect-timeout 2 --max-time 10 \
  -H "Authorization: Bearer $SPICEDB_TOKEN" \
  -H 'Content-Type: application/json' \
  --data-binary "@$RESOURCE_DIR/demo-relationships.json" \
  "$SPICEDB_ENDPOINT/v1/relationships/write"

CHECK_RESPONSE=$(curl --fail-with-body --silent --show-error \
  --connect-timeout 2 --max-time 10 \
  -H "Authorization: Bearer $SPICEDB_TOKEN" \
  -H 'Content-Type: application/json' \
  --data '{"consistency":{"fullyConsistent":true},"resource":{"objectType":"route","objectId":"organizer"},"permission":"access","subject":{"object":{"objectType":"user","objectId":"dvega"}}}' \
  "$SPICEDB_ENDPOINT/v1/permissions/check")
case "$CHECK_RESPONSE" in
  *PERMISSIONSHIP_HAS_PERMISSION*) ;;
  *) printf 'Organizer check failed for SpiceDB subject user:dvega on route:organizer.\n' >&2; exit 1 ;;
esac

HOME_CHECK_RESPONSE=$(curl --fail-with-body --silent --show-error \
  --connect-timeout 2 --max-time 10 \
  -H "Authorization: Bearer $SPICEDB_TOKEN" \
  -H 'Content-Type: application/json' \
  --data '{"consistency":{"fullyConsistent":true},"resource":{"objectType":"route","objectId":"home"},"permission":"access","subject":{"object":{"objectType":"user","objectId":"dvega"}}}' \
  "$SPICEDB_ENDPOINT/v1/permissions/check")
case "$HOME_CHECK_RESPONSE" in
  *PERMISSIONSHIP_HAS_PERMISSION*) ;;
  *) printf 'Landing-page check failed for SpiceDB subject user:dvega on route:home.\n' >&2; exit 1 ;;
esac

printf '\nSpiceDB schema and demo relationships initialized; user:dvega can access route:organizer and route:home.\n'
