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
                {{ selectedRegion?.name || '지역을 선택하세요' }}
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
                v-for="region in filteredRegions"
                :key="region.id"
                class="region-item"
                @click="selectRegion(region)"
              >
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
  import { mockApi } from '@/services/mockApi'

  // Props with validation
  defineProps({
    selectedRegion: {
      type: Object,
      default: () => ({
        id: 1,
        name: '서울시 강남구',
        description: '서울특별시 강남구',
        code: '11680',
      }),
    },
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

  // Reactive data
  const showRegionDialog = ref(false)
  const searchQuery = ref('')
  const regions = ref([])
  const regionsLoading = ref(false)
  const regionsError = ref('')

  // Computed properties
  const filteredRegions = computed(() => {
    if (!searchQuery.value) {
      return regions.value
    }
    return regions.value.filter(region =>
      region.name.toLowerCase().includes(searchQuery.value.toLowerCase())
      || region.description.toLowerCase().includes(searchQuery.value.toLowerCase()),
    )
  })

  // Methods
  /**
   * Open region selection dialog
   */
  const openRegionDialog = async () => {
    showRegionDialog.value = true
    searchQuery.value = ''

    // Load regions if not already loaded
    if (regions.value.length === 0) {
      await loadRegions()
    }
  }

  /**
   * Load regions from API
   */
  const loadRegions = async () => {
    try {
      regionsLoading.value = true
      regionsError.value = ''

      const response = await mockApi.getRegions()
      regions.value = response.data
    } catch (error) {
      regionsError.value = error.message
      console.error('Failed to load regions:', error)
    } finally {
      regionsLoading.value = false
    }
  }

  /**
   * Select a region
   * @param {Object} region - Selected region
   */
  const selectRegion = region => {
    emit('region-change', region)
    showRegionDialog.value = false
  }

  /**
   * Filter regions based on search query
   */
  const filterRegions = () => {
  // Computed property handles filtering automatically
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
