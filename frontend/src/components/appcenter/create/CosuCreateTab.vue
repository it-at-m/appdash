<template>
  <base-widget-card
    :title="t('views.create.cosu.title')"
    :icon="mdiInformation"
    :default-height="false"
  />
</template>

<script setup lang="ts">
import { mdiInformation } from "@mdi/js";
import { useI18n } from "vue-i18n";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";

const { t } = useI18n();
</script>
