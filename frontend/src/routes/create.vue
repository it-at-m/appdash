<template>
  <v-container class="pa-4">
    <div class="d-flex align-center justify-space-between mb-4">
      <div class="d-flex align-center">
        <back-button
          class="mr-2"
          :to="ROUTES.APPS"
        />
        <h1 class="font-weight-bold ma-0">
          {{ t("views.create.header") }}
        </h1>
      </div>

      <v-btn
        id="btn-create-submit"
        :form="currentFormId"
        type="submit"
        size="large"
        density="comfortable"
        variant="elevated"
        :disabled="!canSubmit || isSubmitting"
        :loading="isSubmitting"
      >
        {{ submitButtonLabel }}
      </v-btn>
    </div>

    <base-widget-card
      :title="t('views.create.sectionTypeTitle')"
      :icon="mdiLayersOutline"
      :default-height="false"
      class="mb-4"
    >
      <v-row>
        <v-col
          v-for="item in entryTypes"
          :key="item.value"
          cols="12"
          sm="6"
        >
          <selectable-option-card
            :title="item.title"
            :description="item.desc"
            :icon="item.icon"
            :selected="selectedType === item.value"
            @select="selectedType = item.value"
          />
        </v-col>
      </v-row>
    </base-widget-card>

    <app-create-tab
      v-if="selectedType === CreateEntryType.APP"
      v-model:can-submit="canSubmit"
      v-model:is-submitting="isSubmitting"
    />
    <cosu-create-tab
      v-else
      v-model:can-submit="canSubmit"
      v-model:is-submitting="isSubmitting"
    />
  </v-container>
</template>

<script setup lang="ts">
import { mdiCellphone, mdiLayersOutline, mdiTabletDashboard } from "@mdi/js";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";

import { Category } from "@/api/generated/appdash-backend/models/Category";
import BackButton from "@/components/appcenter/common/element/BackBtn.vue";
import SelectableOptionCard from "@/components/appcenter/common/element/SelectableOptionCard.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import AppCreateTab from "@/components/appcenter/create/AppCreateTab.vue";
import CosuCreateTab from "@/components/appcenter/create/CosuCreateTab.vue";
import { useEnum } from "@/composables/useEnum";
import { EnumName, ROUTES } from "@/constants";
import { Role } from "@/types/Role";

definePage({
  meta: {
    titleKey: "views.create.header",
    hasAnyRole: [Role.ADMIN],
  },
});

const CreateEntryType = {
  APP: "app",
  COSU: "cosu",
} as const;

type CreateEntryType = (typeof CreateEntryType)[keyof typeof CreateEntryType];

const { t } = useI18n();
const { getTitle } = useEnum();
const selectedType = ref<CreateEntryType>(CreateEntryType.APP);

const entryTypes = computed(() => [
  {
    value: CreateEntryType.APP,
    title: t("views.create.typeAppTitle"),
    desc: t("views.create.typeAppDesc"),
    icon: mdiCellphone,
  },
  {
    value: CreateEntryType.COSU,
    title: getTitle(EnumName.CATEGORY, Category.COSU),
    desc: t("views.create.typeCosuDesc"),
    icon: mdiTabletDashboard,
  },
]);

const canSubmit = ref(false);
const isSubmitting = ref(false);

watch(selectedType, () => {
  canSubmit.value = false;
  isSubmitting.value = false;
});

const currentFormId = computed(() =>
  selectedType.value === CreateEntryType.APP
    ? "create-app-form"
    : "create-cosu-form"
);

const submitButtonLabel = computed(() => t("views.create.submit"));
</script>
