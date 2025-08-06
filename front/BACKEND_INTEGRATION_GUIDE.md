# 백엔드 통합 가이드

이 문서는 MSW 기반 프론트엔드 개발을 실제 백엔드와 연결하는 과정을 설명합니다.

## 📋 통합 준비 체크리스트

### ✅ 사전 준비 사항
- [ ] 백엔드 API 서버 준비 완료
- [ ] API 엔드포인트 URL 확인
- [ ] CORS 설정 확인 (개발/프로덕션)
- [ ] 인증 방식 협의 (JWT, Session 등)
- [ ] API 응답 형식 검증

## 🔄 단계별 통합 프로세스

### 1단계: 환경 변수 설정

#### 개발 환경 설정
```bash
# .env.development
VUE_APP_API_BASE_URL=http://localhost:8080/api
# 또는 백엔드 개발 서버 URL
VUE_APP_API_BASE_URL=http://backend.dev.com/api
```

#### 프로덕션 환경 설정
```bash
# .env.production
VUE_APP_API_BASE_URL=https://api.production.com
```

### 2단계: MSW 비활성화

MSW는 프로덕션 빌드에서 자동으로 비활성화됩니다.

```javascript
// main.js (현재 구현된 상태)
if (process.env.NODE_ENV === 'development') {
  await startMocking() // 프로덕션에서는 실행되지 않음
}
```

### 3단계: API 응답 형식 검증

현재 구현된 API 응답 형식이 백엔드와 일치하는지 확인:

```javascript
// 현재 구현된 응답 형식
{
  "success": true,
  "code": 200,
  "message": "성공 메시지",
  "data": {
    // 실제 데이터
  }
}
```

만약 백엔드 응답 형식이 다르다면 `apiService.js`의 응답 처리 로직을 수정해야 합니다.

### 4단계: CORS 설정 확인

백엔드에서 프론트엔드 도메인에 대한 CORS를 허용해야 합니다:

```javascript
// 백엔드에서 설정해야 할 CORS 헤더
Access-Control-Allow-Origin: http://localhost:3000 (개발)
Access-Control-Allow-Origin: https://yourdomain.com (프로덕션)
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
Access-Control-Allow-Headers: Content-Type, Authorization
```

### 5단계: 테스트 및 검증

1. **개발 환경 테스트**
   ```bash
   npm run dev
   ```

2. **프로덕션 빌드 테스트**
   ```bash
   npm run build
   npm run preview
   ```

3. **API 연결 확인**
   - 브라우저 개발자 도구 Network 탭에서 실제 API 호출 확인
   - 에러 응답 처리 테스트
   - 로딩 상태 확인

## 🗑️ 정리해야 할 파일들

### 즉시 삭제 가능한 파일들

```bash
# MSW 관련 파일들 (백엔드 연결 후 불필요)
front/src/mocks/                     # 전체 디렉토리
├── handlers.js                      # MSW 핸들러
└── browser.js                       # MSW 브라우저 설정

front/src/services/mockApi.js        # 기존 Mock API (이미 deprecated)
front/src/components/common/ErrorTestPanel.vue  # 에러 테스트 패널
front/public/mockServiceWorker.js    # MSW Service Worker 파일
```

### 선택적 삭제 파일들

```bash
# 개발 시에만 필요한 파일들 (프로덕션에서는 삭제 가능)
front/MSW_MIGRATION_GUIDE.md        # MSW 마이그레이션 문서
front/BACKEND_INTEGRATION_GUIDE.md  # 이 문서 (통합 완료 후)
```

### 수정이 필요한 파일들

#### 1. `front/src/main.js`
```javascript
// MSW 관련 코드 제거
- import { startMocking } from '@/mocks/browser'

// 조건부 MSW 시작 코드 제거
- if (process.env.NODE_ENV === 'development') {
-   await startMocking()
- }

// 단순화된 앱 시작
const app = createApp(App)
registerPlugins(app)
app.mount('#app')
```

#### 2. `front/src/pages/DashboardView.vue`
```javascript
// ErrorTestPanel 제거
- import ErrorTestPanel from '@/components/common/ErrorTestPanel.vue'

// 템플릿에서 제거
- <ErrorTestPanel />
```

#### 3. `front/src/services/apiService.js`
백엔드 응답 형식이 다르다면 응답 처리 로직 수정:

