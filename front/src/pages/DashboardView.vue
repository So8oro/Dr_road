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
    <v-container fluid class="pa-0">
      <RegionSearch
        :error="error"
        :loading="loading"
        @region-change="handleRegionChange"
      />

      <!-- Dashboard Content Sections -->
      <div v-if="hasData" class="dashboard-content">
        <v-row class="g-6 align-stretch">
          <!-- KPI Card -->
          <v-col cols="12">
            <DailyStatistics
              :error="statisticsError"
              :loading="statisticsLoading"
              :region="appStore.selectedRegion"
              :statistics="currentStatus"
            />
          </v-col>

          <!-- Left column: line charts -->
          <v-col cols="12" lg="8" class="d-flex">
            <v-card class="equal-height-card w-100">
              <v-card-title class="d-flex align-center justify-space-between">
                <span class="text-h6">기간 누적 통계</span>
              </v-card-title>
              <v-card-text>
                <PeriodStatistics :show-title="false" />
              </v-card-text>
            </v-card>
          </v-col>

          <!-- Right column: pie only -->
          <v-col cols="12" lg="4" class="d-flex">
            <v-card class="equal-height-card w-100">
              <v-card-title class="d-flex align-center justify-space-between">
                <span class="text-h6">결함 유형 통계</span>
              </v-card-title>
              <v-card-text>
                <DefectTypeChart
                  :show-title="false"
                  :defect-data="defectTypeStats"
                  :error="statisticsError"
                  :loading="statisticsLoading"
                  :selected-region="appStore.selectedRegion"
                  @status-change="handleDefectStatusChange"
                />
              </v-card-text>
            </v-card>
          </v-col>

          <!-- Full width rows for wide axes -->
          <v-col cols="12">
            <v-card>
              <v-card-title class="d-flex align-center justify-space-between">
                <span class="text-h6">일별 신규/완료 통계</span>
              </v-card-title>
              <v-card-text>
                <DailyNewCompleteStats :show-title="false" />
              </v-card-text>
            </v-card>
          </v-col>

          <!-- Move Regional Stats to very bottom -->
          <v-col cols="12">
            <v-card>
              <v-card-title class="d-flex align-center justify-space-between">
                <span class="text-h6">지역별 통계</span>
              </v-card-title>
              <v-card-text>
                <RegionalStats :show-title="false" />
              </v-card-text>
            </v-card>
          </v-col>
        </v-row>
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
    </v-container>
  </div>
</template>

<script setup>
  import { storeToRefs } from 'pinia'
  import { onMounted } from 'vue'

  import DailyNewCompleteStats from '@/components/dashboard/DailyNewCompleteStats.vue'
  import DailyStatistics from '@/components/dashboard/DailyStatistics.vue'
  import DefectTypeChart from '@/components/dashboard/DefectTypeChart.vue'
  import PeriodStatistics from '@/components/dashboard/PeriodStatistics.vue'
  import RegionalStats from '@/components/dashboard/RegionalStats.vue'
  import RegionSearch from '@/components/forms/RegionSearch.vue'
  import { useAppStore } from '@/stores/app'
  import { useDashboardStore } from '@/stores/dashboard'
  import { useStatisticsStore } from '@/stores/statistics'

  // Store integration
  const dashboardStore = useDashboardStore()
  const statisticsStore = useStatisticsStore()
  const appStore = useAppStore()

  // Destructure reactive state from dashboard store
  const {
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
        await statisticsStore.fetchDefectTypeStats(region.type || 'city', region.name, status, startDate, endDate)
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
.dashboard-view { padding: 16px; }
.dashboard-content { margin-top: 16px; }
.no-data-state { margin-top: 32px; }

/* Make two top cards (PeriodStatistics and DefectTypeChart) equal height */
.equal-height-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.equal-height-card :deep(.v-card-title) { min-height: 52px; }
.equal-height-card :deep(.v-card-text) {
  flex: 1 1 auto;
  display: flex;
  flex-direction: column;
}
</style>
