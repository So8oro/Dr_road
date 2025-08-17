<template>
  <v-app>
    <SideBar />
    <v-main class="app-main">
      <router-view />
    </v-main>
  </v-app>
</template>

<script setup>
// Default layout for all pages
</script>

<style scoped>
.app-main {
  background: rgb(var(--v-theme-background));
}
</style>
