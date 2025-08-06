# MSW 정리 스크립트 (PowerShell 버전)
# 백엔드 연결 완료 후 실행하여 MSW 관련 파일들을 정리합니다.

Write-Host "🧹 MSW 관련 파일 정리를 시작합니다..." -ForegroundColor Yellow
Write-Host ""

# 현재 디렉토리 확인
if (!(Test-Path "package.json")) {
    Write-Host "❌ 오류: front 디렉토리에서 실행해주세요." -ForegroundColor Red
    Write-Host "사용법: cd front; .\cleanup-msw.ps1" -ForegroundColor Red
    exit 1
}

# 사용자 확인
Write-Host "⚠️  이 스크립트는 다음 파일들을 삭제합니다:" -ForegroundColor Yellow
Write-Host "   - src/mocks/ (전체 디렉토리)"
Write-Host "   - src/services/mockApi.js"
Write-Host "   - src/components/common/ErrorTestPanel.vue"
Write-Host "   - public/mockServiceWorker.js"
Write-Host "   - MSW_MIGRATION_GUIDE.md"
Write-Host "   - BACKEND_INTEGRATION_GUIDE.md"
Write-Host "   - cleanup-msw.ps1 (이 스크립트)"
Write-Host "   - cleanup-msw.sh"
Write-Host ""
Write-Host "또한 MSW npm 패키지를 제거합니다." -ForegroundColor Yellow
Write-Host ""

$confirmation = Read-Host "계속하시겠습니까? (y/N)"
if ($confirmation -ne 'y' -and $confirmation -ne 'Y') {
    Write-Host "❌ 취소되었습니다." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "🗑️  파일 삭제 중..." -ForegroundColor Green

# MSW 관련 파일들 삭제
$filesToRemove = @(
    "src\mocks",
    "src\services\mockApi.js",
    "src\components\common\ErrorTestPanel.vue",
    "public\mockServiceWorker.js",
    "MSW_MIGRATION_GUIDE.md",
    "BACKEND_INTEGRATION_GUIDE.md",
    "cleanup-msw.sh"
)

foreach ($file in $filesToRemove) {
    if (Test-Path $file) {
        Remove-Item -Path $file -Recurse -Force
        Write-Host "  ✅ 삭제됨: $file" -ForegroundColor Green
    } else {
        Write-Host "  ⚠️  없음: $file" -ForegroundColor Yellow
    }
}

# MSW 패키지 제거
Write-Host ""
Write-Host "📦 npm 패키지 제거 중..." -ForegroundColor Blue

try {
    $mswCheck = npm list msw 2>$null
    if ($LASTEXITCODE -eq 0) {
        npm uninstall msw
        if ($LASTEXITCODE -eq 0) {
            Write-Host "  ✅ MSW 패키지 제거 완료" -ForegroundColor Green
        } else {
            Write-Host "  ❌ MSW 패키지 제거 실패" -ForegroundColor Red
        }
    } else {
        Write-Host "  ⚠️  MSW 패키지가 설치되어 있지 않습니다" -ForegroundColor Yellow
    }
} catch {
    Write-Host "  ❌ npm 명령 실행 중 오류 발생" -ForegroundColor Red
}

Write-Host ""
Write-Host "✅ MSW 정리가 완료되었습니다!" -ForegroundColor Green
Write-Host ""
Write-Host "📝 수동으로 제거해야 할 코드:" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. src/main.js:" -ForegroundColor White
Write-Host "   - import { startMocking } from '@/mocks/browser'"
Write-Host "   - MSW 시작 관련 코드 전체"
Write-Host ""
Write-Host "2. src/pages/DashboardView.vue:" -ForegroundColor White
Write-Host "   - import ErrorTestPanel from '@/components/common/ErrorTestPanel.vue'"
Write-Host "   - <ErrorTestPanel /> 태그"
Write-Host ""
Write-Host "3. src/services/apiService.js (필요시):" -ForegroundColor White
Write-Host "   - 백엔드 응답 형식에 맞춰 응답 처리 로직 수정"
Write-Host ""
Write-Host "4. 환경 변수 설정:" -ForegroundColor White
Write-Host "   - .env.development 또는 .env.production에 VUE_APP_API_BASE_URL 설정"
Write-Host ""

# 이 스크립트 자체도 삭제
Write-Host "🗑️  정리 스크립트 자체를 삭제합니다..." -ForegroundColor Yellow
$scriptPath = $MyInvocation.MyCommand.Path
Remove-Item -Path $scriptPath -Force

Write-Host ""
Write-Host "🎉 모든 정리가 완료되었습니다!" -ForegroundColor Green
Write-Host "이제 백엔드 API에 연결할 준비가 되었습니다." -ForegroundColor Green