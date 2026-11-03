<template>
  <v-empty-state
    headline="404"
    :title="t('views.catchall.header')"
    :text="t('views.catchall.text')"
    :image="logo"
    :action-text="t('views.catchall.button')"
    @click:action="$router.push(ROUTES.HOME)"
  />
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

import logo from "@/assets/logo.min.svg";
import { ROUTES } from "@/constants";

const { t } = useI18n();

defineOptions({
  name: "404",
});
</script>
