<!--
  Component: DashboardView
  Description: Main dashboard page with region search and data display
  Props: None
  Events: None
  Usage: <DashboardView />
-->
<template>
  <div class="dashboard-view">
    <!-- Region Search Component -->
    <RegionSearch
      :error="error"
      :loading="loading"
      :selected-region="selectedRegion"
      @region-change="handleRegionChange"
    />

    <!-- Dashboard Content -->
    <div v-if="hasData" class="dashboard-content">
      <!-- Placeholder for future dashboard components -->
      <v-card class="mb-6">
        <v-card-title>Dashboard Content</v-card-title>
        <v-card-text>
          <p>Selected Region: {{ selectedRegion.name }}</p>
          <p>Total Issues: {{ totalIssues }}</p>
          <p>Current Status: {{ currentStatus.new }} new, {{ currentStatus.completed }} completed, {{ currentStatus.pending }} pending</p>
        </v-card-text>
      </v-card>
    </div>

    <!-- No Data State -->
    <div v-else-if="!loading" class="no-data-state">
      <v-card>
        <v-card-text class="text-center pa-8">
          <v-icon class="mb-4" color="grey-lighten-1" size="64">
            mdi-chart-line
          </v-icon>
          <h3 class="text-h5 mb-2">데이터가 없습니다</h3>
          <p class="text-body-1 text-grey">
            선택한 지역의 데이터를 불러올 수 없습니다.
          </p>
        </v-card-text>
      </v-card>
    </div>
  </div>
</template>

<script setup>
  import { storeToRefs } from 'pinia'
  import RegionSearch from '@/components/forms/RegionSearch.vue'
  import { useDashboardStore } from '@/stores/dashboard'

  // Store integration
  const dashboardStore = useDashboardStore()

  // Destructure reactive state using storeToRefs
  const {
    selectedRegion,
    currentStatus,
    loading,
    error,
    hasData,
    totalIssues,
  } = storeToRefs(dashboardStore)

  // Destructure actions
  const { updateRegion, fetchDashboardData } = dashboardStore

  /**
   * Handle region change from RegionSearch component
   * @param {Object} region - Selected region
   */
  const handleRegionChange = async region => {
    try {
      await updateRegion(region)
    } catch (error_) {
      console.error('Failed to update region:', error_)
    }
  }

  // Load initial data on component mount
  onMounted(async () => {
    try {
      await fetchDashboardData()
    } catch (error_) {
      console.error('Failed to load dashboard data:', error_)
    }
  })
</script>

<style scoped>
.dashboard-view {
  padding: 24px;
}

.dashboard-content {
  margin-top: 24px;
}

.no-data-state {
  margin-top: 48px;
}
</style>
