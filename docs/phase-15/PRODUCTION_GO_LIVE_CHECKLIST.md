# Production Go-Live Checklist
1. Configure `JWT_SECRET` (>= 32 chars) and production `MONGODB_URI` (`ProductionConfigValidator`).
2. Configure & verify external providers (`ExternalProviderReadinessRegistry`).
3. Verify statutory payroll policies (`PayrollStatutoryPolicyService`).
4. Execute isolated DR drill (`scripts/dr/backup-mongodb.sh` & `scripts/dr/restore-mongodb.sh`).
5. Obtain clinical, security, financial, and PDPA governance approvals.
