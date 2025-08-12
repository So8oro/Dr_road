/**
 * Defect Type Chart Store
 * 결함 유형별 차트 데이터와 필터 상태를 중앙 관리
 */

import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { apiService } from '@/services/apiService'
import { useAppStore } from '@/stores/app'
import { getDefaultValueByUnit, getWeekStartDate } from '@/utils/dateFilterOptions'

export const useDefectChartStore = defineStore('defectChart', () => {
  // ===== STATE =====
  const chartData = ref([])
  const loading = ref(false)
  const error = ref(null)

  // 필터 상태 - 단일 진실 공급원(Single Source of Truth)
  const filters = ref({
    status: 'incomplete',
    unit: 'monthly', // 단위: yearly, monthly, weekly, daily
    value: getDefaultValueByUnit('monthly'),
  })

  // ===== COMPUTED =====
  const hasData = computed(() => {
    // API 응답이 성공했으면 데이터가 있다고 간주 (빈 배열이어도 유효한 데이터)
    return chartData.value !== null && Array.isArray(chartData.value)
  })

  const currentRegion = computed(() => {
    const appStore = useAppStore()
    return appStore.selectedRegion
  })

  const currentLocationInfo = computed(() => {
    const appStore = useAppStore()
    return appStore.currentLocationInfo
  })

  // 날짜 범위 계산 (unit과 value 기반)
  const dateRange = computed(() => {
    const { unit, value } = filters.value
    let startDate, endDate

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
  })

  // 헬퍼 함수: Date를 YYYY-MM-DD 형식으로 변환
  const formatDate = date => {
    const year = date.getFullYear()
    const month = (date.getMonth() + 1).toString().padStart(2, '0')
    const day = date.getDate().toString().padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  // ===== ACTIONS =====

  /**
   * 필터 값 업데이트
   * @param {Object} newFilters - 새로운 필터 값들
   */
  const updateFilters = newFilters => {
    filters.value = { ...filters.value, ...newFilters }
    // 필터 변경 시 자동으로 데이터 재요청
    fetchChartData()
  }

  /**
   * 개별 필터 값 업데이트
   * @param {string} key - 필터 키
   * @param {any} value - 필터 값
   */
  const updateFilter = (key, value) => {
    filters.value[key] = value

    // unit이 변경된 경우 value를 해당 단위의 기본값으로 재설정
    if (key === 'unit') {
      filters.value.value = getDefaultValueByUnit(value)
    }

    fetchChartData()
  }

  /**
   * 차트 데이터 조회
   * @returns {Promise<Array>} 차트 데이터
   */
  const fetchChartData = async () => {
    try {
      loading.value = true
      error.value = null

      const locationInfo = currentLocationInfo.value
      const { startDate, endDate } = dateRange.value

      // 🔍 디버깅: API 요청 파라미터 로그
      const requestParams = {
        ...locationInfo,
        status: filters.value.status,
        startDate,
        endDate,
      }
      console.log('🚀 API 요청 시작:', requestParams)

      const response = await apiService.getDefectTypeStatistics(
        requestParams.loc_type,
        requestParams.location,
        requestParams.status,
        requestParams.startDate,
        requestParams.endDate,
      )

      // 🔍 디버깅: API 응답 로그
      console.log('📥 API 응답:', response)

      if (response.code === 200 && response.data !== undefined) {
        chartData.value = response.data || []
        return response.data
      } else {
        throw new Error(response.message || '차트 데이터 조회에 실패했습니다.')
      }
    } catch (error_) {
      // 에러 처리
      if (error_.isNetworkError) {
        error.value = '네트워크 연결을 확인해주세요'
      } else if (error_.status) {
        switch (error_.status) {
          case 400: {
            error.value = '잘못된 요청입니다'
            break
          }
          case 401: {
            error.value = '로그인이 필요합니다'
            break
          }
          case 404: {
            error.value = '해당 데이터를 찾을 수 없습니다'
            break
          }
          case 500: {
            error.value = '서버 오류가 발생했습니다'
            break
          }
          default: {
            error.value = error_.message || '알 수 없는 오류가 발생했습니다'
            break
          }
        }
      } else {
        error.value = error_.message || '차트 데이터를 불러오는 중 오류가 발생했습니다'
      }

      console.error('Failed to fetch chart data:', error_)
      throw error_
    } finally {
      loading.value = false
    }
  }

  /**
   * 초기화 (컴포넌트 마운트 시 호출)
   */
  const initialize = async () => {
    await fetchChartData()
  }

  /**
   * 상태 리셋
   */
  const reset = () => {
    chartData.value = []
    error.value = null
    filters.value = {
      status: 'incomplete',
      unit: 'monthly',
      value: getDefaultValueByUnit('monthly'),
    }
  }

  return {
    // State
    chartData,
    loading,
    error,
    filters,

    // Computed
    hasData,
    currentRegion,
    currentLocationInfo,
    dateRange,

    // Actions
    updateFilters,
    updateFilter,
    fetchChartData,
    initialize,
    reset,
  }
})
