import type { AppSummaryDTO } from "@/api/generated/appdash-backend/models/AppSummaryDTO";

import { defineStore } from "pinia";
import { computed, ref } from "vue";

export const useFilterStore = defineStore("filterStore", () => {
  const searchQuery = ref<string>("");
  const isInternal = ref<boolean | null>(null);
  const sortStyle = ref<"name" | "eKey">("name");
  const isDrawerOpen = ref<boolean>(false);
  const savedScrollTop = ref<number>(0);

  function setSearchQuery(val = "") {
    searchQuery.value = val;
  }

  const activeFilterCount = computed(() => {
    let count = 0;
    if (isInternal.value !== null) count++;
    return count;
  });

  const hasActiveFilters = computed(() => activeFilterCount.value > 0);

  function resetFilters() {
    isInternal.value = null;
  }

  function filterAndSortApps(apps: AppSummaryDTO[]): AppSummaryDTO[] {
    let list = [...apps];
    const query = searchQuery.value.trim().toLowerCase();

    if (query) {
      list = list.filter((app) => {
        const name = app.name?.toLowerCase() ?? "";
        const eKey = app.eKey?.toLowerCase() ?? "";

        return name.includes(query) || eKey.includes(query);
      });
    }

    if (isInternal.value !== null) {
      list = list.filter((app) => app.isInternal === isInternal.value);
    }

    const isEKey = sortStyle.value === "eKey";
    list.sort((a, b) => {
      const valA = isEKey ? (a.eKey ?? "") : (a.name ?? "");
      const valB = isEKey ? (b.eKey ?? "") : (b.name ?? "");
      return valA.localeCompare(valB, undefined, { sensitivity: "base" });
    });

    return list;
  }

  return {
    searchQuery,
    isInternal,
    sortStyle,
    isDrawerOpen,
    savedScrollTop,
    activeFilterCount,
    hasActiveFilters,
    setSearchQuery,
    resetFilters,
    filterAndSortApps,
  };
});
