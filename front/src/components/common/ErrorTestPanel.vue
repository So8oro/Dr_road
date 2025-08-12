<!--
  ErrorTestPanel.vue

  MSW 에러 시나리오 테스트용 컴포넌트
  개발 환경에서만 표시되며, 다양한 HTTP 에러를 테스트할 수 있습니다.
-->

<template>
  <v-card
    v-if="isDevelopment"
    class="mb-4"
    color="warning"
    variant="outlined"
  >
    <v-card-title class="text-warning">
      <v-icon class="me-2">mdi-bug</v-icon>
      에러 테스트 패널 (개발용)
    </v-card-title>

    <v-card-text>
      <v-row>
        <v-col cols="12" md="6">
          <v-card variant="outlined">
            <v-card-subtitle>HTTP 에러 테스트</v-card-subtitle>
            <v-card-text>
              <v-btn-group
                class="d-flex flex-wrap"
                density="compact"
                variant="outlined"
              >
                <v-btn
                  color="error"
                  :loading="loadingStates['bad-request']"
                  size="small"
                  @click="testError('bad-request')"
                >
                  400 Bad Request
                </v-btn>
                <v-btn
                  color="error"
                  :loading="loadingStates['unauthorized']"
                  size="small"
                  @click="testError('unauthorized')"
                >
                  401 Unauthorized
                </v-btn>
                <v-btn
                  color="error"
                  :loading="loadingStates['not-found']"
                  size="small"
                  @click="testError('not-found')"
                >
                  404 Not Found
                </v-btn>
              </v-btn-group>
            </v-card-text>
          </v-card>
        </v-col>

        <v-col cols="12" md="6">
          <v-card variant="outlined">
            <v-card-subtitle>정상 API 테스트</v-card-subtitle>
            <v-card-text>
              <v-btn-group
                class="d-flex flex-wrap"
                density="compact"
                variant="outlined"
              >
                <v-btn
                  color="success"
                  :loading="loadingStates['normal-local']"
                  size="small"
                  @click="testNormalApi('local')"
                >
                  지역 통계
                </v-btn>
                <v-btn
                  color="success"
                  :loading="loadingStates['normal-regions']"
                  size="small"
                  @click="testNormalApi('regions')"
                >
                  지역 목록
                </v-btn>
                <v-btn
                  color="success"
                  :loading="loadingStates['normal-defect']"
                  size="small"
                  @click="testNormalApi('defect')"
                >
                  결함 통계
                </v-btn>
              </v-btn-group>
            </v-card-text>
          </v-card>
        </v-col>
      </v-row>

      <!-- 테스트 결과 -->
      <v-card class="mt-4" variant="outlined">
        <v-card-subtitle>테스트 결과</v-card-subtitle>
        <v-card-text>
          <div class="d-flex justify-space-between align-center mb-2">
            <span class="text-caption">최근 테스트 결과 (최대 10개)</span>
            <v-btn
              size="small"
              variant="text"
              @click="clearResults"
            >
              결과 지우기
            </v-btn>
          </div>
          <v-list density="compact">
            <v-list-item
              v-for="(result, index) in testResults"
              :key="index"
              :color="result.success ? 'success' : 'error'"
              :prepend-icon="result.success ? 'mdi-check-circle' : 'mdi-alert-circle'"
            >
              <v-list-item-title>{{ result.title }}</v-list-item-title>
              <v-list-item-subtitle>{{ result.message }}</v-list-item-subtitle>
              <template #append>
                <v-chip :color="result.success ? 'success' : 'error'" size="small">
                  {{ result.success ? '성공' : '실패' }}
                </v-chip>
              </template>
            </v-list-item>
          </v-list>
        </v-card-text>
      </v-card>
    </v-card-text>
  </v-card>
</template>

<script setup>
  import { computed, ref } from 'vue'
  import { apiService, testApiService } from '@/services/apiService'

  // ===== REACTIVE DATA =====
  const loadingStates = ref({})
  const testResults = ref([])

  // ===== COMPUTED =====
  const isDevelopment = computed(() => process.env.NODE_ENV === 'development')

  // ===== METHODS =====
  /**
   * 에러 시나리오 테스트
   * @param {string} errorType - 에러 타입
   */
  const testError = async errorType => {
    loadingStates.value[errorType] = true

    try {
      const testFunctions = {
        'bad-request': testApiService.testBadRequest,
        'unauthorized': testApiService.testUnauthorized,
        'not-found': testApiService.testNotFound,
      }

      await testFunctions[errorType]()

      // 이 코드에 도달하면 예상치 못한 성공
      addResult(errorType, true, '예상치 못한 성공 응답')
    } catch (error) {
      // 에러가 발생하는 것이 정상
      const errorMessages = {
        'bad-request': '400 Bad Request 에러 테스트',
        'unauthorized': '401 Unauthorized 에러 테스트',
        'not-found': '404 Not Found 에러 테스트',
      }

      addResult(
        errorMessages[errorType],
        false,
        `${error.message} (상태 코드: ${error.status || 'N/A'})`,
      )
    } finally {
      loadingStates.value[errorType] = false
    }
  }

  /**
   * 정상 API 테스트
   * @param {string} apiType - API 타입
   */
  const testNormalApi = async apiType => {
    const loadingKey = `normal-${apiType}`
    loadingStates.value[loadingKey] = true

    try {
      const testFunctions = {
        local: () => apiService.getLocalStatistics('city', '강남구'),
        regions: () => apiService.getRegions(),
        defect: () => apiService.getDefectTypeStatistics('city', '강남구', 'incomplete', '2025-07-01', '2025-07-31'),
      }

      const response = await testFunctions[apiType]()

      const titles = {
        local: '지역 통계 API',
        regions: '지역 목록 API',
        defect: '결함 통계 API',
      }

      if (response.success) {
        addResult(titles[apiType], true, `정상 응답 (코드: ${response.code})`)
      } else {
        addResult(titles[apiType], false, response.message)
      }
    } catch (error) {
      const titles = {
        local: '지역 통계 API',
        regions: '지역 목록 API',
        defect: '결함 통계 API',
      }

      addResult(
        titles[apiType],
        false,
        `${error.message} (상태 코드: ${error.status || 'N/A'})`,
      )
    } finally {
      loadingStates.value[loadingKey] = false
    }
  }

  /**
   * 테스트 결과 추가
   * @param {string} title - 테스트 제목
   * @param {boolean} success - 성공 여부
   * @param {string} message - 결과 메시지
   */
  const addResult = (title, success, message) => {
    testResults.value.unshift({
      title,
      success,
      message,
      timestamp: new Date().toLocaleTimeString(),
    })

    // 최대 10개 결과만 유지
    if (testResults.value.length > 10) {
      testResults.value = testResults.value.slice(0, 10)
    }
  }

  /**
   * 테스트 결과 지우기
   */
  const clearResults = () => {
    testResults.value = []
  }
</script>

<style scoped>
.v-btn-group .v-btn {
  margin: 2px;
}
</style>
