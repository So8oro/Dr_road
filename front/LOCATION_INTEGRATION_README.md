# 위치 정보 통합 시스템

## 개요
RegionSearch.vue에서 선택한 위치 정보가 모든 dashboard API 요청에 자동으로 적용되는 통합 시스템입니다.

## 구현 내용

### 1. 글로벌 위치 관리 (App Store)
- `front/src/stores/app.js`에 중앙집중식 위치 관리 구현
- `selectedRegion`: 현재 선택된 지역 정보
- `currentLocationInfo`: API 요청용 위치 정보 (`loc_type`, `location`)
- `updateSelectedRegion()`: 지역 변경 및 자동 알림
- `notifyRegionChange()`: 모든 dashboard store에 지역 변경 알림

### 2. Dashboard Store 통합
각 dashboard store들이 app store에서 위치 정보를 가져오도록 수정:

#### 수정된 Store들:
- `front/src/stores/dailyStats.js` - 일별 신규/완료 통계
- `front/src/stores/defectChart.js` - 결함 유형별 차트  
- `front/src/stores/regionalStats.js` - 지역별 통계
- `front/src/stores/periodStats.js` - 기간 누적 통계

#### 주요 변경사항:
- `currentLocationInfo` getter 추가로 통일된 위치 정보 제공
- API 요청 시 `currentLocationInfo`를 사용하여 `loc_type`, `location` 자동 설정
- `refreshOnRegionChange()` 메서드로 지역 변경 시 자동 데이터 새로고침

### 3. RegionSearch 컴포넌트 통합
- `front/src/components/forms/RegionSearch.vue`
- 지역 선택 시 `appStore.updateSelectedRegion()` 호출
- 모든 dashboard 컴포넌트의 데이터가 자동으로 새로고침됨

### 4. Dashboard 컴포넌트 업데이트
모든 dashboard 컴포넌트의 요청 정보 표시도 통합된 위치 정보 사용:
- `front/src/components/dashboard/DailyNewCompleteStats.vue`
- `front/src/components/dashboard/DefectTypeChart.vue`
- `front/src/components/dashboard/RegionalStats.vue`
- `front/src/components/dashboard/PeriodStatistics.vue`

## 동작 원리

1. **지역 선택**: 사용자가 RegionSearch에서 지역 선택
2. **중앙 관리**: App Store에서 선택된 지역 정보 저장
3. **자동 알림**: 모든 dashboard store에 지역 변경 알림
4. **병렬 새로고침**: 모든 API 요청이 병렬로 실행되어 새로운 위치 데이터 로드
5. **UI 업데이트**: 각 dashboard 컴포넌트가 새로운 데이터로 자동 업데이트

## API 요청 형태

이제 모든 API 요청에 위치 정보가 자동으로 포함됩니다:

```javascript
// 이전 (수동 설정)
{
  loc_type: 'city',
  location: '강남구',  // 하드코딩되거나 개별 관리
  // ... 기타 파라미터
}

// 현재 (자동 통합)
{
  ...appStore.currentLocationInfo,  // loc_type: 'city', location: '선택된지역'
  // ... 기타 파라미터
}
```

## 영향을 받는 API 엔드포인트

- `/api/daily` - 일별 신규/완료 통계
- `/api/status` - 결함 유형별 통계  
- `/api/regional` - 지역별 통계
- `/api/period` - 기간 누적 통계
- `/api/local` - 지역 현황 (기존에 이미 적용됨)

## 사용법

지역을 변경하면 모든 dashboard 데이터가 자동으로 새로고침됩니다. 개별 컴포넌트에서 위치 정보를 별도로 관리할 필요가 없습니다.

```vue
<!-- RegionSearch 사용 예시 -->
<RegionSearch 
  :selected-region="appStore.selectedRegion"
  @region-change="handleRegionChange" 
/>
```

이제 위치 변경 시 모든 dashboard API 요청이 새로운 위치 정보로 자동 업데이트됩니다.
