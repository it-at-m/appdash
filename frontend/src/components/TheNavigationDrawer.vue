<template>
  <v-navigation-drawer
    v-model="drawer"
    :rail="isRail && isDesktop"
    :temporary="!isDesktop"
    :permanent="isDesktop"
    color="surface"
    floating
    location="left"
  >
    <v-list
      density="comfortable"
      nav
      class="pa-2"
    >
      <v-list-item
        v-for="item in visibleNavItems"
        :key="item.title"
        :to="item.to"
        :prepend-icon="item.icon"
        :title="item.title"
        base-color="medium-emphasis"
        color="primary"
        class="mb-1"
        active-class="nav-item--active"
      />
    </v-list>

    <template #append>
      <div class="d-flex align-center justify-center pa-2">
        <v-btn
          class="pa-3"
          :icon="isRail ? mdiChevronDoubleRight : mdiChevronDoubleLeft"
          :title="isRail ? 'Expand sidebar' : 'Collapse sidebar'"
          :aria-label="isRail ? 'Expand sidebar' : 'Collapse sidebar'"
          @click="isRail = !isRail"
        />
      </div>
    </template>
  </v-navigation-drawer>
</template>

<script setup lang="ts">
import {
  mdiChartArc,
  mdiChevronDoubleLeft,
  mdiChevronDoubleRight,
  mdiFormatListText,
  mdiHome,
  mdiStateMachine,
  mdiSync,
  mdiViewDashboard,
} from "@mdi/js";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

import { usePermissions } from "@/composables/usePermissions";
import { ROUTES } from "@/constants";

const drawer = defineModel<boolean>({ required: true });

defineProps<{
  isDesktop: boolean;
}>();

const isRail = ref(false);

const { t } = useI18n();
const { isPrivileged } = usePermissions();

const navItems = computed(() => [
  {
    title: t("views.home.navText"),
    to: ROUTES.HOME,
    icon: mdiHome,
    show: true,
  },
  {
    title: t("views.apps.navText"),
    to: ROUTES.APPS,
    icon: mdiFormatListText,
    show: true,
  },
  {
    title: t("views.updates.navText"),
    to: ROUTES.UPDATES,
    icon: mdiSync,
    show: isPrivileged.value,
  },
  {
    title: t("views.cosu.navText"),
    to: ROUTES.COSU,
    icon: mdiStateMachine,
    show: isPrivileged.value,
  },
  {
    title: t("views.dashboard.navText"),
    to: ROUTES.DASHBOARD,
    icon: mdiViewDashboard,
    show: isPrivileged.value,
  },
  {
    title: t("views.overview.navText"),
    to: ROUTES.OVERVIEW,
    icon: mdiChartArc,
    show: isPrivileged.value,
  },
]);

const visibleNavItems = computed(() => navItems.value.filter((i) => i.show));
</script>

<style scoped>
.nav-item--active {
  position: relative;
  font-weight: 600;
}

.nav-item--active::before {
  content: "";
  position: absolute;
  left: 0;
  top: 15%;
  height: 70%;
  width: 4px;
  background-color: rgb(var(--v-theme-primary));
  border-radius: 0 4px 4px 0;
}
</style>
