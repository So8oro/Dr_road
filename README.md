# Dr. 길 - 도로 균열 감지 시스템

## 🚗 프로젝트 개요

Dr. 길은 AI 기반 도로 균열 감지 및 분석 시스템입니다. 실시간으로 도로 균열을 탐지하고, 수집된 데이터를 통계적으로 분석하여 도로 안전 관리를 지원합니다.

### 주요 기능
- 🔍 **실시간 도로 균열 감지**: YOLACT 모델을 활용한 AI 기반 균열 탐지
- 📊 **통계 대시보드**: 지역별, 기간별, 유형별 균열 현황 분석
- 🗺️ **지도 시각화**: Kakao Map API를 통한 균열 위치 표시
- 🚙 **임베디드 시스템**: Qt 기반 차량용 단말기 애플리케이션
- 📈 **모니터링**: Prometheus + Grafana를 통한 시스템 모니터링

## 🏗️ 시스템 아키텍처

```mermaid
graph TB
    %% 차량 및 임베디드 시스템
    Car[🚗 차량] --> Display[🖥️ 디스플레이]
    Display --> YOLACT[NVIDIA<br/>YOLACT 인스턴스 분할 모델]
    
    %% 센서들
    IMU[🧭 IMU<br/>자력, 가속도 I2C] --> YOLACT
    GPS[📍 GPS<br/>위도, 경도 UART] --> YOLACT
    Camera[📷 Dr.길<br/>카메라] --> YOLACT
    
    %% 웹 숏컷 데이터 전송
    YOLACT -->|웹 숏컷 데이터 전송| CloudInfra[☁️ AWS EC2]
    
    %% 클라우드 인프라
    subgraph CloudInfra[☁️ Amazon EC2]
        Client[👤 CLIENT] --> Nginx[🌐 NGINX]
        
        %% 프록시 프로세서
        Nginx -->|프록시 프로세서| SpringBoot[🌱 Spring Boot]
        
        %% 캐시 조회
        SpringBoot -->|캐시 조회| Redis[🔴 Redis]
        
        %% 이미지 업로드
        SpringBoot -->|이미지 업로드| S3[📦 S3]
        
        %% 검색/집계 조회
        SpringBoot -->|검색/집계 조회| Elastic[🔍 Elasticsearch]
        
        %% 인덱싱 등 기타
        SpringBoot -->|인덱싱 등 기타| MySQL[🗄️ MySQL]
        
        %% 프론트엔드 연결
        Nginx --> Vue[💚 Vue.js]
        
        %% 이미지 조회
        Vue -->|이미지 조회| S3
        
        %% 모니터링 시스템
        subgraph Monitoring[📊 모니터링]
            Grafana[📈 Grafana]
            Prometheus[📊 Prometheus]
        end
        
        MySQL -->|인덱싱 등 기타| Elastic
        SpringBoot --> Prometheus
        Prometheus --> Grafana
    end
    
    %% 스타일링
    classDef embeddedSystem fill:#e1f5fe,stroke:#01579b,stroke-width:2px
    classDef cloudService fill:#f3e5f5,stroke:#4a148c,stroke-width:2px
    classDef database fill:#fff3e0,stroke:#e65100,stroke-width:2px
    classDef frontend fill:#e8f5e8,stroke:#1b5e20,stroke-width:2px
    classDef monitoring fill:#fce4ec,stroke:#880e4f,stroke-width:2px
    
    class Car,Display,YOLACT,IMU,GPS,Camera embeddedSystem
    class SpringBoot,Nginx cloudService
    class MySQL,Redis,Elastic,S3 database
    class Vue,Client frontend
    class Grafana,Prometheus monitoring
```

## 📁 프로젝트 구조

