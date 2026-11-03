import "vuetify/styles";

import { useI18n } from "vue-i18n";
import { createVuetify } from "vuetify";
import { aliases, mdi } from "vuetify/iconsets/mdi-svg";
import { createVueI18nAdapter } from "vuetify/locale/adapters/vue-i18n";

import i18n from "@/plugins/i18n";

export default createVuetify({
  icons: {
    defaultSet: "mdi",
    aliases,
    sets: {
      mdi,
    },
  },

  defaults: {
    global: {
      rounded: "lg",
    },
    VSelect: {
      variant: "outlined",
      density: "compact",
      hideDetails: "auto",
    },
    VAutocomplete: {
      variant: "outlined",
      density: "compact",
      chips: true,
      closableChips: true,
      hideDetails: "auto",
    },
    VTextField: {
      variant: "outlined",
      density: "compact",
      hideDetails: "auto",
    },
    VCol: {
      cols: 12,
      md: 6,
    },
    VSwitch: {
      color: "accent",
      density: "compact",
      inset: true,
      hideDetails: "auto",
    },
    VChip: {
      variant: "outlined",
      rounded: "pill",
      density: "comfortable",
      size: "small",
    },
    VBtn: {
      variant: "text",
      density: "compact",
      color: "primary",
    },
    VBtnToggle: {
      density: "compact",
      color: "primary",
      variant: "outlined",
    },
    VTextarea: {
      variant: "outlined",
      density: "compact",
      rows: 3,
      hideDetails: "auto",
    },
    VCard: {
      rounded: "xl",
      variant: "flat",
      border: true,
    },
    VSheet: {
      rounded: "xl",
      variant: "flat",
      border: true,
    },
    VProgressLinear: {
      indeterminate: true,
      color: "primary",
      absolute: true,
      location: "top",
    },
    VMenu: {
      location: "bottom end",
      offset: 8,
      transition: "slide-y-transition",
    },
    VList: {
      prependGap: "12",
    },
  },

  theme: {
    themes: {
      light: {
        colors: {
          primary: "#333333",
          secondary: "#FFCC00",
          "on-secondary": "#000000",
          accent: "rgb(0, 122, 255)",
          surface: "#FFFFFF",
          background: "rgb(242, 242, 247)",

          success: "rgb(52, 199, 89)",
          error: "rgb(255, 59, 48)",
          info: "rgb(50, 173, 230)",
          warning: "rgb(255, 149, 0)",
          "on-warning": "#000000",

          internal: "rgb(88, 86, 214)",
          pilot: "rgb(0, 199, 190)",
          critical: "rgb(255, 59, 48)",

          sunsetOrange: "rgb(234, 88, 12)",
          submarineBlue: "rgb(37, 99, 235)",
          pacificBlue: "rgb(29, 78, 216)",
          digitalCyan: "rgb(6, 182, 212)",
          amberFlame: "rgb(217, 119, 6)",
          crimsonBlaze: "rgb(220, 38, 38)",
          auroraGreen: "rgb(5, 150, 105)",
          deepSky: "rgb(2, 132, 199)",
          cosmicIndigo: "rgb(79, 70, 229)",
          monolithSlate: "rgb(15, 23, 42)",
          lunarSilver: "rgb(100, 116, 139)",
        },
      },
      dark: {
        colors: {
          primary: "#FFFFFF",
          secondary: "#FFCC00",
          "on-secondary": "#000000",
          accent: "rgb(10, 132, 255)",
          surface: "rgb(28, 28, 30)",
          background: "rgb(0, 0, 0)",

          success: "rgb(48, 209, 88)",
          error: "rgb(255, 69, 58)",
          info: "rgb(100, 210, 255)",
          warning: "rgb(255, 159, 10)",
          "on-warning": "#000000",

          internal: "rgb(94, 92, 230)",
          pilot: "rgb(99, 230, 226)",
          critical: "rgb(255, 69, 58)",

          sunsetOrange: "rgb(255, 80, 22)",
          submarineBlue: "rgb(22, 80, 255)",
          pacificBlue: "rgb(56, 189, 248)",
          digitalCyan: "rgb(59, 130, 246)",
          amberFlame: "rgb(245, 158, 11)",
          crimsonBlaze: "rgb(239, 68, 68)",
          auroraGreen: "rgb(16, 185, 129)",
          deepSky: "rgb(163, 230, 53)",
          cosmicIndigo: "rgb(129, 140, 248)",
          monolithSlate: "rgb(255, 255, 255)",
          lunarSilver: "rgb(148, 163, 184)",
        },
      },
    },
  },

  locale: {
    adapter: createVueI18nAdapter({
      i18n: i18n as never,
      useI18n,
    }),
  },
});
