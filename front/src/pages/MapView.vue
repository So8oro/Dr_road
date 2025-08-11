<template>
  <div class="page-wrap">
    <KakaoMap
      :center="center"
      :level="5"
      :markers="markers"
      :auto-radius="true"
      :show-radius="false"
      @center-changed="onCenterChanged"
      @radius-changed="onRadiusChanged"
    >
      <template #controls>
        <div class="panel">
          <div class="row">
            <label>반경(m)</label>
            <input type="number" v-model.number="radius" min="100" step="100" disabled />
            <button @click="reload">현재 반경으로 조회</button>
          </div>
        </div>
      </template>
    </KakaoMap>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import KakaoMap from '@/components/map/KakaoMap.vue'
import { fetchDamagedLanes, normalizeMarkers } from '@/services/mapService'

const center = ref({ lat: 37.5665, lng: 126.9780 })
const radius = ref(500)
const markers = ref([])
const loading = ref(false) // ✅ 추가

function onCenterChanged(next) {
  center.value = next
}

function onRadiusChanged(next) {
  radius.value = next
}

async function reload() {
  try {
    loading.value = true // ✅ 시작
    const res = await fetchDamagedLanes(center.value.lat, center.value.lng, radius.value)
    markers.value = normalizeMarkers(res)
  } catch (err) {
    console.error(err)
    alert(err.message || '조회 실패')
  } finally {
    loading.value = false // ✅ 종료
  }
}

// 첫 로드 시 조회
reload()
</script>

<style scoped>
.page-wrap {
  height: calc(100vh - 64px);
}
.panel {
  background: rgba(255,255,255,0.95);
  padding: 8px 10px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}
.row {
  display: flex;
  gap: 8px;
  align-items: center;
}
input[type="number"] {
  width: 110px;
}
</style>