```javascript
// 현재 코드 (MSW 대응)
if (response.success) {
  // MSW 응답 형식에 맞춘 처리
}

// 백엔드 연결 시 수정 예시
if (response.ok) {
  const data = await response.json()
  // 백엔드 응답 형식에 맞춘 처리
}
```

## 🔧 백엔드별 설정 가이드

### Express.js + Node.js
```javascript
// CORS 설정
const cors = require('cors')
app.use(cors({
  origin: process.env.FRONTEND_URL || 'http://localhost:3000',
  credentials: true
}))
```

### Spring Boot
```java
@CrossOrigin(origins = "${frontend.url:http://localhost:3000}")
@RestController
public class ApiController {
  // API 구현
}
```

### Django
```python
# settings.py
CORS_ALLOWED_ORIGINS = [
    "http://localhost:3000",  # 개발
    "https://yourdomain.com", # 프로덕션
]
```

### Flask
```python
from flask_cors import CORS

app = Flask(__name__)
CORS(app, origins=['http://localhost:3000'])
```

## 📊 API 엔드포인트 매핑

현재 프론트엔드에서 사용하는 API와 백엔드 구현이 필요한 엔드포인트:

| 프론트엔드 API | HTTP 메서드 | 백엔드 구현 필요 |
|---------------|-------------|-----------------|
| `/api/local` | POST | ✅ 지역 당일 통계 |
| `/api/regions` | GET | ✅ 지역 목록 조회 |
| `/api/regions/:id` | GET | ✅ 지역 상세 정보 |
| `/api/statistics/cumulative` | GET | ✅ 누적 통계 |
| `/api/statistics/daily` | GET | ✅ 일별 통계 |
| `/api/statistics/defect-types` | GET | ✅ 결함 유형별 통계 |
| `/api/statistics/regions` | GET | ✅ 지역별 통계 |

### API 요청/응답 예시

#### 지역 당일 통계 (`POST /api/local`)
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

## 🚀 배포 시 고려사항

### 1. 환경별 빌드 설정
```bash
# 개발 빌드 (MSW 포함)
npm run build:dev

# 프로덕션 빌드 (MSW 제외)
npm run build
```

### 2. 프록시 설정 (개발 시)
```javascript
// vite.config.js
export default {
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
}
```

### 3. 에러 처리 강화
백엔드 연결 시 더 세밀한 에러 처리가 필요할 수 있습니다:

```javascript
// apiService.js에 추가할 에러 처리
const handleApiError = (error, response) => {
  if (error.name === 'TypeError') {
    return '네트워크 연결을 확인해주세요'
  }
  
  switch (response?.status) {
    case 401:
      // 로그인 페이지로 리다이렉트
      router.push('/login')
      return '로그인이 필요합니다'
    case 403:
      return '접근 권한이 없습니다'
    case 429:
      return '너무 많은 요청입니다. 잠시 후 다시 시도해주세요'
    default:
      return error.message
  }
}
```

## ✅ 통합 완료 후 정리 스크립트

백엔드 연결이 완료된 후 실행할 정리 스크립트:

```bash
#!/bin/bash
# cleanup-msw.sh

echo "🧹 MSW 관련 파일 정리 중..."

# MSW 파일들 삭제
rm -rf front/src/mocks/
rm -f front/src/services/mockApi.js
rm -f front/src/components/common/ErrorTestPanel.vue
rm -f front/public/mockServiceWorker.js

# 문서 파일들 삭제 (선택사항)
rm -f front/MSW_MIGRATION_GUIDE.md
rm -f front/BACKEND_INTEGRATION_GUIDE.md

# MSW 패키지 제거
cd front
npm uninstall msw

echo "✅ MSW 정리 완료!"
echo "📝 main.js와 DashboardView.vue에서 MSW 관련 코드를 수동으로 제거해주세요."
```

## 트러블슈팅

### 자주 발생하는 문제들

#### 1. CORS 에러
```
Access to fetch at 'http://api.backend.com/api/local' from origin 'http://localhost:3000' has been blocked by CORS policy
```
**해결:** 백엔드에서 CORS 설정 확인

#### 2. 응답 형식 불일치
```
TypeError: Cannot read property 'success' of undefined
```
**해결:** 백엔드 응답 형식에 맞춰 `apiService.js` 수정

#### 3. 인증 토큰 전송
```javascript
// apiService.js에 인증 헤더 추가
const defaultOptions = {
  headers: {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${getAuthToken()}`,
    ...options.headers,
  },
  ...options,
}
```

---