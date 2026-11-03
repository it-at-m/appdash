import { createConsola } from "consola/browser";

const logLevel = import.meta.env.DEV ? 4 : 1;

export const logger = createConsola({
  level: logLevel,
  formatOptions: {
    colors: true,
    compact: false,
    date: true,
  },
});
