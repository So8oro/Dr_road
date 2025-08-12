/**
 * Statistics Store
 *
 * Manages statistics data for dashboard components.
 * Handles daily statistics for selected region and defect type statistics.
 *
 * State:
 * - currentStatus: Daily statistics (new, completed, pending)
 * - defectTypeStats: Defect type statistics data
 * - loading: Loading state for statistics
 * - error: Error message for statistics
 *
 * Actions:
 * - fetchCurrentStatus(locType, location): Load current daily statistics
 * - fetchDefectTypeStats(locType, location, status, startDate, endDate): Load defect type statistics
 * - fetchAllStatistics(locType, location): Load all statistics data
 *
 * Usage:
 * const statisticsStore = useStatisticsStore()
 * await statisticsStore.fetchCurrentStatus('city', '강남구')
 */

import { defineStore } from 'pinia'
import { apiService } from '@/services/apiService'

export const useStatisticsStore = defineStore('statistics', () => {
  // ===== STATE =====
  const currentStatus = ref({
    new: 0,
    completed: 0,
    pending: 0,
  })

  const defectTypeStats = ref([])
  const loading = ref(false)
  const error = ref(null)

  // ===== COMPUTED =====
  const hasData = computed(() => {
    // API 응답이 성공했으면 데이터가 있다고 간주 (값이 0이어도 유효한 데이터)
    return currentStatus.value !== null &&
           (currentStatus.value.new >= 0 ||
            currentStatus.value.completed >= 0 ||
            currentStatus.value.pending >= 0)
  })

  const totalIssues = computed(() => {
    return currentStatus.value.new
      + currentStatus.value.completed
      + currentStatus.value.pending
  })

  const hasDefectData = computed(() => {
    return defectTypeStats.value.length > 0
  })

  // ===== ACTIONS =====
  /**
   * Fetch current status for region using new API
   * @param {string} locType - 지역 타입 (province, city, district)
   * @param {string} location - 지역명
   * @returns {Promise<Object>} Current status data
   */
  const fetchCurrentStatus = async (locType = 'city', location = '강남구') => {
    try {
      loading.value = true
      error.value = null

      const response = await apiService.getLocalStatistics(locType, location)

      if (response.code === 200 && response.data) {
        // API 응답 형식에 맞춰 매핑
        currentStatus.value = {
          new: response.data.new_count || response.data.new || 0,
          completed: response.data.complete_count || response.data.complete || 0,
          pending: response.data.incomplete_count || response.data.incomplete || 0,
        }
        return response.data
      } else {
        throw new Error(response.message || 'API 요청이 실패했습니다.')
      }
    } catch (error_) {
      // 에러 타입별 처리
      if (error_.isNetworkError) {
        error.value = '네트워크 연결을 확인해주세요'
      } else if (error_.status) {
        // HTTP 에러 상태 코드별 처리
        switch (error_.status) {
          case 400: {
            error.value = '잘못된 요청입니다'
            break
          }
          case 401: {
            error.value = '로그인이 필요합니다'
            break
          }
          case 403: {
            error.value = '접근 권한이 없습니다'
            break
          }
          case 404: {
            error.value = '해당 지역을 찾을 수 없습니다'
            break
          }
          case 500: {
            error.value = '서버 오류가 발생했습니다'
            break
          }
          case 503: {
            error.value = '서비스를 일시적으로 사용할 수 없습니다'
            break
          }
          default: {
            error.value = error_.message || '알 수 없는 오류가 발생했습니다'
          }
        }
      } else {
        error.value = error_.message || '요청 처리 중 오류가 발생했습니다'
      }
      console.error('Failed to fetch current status:', error_)
      throw error_
    } finally {
      loading.value = false
    }
  }

  /**
   * Fetch defect type statistics
   * @param {string} locType - 지역 타입 (province, city, district)
   * @param {string} location - 지역명
   * @param {string} status - 상태 (new, complete, incomplete)
   * @param {string} startDate - 조회 시작일 (YYYY-MM-DD)
   * @param {string} endDate - 조회 종료일 (YYYY-MM-DD)
   * @returns {Promise<Array>} Defect type statistics data
   */
  const fetchDefectTypeStats = async (locType = 'city', location = '강남구', status = 'incomplete', startDate = '2025-07-01', endDate = '2025-07-31') => {
    try {
      loading.value = true
      error.value = null

      const response = await apiService.getDefectTypeStatistics(locType, location, status, startDate, endDate)

      if (response.code === 200 && response.data) {
        defectTypeStats.value = response.data
        return response.data
      } else {
        throw new Error(response.message || 'API 요청이 실패했습니다.')
      }
    } catch (error_) {
      // 에러 타입별 처리
      if (error_.isNetworkError) {
        error.value = '네트워크 연결을 확인해주세요'
      } else if (error_.status) {
        // HTTP 에러 상태 코드별 처리
        switch (error_.status) {
          case 400: {
            error.value = '잘못된 요청입니다'
            break
          }
          case 401: {
            error.value = '로그인이 필요합니다'
            break
          }
          case 403: {
            error.value = '접근 권한이 없습니다'
            break
          }
          case 404: {
            error.value = '해당 지역을 찾을 수 없습니다'
            break
          }
          case 500: {
            error.value = '서버 오류가 발생했습니다'
            break
          }
          case 503: {
            error.value = '서비스를 일시적으로 사용할 수 없습니다'
            break
          }
          default: {
            error.value = error_.message || '알 수 없는 오류가 발생했습니다'
          }
        }
      } else {
        error.value = error_.message || '요청 처리 중 오류가 발생했습니다'
      }
      console.error('Failed to fetch defect type stats:', error_)
      throw error_
    } finally {
      loading.value = false
    }
  }

  /**
   * Fetch all statistics data
   * @param {string} locType - 지역 타입 (province, city, district)
   * @param {string} location - 지역명
   * @returns {Promise<Object>} All statistics data
   */
  const fetchAllStatistics = async (locType = 'city', location = '강남구') => {
    try {
      loading.value = true
      error.value = null

      // 현재 상태와 결함 유형 통계 조회
      const [statusData, defectData] = await Promise.all([
        fetchCurrentStatus(locType, location),
        fetchDefectTypeStats(locType, location, 'incomplete'),
      ])

      return {
        currentStatus: statusData,
        defectTypeStats: defectData,
      }
    } catch (error_) {
      error.value = error_.message
      console.error('Failed to fetch all statistics:', error_)
      throw error_
    } finally {
      loading.value = false
    }
  }

  /**
   * Reset store state
   */
  const reset = () => {
    currentStatus.value = {
      new: 0,
      completed: 0,
      pending: 0,
    }
    defectTypeStats.value = []
    loading.value = false
    error.value = null
  }

  // ===== RETURN =====
  return {
    // State
    currentStatus: readonly(currentStatus),
    defectTypeStats: readonly(defectTypeStats),
    loading: readonly(loading),
    error: readonly(error),

    // Computed
    hasData,
    totalIssues,
    hasDefectData,

    // Actions
    fetchCurrentStatus,
    fetchDefectTypeStats,
    fetchAllStatistics,
    reset,
  }
})
