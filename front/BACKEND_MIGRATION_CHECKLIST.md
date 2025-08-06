# 백엔드 연결 체크리스트

이 문서는 MSW에서 실제 백엔드로 전환하는 과정을 단계별로 체크할 수 있는 체크리스트입니다.

## 📋 사전 준비

### 백엔드 팀과 협의
- [ ] API 엔드포인트 URL 확정
- [ ] 요청/응답 형식 협의 완료
- [ ] 인증 방식 결정 (JWT, Session, API Key 등)
- [ ] CORS 설정 방법 협의
- [ ] 에러 코드 및 메시지 형식 협의

### 개발 환경 점검
- [ ] 백엔드 개발 서버 접근 가능 확인
- [ ] API 테스트 도구 준비 (Postman, Insomnia 등)
- [ ] 프론트엔드 빌드 환경 테스트 완료

## 🔧 설정 변경

### 1. 환경 변수 설정
- [ ] `.env.development` 파일에 백엔드 개발 서버 URL 설정
- [ ] `.env.production` 파일에 백엔드 프로덕션 서버 URL 설정
- [ ] API Base URL 형식 확인 (예: `http://localhost:8080/api`)

### 2. 네트워크 설정
- [ ] CORS 설정이 백엔드에 적용되었는지 확인
- [ ] 프록시 설정 필요 시 `vite.config.js` 수정
- [ ] 로컬 HTTPS 설정 필요 시 인증서 준비

## 🗑️ MSW 관련 파일 정리

### 자동 정리 (스크립트 사용)
- [ ] Windows: `.\cleanup-msw.ps1` 실행
- [ ] Linux/Mac: `./cleanup-msw.sh` 실행

### 수동 정리 (스크립트 미사용 시)
#### 삭제할 파일/디렉토리
- [ ] `src/mocks/` 전체 디렉토리
- [ ] `src/services/mockApi.js`
- [ ] `src/components/common/ErrorTestPanel.vue`
- [ ] `public/mockServiceWorker.js`
- [ ] `MSW_MIGRATION_GUIDE.md`
- [ ] `BACKEND_INTEGRATION_GUIDE.md`
- [ ] `cleanup-msw.sh`
- [ ] `cleanup-msw.ps1`

#### MSW 패키지 제거
- [ ] `npm uninstall msw` 실행

## ✏️ 코드 수정

### 1. `src/main.js` 수정
- [ ] MSW import 제거: `import { startMocking } from '@/mocks/browser'`
- [ ] MSW 시작 코드 전체 제거
- [ ] 단순한 앱 시작 코드로 변경

**수정 전:**
```javascript
import { startMocking } from '@/mocks/browser'

const startApp = async () => {
  if (process.env.NODE_ENV === 'development') {
    await startMocking()
  }
  const app = createApp(App)
  registerPlugins(app)
  app.mount('#app')
}
startApp()
```

**수정 후:**
```javascript
const app = createApp(App)
registerPlugins(app)
app.mount('#app')
```

### 2. `src/pages/DashboardView.vue` 수정
- [ ] ErrorTestPanel import 제거
- [ ] `<ErrorTestPanel />` 태그 제거

### 3. `src/services/apiService.js` 검토
- [ ] 백엔드 응답 형식과 일치하는지 확인
- [ ] 필요시 응답 처리 로직 수정
- [ ] 인증 헤더 추가 (필요한 경우)

## 🧪 테스트

### 개발 환경 테스트
- [ ] `npm run dev` 실행하여 개발 서버 시작
- [ ] 브라우저 콘솔에 MSW 관련 메시지 없는지 확인
- [ ] Network 탭에서 실제 백엔드 API 호출 확인
- [ ] 각 페이지별 기능 정상 작동 확인

### API 연결 확인
- [ ] 지역 목록 조회 (`GET /api/regions`)
- [ ] 지역 당일 통계 (`POST /api/local`)
- [ ] 누적 통계 (`GET /api/statistics/cumulative`)
- [ ] 일별 통계 (`GET /api/statistics/daily`)
- [ ] 결함 유형별 통계 (`GET /api/statistics/defect-types`)
- [ ] 지역별 통계 (`GET /api/statistics/regions`)

### 에러 처리 테스트
- [ ] 400 Bad Request 에러 처리
- [ ] 401 Unauthorized 에러 처리
- [ ] 403 Forbidden 에러 처리
- [ ] 404 Not Found 에러 처리
- [ ] 500 Internal Server Error 처리
- [ ] 네트워크 연결 실패 처리

## 🚀 배포 준비

### 빌드 테스트
- [ ] `npm run build` 실행하여 프로덕션 빌드 확인
- [ ] 빌드된 파일에 MSW 관련 코드 포함되지 않았는지 확인
- [ ] `npm run preview`로 프로덕션 빌드 로컬 테스트

### 환경별 설정 확인
- [ ] 개발 환경: 백엔드 개발 서버 연결
- [ ] 스테이징 환경: 백엔드 스테이징 서버 연결
- [ ] 프로덕션 환경: 백엔드 프로덕션 서버 연결

## 🔍 최종 점검

### 기능 검증
- [ ] 모든 화면 정상 렌더링
- [ ] 지역 검색 기능 작동
- [ ] 통계 데이터 표시 정상
- [ ] 로딩 상태 표시 정상
- [ ] 에러 메시지 표시 정상

### 성능 확인
- [ ] 페이지 로딩 속도 확인
- [ ] API 응답 시간 측정
- [ ] 브라우저 콘솔 에러 없음
- [ ] 메모리 누수 없음

### 보안 점검
- [ ] 민감 정보 하드코딩 없음
- [ ] API 키 환경변수 처리 확인
- [ ] HTTPS 사용 확인 (프로덕션)

## 📚 문서화

### 팀 공유
- [ ] 백엔드 연결 완료 공지
- [ ] API 연동 방법 문서 업데이트
- [ ] 배포 가이드 업데이트
- [ ] 트러블슈팅 가이드 작성

### 코드 정리
- [ ] 주석 정리 및 업데이트
- [ ] TODO 주석 제거
- [ ] 버전 관리 시스템에 커밋

## ✅ 완료 후 확인사항

- [ ] MSW 관련 파일 모두 제거됨
- [ ] 백엔드 API 정상 연결
- [ ] 모든 기능 정상 작동
- [ ] 에러 처리 적절히 구현
- [ ] 성능 이슈 없음
- [ ] 팀원들에게 변경사항 공유 완료

---

## 🆘 문제 해결

### 자주 발생하는 문제

1. **CORS 에러**
   - 백엔드 팀에 CORS 설정 요청
   - 개발 시 프록시 설정 고려

2. **응답 형식 불일치**
   - API 문서와 실제 응답 비교
   - `apiService.js`의 응답 처리 로직 수정

3. **인증 토큰 전송 실패**
   - Authorization 헤더 추가
   - 토큰 저장/관리 방식 확인

4. **환경 변수 로딩 실패**
   - `.env` 파일 위치 확인
   - 변수명 `VUE_APP_` 접두사 확인

---

**체크리스트 작성일:** 2025년 1월 28일  
**예상 소요 시간:** 2-4시간  
**담당자:** 프론트엔드 개발팀