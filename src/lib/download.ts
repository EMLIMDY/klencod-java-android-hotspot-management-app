import { APK_B64, ZIP_B64 } from "@/assets/binaries";

export const ASSETS = {
  zip: { b64: ZIP_B64, name: "mywifi.zip", mime: "application/zip", size: "695 KB" },
  apk: { b64: APK_B64, name: "mywifi-debug.apk", mime: "application/vnd.android.package-archive", size: "412 KB" },
} as const;

function toBlob(b64: string, mime: string): Blob {
  const bin = atob(b64);
  const bytes = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
  return new Blob([bytes], { type: mime });
}

/**
 * الملفات مضمّنة داخل الصفحة (base64) فيعمل التحميل حتى لو قُدِّم index.html وحده
 * (نسخ مستقلة من الملفين موجودة أيضاً بجانبه: mywifi.zip و mywifi-debug.apk).
 */
export function downloadAsset(kind: keyof typeof ASSETS): void {
  const { b64, name, mime } = ASSETS[kind];
  const href = URL.createObjectURL(toBlob(b64, mime));
  const a = document.createElement("a");
  a.href = href;
  a.download = name;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(href), 8000);
}
