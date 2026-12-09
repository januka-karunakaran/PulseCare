# Feature 13 Operations Runbook
- Payroll recovery: use `PayrollAdjustmentService` compensating entries; never edit `FINALIZED_LOCKED` runs.
- Accounting recovery: use `FinancePeriodClosingService.reverseJournal` compensating entries; never delete posted journals.
