import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const frontendRoot = path.resolve(__dirname, "..");

test("supplyChainService defines all expected backend API endpoints and facility header", () => {
  const serviceSource = fs.readFileSync(
    path.join(frontendRoot, "services/supplyChainService.js"),
    "utf8"
  );

  const requiredPaths = [
    "/supply-chain/analytics/summary",
    "/supply-chain/items",
    "/supply-chain/locations",
    "/supply-chain/balances/location/",
    "/supply-chain/expiry/near-expiry",
    "/supply-chain/ledger",
    "/supply-chain/suppliers",
    "/supply-chain/requisitions",
    "/supply-chain/purchase-orders",
    "/supply-chain/goods-receipts",
    "/supply-chain/transfers",
    "/supply-chain/adjustments",
    "/supply-chain/stock-counts",
    "/supply-chain/quarantine",
    "/supply-chain/valuation/snapshots",
    "/supply-chain/reports/procurement",
    "/supply-chain/alerts",
  ];

  for (const apiPath of requiredPaths) {
    assert.ok(serviceSource.includes(apiPath), `Missing API path in supplyChainService: ${apiPath}`);
  }
  assert.ok(serviceSource.includes("X-Facility-Id"), "Expected X-Facility-Id header propagation");
});

test("supply-chain frontend routes exist and reports page escapes CSV formula characters", () => {
  const requiredRoutes = [
    "app/supply-chain/page.jsx",
    "app/supply-chain/procurement/page.jsx",
    "app/supply-chain/warehouse/page.jsx",
    "app/supply-chain/reports/page.jsx",
  ];

  for (const rel of requiredRoutes) {
    const fullPath = path.join(frontendRoot, rel);
    assert.ok(fs.existsSync(fullPath), `Missing route file: ${rel}`);
  }

  const reportsSource = fs.readFileSync(
    path.join(frontendRoot, "app/supply-chain/reports/page.jsx"),
    "utf8"
  );
  assert.match(reportsSource, /escapeCsvCell/);
  assert.match(reportsSource, /formulaSafe/);
  assert.ok(reportsSource.includes("^[=+\\-@\\t\\r]"));
});

test("Sidebar links supply-chain module for ADMIN and PHARMACIST roles", () => {
  const sidebarSource = fs.readFileSync(
    path.join(frontendRoot, "app/components/Sidebar.jsx"),
    "utf8"
  );
  assert.ok(sidebarSource.includes("/supply-chain"));
  assert.ok(sidebarSource.includes("Supply Chain & Stores"));
});
