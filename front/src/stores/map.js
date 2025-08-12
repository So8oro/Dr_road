// src/stores/map.js
import { defineStore } from 'pinia'

export const useMapStore = defineStore('map', {
  state: () => ({
    selectedPin: null, // { carlineId, lat, lng, ... } from markers
    detailLoading: false,
    detail: null, // { carlineId, sectionId, imageUrl }
    detailError: null,
  }),
  actions: {
    setSelectedPin (p) {
      this.selectedPin = p
    },
    clearDetail () {
      this.detail = null
      this.detailError = null
    },
    setDetailLoading (b) {
      this.detailLoading = b
    },
    setDetail (d) {
      this.detail = d
    },
    setDetailError (msg) {
      this.detailError = msg
    },
  },
})
