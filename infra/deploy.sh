#!/usr/bin/env bash
# Deploy ChronoShop by pulling pre-built images from ghcr.io and starting the
# stack - no source build involved, unlike local dev's "docker compose up -d --build".
# Usage: infra/deploy.sh [tag]   (tag defaults to "latest")
set -euo pipefail

TAG="${1:-latest}"
cd "$(dirname "$0")/.."

export IMAGE_TAG="$TAG"

echo "Deploying ChronoShop (image tag: $IMAGE_TAG)"
docker compose pull
docker compose up -d --wait --wait-timeout 300
