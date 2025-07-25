<template>
  <v-app id="sidebar">
    <v-navigation-drawer
      class="pt-4"
      color="grey-lighten-3"
      model-value
      rail>
      <router-link to="/">
        <v-avatar color="grey-darken-1"
        size="36"
        class="d-flex align-center justify-center mx-auto mb-9">
          <v-img src="@/assets/icons/home.png" height="30" width="30" contains></v-img>
        </v-avatar>
      </router-link>
      <router-link to="/dashboard">
        <v-avatar color="grey-lighten-1"
                  size="30"
                  class="d-flex align-center justify-center mx-auto mb-9">
          <v-img src="@/assets/icons/dashboard.png" height="30" width="30" contains></v-img>
        </v-avatar>
      </router-link>
      <router-link to="/map">
        <v-avatar color="grey-lighten-1"
                  size="30"
                  class="d-flex align-center justify-center mx-auto mb-9">
          <v-img src="@/assets/icons/map.png" height="22" width="22"  contains></v-img>
        </v-avatar>
      </router-link>
    </v-navigation-drawer>
    <v-main>
      <router-view/>
    </v-main>
  </v-app>
</template>

<script setup>
  //
</script>
