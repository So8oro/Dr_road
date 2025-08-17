<!--
  Component: RegionalStats
  Description: 지역별 통계 컴포넌트
  Features:
    - Pinia Store를 통한 상태 관리
    - DefectTypeChart와 동일한 FilterControls 재활용
    - Chart.js 스택형 바 차트 (지역별 통계)
    - 결함 유형별 데이터 시각화
-->

<template>
  <div class="regional-stats">
    <!-- Loading State -->
    <div v-if="store.loading">
      <h3 v-if="showTitle">지역별 통계</h3>
      <p>데이터를 불러오는 중...</p>
    </div>

    <!-- Error State -->
    <div v-else-if="store.error">
      <h3 v-if="showTitle">지역별 통계</h3>
      <p>오류: {{ store.error }}</p>
    </div>

    <!-- Main Content -->
    <div v-else>
      <h3 v-if="showTitle">지역별 통계</h3>

      <!-- District Type Message -->
      <div v-if="store.isDistrictType" style="display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 400px; color: #666;">
        <div style="margin-bottom: 16px; font-size: 48px;">🏢</div>
        <p style="margin: 0; font-size: 18px; font-weight: 500;">하위 지역이 없습니다</p>
        <p style="margin: 8px 0 0 0; font-size: 14px; color: #999;">{{ store.currentRegion?.description }} 은/는 최하위 행정구역입니다</p>
      </div>

      <!-- Normal Content for non-district types -->
      <div v-else>
        <!-- Filter Controls (DefectTypeChart와 동일한 패턴) -->
        <FilterControls
          ref="filterControlsRef"
          v-model="store.filters"
          :filters="filterConfig"
          :force-single-row="true"
          :loading="store.loading"
          @filter-change="handleFilterChange"
        />

        <!-- Request Info -->
        <!-- <div>
          <h4>요청 정보:</h4>
          <pre>{{ JSON.stringify(requestInfo, null, 2) }}</pre>
        </div> -->

        <!-- Response Data -->
        <div>
          <!-- <h4>응답 데이터:</h4> -->

          <!-- Chart Visualization -->
          <div style="margin-bottom: 20px;">
            <div style="max-width: 1200px; margin: 0 auto; min-height: 420px; position: relative;">
              <!-- Loading State for Chart -->
              <div v-if="store.loading" style="display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 400px;">
                <div style="margin-bottom: 16px;">
                  <svg style="animation: spin 1s linear infinite; width: 40px; height: 40px;" viewBox="0 0 24 24">
                    <circle
                      cx="12"
                      cy="12"
                      fill="none"
                      r="10"
                      stroke="currentColor"
                      stroke-dasharray="32"
                      stroke-dashoffset="32"
                      stroke-width="4"
                    >
                      <animate
                        attributeName="stroke-dasharray"
                        dur="2s"
                        repeatCount="indefinite"
                        values="0 32;16 16;0 32;0 32"
                      />
                      <animate
                        attributeName="stroke-dashoffset"
                        dur="2s"
                        repeatCount="indefinite"
                        values="0;-16;-32;-32"
                      />
                    </circle>
                  </svg>
                </div>
                <p style="color: #666; margin: 0;">차트를 불러오는 중...</p>
              </div>

              <!-- Error State for Chart -->
              <div v-else-if="store.error" style="display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 400px; color: #666;">
                <div style="margin-bottom: 16px; font-size: 48px;">📊</div>
                <p style="margin: 0;">차트를 불러올 수 없습니다</p>
                <p style="margin: 4px 0 0 0; font-size: 14px;">{{ store.error }}</p>
              </div>

              <!-- Chart Canvas -->
              <canvas v-else-if="store.chartData.length > 0" ref="chartCanvas" />

              <!-- No Data State -->
              <div v-else style="display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 400px; color: #666;">
                <div style="margin-bottom: 16px; font-size: 48px;">📊</div>
                <p style="margin: 0;">표시할 데이터가 없습니다</p>
              </div>
            </div>
          </div>

          <!-- <pre>{{ JSON.stringify(store.chartData, null, 2) }}</pre> -->

          <!-- 변경 사항 확인용 -->
          <!-- <div v-if="store.chartData.length > 0" style="margin-top: 10px; padding: 10px; background: #202124; border-radius: 4px;">
            <strong>🔍 데이터 변화 확인:</strong><br>
            <span v-for="(item, index) in store.chartData" :key="index">
              {{ item.location }}:
              <span v-for="(categoryData, catIndex) in item.list" :key="catIndex">
                {{ categoryData.category }} {{ categoryData.count }}
                <span v-if="catIndex < item.list.length - 1">, </span>
              </span>
              <br>
            </span>
          </div> -->
        </div>

        <!-- Filters State -->
        <!-- <div>
          <h4>현재 필터:</h4>
          <pre>{{ JSON.stringify(store.filters, null, 2) }}</pre>
        </div> -->

        <!-- Region Info -->
        <!-- <div>
          <h4>선택된 지역:</h4>
          <pre>{{ JSON.stringify(store.currentRegion, null, 2) }}</pre>
        </div> -->

        <!-- Date Range -->
        <!-- <div>
          <h4>계산된 날짜 범위:</h4>
          <pre>{{ JSON.stringify(store.dateRange, null, 2) }}</pre>
        </div> -->
      </div>
    </div>
  </div>
