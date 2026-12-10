// Inspects MongoDB index usage and executionStats for high-traffic queries.
// Usage: mongosh mongodb://localhost:27018/pulsecare_test scripts/perf/verify-mongo-indexes.js

const apptExplain = db.appointments
  .find({ patientId: 'synthetic-patient-1' })
  .sort({ appointmentDate: -1 })
  .explain('executionStats');

print('Appointments query winningPlan stage: ' + JSON.stringify(apptExplain.queryPlanner.winningPlan.stage));
print('Appointments executionTimeMillis: ' + apptExplain.executionStats.executionTimeMillis);
