import http from "k6/http";
import { check } from "k6";
import { Counter } from "k6/metrics";

const BASE_URL = __ENV.BASE_URL || "http://host.docker.internal:8080";

const cacheHit = new Counter("cache_hits");
const cacheMiss = new Counter("cache_miss");

export const options = {
  summaryTrendStats: ["avg", "min", "med", "max", "p(90)", "p(95)", "p(99)"],
  scenarios: {
    redirect_load: {
      executor: "constant-arrival-rate",
      rate: Number(__ENV.RATE || 200),
      timeUnit: "1s",
      duration: __ENV.DURATION || "60s",
      preAllocatedVUs: Number(__ENV.PRE_ALLOCATED_VUS || 50),
      maxVUs: Number(__ENV.MAX_VUS || 200),
    },
  },
  discardResponseBodies: true,
};

function loadCodes() {
  return JSON.parse(open("./data/codes.json"));
}

const codes = loadCodes();
const ZIPF_S = Number(__ENV.ZIPF_S || 1.1);
const weights = codes.map((_, i) => 1 / Math.pow(i + 1, ZIPF_S));
const totalWeight = weights.reduce((a, b) => a + b, 0);

function pickCode() {
  let r = Math.random() * totalWeight;
  for (let i = 0; i < codes.length; i++) {
    r -= weights[i];
    if (r <= 0) return codes[i];
  }
  return codes[codes.length - 1];
}

export default function () {
  const code = pickCode();
  const res = http.get(`${BASE_URL}/${code}`, {
    redirects: 0,
    tags: { name: "redirect" },
  });

  check(res, {
    "status is 302": (r) => r.status === 302,
  });

  const xs = res.headers["X-Cache-Status"];
  if (xs === "HIT") cacheHit.add(1);
  else if (xs === "MISS") cacheMiss.add(1);
}

export function handleSummary(data) {
  const path = __ENV.SUMMARY_PATH || "results/summary.json";
  return { [path]: JSON.stringify(data, null, 2) };
}
