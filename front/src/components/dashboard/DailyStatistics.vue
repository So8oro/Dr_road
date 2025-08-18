<!--
  Component: DailyStatistics
  Description: Daily statistics display for selected region
  Props:
    - region: Object - Current selected region
    - statistics: Object - Daily statistics data
    - loading: Boolean - Loading state
    - error: String - Error message
  Events: None
  Usage:
    <DailyStatistics :region="region" :statistics="stats" :loading="loading" />
-->
<template>
  <div class="daily-statistics">
    <!-- Loading State -->
    <v-card v-if="loading" class="mb-6">
      <v-card-title>지역당일통계</v-card-title>
      <v-card-text class="text-center pa-8">
        <v-progress-circular color="primary" indeterminate />
        <p class="mt-4 text-grey">데이터를 불러오는 중...</p>
      </v-card-text>
    </v-card>

    <!-- Error State -->
    <v-card v-else-if="error" class="mb-6">
      <v-card-title>지역당일통계</v-card-title>
      <v-card-text>
        <v-alert class="mb-4" color="error">
          {{ error }}
        </v-alert>
      </v-card-text>
    </v-card>

    <!-- Content -->
    <v-card v-else class="daily-statistics-card mb-6" elevation="2">
      <v-card-title class="d-flex align-center justify-space-between">
        <span class="text-h6">지역당일통계</span>
        <v-chip v-if="region?.name" color="primary" size="small" variant="tonal">
          {{ region.name }}
        </v-chip>
      </v-card-title>
      <v-card-text class="pa-6">
        <v-row class="statistics-grid" no-gutters>
          <v-col cols="12" md="4">
            <div class="stat-item text-center">
              <v-icon class="stat-icon mb-2" color="info" size="28">mdi-plus-circle</v-icon>
              <h3 class="text-h4 font-weight-bold text-info mb-1">{{ statistics?.new || 0 }}</h3>
              <p class="text-body-2 text-medium-emphasis">신규 이슈</p>
            </div>
          </v-col>

          <!-- Completed Issues -->
          <v-col cols="12" md="4">
            <div class="stat-item text-center">
              <v-icon class="stat-icon mb-2" color="success" size="28">
                mdi-check-circle
              </v-icon>
              <h3 class="text-h4 font-weight-bold text-success mb-1">
                {{ statistics?.completed || 0 }}
              </h3>
              <p class="text-body-2 text-medium-emphasis">완료</p>
            </div>
          </v-col>

          <!-- Pending Issues -->
          <v-col cols="12" md="4">
            <div class="stat-item text-center">
              <v-icon class="stat-icon mb-2" color="warning" size="28">
                mdi-clock-outline
              </v-icon>
              <h3 class="text-h4 font-weight-bold text-warning mb-1">
                {{ statistics?.pending || 0 }}
              </h3>
              <p class="text-body-2 text-medium-emphasis">진행중</p>
            </div>
          </v-col>
        </v-row>

        <!-- Summary -->
        <!-- <v-divider class="my-4" />
        <div class="summary-section text-center">
          <p class="text-h6 mb-2">
            총 이슈: <strong>{{ totalIssues }}</strong>
          </p>
          <p class="text-body-2 text-grey">
            {{ region?.description || '지역을 선택하세요' }}
          </p>
        </div> -->
      </v-card-text>
    </v-card>
  </div>
</template>

<script setup>
  // Props with validation

  // Note: props variable needed for computed property access
  const props = defineProps({
    region: {
      type: Object,
      default: () => null,
    },
    statistics: {
      type: Object,
      default: () => ({
        new: 0,
        completed: 0,
        pending: 0,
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

  // Computed properties
  const totalIssues = computed(() => {
    const stats = props.statistics || {}
    return (stats.new || 0) + (stats.completed || 0) + (stats.pending || 0)
  })
</script>

<style scoped>
.daily-statistics-card {
  border-radius: 12px;
}

.statistics-grid { margin: 0; }

.stat-item {
  padding: 16px;
  border-radius: 12px;
  background: rgb(var(--v-theme-surface-variant));
}

.stat-icon { opacity: .9; }

@media (max-width: 600px) {
  .stat-item { padding: 12px; }
}

.summary-section {
  padding: 16px;
  background: rgb(var(--v-theme-surface-bright));
  border-radius: 8px;
}
</style>
