<template>
  <v-empty-state
    :headline="t('views.catchall.code')"
    :title="t('views.catchall.header')"
    :text="t('views.catchall.text')"
    :image="logo"
    :action-text="t('views.catchall.button')"
    @click:action="router.push(ROUTES.HOME)"
  />
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

import logo from "@/assets/logo.min.svg";
import { ROUTES } from "@/constants";

const { t } = useI18n();
const router = useRouter();
</script>
