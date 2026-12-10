// Deterministic synthetic test account provisioning for isolated PulseCare test environments.
// Usage: mongosh mongodb://localhost:27018/pulsecare_test scripts/test/seed-synthetic-accounts.js

const syntheticRoles = [
  { email: 'admin.test@pulsecare.local', role: 'ADMIN', name: 'Synthetic Admin' },
  { email: 'doctor.test@pulsecare.local', role: 'DOCTOR', name: 'Synthetic Doctor' },
  { email: 'nurse.test@pulsecare.local', role: 'NURSE', name: 'Synthetic Nurse' },
  { email: 'lab.test@pulsecare.local', role: 'LAB_TECH', name: 'Synthetic Lab Tech' },
  { email: 'pharmacy.test@pulsecare.local', role: 'PHARMACIST', name: 'Synthetic Pharmacist' },
  { email: 'finance.test@pulsecare.local', role: 'FINANCE', name: 'Synthetic Finance' },
  { email: 'hr.test@pulsecare.local', role: 'HR', name: 'Synthetic HR' },
  { email: 'patient.test@pulsecare.local', role: 'PATIENT', name: 'Synthetic Patient' }
];

syntheticRoles.forEach((acct) => {
  db.users.updateOne(
    { email: acct.email },
    {
      $set: {
        email: acct.email,
        fullName: acct.name,
        role: acct.role,
        active: true,
        syntheticTestAccount: true,
        updatedAt: new Date()
      },
      $setOnInsert: {
        createdAt: new Date()
      }
    },
    { upsert: true }
  );
});

print('Seeded ' + syntheticRoles.length + ' synthetic test accounts.');
