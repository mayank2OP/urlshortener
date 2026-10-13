import http from "k6/http";
import { check } from "k6";

const BASE_URL = __ENV.BASE_URL || "http://host.docker.internal:8080";

export const options = {
  scenarios: {
    burst_auth: {
      executor: "per-vu-iterations",
      vus: 1,
      iterations: 25,
      maxDuration: "1m",
    },
  },
};

export default function () {
  const res = http.post(
    `${BASE_URL}/auth/login`,
    JSON.stringify({ email: "nobody@example.com", password: "wrong" }),
    { headers: { "Content-Type": "application/json" } }
  );
  check(res, { "401 or 429": (r) => r.status === 401 || r.status === 429 });
  if (res.status === 429) {
    console.log(`429 Retry-After=${res.headers["Retry-After"]}`);
  }
}

export function handleSummary(data) {
  return { "results/rate-limit.json": JSON.stringify(data, null, 2) };
}
