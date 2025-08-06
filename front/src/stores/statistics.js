/**
 * Statistics Store
 *
 * Manages statistics data for dashboard components.
 * Handles daily stats, cumulative data, and defect type statistics.
 *
 * State:
 * - currentStatus: Daily statistics (new, completed, pending)
 * - cumulativeStats: Historical cumulative data
 * - dailyStats: Daily breakdown data
 * - defectTypeStats: Statistics by defect type
 * - loading: Loading state for statistics
 * - error: Error message for statistics
 *
 * Actions:
 * - fetchCurrentStatus(regionId): Load current daily statistics
 * - fetchCumulativeStats(regionId): Load cumulative statistics
 * - fetchDailyStats(regionId): Load daily breakdown
 * - fetchDefectTypeStats(regionId): Load defect type statistics
 * - fetchAllStatistics(regionId): Load all statistics data
 *
 * Usage:
 * const statisticsStore = useStatisticsStore()
 * await statisticsStore.fetchCurrentStatus(regionId)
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

  const cumulativeStats = ref([])
  const dailyStats = ref([])
  const defectTypeStats = ref([])
  const loading = ref(false)
  const error = ref(null)

  // ===== COMPUTED =====
  const hasData = computed(() => {
    return currentStatus.value.new > 0
      || currentStatus.value.completed > 0
      || currentStatus.value.pending > 0
  })

  const totalIssues = computed(() => {
    return currentStatus.value.new
      + currentStatus.value.completed
      + currentStatus.value.pending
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

      if (response.success) {
        // API 응답 형식에 맞춰 매핑
        currentStatus.value = {
          new: response.data.new,
          completed: response.data.complete,
          pending: response.data.incomplete,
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
   * Fetch cumulative statistics
   * @returns {Promise<Array>} Cumulative stats data
   */
  const fetchCumulativeStats = async () => {
    try {
      const response = await apiService.getCumulativeStatistics()

      if (response.success) {
        cumulativeStats.value = response.data
        return response.data
      } else {
        throw new Error(response.message || 'API 요청이 실패했습니다.')
      }
    } catch (error_) {
      console.error('Failed to fetch cumulative stats:', error_)
      throw error_
    }
  }

  /**
   * Fetch daily statistics
   * @returns {Promise<Array>} Daily stats data
   */
  const fetchDailyStats = async () => {
    try {
      const response = await apiService.getDailyStatistics()

      if (response.success) {
        dailyStats.value = response.data
        return response.data
      } else {
        throw new Error(response.message || 'API 요청이 실패했습니다.')
      }
    } catch (error_) {
      console.error('Failed to fetch daily stats:', error_)
      throw error_
    }
  }

  /**
   * Fetch defect type statistics
   * @returns {Promise<Array>} Defect type stats data
   */
  const fetchDefectTypeStats = async () => {
    try {
      const response = await apiService.getDefectTypeStatistics()

      if (response.success) {
        defectTypeStats.value = response.data
        return response.data
      } else {
        throw new Error(response.message || 'API 요청이 실패했습니다.')
      }
    } catch (error_) {
      console.error('Failed to fetch defect type stats:', error_)
      throw error_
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

      // Fetch all statistics in parallel
      const [statusData, cumulativeData, dailyData, defectData] = await Promise.all([
        fetchCurrentStatus(locType, location),
        fetchCumulativeStats(),
        fetchDailyStats(),
        fetchDefectTypeStats(),
      ])

      return {
        currentStatus: statusData,
        cumulativeStats: cumulativeData,
        dailyStats: dailyData,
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
   * Reset statistics state
   */
  const reset = () => {
    currentStatus.value = { new: 0, completed: 0, pending: 0 }
    cumulativeStats.value = []
    dailyStats.value = []
    defectTypeStats.value = []
    loading.value = false
    error.value = null
  }

  // ===== RETURN =====
  return {
    // State (readonly to prevent direct mutations)
    currentStatus: readonly(currentStatus),
    cumulativeStats: readonly(cumulativeStats),
    dailyStats: readonly(dailyStats),
    defectTypeStats: readonly(defectTypeStats),
    loading: readonly(loading),
    error: readonly(error),

    // Computed
    hasData,
    totalIssues,

    // Actions
    fetchCurrentStatus,
    fetchCumulativeStats,
    fetchDailyStats,
    fetchDefectTypeStats,
    fetchAllStatistics,
    reset,
  }
})
