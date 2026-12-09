# Feature 13 Security Matrix

- Facility & organizational isolation on all HR, Payroll, and Finance records.
- Maker-checker segregation on payroll runs, approvals, and journal reversals (no self-approval).
- Payslip IDOR protection (employees access only their own payslips).
- `FailClosedBinaryStorageAdapter` (`NOT_CONFIGURED`) for HR documents; `NOT_CONFIGURED` for banking/disbursement and unverified statutory policies.
- CSV formula injection escaping on financial exports.
