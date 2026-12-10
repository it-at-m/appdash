<template>
  <v-app>
    <the-notification-stack />

    <the-app-bar
      :is-desktop="mdAndUp"
      @toggle-navigation="drawer = !drawer"
    />

    <the-navigation-drawer
      v-model="drawer"
      :is-desktop="mdAndUp"
    />

    <v-main class="bg-surface main-layout">
      <div class="h-100 overflow-hidden">
        <v-sheet
          id="main-scroll-sheet"
          color="background"
          :rounded="mdAndUp ? 's-xl' : ''"
          border="s"
          class="h-100 overflow-y-auto"
        >
          <router-view v-slot="{ Component, route }">
            <component
              :is="Component"
              :key="route.path"
            />
          </router-view>
        </v-sheet>
      </div>
    </v-main>
  </v-app>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
import { useDisplay } from "vuetify";

import TheAppBar from "@/components/TheAppBar.vue";
import TheNavigationDrawer from "@/components/TheNavigationDrawer.vue";
import TheNotificationStack from "@/components/TheNotificationStack.vue";

const { mdAndUp } = useDisplay();
const drawer = ref(mdAndUp.value);

watch(mdAndUp, (isDesktop) => {
  drawer.value = isDesktop;
});
</script>

<style scoped>
.main-layout {
  height: 100dvh;
  overflow: hidden;
}
</style>

<style>
.user-select-none {
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  user-select: none;
}

.user-select-none input,
.user-select-none textarea {
  -webkit-user-select: text;
  -moz-user-select: text;
  -ms-user-select: text;
  user-select: text;
}

.v-tab > .v-btn__overlay,
.v-tab > .v-ripple__container {
  border-radius: inherit;
}
</style>
