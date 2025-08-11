<!--
  Component: DefectTypeChart (Simplified)
  Description: API 요청과 응답을 JSON으로 표시하는 단순한 컴포넌트
  Features:
    - Pinia Store를 통한 상태 관리
    - FilterControls 통합
    - 순수 JSON 텍스트 렌더링
-->

<template>
  <div class="defect-type-chart">
    <!-- Loading State -->
    <div v-if="store.loading">
      <h3>결함 유형별 통계</h3>
      <p>데이터를 불러오는 중...</p>
    </div>

    <!-- Error State -->
    <div v-else-if="store.error">
      <h3>결함 유형별 통계</h3>
      <p>오류: {{ store.error }}</p>
    </div>

    <!-- Main Content -->
    <div v-else>
      <h3>결함 유형별 통계</h3>

      <!-- Filter Controls -->
      <FilterControls
        ref="filterControlsRef"
        v-model="store.filters"
        :filters="filterConfig"
        :loading="store.loading"
        @filter-change="handleFilterChange"
      />

      <!-- Request Info -->
      <div>
        <h4>요청 정보:</h4>
        <pre>{{ JSON.stringify(requestInfo, null, 2) }}</pre>
      </div>

      <!-- Response Data -->
      <div>
        <h4>응답 데이터:</h4>
        <pre>{{ JSON.stringify(store.chartData, null, 2) }}</pre>

        <!-- 변경 사항 확인용 -->
        <div v-if="store.chartData.length > 0" style="margin-top: 10px; padding: 10px; background: #f5f5f5; border-radius: 4px;">
          <strong>🔍 데이터 변화 확인:</strong><br>
          <span v-for="(item, index) in store.chartData" :key="index">
            {{ item.category }}: {{ item.portion }}
            <span v-if="item.generatedAt" style="color: #666; font-size: 0.8em;">
              (생성: {{ new Date(item.generatedAt).toLocaleTimeString() }})
            </span>
            <br>
          </span>
        </div>
      </div>

      <!-- Filters State -->
      <div>
        <h4>현재 필터:</h4>
        <pre>{{ JSON.stringify(store.filters, null, 2) }}</pre>
      </div>

      <!-- Region Info -->
      <div>
        <h4>선택된 지역:</h4>
        <pre>{{ JSON.stringify(store.currentRegion, null, 2) }}</pre>
      </div>

      <!-- Date Range -->
      <div>
        <h4>계산된 날짜 범위:</h4>
        <pre>{{ JSON.stringify(store.dateRange, null, 2) }}</pre>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { computed, nextTick, onMounted, ref } from 'vue'
  import FilterControls from '@/components/common/FilterControls.vue'
  import { useDefectChartStore } from '@/stores/defectChart'
  import { generateOptionsByUnit, getDefaultValueByUnit } from '@/utils/dateFilterOptions'

  // Store 사용
  const store = useDefectChartStore()

  // 필터 컨트롤 참조
  const filterControlsRef = ref(null)

  // Filter configuration
  const filterConfig = computed(() => [
    {
      key: 'status',
      label: '상태',
      items: [
        { label: '신규', value: 'new' },
        { label: '완료', value: 'complete' },
        { label: '미완료', value: 'incomplete' },
      ],
      defaultValue: 'incomplete',
      prependIcon: 'mdi-format-list-bulleted-type',
      cols: 12,
      sm: 4,
    },
    {
      key: 'unit',
      label: '단위',
      items: [
        { label: '연간', value: 'yearly' },
        { label: '월간', value: 'monthly' },
        { label: '주간', value: 'weekly' },
        { label: '일간', value: 'daily' },
      ],
      defaultValue: 'monthly',
      prependIcon: 'mdi-calendar-range',
      cols: 12,
      sm: 4,
      cascadeTarget: 'value', // unit 변경시 value 드롭다운 자동 펼침
    },
    {
      key: 'value',
      label: '세부 기간',
      ref: 'valueSelect', // cascade를 위한 ref
      items: () => generateOptionsByUnit(store.filters.unit),
      defaultValue: getDefaultValueByUnit('monthly'),
      prependIcon: 'mdi-calendar',
      cols: 12,
      sm: 4,
      // 일간일 때는 날짜 선택기 표시
      customComponent: store.filters.unit === 'daily' ? 'date-picker' : null,
    },
  ])

  // 요청 정보 표시용
  const requestInfo = computed(() => {
    const { startDate, endDate } = store.dateRange
    return {
      endpoint: '/api/status',
      method: 'POST',
      body: {
        loc_type: 'city',
        location: store.currentRegion?.name || '강남구',
        status: store.filters.status,
        start_date: startDate,
        end_date: endDate,
      },
    }
  })

  // 필터 변경 핸들러 (cascade 기능 포함)
  const handleFilterChange = async filterChangeEvent => {
    const { key, value } = filterChangeEvent

    // Store의 updateFilter 호출 (자동 API 요청 포함)
    store.updateFilter(key, value)

    // unit이 변경된 경우, value 드롭다운을 자동으로 펼침
    if (key === 'unit') {
      await nextTick() // DOM 업데이트 대기

      // FilterControls의 openFilterDropdown 메서드 호출
      const filterControls = filterControlsRef.value
      if (filterControls && filterControls.openFilterDropdown) {
        filterControls.openFilterDropdown('value')
      }
    }
  }

  // 컴포넌트 마운트 시 초기화
  onMounted(() => {
    store.initialize()
  })
</script>
