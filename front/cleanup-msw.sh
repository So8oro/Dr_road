#!/bin/bash

# MSW 정리 스크립트
# 백엔드 연결 완료 후 실행하여 MSW 관련 파일들을 정리합니다.

echo "🧹 MSW 관련 파일 정리를 시작합니다..."
echo ""

# 현재 디렉토리 확인
if [ ! -f "package.json" ]; then
    echo "❌ 오류: front 디렉토리에서 실행해주세요."
    echo "사용법: cd front && ./cleanup-msw.sh"
    exit 1
fi

# 사용자 확인
echo "⚠️  이 스크립트는 다음 파일들을 삭제합니다:"
echo "   - src/mocks/ (전체 디렉토리)"
echo "   - src/services/mockApi.js"
echo "   - src/components/common/ErrorTestPanel.vue"
echo "   - public/mockServiceWorker.js"
echo "   - MSW_MIGRATION_GUIDE.md"
echo "   - BACKEND_INTEGRATION_GUIDE.md"
echo "   - cleanup-msw.sh (이 스크립트)"
echo ""
echo "또한 MSW npm 패키지를 제거합니다."
echo ""

read -p "계속하시겠습니까? (y/N): " -n 1 -r
echo ""

if [[ ! $REPLY =~ ^[Yy]$ ]]; then
    echo "❌ 취소되었습니다."
    exit 1
fi

echo ""
echo "🗑️  파일 삭제 중..."

# MSW 관련 파일들 삭제
files_to_remove=(
    "src/mocks/"
    "src/services/mockApi.js"
    "src/components/common/ErrorTestPanel.vue"
    "public/mockServiceWorker.js"
    "MSW_MIGRATION_GUIDE.md"
    "BACKEND_INTEGRATION_GUIDE.md"
)

for file in "${files_to_remove[@]}"; do
    if [ -e "$file" ]; then
        rm -rf "$file"
        echo "  ✅ 삭제됨: $file"
    else
        echo "  ⚠️  없음: $file"
    fi
done

# MSW 패키지 제거
echo ""
echo "📦 npm 패키지 제거 중..."
if npm list msw >/dev/null 2>&1; then
    npm uninstall msw
    echo "  ✅ MSW 패키지 제거 완료"
else
    echo "  ⚠️  MSW 패키지가 설치되어 있지 않습니다"
fi

echo ""
echo "✅ MSW 정리가 완료되었습니다!"
echo ""
echo "📝 수동으로 제거해야 할 코드:"
echo ""
echo "1. src/main.js:"
echo "   - import { startMocking } from '@/mocks/browser'"
echo "   - MSW 시작 관련 코드 전체"
echo ""
echo "2. src/pages/DashboardView.vue:"
echo "   - import ErrorTestPanel from '@/components/common/ErrorTestPanel.vue'"
echo "   - <ErrorTestPanel /> 태그"
echo ""
echo "3. src/services/apiService.js (필요시):"
echo "   - 백엔드 응답 형식에 맞춰 응답 처리 로직 수정"
echo ""
echo "4. 환경 변수 설정:"
echo "   - .env.development 또는 .env.production에 VUE_APP_API_BASE_URL 설정"
echo ""

# 이 스크립트 자체도 삭제
echo "🗑️  정리 스크립트 자체를 삭제합니다..."
rm -- "$0"

echo ""
echo "🎉 모든 정리가 완료되었습니다!"
echo "이제 백엔드 API에 연결할 준비가 되었습니다."