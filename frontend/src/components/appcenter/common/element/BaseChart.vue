<template>
  <div
    class="position-relative w-100"
    style="height: 210px"
  >
    <canvas ref="canvasRef" />
  </div>
</template>

<script setup lang="ts">
import Chart from "chart.js/auto";
import { onBeforeUnmount, onMounted, ref, watch } from "vue";

interface Props {
  labels: string[];
  data: number[];
  colors: string[];
}

const props = defineProps<Props>();

const canvasRef = ref<HTMLCanvasElement | null>(null);
let chart: Chart | null = null;

const fixedLegendHeightPlugin = {
  id: "fixedLegendHeight",
  beforeInit(chartInstance: Chart) {
    const legend = chartInstance.legend;
    if (!legend) return;
    const originalFit = legend.fit;
    legend.fit = function fit(this: { height: number }) {
      originalFit.call(this);
      this.height = Math.max(this.height, 46);
    };
  },
};

function initChart() {
  if (!canvasRef.value) return;

  chart = new Chart(canvasRef.value, {
    type: "doughnut",
    plugins: [fixedLegendHeightPlugin],
    data: {
      labels: props.labels,
      datasets: [
        {
          data: props.data,
          backgroundColor: props.colors,
          borderWidth: 0,
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          display: true,
          position: "bottom",
          labels: {
            boxWidth: 8,
            boxHeight: 8,
            usePointStyle: true,
            pointStyle: "circle",
            padding: 12,
            font: {
              size: 11,
            },
            color: "rgba(180, 180, 180, 0.8)",
          },
        },
      },
    },
  });
}

watch(
  () => [props.data, props.labels, props.colors],
  () => {
    const dataset = chart?.data.datasets[0];
    if (!chart || !dataset) return;

    chart.data.labels = props.labels;
    dataset.data = props.data;
    dataset.backgroundColor = props.colors;
    chart.update();
  },
  { deep: true }
);

onMounted(() => {
  initChart();
});

onBeforeUnmount(() => {
  chart?.destroy();
  chart = null;
});

defineExpose({
  resize: () => chart?.resize(),
});
</script>
