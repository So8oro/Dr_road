<!--
  Component: PeriodStatistics
  Description: 기간 누적 통계 컴포넌트
  Features:
    - Pinia Store를 통한 상태 관리
    - FilterControls 재활용
    - Chart.js 라인 차트 (누적 통계)
    - 완료/미완료 데이터 시각화
-->

<template>
  <div class="period-statistics">
    <!-- Loading State -->
    <div v-if="store.loading">
      <h3 v-if="showTitle">기간 누적 통계</h3>
      <p>데이터를 불러오는 중...</p>
    </div>

    <!-- Error State -->
    <div v-else-if="store.error">
      <h3 v-if="showTitle">기간 누적 통계</h3>
      <p>오류: {{ store.error }}</p>
    </div>

    <!-- Main Content -->
    <div v-else>
      <h3 v-if="showTitle">기간 누적 통계</h3>

      <!-- Filter Controls -->
      <FilterControls
        ref="filterControlsRef"
        v-model="store.filters"
        :filters="filterConfig"
        :force-single-row="true"
        :loading="store.loading"
        @filter-change="handleFilterChange"
      />
      <!-- reserve space so this card matches the two-row filter height of the chart card -->
      <div aria-hidden="true" class="filters-spacer" />

      <!-- Request Info -->
      <!-- <div>
        <h4>요청 정보:</h4>
        <pre>{{ JSON.stringify(requestInfo, null, 2) }}</pre>
      </div> -->

      <!-- Response Data -->
      <div>
        <!-- <h4>응답 데이터:</h4> -->

        <!-- Chart Visualization -->
        <div class="chart-flex">
          <div class="chart-box">
            <!-- Loading State for Chart -->
            <div v-if="store.loading" class="chart-center">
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
            <div v-else-if="store.error" class="chart-center text-muted">
              <div style="margin-bottom: 16px; font-size: 48px;">📊</div>
              <p style="margin: 0;">차트를 불러올 수 없습니다</p>
              <p style="margin: 4px 0 0 0; font-size: 14px;">{{ store.error }}</p>
            </div>

            <!-- Chart Canvas -->
            <canvas v-else-if="store.chartData.length > 0" ref="chartCanvas" />

            <!-- No Data State -->
            <div v-else class="chart-center text-muted">
              <div style="margin-bottom: 16px; font-size: 48px;">📈</div>
              <p style="margin: 0;">표시할 데이터가 없습니다</p>
            </div>
          </div>
        </div>

        <!-- <pre>{{ JSON.stringify(store.chartData, null, 2) }}</pre> -->

        <!-- 변경 사항 확인용 -->
        <!-- <div v-if="store.chartData.length > 0" style="margin-top: 10px; padding: 10px; background: #202124; border-radius: 4px;">
          <strong>🔍 데이터 변화 확인:</strong><br>
          <span v-for="(item, index) in store.chartData" :key="index">
            {{ item.date }}: 완료 {{ item.complete }}, 미완료 {{ item.incomplete }}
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
</template>

