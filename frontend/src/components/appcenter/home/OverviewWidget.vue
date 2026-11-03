<template>
  <base-widget-card
    :title="t('views.home.overview.title')"
    :icon="mdiChartArc"
  >
    <div
      ref="widgetContainerRef"
      class="fill-height w-100"
    >
      <v-row
        density="compact"
        class="fill-height align-content-center"
      >
        <v-col
          v-for="(chart, index) in visibleCharts"
          :key="chart.title"
          :cols="isCompact ? 12 : 4"
          :md="false"
          class="d-flex flex-column align-center"
        >
          <span class="text-caption font-weight-bold text-medium-emphasis">
            {{ chart.title }}
          </span>
          <base-chart
            :ref="(el) => setChartRef(el, index)"
            :labels="chart.labels"
            :data="chart.data"
            :colors="chart.colors"
          />
        </v-col>
      </v-row>
    </div>
  </base-widget-card>
</template>

<script setup lang="ts">
import { mdiChartArc } from "@mdi/js";
import { useElementSize } from "@vueuse/core";
import { computed, nextTick, ref, watch } from "vue";
import { useI18n } from "vue-i18n";

import BaseChart from "@/components/appcenter/common/element/BaseChart.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";

interface ChartInstance {
  resize: () => void;
}

interface ChartConfig {
  title: string;
  labels: string[];
  data: number[];
  colors: string[];
}

const { t } = useI18n();

const widgetContainerRef = ref<HTMLElement | null>(null);
const { width: containerWidth } = useElementSize(widgetContainerRef);

const isCompact = computed(
  () => containerWidth.value > 0 && containerWidth.value < 560
);

const chartRefs = ref<ChartInstance[]>([]);

function setChartRef(el: unknown, index: number) {
  if (el) {
    chartRefs.value[index] = el as ChartInstance;
  }
}

const charts = computed<ChartConfig[]>(() => [
  {
    title: t("views.detail.processTab.info.os"),
    labels: [t("enums.os.ANDROID"), t("enums.os.IOS")],
    data: [65, 35],
    colors: ["#30d158", "#8e8e93"],
  },
  {
    title: t("views.detail.processTab.info.status"),
    labels: [
      t("enums.status.PRODUCTIVE"),
      t("enums.status.IN_PROGRESS"),
      t("enums.status.WAITING"),
      t("enums.status.PLANNED"),
    ],
    data: [50, 20, 20, 10],
    colors: ["#06b6d4", "#3b82f6", "#6366f1", "#1e3a8a"],
  },
  {
    title: t("views.detail.appTab.info.priority"),
    labels: [
      t("enums.priority.HIGH"),
      t("enums.priority.DEFAULT"),
      t("enums.priority.LOW"),
    ],
    data: [20, 50, 30],
    colors: ["#ff453a", "#ff9f0a", "#ffd60a"],
  },
]);

const visibleCharts = computed<ChartConfig[]>(() =>
  isCompact.value ? charts.value.slice(0, 1) : charts.value
);

watch(isCompact, () => {
  nextTick(() => {
    chartRefs.value.forEach((instance: ChartInstance) => {
      instance?.resize();
    });
  });
});
</script>
