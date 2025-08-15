#!/bin/bash

set -e
echo "빌드 시작"
./gradlew clean build -x test
docker compose build
docker compose down
docker compose up -d
echo "빌드 완료"
