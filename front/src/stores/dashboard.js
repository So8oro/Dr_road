/**
 * Dashboard Store
 *
 * Orchestrates dashboard layout and coordinates between different stores.
 * Manages overall dashboard state, data loading coordination, and UI state.
 *
 * State:
 * - currentDate: Selected date for dashboard data
 * - loading: Global loading state for dashboard
 * - error: Global error state for dashboard
 * - refreshing: Whether dashboard is refreshing data
 *
 * Actions:
 * - initializeDashboard(): Initialize dashboard with default data
 * - refreshDashboard(regionId): Refresh all dashboard data
 * - updateDateFilter(date): Update date filter and refresh data
 * - handleRegionChange(region): Handle region change across all stores
 *
 * Usage:
 * const dashboardStore = useDashboardStore()
 * await dashboardStore.initializeDashboard()
 */

import { defineStore } from 'pinia'
import { useRegionsStore } from './regions'
import { useStatisticsStore } from './statistics'

export const useDashboardStore = defineStore('dashboard', () => {
  // ===== STATE =====
  const currentDate = ref(new Date())
  const loading = ref(false)
  const error = ref(null)
  const refreshing = ref(false)

  // ===== COMPUTED =====
  const hasData = computed(() => {
    const statisticsStore = useStatisticsStore()
    return statisticsStore.hasData
  })

  const selectedRegion = computed(() => {
    const regionsStore = useRegionsStore()
    return regionsStore.selectedRegion
  })

  const totalIssues = computed(() => {
    const statisticsStore = useStatisticsStore()
    return statisticsStore.totalIssues
  })

  // ===== ACTIONS =====
  /**
   * Initialize dashboard with default data
   * @returns {Promise<void>}
   */
  const initializeDashboard = async () => {
    try {
      loading.value = true
      error.value = null

      const regionsStore = useRegionsStore()
      const statisticsStore = useStatisticsStore()

      // Load regions if not already loaded
      if (!regionsStore.hasRegions) {
        await regionsStore.fetchRegions()
      }

      // Load statistics for selected region
      await statisticsStore.fetchAllStatistics(regionsStore.selectedRegion.id)

      console.log('Dashboard initialized successfully')
    } catch (error_) {
      error.value = error_.message
      console.error('Failed to initialize dashboard:', error_)
      throw error_
    } finally {
      loading.value = false
    }
  }

  /**
   * Refresh all dashboard data
   * @param {number} regionId - Optional region ID override
   * @returns {Promise<void>}
   */
  const refreshDashboard = async (regionId = null) => {
    try {
      refreshing.value = true
      error.value = null

      const regionsStore = useRegionsStore()
      const statisticsStore = useStatisticsStore()

      const targetRegionId = regionId || regionsStore.selectedRegion.id

      // Refresh all statistics
      await statisticsStore.fetchAllStatistics(targetRegionId)

      console.log('Dashboard refreshed for region:', targetRegionId)
    } catch (error_) {
      error.value = error_.message
      console.error('Failed to refresh dashboard:', error_)
      throw error_
    } finally {
      refreshing.value = false
    }
  }

  /**
   * Update date filter and refresh data
   * @param {Date} date - New date
   * @returns {Promise<void>}
   */
  const updateDateFilter = async (date) => {
    try {
      currentDate.value = date
      await refreshDashboard()
      console.log('Date filter updated:', date)
    } catch (error_) {
      console.error('Failed to update date filter:', error_)
      throw error_
    }
  }

  /**
   * Handle region change across all stores
   * @param {Object} region - New region object
   * @returns {Promise<void>}
   */
  const handleRegionChange = async (region) => {
    try {
      const regionsStore = useRegionsStore()

      // Update selected region
      regionsStore.updateSelectedRegion(region)

      // Refresh dashboard data for new region
      await refreshDashboard(region.id)

      console.log('Region changed to:', region.name)
    } catch (error_) {
      console.error('Failed to handle region change:', error_)
      throw error_
    }
  }

  /**
   * Reset dashboard state
   */
  const reset = () => {
    currentDate.value = new Date()
    loading.value = false
    error.value = null
    refreshing.value = false
  }

  // ===== RETURN =====
  return {
    // State (readonly to prevent direct mutations)
    currentDate: readonly(currentDate),
    loading: readonly(loading),
    error: readonly(error),
    refreshing: readonly(refreshing),

    // Computed (delegated to other stores)
    hasData,
    selectedRegion,
    totalIssues,

    // Actions
    initializeDashboard,
    refreshDashboard,
    updateDateFilter,
    handleRegionChange,
    reset,
  }
})
