#!/usr/bin/env bash

echo "프론트 서버 배포 중..."
docker compose down
docker compose build --no-cache
docker compose up -d
echo "프론트 서버 배포 완료"