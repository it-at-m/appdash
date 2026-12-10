<template>
  <base-widget-card
    :title="t('views.overview.title')"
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
          :key="chart.id"
          :cols="isCompact ? 12 : 4"
          :md="false"
          class="d-flex flex-column align-center"
        >
          <span class="font-weight-bold text-medium-emphasis">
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
import { useTheme } from "vuetify";

import { OS } from "@/api/generated/appdash-backend/models/OS";
import { Priority } from "@/api/generated/appdash-backend/models/Priority";
import { Status } from "@/api/generated/appdash-backend/models/Status";
import BaseChart from "@/components/appcenter/common/element/BaseChart.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import { useEnum } from "@/composables/useEnum";
import { EnumName, THEME_COLORS } from "@/constants";

interface ChartInstance {
  resize: () => void;
}

interface ChartConfig {
  id: string;
  title: string;
  labels: string[];
  data: number[];
  colors: string[];
}

const { t } = useI18n();
const { getTitle } = useEnum();
const theme = useTheme();

const widgetContainerRef = ref<HTMLElement | null>(null);
const { width: containerWidth } = useElementSize(widgetContainerRef);

const isCompact = computed(
  () => containerWidth.value > 0 && containerWidth.value < 560
);

const chartRefs: (ChartInstance | null)[] = [];

function setChartRef(el: unknown, index: number) {
  chartRefs[index] = el as ChartInstance | null;
}

function getThemeColor(key: string, fallback: string): string {
  const value = theme.current.value.colors[key];
  return typeof value === "string" ? value : fallback;
}

const charts = computed<ChartConfig[]>(() => [
  {
    id: EnumName.OS,
    title: t("views.detail.processTab.info.os"),
    labels: [getTitle(EnumName.OS, OS.ANDROID), getTitle(EnumName.OS, OS.IOS)],
    data: [65, 35],
    colors: [
      getThemeColor(THEME_COLORS.SUCCESS, "#30d158"),
      getThemeColor("lunarSilver", "#8e8e93"),
    ],
  },
  {
    id: EnumName.STATUS,
    title: t("views.detail.processTab.info.status"),
    labels: [
      getTitle(EnumName.STATUS, Status.PRODUCTIVE),
      getTitle(EnumName.STATUS, Status.IN_PROGRESS),
      getTitle(EnumName.STATUS, Status.WAITING),
      getTitle(EnumName.STATUS, Status.PLANNED),
    ],
    data: [50, 20, 20, 10],
    colors: [
      getThemeColor(THEME_COLORS.DIGITAL_CYAN, "#06b6d4"),
      getThemeColor(THEME_COLORS.SUBMARINE_BLUE, "#3b82f6"),
      getThemeColor(THEME_COLORS.COSMIC_INDIGO, "#6366f1"),
      getThemeColor(THEME_COLORS.PACIFIC_BLUE, "#1e3a8a"),
    ],
  },
  {
    id: EnumName.PRIORITY,
    title: t("views.detail.appTab.info.priority"),
    labels: [
      getTitle(EnumName.PRIORITY, Priority.HIGH),
      getTitle(EnumName.PRIORITY, Priority.DEFAULT),
      getTitle(EnumName.PRIORITY, Priority.LOW),
    ],
    data: [20, 50, 30],
    colors: [
      getThemeColor(THEME_COLORS.ERROR, "#ff453a"),
      getThemeColor(THEME_COLORS.WARNING, "#ff9f0a"),
      getThemeColor(THEME_COLORS.SECONDARY, "#ffd60a"),
    ],
  },
]);

const visibleCharts = computed<ChartConfig[]>(() =>
  isCompact.value ? charts.value.slice(0, 1) : charts.value
);

watch(isCompact, async () => {
  await nextTick();
  for (const instance of chartRefs) {
    instance?.resize();
  }
});
</script>
