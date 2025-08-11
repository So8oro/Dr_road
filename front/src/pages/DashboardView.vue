<!--
  Component: DashboardView
  Description: Main dashboard page with region search and data display
  Props: None
  Events: None
  Usage: <DashboardView />
-->
<template>
  <div class="dashboard-view">
    <!-- MSW Error Test Panel (개발용) -->
    <ErrorTestPanel />

    <!-- Region Search Component -->
    <RegionSearch
      :error="error"
      :loading="loading"
      @region-change="handleRegionChange"
    />

    <!-- Dashboard Content Sections -->
    <div v-if="hasData" class="dashboard-content">
      <!-- Daily Statistics Section -->
      <DailyStatistics
        :error="statisticsError"
        :loading="statisticsLoading"
        :region="appStore.selectedRegion"
        :statistics="currentStatus"
      />

      <!-- Defect Type Chart Section -->
      <DefectTypeChart
        :defect-data="defectTypeStats"
        :error="statisticsError"
        :loading="statisticsLoading"
        :selected-region="appStore.selectedRegion"
        @status-change="handleDefectStatusChange"
      />

      <!-- Period Statistics Section -->
      <PeriodStatistics />

      <!-- Daily New/Complete Statistics Section -->
      <DailyNewCompleteStats />

      <!-- Regional Statistics Section -->
      <RegionalStats />

      <!-- Future Dashboard Sections -->
      <!-- TODO: Add more dashboard components here -->
      <!-- - Analytics Component -->
      <!-- - Reports Component -->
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
  import { onMounted } from 'vue'
  import { storeToRefs } from 'pinia'
  import ErrorTestPanel from '@/components/common/ErrorTestPanel.vue'
  import DailyStatistics from '@/components/dashboard/DailyStatistics.vue'
  import DefectTypeChart from '@/components/dashboard/DefectTypeChart.vue'
  import PeriodStatistics from '@/components/dashboard/PeriodStatistics.vue'
  import DailyNewCompleteStats from '@/components/dashboard/DailyNewCompleteStats.vue'
  import RegionalStats from '@/components/dashboard/RegionalStats.vue'
  import RegionSearch from '@/components/forms/RegionSearch.vue'
  import { useDashboardStore } from '@/stores/dashboard'
  import { useStatisticsStore } from '@/stores/statistics'
  import { useAppStore } from '@/stores/app'

  // Store integration
  const dashboardStore = useDashboardStore()
  const statisticsStore = useStatisticsStore()
  const appStore = useAppStore()

  // Destructure reactive state from dashboard store
  const {
    selectedRegion,
    loading,
    error,
    hasData,
  } = storeToRefs(dashboardStore)

  // Destructure reactive state from statistics store
  const {
    currentStatus,
    defectTypeStats,
    loading: statisticsLoading,
    error: statisticsError,
  } = storeToRefs(statisticsStore)

  // Destructure actions
  const { handleRegionChange, initializeDashboard } = dashboardStore

  // Handle defect status change
  const handleDefectStatusChange = async filterData => {
    try {
      const { status, startDate, endDate } = filterData
      const region = appStore.selectedRegion

      if (region && region.name) {
        await statisticsStore.fetchDefectTypeStats('city', region.name, status, startDate, endDate)
      }
    } catch (error_) {
      console.error('Failed to fetch defect type stats:', error_)
    }
  }

  // Load initial data on component mount
  onMounted(async () => {
    try {
      await initializeDashboard()
    } catch (error_) {
      console.error('Failed to initialize dashboard:', error_)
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
