#!/usr/bin/env sh
set -eu

registry_url="${REGISTRY_URL:-http://localhost:8280}"
script_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
schema_file="${script_dir}/../contracts/schemas/order-created-v1.json"

jq -Rs '{
  artifactId: "order-created-v1",
  artifactType: "JSON",
  firstVersion: {
    version: "1.0.0",
    content: {content: ., contentType: "application/json"}
  }
}' "${schema_file}" | curl --fail-with-body --silent --show-error \
  -X POST \
  -H 'Content-Type: application/json' \
  --data-binary @- \
  "${registry_url}/apis/registry/v3/groups/rhaf/artifacts"

printf '\nRegistered rhaf/order-created-v1 in Apicurio Registry.\n'
