/**
 * Store: Regional Statistics
 * Description: 지역별 통계 관련 상태 관리
 * Features:
 *   - API 요청/응답 관리
 *   - 필터 상태 관리 (DefectTypeChart와 동일한 패턴)
 *   - 날짜 범위 계산
 *   - 차트 데이터 변환 (스택형 바 차트용)
 */

import { defineStore } from 'pinia'
import { apiService } from '@/services/apiService'
import { useAppStore } from '@/stores/app'
import { getDefaultValueByUnit, getWeekStartDate } from '@/utils/dateFilterOptions'

export const useRegionalStatsStore = defineStore('regionalStats', {
  state: () => ({
    // API 상태
    loading: false,
    error: null,

    // 필터 상태 (DefectTypeChart와 동일한 패턴)
    filters: {
      status: 'complete',
      unit: 'monthly',
      value: getDefaultValueByUnit('monthly'),
    },

    // 차트 데이터
    chartData: [],

    // 원본 API 응답 데이터
    rawData: [],
  }),

  getters: {
    // 현재 지역 정보 (app store에서 가져옴)
    currentRegion: () => {
      const appStore = useAppStore()
      return appStore.selectedRegion
    },

    // 현재 위치 정보 (API 요청용)
    currentLocationInfo: () => {
      const appStore = useAppStore()
      return appStore.currentLocationInfo
    },

    // 현재 지역이 district 타입인지 확인
    isDistrictType: () => {
      const appStore = useAppStore()
      return appStore.currentLocationInfo?.loc_type === 'district'
    },

    // 날짜 범위 계산 (기존 패턴과 동일)
    dateRange: state => {
      const { unit, value } = state.filters
      let startDate, endDate

      // 헬퍼 함수: Date를 YYYY-MM-DD 형식으로 변환
      const formatDate = date => {
        const year = date.getFullYear()
        const month = (date.getMonth() + 1).toString().padStart(2, '0')
        const day = date.getDate().toString().padStart(2, '0')
        return `${year}-${month}-${day}`
      }

      switch (unit) {
        case 'yearly': {
          // 연간: 2024 → 2024-01-01 ~ 2024-12-31
          const year = Number.parseInt(value, 10)
          startDate = `${year}-01-01`
          endDate = `${year}-12-31`
          break
        }
        case 'monthly': {
          // 월간: 2024-01 → 2024-01-01 ~ 2024-01-31
          const [year, month] = value.split('-').map(Number)
          startDate = `${year}-${month.toString().padStart(2, '0')}-01`
          const lastDay = new Date(year, month, 0).getDate()
          endDate = `${year}-${month.toString().padStart(2, '0')}-${lastDay.toString().padStart(2, '0')}`
          break
        }
        case 'weekly': {
          // 주간: "2024-30" (30주차) → 해당 주의 월요일~일요일
          const [year, week] = value.split('-').map(Number)
          const startOfWeek = getWeekStartDate(year, week)
          const endOfWeek = new Date(startOfWeek)
          endOfWeek.setDate(startOfWeek.getDate() + 6)

          startDate = formatDate(startOfWeek)
          endDate = formatDate(endOfWeek)
          break
        }
        case 'daily': {
          // 일간: 2024-07-15 → 2024-07-15 ~ 2024-07-15
          startDate = endDate = value
          break
        }
        default: {
          startDate = endDate = value
          break
        }
      }

      return { startDate, endDate }
    },

    // 데이터 존재 여부 확인
    hasData: (state) => {
      // API 응답이 성공했으면 데이터가 있다고 간주 (빈 배열이어도 유효한 데이터)
      return state.rawData !== null && Array.isArray(state.rawData)
    },

    // 스택형 바 차트용 데이터 변환
    processedChartData: state => {
      if (!state.rawData || state.rawData.length === 0) {
        return {
          labels: [],
          datasets: [],
        }
      }

      // 지역명 추출
      const labels = state.rawData.map(item => item.location)

      // 결함 유형별 데이터 그룹화
      const categoryMap = new Map()

      for (const item of state.rawData) {
        for (const categoryData of item.list) {
          if (!categoryMap.has(categoryData.category)) {
            categoryMap.set(categoryData.category, [])
          }
          categoryMap.get(categoryData.category).push(categoryData.count)
        }
      }

      // 결함 유형별 색상 정의
      const categoryColors = {
        carline: '#FF6384', // Red
        crosswalk: '#36A2EB', // Blue
        blackice: '#FFCE56', // Yellow
        pothole: '#4BC0C0', // Teal
      }

      // 데이터셋 생성
      const datasets = Array.from(categoryMap.entries()).map(([category, data]) => ({
        label: category,
        data,
        backgroundColor: categoryColors[category] || '#9966FF',
        borderColor: categoryColors[category] || '#9966FF',
        borderWidth: 1,
      }))

      return {
        labels,
        datasets,
      }
    },
  },

  actions: {
    /**
     * Store 초기화
     */
    async initialize () {
      try {
        this.loading = true
        this.error = null

        // 기본 필터로 데이터 로드
        await this.fetchData()
      } catch (error) {
        console.error('Regional stats store initialization failed:', error)
        this.error = '초기화 중 오류가 발생했습니다.'
      } finally {
        this.loading = false
      }
    },

    /**
     * API 데이터 요청
     */
    async fetchData () {
      try {
        this.loading = true
        this.error = null

        const { startDate, endDate } = this.dateRange
        const locationInfo = this.currentLocationInfo

        // district 타입인 경우 API 요청하지 않음
        if (locationInfo.loc_type === 'district') {
          console.log('📍 [Regional Stats] District 타입 - API 요청 건너뜀')
          this.rawData = []
          this.chartData = []
          return
        }

        const requestData = {
          ...locationInfo,
          status: this.filters.status,
          start_date: startDate,
          end_date: endDate,
        }

        console.log('🔄 [Regional Stats] API 요청:', requestData)

        const response = await apiService.getRegionalStatistics(
          requestData.loc_type,
          requestData.location,
          requestData.status,
          requestData.start_date,
          requestData.end_date,
        )

        console.log('✅ [Regional Stats] API 응답:', response)

        if (response.code === 200 && response.data !== undefined) {
          this.rawData = response.data
          this.chartData = response.data
        } else {
          throw new Error(response.message || 'API 응답이 올바르지 않습니다.')
        }
      } catch (error) {
        console.error('❌ [Regional Stats] API 요청 실패:', error)
        this.error = error.message || 'API 요청 중 오류가 발생했습니다.'
        this.rawData = []
        this.chartData = []
      } finally {
        this.loading = false
      }
    },

    /**
     * 필터 업데이트
     */
    async updateFilter (key, value) {
      console.log(`🔧 [Regional Stats] 필터 업데이트: ${key} = ${value}`)

      this.filters[key] = value

      // unit이 변경되면 value를 기본값으로 리셋
      if (key === 'unit') {
        this.filters.value = getDefaultValueByUnit(value)
      }

      // 필터 변경시 자동으로 데이터 재요청
      await this.fetchData()
    },

    /**
     * 지역 변경시 데이터 새로고침
     */
    async refreshOnRegionChange () {
      console.log('🌍 [Regional Stats] 지역 변경으로 인한 데이터 새로고침')
      await this.fetchData()
    },

    /**
     * 수동 새로고침
     */
    async refresh () {
      console.log('🔄 [Regional Stats] 수동 새로고침')
      await this.fetchData()
    },

    /**
     * Store 리셋
     */
    reset () {
      this.loading = false
      this.error = null
      this.rawData = []
      this.chartData = []
      this.filters = {
        status: 'complete',
        unit: 'monthly',
        value: getDefaultValueByUnit('monthly'),
      }
    },
  },
})
