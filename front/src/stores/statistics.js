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
import { mockApi } from '@/services/mockApi'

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
   * Fetch current status for region
   * @param {number} regionId - Region ID
   * @returns {Promise<Object>} Current status data
   */
  const fetchCurrentStatus = async (regionId = null) => {
    try {
      loading.value = true
      error.value = null

      const response = await mockApi.getCurrentStatus()
      currentStatus.value = response.data

      return response.data
    } catch (error_) {
      error.value = error_.message
      console.error('Failed to fetch current status:', error_)
      throw error_
    } finally {
      loading.value = false
    }
  }

  /**
   * Fetch cumulative statistics
   * @param {number} regionId - Region ID
   * @returns {Promise<Array>} Cumulative stats data
   */
  const fetchCumulativeStats = async (regionId = null) => {
    try {
      const response = await mockApi.getCumulativeStats()
      cumulativeStats.value = response.data
      return response.data
    } catch (error_) {
      console.error('Failed to fetch cumulative stats:', error_)
      throw error_
    }
  }

  /**
   * Fetch daily statistics
   * @param {number} regionId - Region ID
   * @returns {Promise<Array>} Daily stats data
   */
  const fetchDailyStats = async (regionId = null) => {
    try {
      const response = await mockApi.getDailyStats()
      dailyStats.value = response.data
      return response.data
    } catch (error_) {
      console.error('Failed to fetch daily stats:', error_)
      throw error_
    }
  }

  /**
   * Fetch defect type statistics
   * @param {number} regionId - Region ID
   * @returns {Promise<Array>} Defect type stats data
   */
  const fetchDefectTypeStats = async (regionId = null) => {
    try {
      const response = await mockApi.getDefectTypeStats()
      defectTypeStats.value = response.data
      return response.data
    } catch (error_) {
      console.error('Failed to fetch defect type stats:', error_)
      throw error_
    }
  }

  /**
   * Fetch all statistics data
   * @param {number} regionId - Region ID
   * @returns {Promise<Object>} All statistics data
   */
  const fetchAllStatistics = async (regionId = null) => {
    try {
      loading.value = true
      error.value = null

      // Fetch all statistics in parallel
      const [statusData, cumulativeData, dailyData, defectData] = await Promise.all([
        fetchCurrentStatus(regionId),
        fetchCumulativeStats(regionId),
        fetchDailyStats(regionId),
        fetchDefectTypeStats(regionId),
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