```
S13P11A104/
├── Dr_road/           # 임베디드 Qt 애플리케이션
│   ├── main.cpp       # Qt 메인 애플리케이션 진입점
│   ├── mainwindow.*   # GUI 메인 윈도우 (전체화면 UI)
│   ├── camera_handler.* # 카메라 스레드 및 OpenCV 처리
│   ├── gps_handler.*  # GPS 스레드 및 칼만 필터 적용
│   ├── magnetometer_handler.* # 자력계 스레드 및 방위각 계산
│   ├── python_bridge.* # Python C API 브리지
│   ├── py_evaluator.* # YOLACT 모델 추론 래퍼
│   ├── api_client.*   # REST API 클라이언트 (cURL 기반)
│   ├── inference_thread.* # AI 추론 전용 스레드
│   ├── calendar.*     # 로그 날짜 선택 UI
│   └── CMakeLists.txt # CMake 빌드 설정
├── back/              # Spring Boot 백엔드
│   ├── src/main/java/com/ssafy/carline/
│   │   ├── dataLookup/     # 데이터 조회 API
│   │   ├── embedded/       # 임베디드 통신 API
│   │   └── global/         # 공통 설정
│   ├── docker-compose.yml  # 인프라 구성
│   └── Dockerfile
├── front/             # Vue.js 프론트엔드
│   ├── src/
│   │   ├── components/     # Vue 컴포넌트
│   │   ├── pages/         # 페이지 컴포넌트
│   │   ├── stores/        # Pinia 상태관리
│   │   └── services/      # API 서비스
│   └── package.json
├── yolact/            # AI 모델 (YOLACT)
│   ├── yolact.py      # 모델 구현
│   ├── eval.py        # 모델 평가
│   └── weights/       # 학습된 모델 가중치
└── dataset/           # 데이터셋 관리
    └── mapillary/     # Mapillary 데이터 변환
```

## 🚀 시작하기

### 사전 요구사항
- Docker & Docker Compose
- Node.js 18+ (프론트엔드)
- Java 21+ (백엔드)
- Qt 5.15+ (임베디드 애플리케이션)
- Python 3.8+ (AI 모델)

### 1. 백엔드 서버 실행

```bash
cd back
docker-compose up -d
```

서비스 구성:
- **Spring Boot**: `localhost:8080`
- **MySQL**: `localhost:3306`
- **Redis**: `localhost:6379` 
- **Elasticsearch**: `localhost:9200`
- **Kibana**: `localhost:5601`
- **Prometheus**: `localhost:9090`
- **Grafana**: `localhost:3000`

### 2. 프론트엔드 실행

```bash
cd front
npm install
npm run dev
```

웹 애플리케이션: `localhost:3000`

### 3. 임베디드 애플리케이션 빌드

```bash
cd Dr_road
mkdir build && cd build
cmake ..
make
./Dr_road
```

**필요한 의존성**:
- Qt5/Qt6 (Widgets, SerialPort)
- OpenCV
- Python3 Development Headers
- cURL library
- 하드웨어: GPS 모듈, 자력계 센서, USB 카메라

## 🔧 기술 스택

### 백엔드
- **Framework**: Spring Boot 3.5.3
- **언어**: Java 21
- **데이터베이스**: MySQL, Redis, Elasticsearch
- **모니터링**: Prometheus, Grafana
- **클라우드**: AWS S3
- **API**: Kakao Map API

### 프론트엔드
- **Framework**: Vue.js 3
- **UI 라이브러리**: Vuetify 3
- **상태관리**: Pinia
- **차트**: Chart.js, Vue-ChartJS
- **빌드도구**: Vite

### 임베디드 (Qt 애플리케이션)
- **Framework**: Qt 5/6 with CMake
- **언어**: C++ 11
- **UI**: 전체화면 터치 인터페이스
- **하드웨어 제어**: 
  - 📷 **카메라**: OpenCV 기반 실시간 영상 처리
  - 🧭 **자력계**: I2C 통신으로 방위각 측정 및 칼만 필터링
  - 📍 **GPS**: 위치 데이터 수집 및 칼만 필터 보정
- **AI 연동**: Python C API를 통한 YOLACT 모델 실시간 추론
- **통신**: cURL을 이용한 REST API 통신
- **로깅**: 일별 로그 파일 관리 및 검색 기능