<script setup>
  import {
    CategoryScale,
    Chart,
    Filler,
    Legend,
    LinearScale,
    LineController,
    LineElement,
    PointElement,
    Tooltip,
  } from 'chart.js'
  import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
  import FilterControls from '@/components/common/FilterControls.vue'
  import { usePeriodStatsStore } from '@/stores/periodStats'
  import { generateOptionsByUnit, getDefaultValueByUnit } from '@/utils/dateFilterOptions'
  defineProps({ showTitle: { type: Boolean, default: true } })

  // Chart.js 컴포넌트 등록
  Chart.register(
    CategoryScale,
    LinearScale,
    LineController,
    LineElement,
    PointElement,
    Tooltip,
    Legend,
    Filler,
  )

  // Store 사용
  const store = usePeriodStatsStore()

  // 필터 컨트롤 참조
  const filterControlsRef = ref(null)

  // 차트 관련 참조
  const chartCanvas = ref(null)
  let chartInstance = null

  // Filter configuration (API 명세에 맞게 status 필터 제거)
  const filterConfig = computed(() => [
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
      sm: 6,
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
      sm: 6,
      // 일간일 때는 날짜 선택기 표시
      customComponent: store.filters.unit === 'daily' ? 'date-picker' : null,
    },
  ])

  // 요청 정보 표시용
  const requestInfo = computed(() => {
    const { startDate, endDate } = store.dateRange
    const locationInfo = store.currentLocationInfo
    return {
      endpoint: '/api/period',
      method: 'POST',
      body: {
        ...locationInfo,
        start_date: startDate,
        end_date: endDate,
      },
    }
  })

  // 통합된 차트 렌더링 함수 (생성/업데이트 통합)
  const renderChart = () => {
    // 항상 기존 차트 제거
    if (chartInstance) {
      chartInstance.destroy()
      chartInstance = null
    }

    // 데이터나 캔버스가 없으면 종료
    if (!chartCanvas.value || store.chartData.length === 0) {
      return
    }

    // 처리된 차트 데이터 가져오기
    const { labels, completeData, incompleteData } = store.processedChartData

    // 새 차트 생성
    const ctx = chartCanvas.value.getContext('2d')

    // 동적으로 y축 최대값 계산 (데이터의 10% 여유)
    const computedMaxY = Math.max(
      0,
      ...completeData.map(v => Number(v) || 0),
      ...incompleteData.map(v => Number(v) || 0),
    )

    chartInstance = new Chart(ctx, {
      type: 'line',
      data: {
        labels,
        datasets: [
          {
            label: '완료 누적',
            data: completeData,
            borderColor: '#4CAF50',
            backgroundColor: 'rgba(76, 175, 80, 0.1)',
            fill: true,
            tension: 0.4,
            pointBackgroundColor: '#4CAF50',
            pointBorderColor: '#fff',
            pointBorderWidth: 2,
            pointRadius: 5,
            pointHoverRadius: 7,
          },
          {
            label: '미완료 누적',
            data: incompleteData,
            borderColor: '#FF5722',
            backgroundColor: 'rgba(255, 87, 34, 0.1)',
            fill: true,
            tension: 0.4,
            pointBackgroundColor: '#FF5722',
            pointBorderColor: '#fff',
            pointBorderWidth: 2,
            pointRadius: 5,
            pointHoverRadius: 7,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: true,
        animation: { duration: 300 },
        elements: { point: { radius: 3, hoverRadius: 5 } },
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
                return `날짜: ${context[0].label}`
              },
              label (context) {
                const label = context.dataset.label || ''
                const value = context.parsed.y || 0
                return `${label}: ${value}건`
              },
            },
          },
          filler: { propagate: false },
        },
        scales: {
          x: {
            display: true,
            title: { display: true, text: '날짜', color: '#374151', font: { weight: '600' } },
            grid: { display: false },
            ticks: { color: '#6B7280' },
          },
          y: {
            type: 'linear',
            display: true,
            title: { display: true, text: '누적 건수', color: '#374151', font: { weight: '600' } },
            beginAtZero: true,
            min: 0,
            max: Math.max(1, Math.ceil((Number.isFinite(computedMaxY) ? computedMaxY : 0) * 1.1)),
            grid: { color: 'rgba(148,163,184,.25)', drawBorder: false },
            ticks: { color: '#6B7280' },
          },
        },
        interaction: { mode: 'nearest', axis: 'x', intersect: false },
      },
    })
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
  .chart-flex { margin-bottom: 0; display: flex; flex: 1 1 auto; }
  .chart-box { max-width: 800px; margin: 0 auto; min-height: 420px; position: relative; flex: 1 1 auto; }
  .chart-center { display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 420px; }
  .text-muted { color: #666; }
  /* height of one filter row to visually align with DefectTypeChart two-row filters */
  .filters-spacer { height: 56px; }
</style>
