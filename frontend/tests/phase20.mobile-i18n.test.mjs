import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

import {
  SUPPORTED_LOCALES,
  normalizeLocale,
  translate,
  getMissingKeysSnapshot,
} from "../i18n/index.js";
import {
  formatLocalizedDate,
  formatLocalizedNumber,
  formatLocalizedCurrencyLkr,
  formatClinicalMeasurement,
} from "../i18n/formatters.js";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const frontendRoot = path.resolve(__dirname, "..");

function flattenKeys(obj, prefix = "") {
  const keys = [];
  for (const [k, v] of Object.entries(obj)) {
    const full = prefix ? `${prefix}.${k}` : k;
    if (v && typeof v === "object" && !Array.isArray(v)) {
      keys.push(...flattenKeys(v, full));
    } else {
      keys.push([full, v]);
    }
  }
  return keys;
}

test("i18n dictionaries have 100% key parity across en, ta, and si", () => {
  const en = JSON.parse(fs.readFileSync(path.join(frontendRoot, "i18n/en.json"), "utf8"));
  const ta = JSON.parse(fs.readFileSync(path.join(frontendRoot, "i18n/ta.json"), "utf8"));
  const si = JSON.parse(fs.readFileSync(path.join(frontendRoot, "i18n/si.json"), "utf8"));

  const enEntries = flattenKeys(en);
  const taMap = new Map(flattenKeys(ta));
  const siMap = new Map(flattenKeys(si));

  assert.ok(enEntries.length >= 40, "Expected at least 40 translation keys");
  for (const [key] of enEntries) {
    assert.ok(taMap.has(key) && String(taMap.get(key)).trim().length > 0, `Missing Tamil key: ${key}`);
    assert.ok(siMap.has(key) && String(siMap.get(key)).trim().length > 0, `Missing Sinhala key: ${key}`);
  }
});

test("normalizeLocale and translate support en, ta, si with interpolation and fallback", () => {
  assert.deepEqual(SUPPORTED_LOCALES, ["en", "ta", "si"]);
  assert.equal(normalizeLocale("ta-LK"), "ta");
  assert.equal(normalizeLocale("si-LK"), "si");
  assert.equal(normalizeLocale("fr-FR"), "en");

  const taGreeting = translate("ta", "dashboard.welcomePatient", { name: "Arjun" });
  assert.ok(taGreeting.includes("Arjun"));
  assert.notEqual(taGreeting, "dashboard.welcomePatient");

  const missingFallback = translate("ta", "nonexistent.key.example");
  assert.equal(missingFallback, "nonexistent.key.example");
  assert.ok(getMissingKeysSnapshot().includes("ta:nonexistent.key.example"));
});

test("formatters handle dates, numbers, LKR currency, and preserve clinical units", () => {
  assert.equal(formatLocalizedDate("not-a-date", "en"), "—");
  assert.notEqual(formatLocalizedDate("2026-12-28T10:30:00Z", "ta"), "—");
  assert.notEqual(formatLocalizedNumber(1250.5, "si"), "—");
  assert.ok(formatLocalizedCurrencyLkr(4500, "en").includes("4,500.00"));
  assert.equal(formatClinicalMeasurement(120, "mmHg", "en"), "120 mmHg");
});

test("service worker excludes API/auth/fhir routes and precaches offline fallback", () => {
  const swSource = fs.readFileSync(path.join(frontendRoot, "public/sw.js"), "utf8");
  assert.match(swSource, /\/api\//);
  assert.match(swSource, /\/auth\//);
  assert.match(swSource, /\/fhir\//);
  assert.match(swSource, /\/offline/);
  assert.match(swSource, /request\.method !== "GET"/);
});

test("manifest.webmanifest is valid JSON with standalone display and icons", () => {
  const manifest = JSON.parse(
    fs.readFileSync(path.join(frontendRoot, "public/manifest.webmanifest"), "utf8")
  );
  assert.equal(manifest.display, "standalone");
  assert.equal(manifest.start_url, "/patient/dashboard");
  assert.ok(Array.isArray(manifest.icons) && manifest.icons.length >= 2);
});