</template>

<script setup>
  import {
    BarController,
    BarElement,
    CategoryScale,
    Chart,
    Legend,
    LinearScale,
    Tooltip,
  } from 'chart.js'
  import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
  import FilterControls from '@/components/common/FilterControls.vue'
  import { useRegionalStatsStore } from '@/stores/regionalStats'
  import { generateOptionsByUnit, getDefaultValueByUnit } from '@/utils/dateFilterOptions'
  defineProps({ showTitle: { type: Boolean, default: true } })

  // Chart.js 컴포넌트 등록
  Chart.register(
    BarController,
    BarElement,
    CategoryScale,
    LinearScale,
    Tooltip,
    Legend,
  )

  // Store 사용
  const store = useRegionalStatsStore()

  // 필터 컨트롤 참조
  const filterControlsRef = ref(null)

  // 차트 관련 참조
  const chartCanvas = ref(null)
  let chartInstance = null

  // Filter configuration (DefectTypeChart와 동일한 패턴)
  const filterConfig = computed(() => [
    {
      key: 'status',
      label: '상태',
      items: [
        { label: '신규', value: 'new' },
        { label: '완료', value: 'complete' },
        { label: '미완료', value: 'incomplete' },
      ],
      defaultValue: 'complete',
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
    const locationInfo = store.currentLocationInfo
    return {
      endpoint: '/api/regional',
      method: 'POST',
      body: {
        ...locationInfo,
        status: store.filters.status,
        start_date: startDate,
        end_date: endDate,
      },
    }
  })

  // 통합된 차트 렌더링 함수 (스택형 바 차트)
  const renderChart = () => {
    // 항상 기존 차트 제거 (Canvas 재사용 문제 해결)
    if (chartInstance) {
      chartInstance.destroy()
      chartInstance = null
    }

    // 데이터나 캔버스가 없으면 종료
    if (!chartCanvas.value || store.chartData.length === 0) {
      return
    }

    // 처리된 차트 데이터 가져오기
    const { labels, datasets } = store.processedChartData

    // Canvas context 확인
    const ctx = chartCanvas.value.getContext('2d')
    if (!ctx) {
      console.error('Canvas context not available')
      return
    }

    try {
      // Chart.js 공식 문서 패턴에 따른 스택형 바 차트 생성
      chartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
          labels,
          datasets,
        },
        options: {
          responsive: true,
          maintainAspectRatio: true,
          animation: { duration: 300 },
          elements: { bar: { borderRadius: 4, borderWidth: 0 } },
          plugins: {
            legend: {
              position: 'bottom',
              align: 'start',
              labels: {
                padding: 12,
                usePointStyle: true,
                boxWidth: 10,
                boxHeight: 10,
                color: '#4B5563',
                font: { size: 12, weight: '600' },
              },
            },
            tooltip: {
              backgroundColor: 'rgba(17,24,39,.9)',
              padding: 10,
              displayColors: false,
              mode: 'index',
              intersect: false,
              callbacks: {
                title (context) {
                  return `지역: ${context[0].label}`
                },
                label (context) {
                  const label = context.dataset.label || ''
                  const value = context.parsed.y || 0
                  return `${label}: ${value}건`
                },
              },
            },
          },
          scales: {
            x: {
              stacked: true,
              grid: { display: false, drawBorder: false },
              ticks: { maxRotation: 0, autoSkip: true, color: '#6B7280', font: { size: 12, weight: '600' } },
              title: { display: true, text: '지역', color: '#374151', font: { weight: '600' } },
            },
            y: {
              stacked: true,
              beginAtZero: true,
              grid: { color: 'rgba(148,163,184,.25)', drawBorder: false },
              ticks: { color: '#6B7280', font: { size: 12 } },
              title: { display: true, text: '건수', color: '#374151', font: { weight: '600' } },
            },
          },
          interaction: { mode: 'nearest', axis: 'x', intersect: false },
        },
      })
    } catch (error) {
      console.error('Chart creation failed:', error)
    }
  }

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

  // chartData 변경 감지하여 차트 렌더링
  watch(() => store.chartData, () => {
    nextTick(() => {
      renderChart()
    })
  }, { deep: true })

  // 컴포넌트 마운트 시 비동기 초기화
  onMounted(async () => {
    await store.initialize() // API 완료까지 대기
    nextTick(() => {
      renderChart() // 데이터 로딩 완료 후 차트 생성
    })
  })

  // 컴포넌트 언마운트 시 차트 정리
  onBeforeUnmount(() => {
    if (chartInstance) {
      chartInstance.destroy()
    }
  })
</script>

<style scoped>
  @keyframes spin {
    from {
      transform: rotate(0deg);
    }
    to {
      transform: rotate(360deg);
    }
  }
</style>
