/**
 * App Store
 *
 * Global application state management
 * - Selected region management
 * - Region change event broadcasting
 */

import { defineStore } from 'pinia'
import { nextTick } from 'vue'

export const useAppStore = defineStore('app', {
  state: () => ({
    // 전역 선택된 지역
    selectedRegion: {
      id: 1,
      name: '서울시 강남구',
      description: '서울특별시 강남구',
      code: '11680',
    },
  }),

  getters: {
    // 현재 위치 정보 (API 요청용)
    currentLocationInfo: state => ({
      loc_type: 'city',
      location: state.selectedRegion?.name || '강남구',
    }),
  },

  actions: {
    /**
     * 지역 변경
     * @param {Object} region - 새로운 지역 정보
     */
    updateSelectedRegion (region) {
      console.log('🌍 [App Store] 지역 변경:', region.name)
      this.selectedRegion = region

      // 모든 dashboard store들에게 지역 변경 알림
      this.notifyRegionChange()
    },

    /**
     * 지역 변경을 모든 관련 store에 알림
     */
    async notifyRegionChange () {
      console.log('📢 [App Store] 지역 변경 알림 전송')

      // nextTick을 사용하여 다음 틱에서 실행 (순환 종속성 방지)
      await nextTick()

      try {
        // Dynamic import로 순환 종속성 방지
        const storeModules = await Promise.all([
          import('@/stores/dailyStats'),
          import('@/stores/defectChart'),
          import('@/stores/regionalStats'),
          import('@/stores/periodStats'),
        ])

        // 모든 store 인스턴스 생성
        const stores = storeModules.map(module => {
          const storeFunction = Object.values(module)[0]
          return storeFunction()
        })

        // 병렬로 데이터 새로고침
        await Promise.all(
          stores.map(store => {
            if (store.refreshOnRegionChange) {
              return store.refreshOnRegionChange()
            } else if (store.fetchChartData) {
              return store.fetchChartData()
            }
            return Promise.resolve()
          }),
        )

        console.log('✅ [App Store] 모든 store 새로고침 완료')
      } catch (error) {
        console.error('❌ [App Store] 지역 변경 알림 실패:', error)
      }
    },

    /**
     * Store 리셋
     */
    reset () {
      this.selectedRegion = {
        id: 1,
        name: '서울시 강남구',
        description: '서울특별시 강남구',
        code: '11680',
      }
    },
  },
})
