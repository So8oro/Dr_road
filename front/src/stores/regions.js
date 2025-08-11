/**
 * Regions Store
 *
 * Manages region data and selection state.
 * Handles region list, current selection, and region-related operations.
 *
 * State:
 * - selectedRegion: Currently selected region
 * - regions: List of available regions
 * - loading: Loading state for regions
 * - error: Error message for region operations
 *
 * Actions:
 * - fetchRegions(): Load all available regions
 * - fetchRegionById(id): Load specific region by ID
 * - updateSelectedRegion(region): Update current selection
 * - searchRegions(query): Search regions by name/description
 *
 * Usage:
 * const regionsStore = useRegionsStore()
 * await regionsStore.fetchRegions()
 * regionsStore.updateSelectedRegion(region)
 */

import { defineStore } from 'pinia'
import { apiService } from '@/services/apiService'

export const useRegionsStore = defineStore('regions', () => {
  // ===== STATE =====
  const selectedRegion = ref({
    id: 1,
    name: '서울시 강남구',
    description: '서울특별시 강남구',
    code: '11680',
  })

  const regions = ref([])
  const loading = ref(false)
  const error = ref(null)

  // ===== COMPUTED =====
  const hasRegions = computed(() => regions.value.length > 0)

  const regionById = computed(() => id => {
    return regions.value.find(region => region.id === id)
  })

  const regionsByName = computed(() => query => {
    if (!query) {
      return regions.value
    }

    const searchQuery = query.toLowerCase()
    return regions.value.filter(region =>
      region.name.toLowerCase().includes(searchQuery)
      || region.description.toLowerCase().includes(searchQuery),
    )
  })

  // ===== ACTIONS =====
  /**
   * Fetch all available regions
   * @returns {Promise<Array>} Regions data
   */
  const fetchRegions = async () => {
    try {
      loading.value = true
      error.value = null

      const response = await apiService.getRegions()

      if (response.success) {
        regions.value = response.data
        return response.data
      } else {
        throw new Error(response.message || 'API 요청이 실패했습니다.')
      }
    } catch (error_) {
      error.value = error_.message || '지역 목록을 불러오는 중 오류가 발생했습니다.'
      console.error('Failed to fetch regions:', error_)
      throw error_
    } finally {
      loading.value = false
    }
  }

  /**
   * Fetch specific region by ID
   * @param {number} id - Region ID
   * @returns {Promise<Object>} Region data
   */
  const fetchRegionById = async id => {
    try {
      const response = await apiService.getRegionById(id)

      if (response.success) {
        return response.data
      } else {
        throw new Error(response.message || 'API 요청이 실패했습니다.')
      }
    } catch (error_) {
      console.error('Failed to fetch region by ID:', error_)
      throw error_
    }
  }

  /**
   * Update selected region
   * @param {Object} region - New region object
   */
  const updateSelectedRegion = region => {
    selectedRegion.value = region
    console.log('Selected region updated:', region.name)
  }

  /**
   * Search regions by query
   * @param {string} query - Search query
   * @returns {Array} Filtered regions
   */
  const searchRegions = query => {
    return regionsByName.value(query)
  }

  /**
   * Reset regions state
   */
  const reset = () => {
    selectedRegion.value = {
      id: 1,
      name: '서울시 강남구',
      description: '서울특별시 강남구',
      code: '11680',
    }
    regions.value = []
    loading.value = false
    error.value = null
  }

  // ===== RETURN =====
  return {
    // State (readonly to prevent direct mutations)
    selectedRegion: readonly(selectedRegion),
    regions: readonly(regions),
    loading: readonly(loading),
    error: readonly(error),

    // Computed
    hasRegions,
    regionById,
    regionsByName,

    // Actions
    fetchRegions,
    fetchRegionById,
    updateSelectedRegion,
    searchRegions,
    reset,
  }
})
