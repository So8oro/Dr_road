/**
 * Dashboard Store
 *
 * Manages dashboard data, filters, and user interactions.
 * Handles region selection, data fetching, and state management.
 *
 * State:
 * - selectedRegion: Current selected region
 * - currentDate: Selected date for data
 * - loading: Boolean indicating loading state
 * - error: String containing error message
 *
 * Actions:
 * - fetchDashboardData(): Load dashboard data
 * - updateRegion(region): Change selected region
 * - updateDate(date): Change selected date
 *
 * Usage:
 * const dashboardStore = useDashboardStore()
 * await dashboardStore.fetchDashboardData()
 */

import { defineStore } from 'pinia'
import { mockApi } from '@/services/mockApi'

export const useDashboardStore = defineStore('dashboard', () => {
  // ===== STATE =====
  const selectedRegion = ref({
    id: 1,
    name: '서울시 강남구',
    description: '서울특별시 강남구',
    code: '11680',
  })

  const currentDate = ref(new Date())
  const loading = ref(false)
  const error = ref(null)

  // Dashboard data
  const currentStatus = ref({
    new: 0,
    completed: 0,
    pending: 0,
  })

  const cumulativeStats = ref([])
  const dailyStats = ref([])
  const defectTypeStats = ref([])
  const regionStats = ref([])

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
   * Fetch all dashboard data for current region
   * @param {number} regionId - Optional region ID override
   * @returns {Promise<Object>} Dashboard data
   */
  const fetchDashboardData = async (regionId = null) => {
    try {
      loading.value = true
      error.value = null

      const region = regionId || selectedRegion.value.id

      // Fetch all dashboard data in parallel
      const [statusData, cumulativeData, dailyData, defectData, regionData]
        = await Promise.all([
          mockApi.getCurrentStatus(region),
          mockApi.getCumulativeStats(region),
          mockApi.getDailyStats(region),
          mockApi.getDefectTypeStats(region),
          mockApi.getRegionStats(region),
        ])

      // Update state
      currentStatus.value = statusData.data
      cumulativeStats.value = cumulativeData.data
      dailyStats.value = dailyData.data
      defectTypeStats.value = defectData.data
      regionStats.value = regionData.data

      return {
        status: statusData.data,
        cumulative: cumulativeData.data,
        daily: dailyData.data,
        defect: defectData.data,
        region: regionData.data,
      }
    } catch (error_) {
      error.value = error_.message
      console.error('Failed to fetch dashboard data:', error_)
      throw error_
    } finally {
      loading.value = false
    }
  }

  /**
   * Update selected region and refresh data
   * @param {Object} region - New region object
   */
  const updateRegion = async region => {
    try {
      selectedRegion.value = region

      // Refresh data for new region
      await fetchDashboardData(region.id)

      console.log('Region updated:', region.name)
    } catch (error_) {
      console.error('Failed to update region:', error_)
      throw error_
    }
  }

  /**
   * Update selected date and refresh data
   * @param {Date} date - New date
   */
  const updateDate = async date => {
    try {
      currentDate.value = date

      // Refresh data for new date
      await fetchDashboardData()
    } catch (error_) {
      console.error('Failed to update date:', error_)
      throw error_
    }
  }

  /**
   * Reset store state to initial values
   */
  const reset = () => {
    selectedRegion.value = {
      id: 1,
      name: '서울시 강남구',
      description: '서울특별시 강남구',
      code: '11680',
    }
    currentDate.value = new Date()
    loading.value = false
    error.value = null
    currentStatus.value = { new: 0, completed: 0, pending: 0 }
    cumulativeStats.value = []
    dailyStats.value = []
    defectTypeStats.value = []
    regionStats.value = []
  }

  // ===== RETURN =====
  return {
    // State (readonly to prevent direct mutations)
    selectedRegion: readonly(selectedRegion),
    currentDate: readonly(currentDate),
    loading: readonly(loading),
    error: readonly(error),
    currentStatus: readonly(currentStatus),
    cumulativeStats: readonly(cumulativeStats),
    dailyStats: readonly(dailyStats),
    defectTypeStats: readonly(defectTypeStats),
    regionStats: readonly(regionStats),

    // Computed
    hasData,
    totalIssues,

    // Actions
    fetchDashboardData,
    updateRegion,
    updateDate,
    reset,
  }
})
