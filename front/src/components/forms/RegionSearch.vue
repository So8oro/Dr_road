<!--
  Component: RegionSearch
  Description: Search and select region for dashboard data
  Props:
    - selectedRegion: Object - Currently selected region
    - loading: Boolean - Loading state
    - error: String - Error message
  Events:
    - region-change: Emitted when region is selected
  Usage:
    <RegionSearch :selected-region="region" @region-change="handleChange" />
-->
<template>
  <div class="region-search">
    <!-- Loading state -->
    <v-progress-circular v-if="loading" indeterminate size="24" />

    <!-- Error state -->
    <v-alert v-else-if="error" class="mb-4" color="error">
      {{ error }}
    </v-alert>

    <!-- Content -->
    <div v-else>
      <!-- Region Display Card -->
      <v-card class="region-search-card mb-6" elevation="2">
        <v-card-text class="pa-4">
          <div class="d-flex align-center justify-space-between">
            <div class="d-flex align-center">
              <h2 class="text-h4 font-weight-bold text-primary mb-0">
                {{ appStore.selectedRegion?.description || '지역을 선택하세요' }}
              </h2>
            </div>
            <v-btn
              class="search-icon-btn"
              color="primary"
              icon
              size="large"
              variant="text"
              @click="openRegionDialog"
            >
              <v-icon size="24">mdi-magnify</v-icon>
            </v-btn>
          </div>
        </v-card-text>
      </v-card>

      <!-- Region Selection Dialog -->
      <v-dialog v-model="showRegionDialog" max-width="500">
        <v-card>
          <v-card-title class="text-h6 pa-4">
            지역 선택
          </v-card-title>
          <v-card-text class="pa-4">
            <v-text-field
              v-model="searchQuery"
              clearable
              label="지역 검색"
              prepend-inner-icon="mdi-magnify"
              variant="outlined"
              @input="filterRegions"
            />
            <v-list class="region-list">
              <v-list-item
                v-for="region in sortedRegions"
                :key="region.id"
                class="region-item"
                @click="selectRegion(region)"
              >
                <template #prepend>
                  <v-icon :color="getRegionTypeColor(region.type)">
                    {{ getRegionTypeIcon(region.type) }}
                  </v-icon>
                </template>
                <v-list-item-title>{{ region.name }}</v-list-item-title>
                <v-list-item-subtitle>{{ region.description }}</v-list-item-subtitle>
              </v-list-item>
            </v-list>
          </v-card-text>
          <v-card-actions class="pa-4">
            <v-spacer />
            <v-btn
              color="primary"
              variant="text"
              @click="showRegionDialog = false"
            >
              닫기
            </v-btn>
          </v-card-actions>
        </v-card>
      </v-dialog>
    </div>
  </div>
</template>

<script setup>
  import { useAppStore } from '@/stores/app'
  import { useRegionsStore } from '@/stores/regions'

  // Props with validation
  defineProps({
    loading: {
      type: Boolean,
      default: false,
    },
    error: {
      type: String,
      default: '',
    },
  })

  // Emits with type validation
  const emit = defineEmits({
    'region-change': region => {
      return region && typeof region === 'object' && region.id
    },
  })

  // Store integration
  const regionsStore = useRegionsStore()
  const appStore = useAppStore()

  // Reactive data
  const showRegionDialog = ref(false)
  const searchQuery = ref('')

  // Computed properties
  const filteredRegions = computed(() => {
    return regionsStore.regionsByName(searchQuery.value)
  })

  // 지역을 타입별로 정렬 (province > city > district)
  const sortedRegions = computed(() => {
    const typeOrder = { province: 1, city: 2, district: 3 }
    return [...filteredRegions.value].sort((a, b) => {
      const orderDiff = typeOrder[a.type] - typeOrder[b.type]
      if (orderDiff !== 0) return orderDiff
      return a.name.localeCompare(b.name)
    })
  })

  // Methods
  /**
   * Open region selection dialog
   */
  const openRegionDialog = () => {
    showRegionDialog.value = true
    searchQuery.value = ''
    // 정적 지역 목록을 사용하므로 API 호출 불필요
  }

  /**
   * Select a region
   * @param {Object} region - Selected region
   */
  const selectRegion = region => {
    // App store에 지역 변경 알림 (모든 dashboard store 자동 새로고침)
    appStore.updateSelectedRegion(region)

    // 상위 컴포넌트에도 이벤트 발송 (호환성 유지)
    emit('region-change', region)
    showRegionDialog.value = false
  }

  /**
   * Filter regions based on search query
   */
  const filterRegions = () => {
    // Computed property handles filtering automatically
  }

  /**
   * 지역 타입별 아이콘 반환
   * @param {string} type - 지역 타입
   * @returns {string} 아이콘 이름
   */
  const getRegionTypeIcon = type => {
    switch (type) {
      case 'province': {
        return 'mdi-map'
      }
      case 'city': {
        return 'mdi-city'
      }
      case 'district': {
        return 'mdi-home-map-marker'
      }
      default: {
        return 'mdi-map-marker'
      }
    }
  }

  /**
   * 지역 타입별 색상 반환
   * @param {string} type - 지역 타입
   * @returns {string} 색상
   */
  const getRegionTypeColor = type => {
    switch (type) {
      case 'province': {
        return 'primary'
      }
      case 'city': {
        return 'info'
      }
      case 'district': {
        return 'success'
      }
      default: {
        return 'grey'
      }
    }
  }
</script>

<style scoped>
.region-search-card {
  border-radius: 12px;
  transition: box-shadow 0.3s ease;
}

.region-search-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.search-icon-btn {
  transition: transform 0.2s ease;
}

.search-icon-btn:hover {
  transform: scale(1.1);
}

.region-list {
  max-height: 300px;
  overflow-y: auto;
}

.region-item {
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.region-item:hover {
  background-color: rgb(var(--v-theme-surface-variant));
}

/* Scrollbar styling */
.region-list::-webkit-scrollbar {
  width: 6px;
}

.region-list::-webkit-scrollbar-track {
  background: rgb(var(--v-theme-surface-variant));
  border-radius: 3px;
}

.region-list::-webkit-scrollbar-thumb {
  background: rgb(var(--v-theme-outline));
  border-radius: 3px;
}

.region-list::-webkit-scrollbar-thumb:hover {
  background: rgb(var(--v-theme-outline-variant));
}
</style>
