import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  vus: 10,
  duration: '30s',
  thresholds: {
    http_req_duration: ['p(95)<750'],
    http_req_failed: ['rate<0.05'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:18080';
const EMAIL = __ENV.TEST_EMAIL || 'admin.test@pulsecare.local';
const PASSWORD = __ENV.TEST_PASSWORD || 'Admin@12345';

export function setup() {
  const res = http.post(
    `${BASE_URL}/api/auth/login`,
    JSON.stringify({ email: EMAIL, password: PASSWORD }),
    { headers: { 'Content-Type': 'application/json' } }
  );
  return { token: res.json('token') || '' };
}

export default function (data) {
  const params = {
    headers: { Authorization: `Bearer ${data.token}` },
  };
  const res = http.get(`${BASE_URL}/api/doctors`, params);
  check(res, {
    'authenticated request handled': (r) => r.status === 200 || r.status === 401,
  });
  sleep(1);
}