### AI/ML
- **모델**: YOLACT (Instance Segmentation)
- **프레임워크**: PyTorch
- **데이터셋**: Mapillary (도로 균열 데이터)

## 📊 API 엔드포인트

### 통계 API (`/api/stat`)
- `POST /daily` - 일별 통계
- `POST /local` - 지역별 통계  
- `POST /period` - 기간별 통계
- `POST /regional` - 행정구역별 통계
- `POST /status` - 상태별 통계

### 지도 API (`/api/map`)
- `GET /pin` - 지도 핀 데이터
- `GET /bubble` - 지도 버블 데이터
- `GET /{carlineId}` - 균열 상세 정보

### 임베디드 API
- `POST /api/carline` - 균열 데이터 업로드

### 주소 검색 API (`/api/address`)
- `GET /` - 주소 자동완성 검색

## 🎯 주요 화면 및 기능

### 1. 웹 대시보드 (Vue.js)
- **실시간 모니터링**: 균열 탐지 현황 및 통계
- **통계 차트**: Chart.js를 활용한 시각적 데이터 표현
  - 일별/기간별 균열 발생 추이
  - 지역별 균열 분포 현황
  - 균열 유형별 분석 (크랙, 포트홀 등)
- **지도 뷰**: Kakao Map API 기반
  - 균열 위치 핀 표시 및 클러스터링
  - 균열 상세 정보 팝업
  - 지역 필터링 및 검색 기능
- **반응형 디자인**: Vuetify를 통한 모바일 호환

### 2. 임베디드 단말기 (Qt C++)
- **전체화면 터치 UI**: 차량용 최적화 인터페이스
- **실시간 영상 표시**: 
  - 카메라 영상 스트리밍 (왼쪽 화면)
  - AI 균열 탐지 결과 오버레이 (오른쪽 화면)
- **센서 정보 표시**:
  - GPS 좌표 (위도/경도) 실시간 업데이트
  - 자력계 방위각 정보 (0-359도)
  - 센서 연결 상태 표시
- **로그 관리 시스템**:
  - 일별 로그 파일 자동 생성
  - 로그 검색 및 필터링 기능
  - 날짜별 로그 조회 (캘린더 UI)
- **키보드 단축키**: F11 (전체화면 토글), ESC (종료)

### 3. AI 균열 감지 시스템
- **실시간 처리**: YOLACT 모델을 통한 즉시 균열 탐지
- **멀티스레딩**: 
  - 카메라 스레드: 영상 캡처 및 저장
  - 추론 스레드: AI 모델 실행
  - GPS/자력계 스레드: 센서 데이터 수집
- **결과 처리**: 
  - JSON 형태의 균열 정보 생성
  - 서버 자동 업로드 (좌표, 방위각, 이미지, 균열 정보)
  - 로컬 결과 이미지 저장

## 🔧 개발 환경 설정

### 백엔드 개발
```bash
cd back
./gradlew bootRun
```

### 프론트엔드 개발
```bash
cd front
npm run dev
# 또는
npm run build    # 프로덕션 빌드
npm run preview  # 빌드 결과 미리보기
```

### 임베디드 개발
```bash
cd Dr_road
# 개발 모드 (일반 창)
mkdir build && cd build
cmake -DDEBUG_MODE=ON ..
make
./Dr_road

# 배포 모드 (전체화면)
cmake -DDEBUG_MODE=OFF ..
make
./Dr_road
```

### AI 모델 학습
```bash
cd yolact
# Mapillary 도로 균열 데이터셋으로 학습
python train.py --config=config_v2.0 --dataset=mapillary_crack

# 기존 가중치에서 이어서 학습
python train.py --config=config_v2.0 --resume=weights/latest_resnet50_54_800000.pth
```

### AI 모델 평가
```bash
cd yolact
# 학습된 모델 평가
python eval.py --trained_model=weights/yolact_mapillary_152_150000.pth --dataset=mapillary_crack

# 단일 이미지 테스트
python eval.py --trained_model=weights/yolact_mapillary_152_150000.pth --image=test_image.jpg
```

