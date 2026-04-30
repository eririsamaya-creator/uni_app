"use strict";
const common_vendor = require("../common/vendor.js");
const utils_config = require("./config.js");
function regeoByLngLat(longitude, latitude, opts) {
  const extensions = (opts == null ? void 0 : opts.extensions) || "base";
  const radius = (opts == null ? void 0 : opts.radius) != null ? opts.radius : 800;
  const base = String(utils_config.getApiBaseUrl() || "").replace(/\/+$/, "");
  const r = extensions === "all" ? radius : 800;
  const qs = [
    `longitude=${encodeURIComponent(longitude)}`,
    `latitude=${encodeURIComponent(latitude)}`,
    `extensions=${encodeURIComponent(extensions)}`,
    `radius=${encodeURIComponent(r)}`
  ].join("&");
  const url = `${base}/public/geo/regeo?${qs}`;
  return new Promise((resolve, reject) => {
    common_vendor.index.request({
      url,
      method: "GET",
      success: (res) => {
        if (res.statusCode !== 200) {
          reject(new Error(`网络错误 ${res.statusCode}`));
          return;
        }
        const body = res.data;
        if (body && Number(body.code) === 200 && body.data) {
          const d = body.data;
          const out = {
            formattedAddress: d.formattedAddress || "",
            component: d.component || {},
            pois: Array.isArray(d.pois) ? d.pois : []
          };
          resolve(out);
          return;
        }
        reject(new Error((body == null ? void 0 : body.message) || "逆地理编码失败"));
      },
      fail: (e) => reject(e)
    });
  });
}
function pickNearestCanteenPoi(pois, refLng, refLat) {
  if (!pois || !pois.length)
    return null;
  const parseLoc = (locStr) => {
    if (!locStr || typeof locStr !== "string")
      return null;
    const parts = locStr.split(",").map(Number);
    if (parts.length < 2 || !Number.isFinite(parts[0]) || !Number.isFinite(parts[1]))
      return null;
    return { lng: parts[0], lat: parts[1] };
  };
  const distM = (p) => {
    const d = parseFloat(p.distance);
    if (Number.isFinite(d))
      return d;
    const pt2 = parseLoc(p.location);
    if (!pt2 || refLng == null || refLat == null)
      return Infinity;
    const R = 6371e3;
    const toR = (x) => x * Math.PI / 180;
    const dLat = toR(pt2.lat - refLat);
    const dLng = toR(pt2.lng - refLng);
    const a = Math.sin(dLat / 2) ** 2 + Math.cos(toR(refLat)) * Math.cos(toR(pt2.lat)) * Math.sin(dLng / 2) ** 2;
    return 2 * R * Math.asin(Math.sqrt(Math.min(1, a)));
  };
  const score = (p) => {
    const name = p.name || "";
    const type = p.type || "";
    if (/食堂/.test(name))
      return 3;
    if (/餐厅|美食|风味|楼面|小吃|快餐/.test(name))
      return 2;
    if (/餐饮服务|中餐厅|外国餐厅|甜品店|饮品店/.test(type))
      return 1;
    return 0;
  };
  const pickMinDist = (list) => {
    let best2 = null;
    let bestD = Infinity;
    for (const p of list) {
      const d = distM(p);
      if (d < bestD) {
        bestD = d;
        best2 = p;
      }
    }
    return best2;
  };
  const canteenNamed = pois.filter((p) => /食堂/.test(p.name || ""));
  let best = pickMinDist(canteenNamed.length ? canteenNamed : []);
  if (!best) {
    const food = pois.filter((p) => score(p) >= 1);
    best = pickMinDist(food);
  }
  if (!best)
    return null;
  const pt = parseLoc(best.location);
  if (!pt)
    return null;
  const label = [best.name, best.address].filter(Boolean).join(" ") || best.name;
  return { lng: pt.lng, lat: pt.lat, label, raw: best };
}
exports.pickNearestCanteenPoi = pickNearestCanteenPoi;
exports.regeoByLngLat = regeoByLngLat;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/amap.js.map
