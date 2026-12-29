# Feature 21 — Hospital Inventory, Procurement & Supply Chain Architecture Audit

## 1. Existing Repository Inventory & Procurement Assets (Inspected on `origin/main` @ `a7169b58ca078e7333b0abeb3d7647bfe9d57a49`)

### 1.1 Legacy General Inventory
- `backend/src/main/java/com/hospital/backend/model/InventoryItem.java` (`inventory` collection)
- `backend/src/main/java/com/hospital/backend/controller/InventoryController.java` (`/api/inventory`)
- `backend/src/main/java/com/hospital/backend/service/impl/InventoryServiceImpl.java`
- **Gaps**: Flat single-counter `stockLevel`, no multi-location/warehouse support, no SKU/classification, no unit conversion, no immutable stock ledger, no batch/expiry/FEFO, no reservations, no transfers, no stock counts, no quarantine.

### 1.2 Pharmacy & Medication Inventory (Existing — Must Reuse, Not Duplicate)
- `PharmacyMedicine`, `PharmacyStockBatch`, `PharmacyStockMovement` (`pharmacy_stock_movements`), `PharmacyDispense`
- `PharmacyController`, `PharmacyServiceImpl`
- Frontend: `/pharmacy/dashboard`, `/pharmacy/inventory`, `/pharmacy/batches`, `/pharmacy/prescriptions`
- **Integration Strategy**: Preserve `PharmacyMedicine` / `PharmacyStockBatch` / `PharmacyStockMovement` and Feature 17 medication safety workflows untouched; bridge general supply-chain ledger and location views to pharmacy stock via a dedicated integration service without duplicating medication dispensing or prescribing logic.

### 1.3 Existing Procurement & Supplier Models (Pharmacy-Scoped — Must Extend/Bridge)
- `Supplier` (`pharmacy_suppliers`), `PurchaseRequisition` (`pharmacy_purchase_requisitions`), `PurchaseOrder` (`pharmacy_purchase_orders`), `PurchaseOrderItem`, `SupplierReturn`, `SupplierReturnItem`
- Controllers: `SupplierController`, `PurchaseRequisitionController`, `PurchaseOrderController`, `SupplierReturnController`, `ProcurementAnalyticsController`
- Finance AP bridge: `FinanceProcurementApService` (`1300-INV` debit / `2100-AP` credit requiring a `grnRefId`)
- Frontend: `/pharmacy/procurement/suppliers`, `/pharmacy/procurement/purchase-orders`, `/pharmacy/procurement/analytics`
- **Gaps**: Procurement models are pharmacy-centric (`pharmacy_*` collections) and lack hospital-wide multi-store/department supply-chain workflows (central warehouse, department stores, laboratory consumables, medical equipment consumables, general hospital supplies, inter-location transfers, department issue/return, blind stock counts, supplier catalog pricing history, segregation-of-duties approval stages, and inventory valuation).

## 2. Target Feature 21 Architecture (`supplychain` Domain)
- **Backend Package**: `com.hospital.backend.{model,enums,repository,dto,service,controller}.supplychain`
- **Collections**: `sc_categories`, `sc_units`, `sc_unit_conversions`, `sc_locations`, `sc_items`, `sc_stock_balances`, `sc_stock_ledger`, `sc_batches`, `sc_reservations`, `sc_suppliers`, `sc_supplier_catalog_prices`, `sc_requisitions`, `sc_purchase_orders`, `sc_goods_receipts`, `sc_transfers`, `sc_department_issues`, `sc_department_returns`, `sc_stock_adjustments`, `sc_stock_counts`, `sc_low_stock_alerts`, `sc_quarantine_records`, `sc_valuation_snapshots`
- **Frontend Routes**: `/supply-chain` (overview/analytics), `/supply-chain/catalogue`, `/supply-chain/locations`, `/supply-chain/procurement`, `/supply-chain/warehouse`, `/supply-chain/reports`
- **External Integrations**: Any external supplier EDI/email dispatch, barcode hardware scanner, or statutory ERP settlement remains `NOT_CONFIGURED` / fail-closed unless explicit credentials/endpoints are configured.
