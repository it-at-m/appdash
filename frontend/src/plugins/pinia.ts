// Utilities
import { createPinia } from "pinia";

import { piniaLogger } from "@/plugins/piniaLogger";

const pinia = createPinia();

pinia.use(piniaLogger);

export default pinia;
