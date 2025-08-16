<template>
  <div class="page-wrap">
    <KakaoMap
      :auto-radius="true"
      :bubbles="bubbles"
      :center="center"
      :level="9"
      :markers="markers"
      :show-radius="false"
      @center-changed="onCenterChanged"
      @map-click="onMapClick"
      @marker-click="onMarkerClick"
      @radius-changed="onRadiusChanged"
    >
      <template #controls>
        <div class="panel">
          <div class="row">
            <label>반경(m)</label>
            <input
              v-model.number="radius"
              disabled
              min="100"
              step="100"
              type="number"
            >
            <button class="reload-btn" :disabled="loading" @click="reload">
              <span v-if="loading" class="btn-spinner" />
              <span>{{ loading ? '조회 중...' : '현재 반경으로 조회' }}</span>
            </button>
          </div>
          <!-- 현재 모드 표시 (선택) -->
          <div class="row" style="margin-top:6px;font-size:12px;opacity:.75">
            <span>모드: {{ modeLabel }}</span>
          </div>
        </div>
      </template>
    </KakaoMap>

    <div v-if="loading" class="loading-overlay">
      <div class="overlay-spinner" />
    </div>

    <PinDetailPanel @close="selectedPin = null" />
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import KakaoMap from '@/components/map/KakaoMap.vue'
import PinDetailPanel from '@/components/map/PinDetailPanel.vue'
import { fetchBubbles, fetchDamagedLanes, fetchPinDetail, normalizeMarkers } from '@/services/mapService'
import { useMapStore } from '@/stores/map'

/** 임계값: 이 반경(m) 이상이면 버블, 미만이면 핀 */
const MODE_RADIUS_THRESHOLD = 4000
/** 디바운스(ms): 드래그/줌 종료 후 N ms 뒤에 조회 */
const RELOAD_DEBOUNCE = 250

/** 자동 새로고침(ms). 필요시 조정 */
const AUTO_REFRESH_MS = 10000
let autoTimer = null

const center = ref({ lat: 37.5665, lng: 126.978 })
const radius = ref(500)
const markers = ref([])
const bubbles = ref([])
const loading = ref(false)
const mapStore = useMapStore()
const selectedPin = computed({
  get: () => mapStore.selectedPin,
  set: v => mapStore.setSelectedPin(v),
})

const modeLabel = computed(() =>
  radius.value >= MODE_RADIUS_THRESHOLD ? '버블(집계)' : '핀(상세)'
)

function onMapClick () {
  // 선택 해제 → 패널 닫힘
  mapStore.setSelectedPin(null)
  mapStore.clearDetail()
  // 필요시 포커스/하이라이트도 해제
}

function onCenterChanged (next) {
  center.value = next
  scheduleReload()
}

function onRadiusChanged (next) {
  radius.value = next
  scheduleReload()
}

/** 최신 요청만 반영을 위한 Abort/시퀀스 관리 */
let reloadAbort, detailAbort, debounceTimer
let lastSeq = 0
/** 소폭 이동/줌시 중복 호출 방지 (간단 캐시 키) */
let lastFetchKey = ''

function buildKey () {
  // 중심 4자리 반올림(≈11m), 반경 100m 단위
  const q = (n, p) => Math.round(n * 10 ** p) / 10 ** p
  const qLat = q(center.value.lat, 4)
  const qLng = q(center.value.lng, 4)
  const qR = Math.round(radius.value / 100) * 100
  const mode = radius.value >= MODE_RADIUS_THRESHOLD ? 'bubble' : 'pin'
  return `${mode}:${qLat},${qLng},r=${qR}`
}

function scheduleReload () {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => { reload() }, RELOAD_DEBOUNCE)
}

async function reload () {
  const key = buildKey()
  if (key === lastFetchKey) return // 유사 범위 재요청 방지
  lastFetchKey = key

  try {
    // 이전 조회 취소
    reloadAbort?.abort()
    reloadAbort = new AbortController()

    loading.value = true
    const seq = ++lastSeq

    if (radius.value >= MODE_RADIUS_THRESHOLD) {
      // === 버블 조회 ===
      const res = await fetchBubbles(
        center.value.lat, center.value.lng, radius.value,
        { signal: reloadAbort.signal },
      )
      if (seq !== lastSeq) return // 최신요청만 반영
      bubbles.value = res.data || []
      markers.value = [] // 버블 모드에서는 마커 숨김
    } else {
      // === 핀(상세 좌표) 조회 ===
      const res = await fetchDamagedLanes(
        center.value.lat, center.value.lng, radius.value,
        { signal: reloadAbort.signal }, // ← opts 지원 (아래 mapService 수정)
      )
      if (seq !== lastSeq) return
      markers.value = normalizeMarkers(res)
      bubbles.value = [] // 핀 모드에서는 버블 숨김
    }
  } catch (error) {
    if (error?.name !== 'AbortError') {
      console.error(error)
      alert(error.message || '조회 실패')
    }
  } finally {
    loading.value = false
  }
}

async function onMarkerClick (point) {
  if (!point?.carlineId) return
  mapStore.setSelectedPin(point)
  mapStore.clearDetail()

  try {
    detailAbort?.abort()
    detailAbort = new AbortController()

    mapStore.setDetailLoading(true)
    const detail = await fetchPinDetail(point.carlineId, { signal: detailAbort.signal })
    mapStore.setDetail(detail)
  } catch (error) {
    if (error?.name !== 'AbortError') {
      console.error(error)
      mapStore.setDetailError(error?.message || '상세 조회 실패')
    }
  } finally {
    mapStore.setDetailLoading(false)
  }
}

// 페이지 진입 시 자동 새로고침 시작
onMounted(() => {
  // 중복 타이머 방지
  if (autoTimer) clearInterval(autoTimer)
  autoTimer = setInterval(() => {
    // 로딩 중일 때는 건너뛰어 불필요한 취소를 줄임
    if (!loading.value) reload()
  }, AUTO_REFRESH_MS)
})

// 페이지 이탈 시 정리
onBeforeUnmount(() => {
  if (autoTimer) {
    clearInterval(autoTimer)
    autoTimer = null
  }
})

// 첫 로드 시 1회 조회
reload()
</script>

<style scoped>
.page-wrap { height: calc(100vh - 64px); position: relative; }
.panel {
  background: rgba(255,255,255,0.95);
  padding: 8px 10px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}
.row { display: flex; gap: 8px; align-items: center; }
input[type="number"] { width: 110px; }
.reload-btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 6px 12px; border: 1px solid #1976d2; background: #1976d2;
  color: #fff; border-radius: 6px;
}
.reload-btn:disabled { opacity: .7; cursor: not-allowed; }
.btn-spinner {
  width: 16px; height: 16px; border: 2px solid rgba(255,255,255,0.5);
  border-top-color: #fff; border-radius: 50%; animation: spin .8s linear infinite;
}
.loading-overlay {
  position: absolute; inset: 64px 0 0 256px; display: flex;
  align-items: center; justify-content: center; pointer-events: none;
}
.overlay-spinner {
  width: 48px; height: 48px; border: 4px solid rgba(25,118,210,0.25);
  border-top-color: #1976d2; border-radius: 50%; animation: spin 1s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
