<template>
  <section
    class="notification-container"
    aria-live="polite"
    :aria-label="t('common.notifications')"
  >
    <transition-group
      name="notification-slide"
      tag="div"
      class="d-flex flex-column"
      @before-leave="onBeforeLeave"
    >
      <v-alert
        v-for="item in notifications"
        :key="item.id"
        :type="item.type"
        :title="item.title"
        :text="item.text"
        :icon="item.icon"
        elevation="4"
        class="custom-notification mb-3"
        closable
        variant="tonal"
        @click:close="notificationStore.remove(item.id)"
      />
    </transition-group>
  </section>
</template>

<script setup lang="ts">
import { storeToRefs } from "pinia";
import { useI18n } from "vue-i18n";

import { useNotificationStore } from "@/stores/notification";

const { t } = useI18n();
const notificationStore = useNotificationStore();
const { notifications } = storeToRefs(notificationStore);

function onBeforeLeave(el: Element) {
  const htmlEl = el as HTMLElement;
  const container = htmlEl.closest<HTMLElement>(".notification-container");
  if (!container) return;

  const containerRect = container.getBoundingClientRect();
  const elRect = htmlEl.getBoundingClientRect();

  htmlEl.style.bottom = `${containerRect.bottom - elRect.bottom}px`;
  htmlEl.style.left = `${elRect.left - containerRect.left}px`;
  htmlEl.style.width = `${elRect.width}px`;
}
</script>

<style scoped>
.notification-container {
  position: fixed;
  bottom: 16px;
  right: 16px;
  width: 420px;
  max-width: calc(100vw - 32px);
  z-index: 99999;
  pointer-events: none;
}

.custom-notification {
  pointer-events: auto;
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.notification-slide-enter-active,
.notification-slide-leave-active {
  transition: all 0.35s cubic-bezier(0.2, 0.8, 0.25, 1);
}

.notification-slide-leave-active {
  position: absolute;
  margin: 0;
  pointer-events: none;
}

.notification-slide-enter-from {
  opacity: 0;
  transform: translateX(60px) scale(0.95);
}

.notification-slide-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

.notification-slide-move {
  transition: transform 0.35s cubic-bezier(0.2, 0.8, 0.25, 1);
}
</style>
