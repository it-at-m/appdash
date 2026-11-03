import i18n from "@/plugins/i18n";

type DateInput = Date | string | number | null | undefined;

function toDate(val: DateInput): Date | null {
  if (!val) return null;
  const d = val instanceof Date ? val : new Date(val);
  return Number.isNaN(d.getTime()) ? null : d;
}

export function toFirstLetterUppercase(text: string): string {
  return text ? text[0]?.toUpperCase() + text.slice(1).toLowerCase() : "";
}

export function toDateString(date: DateInput): string {
  const d = toDate(date);
  return d ? i18n.global.d(d, "short") : "";
}

export function toDateAndTimeString(date: DateInput): string {
  const d = toDate(date);
  return d ? i18n.global.d(d, "long") : "";
}

export function toTimeString(date: DateInput): string {
  const d = toDate(date);
  if (!d) return "";
  return d.toLocaleTimeString(i18n.global.locale.value, {
    hour: "2-digit",
    minute: "2-digit",
  });
}
