# MSW 마이그레이션 가이드

이 문서는 기존 Mock API에서 MSW (Mock Service Worker)로의 전환 과정을 설명합니다.

## 📋 변경 사항 요약

### 이전 방식 vs MSW 방식

| 구분 | 이전 방식 | MSW 방식 |
|------|-----------|----------|
| **API 호출** | `mockApi.getCurrentStatus()` | `fetch('/api/local', { method: 'POST' })` |
| **에러 처리** | 단순 함수 에러 | 실제 HTTP 상태 코드 |
| **네트워크 시뮬레이션** | 불가능 | Service Worker로 실제 요청 가로채기 |
| **브라우저 DevTools** | 지원 안함 | Network 탭에서 확인 가능 |
| **백엔드 통합** | 코드 변경 필요 | URL만 변경 |

## 🔧 주요 변경 파일

### 1. 새로 추가된 파일
- `src/mocks/handlers.js` - MSW 요청 핸들러
- `src/mocks/browser.js` - 브라우저 통합 설정
- `src/services/apiService.js` - 실제 HTTP 요청 서비스
- `src/components/common/ErrorTestPanel.vue` - 에러 테스트 패널
- `MSW_MIGRATION_GUIDE.md` - 이 문서

### 2. 수정된 파일
- `src/main.js` - MSW 초기화 추가
- `src/stores/statistics.js` - mockApi → apiService로 변경
- `src/stores/regions.js` - mockApi → apiService로 변경
- `src/pages/DashboardView.vue` - ErrorTestPanel 추가
- `src/services/mockApi.js` - DEPRECATED 표시

## 🆕 새로운 API 스펙

### 지역 당일 통계 API

**Endpoint:** `POST /api/local`

**Request:**
```json
{
  "loc_type": "city",
  "location": "강남구"
}
```

**Response:**
```json
{
  "success": true,
  "code": 200,
  "message": "지역 당일 통계를 성공적으로 조회했습니다.",
  "data": {
    "new": 5,
    "complete": 7,
    "incomplete": 5
  }
}
```

**지역 타입:**
- `province` - 도/시
- `city` - 시/구
- `district` - 동/면

## 🚀 MSW 사용법

### 1. 개발 환경에서 자동 시작
MSW는 개발 환경에서 자동으로 시작됩니다.

```javascript
// main.js에서 자동 초기화
if (process.env.NODE_ENV === 'development') {
  await startMocking()
}
```

### 2. 브라우저 콘솔에서 제어
```javascript
// MSW 중지
window.msw.stop()

// MSW 재시작
window.msw.start()

// 핸들러 초기화
window.msw.resetHandlers()
```

### 3. Store에서 API 호출
```javascript
// 이전 방식
const response = await mockApi.getCurrentStatus()

// MSW 방식
const response = await apiService.getLocalStatistics('city', '강남구')
```

## 🧪 에러 테스트

### ErrorTestPanel 사용
개발 환경에서 대시보드 상단에 표시되는 에러 테스트 패널을 통해 다양한 에러 시나리오를 테스트할 수 있습니다.

**테스트 가능한 에러:**
- 400 Bad Request
- 401 Unauthorized  
- 403 Forbidden
- 404 Not Found
- 503 Service Unavailable
- 네트워크 에러
- 타임아웃 (30초)

### 프로그래밍 방식 에러 테스트
```javascript
import { testApiService } from '@/services/apiService'

// 400 에러 테스트
try {
  await testApiService.testBadRequest()
} catch (error) {
  console.log('에러 상태:', error.status) // 400
  console.log('에러 메시지:', error.message)
}
```

## 📊 HTTP 상태 코드별 에러 처리

```javascript
// apiService.js에서 자동 처리
if (!response.ok) {
  const errorData = await response.json().catch(() => ({}))
  const error = new Error(errorData.message || `HTTP Error: ${response.status}`)
  error.status = response.status
  error.code = errorData.code || response.status
  error.response = errorData
  throw error
}
```

## 🔄 백엔드 통합 준비

### 1. 환경 변수 설정
```javascript
// .env.production
VUE_APP_API_BASE_URL=https://api.production.com

// .env.development
VUE_APP_API_BASE_URL=/api
```

### 2. 프로덕션 빌드 시 MSW 제외
```javascript
// main.js
if (process.env.NODE_ENV === 'development') {
  await startMocking() // 프로덕션에서는 실행되지 않음
}
```

### 3. 실제 백엔드 연결
MSW를 제거하고 `VUE_APP_API_BASE_URL`만 변경하면 즉시 실제 백엔드와 연결됩니다.

## 🎯 장점

### 1. 실제 HTTP 요청 시뮬레이션
- Service Worker를 통한 실제 네트워크 요청 가로채기
- 브라우저 DevTools에서 확인 가능
- 실제 환경과 동일한 디버깅 경험

### 2. 풍부한 에러 시나리오
- HTTP 상태 코드별 에러 처리
- 네트워크 에러 시뮬레이션
- 타임아웃 및 연결 실패 테스트

### 3. 백엔드 통합 용이성
- 동일한 API 호출 패턴
- URL만 변경하면 즉시 전환 가능
- 최소한의 코드 변경

### 4. 개발자 경험 향상
- 실시간 에러 테스트 패널
- 브라우저 콘솔에서 제어 가능
- 테스트와 개발에서 동일한 mock 사용

## 📝 마이그레이션 체크리스트

- [x] MSW 패키지 설치
- [x] Service Worker 파일 생성
- [x] MSW 핸들러 구현
- [x] 브라우저 통합 설정
- [x] API 서비스 전환
- [x] Store 업데이트
- [x] 에러 테스트 패널 추가
- [x] 기존 mockApi deprecated 처리
- [x] 문서 작성

## 🔗 참고 자료

- [MSW 공식 문서](https://mswjs.io/docs/quick-start)
- [MSW 브라우저 통합](https://mswjs.io/docs/integrations/browser)
- [MSW 에러 처리](https://mswjs.io/docs/recipes/network-behavior-overrides)

---

📅 **마이그레이션 완료일:** 2025년 1월 28일  
🔧 **MSW 버전:** 2.x  
✨ **새로운 기능:** 실제 HTTP 요청 시뮬레이션, 에러 테스트 패널