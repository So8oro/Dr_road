/**
 * Regions Store
 *
 * Manages region data and selection state.
 * Uses static region list stored in frontend.
 *
 * State:
 * - selectedRegion: Currently selected region
 * - regions: Static list of available regions
 *
 * Actions:
 * - updateSelectedRegion(region): Update current selection
 * - searchRegions(query): Search regions by name/description
 *
 * Usage:
 * const regionsStore = useRegionsStore()
 * regionsStore.updateSelectedRegion(region)
 * const filteredRegions = regionsStore.searchRegions('강남')
 */

import { defineStore } from 'pinia'
import { DEFAULT_REGION, REGIONS } from '@/constants/regions'

export const useRegionsStore = defineStore('regions', () => {
  // ===== STATE =====
  const selectedRegion = ref(DEFAULT_REGION)

  // 정적 지역 목록 사용 (API 호출 불필요)
  const regions = ref(REGIONS)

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
    selectedRegion.value = DEFAULT_REGION
    // 정적 목록이므로 초기화 불필요
  }

  // ===== RETURN =====
  return {
    // State (readonly to prevent direct mutations)
    selectedRegion: readonly(selectedRegion),
    regions: readonly(regions),

    // Computed
    hasRegions,
    regionById,
    regionsByName,

    // Actions
    updateSelectedRegion,
    searchRegions,
    reset,
  }
})