## 📈 모니터링

시스템 모니터링은 Prometheus + Grafana를 통해 제공됩니다:

- **Grafana**: `http://localhost:3000`
  - 계정: admin/admin
  - Spring Boot 애플리케이션 메트릭
  - 데이터베이스 성능 지표
  - 시스템 리소스 모니터링

## 🔒 보안

- API 키는 환경변수로 관리
- Docker Compose 환경에서 네트워크 격리
- 입력 데이터 유효성 검증
- CORS 정책 적용

## 🤝 기여하기

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 라이센스

이 프로젝트는 [MIT License](LICENSE)에 따라 라이센스가 부여됩니다.

## 🔧 시스템 구성 요소

### Qt 임베디드 애플리케이션 상세 기능

#### 🖥️ 메인 윈도우 (MainWindow)
- **전체화면 터치 UI**: 차량 환경에 최적화된 인터페이스
- **실시간 센서 모니터링**: GPS, 자력계, 카메라 상태 표시
- **이중 화면 구성**: 원본 영상 + AI 결과 영상 동시 표시
- **로그 시스템**: 일별 로그 파일 관리 및 실시간 검색

#### 📷 카메라 시스템 (CameraThread)
- **OpenCV 기반**: USB 카메라 실시간 영상 처리
- **자동 저장**: 프레임별 이미지 자동 저장
- **멀티스레딩**: GUI 블로킹 없는 영상 처리
- **해상도 최적화**: 실시간 처리를 위한 해상도 조정

#### 🧭 센서 관리 시스템
**GPS Handler (GpsThread)**:
- **칼만 필터**: 위치 데이터 노이즈 제거 및 안정화
- **실시간 위치 추적**: 위도/경도 연속 업데이트
- **연결 상태 모니터링**: GPS 모듈 상태 실시간 확인

**자력계 Handler (MagThread)**:
- **I2C 통신**: 하드웨어 센서와 직접 통신
- **방위각 계산**: 자기장 데이터를 방위각으로 변환
- **캘리브레이션**: 센서 보정 및 오차 보정

#### 🤖 AI 추론 시스템 (PyEvaluator)
- **Python C API**: Qt-Python 브리지를 통한 모델 호출
- **YOLACT 모델**: 실시간 인스턴스 세그멘테이션
- **비동기 처리**: 추론 중 시스템 정지 방지
- **결과 후처리**: JSON 형태의 균열 정보 생성

#### 🌐 API 통신 (ApiClient)
- **cURL 기반**: REST API 호출을 위한 HTTP 클라이언트
- **Multipart 전송**: 이미지 + JSON 데이터 동시 전송
- **자동 재시도**: 네트워크 오류 시 자동 재전송
- **에러 처리**: 상세한 에러 로깅 및 알림

## 👥 팀 역할

- **임베디드 개발**: Qt C++ 기반 차량용 단말기 개발
  - 센서 데이터 수집 및 처리
  - 실시간 영상 처리 시스템
  - AI 모델 통합 및 최적화
- **백엔드 개발**: Spring Boot API 서버 및 인프라 구성
  - RESTful API 설계 및 구현
  - 데이터베이스 스키마 설계
  - 모니터링 시스템 구축
- **프론트엔드 개발**: Vue.js 웹 대시보드 개발
  - 반응형 웹 UI/UX 디자인
  - 데이터 시각화 및 차트
  - 지도 서비스 통합
- **AI/ML**: YOLACT 기반 균열 감지 모델 개발
  - 도로 균열 데이터셋 구축
  - 모델 학습 및 최적화
  - 실시간 추론 성능 튜닝

## 📞 문의

프로젝트에 대한 질문이나 제안사항이 있으시면 이슈를 통해 연락해 주세요.

---

**Dr. 길** - 안전한 도로를 위한 스마트 균열 감지 시스템 🛣️