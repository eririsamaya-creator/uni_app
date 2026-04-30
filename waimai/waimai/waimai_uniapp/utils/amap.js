/**
 * 逆地理：优先走后端 /public/geo/regeo（与小程序同域名，避免未配置 https://restapi.amap.com 合法域名导致失败）。
 * 高德 Web Key 仅配置在服务端 application.yml 的 waimai.amap.web-key。
 */
import { getApiBaseUrl } from './config';

/**
 * 逆地理编码：经纬度 -> 结构化地址
 * @param {number} longitude 经度
 * @param {number} latitude 纬度
 * @param {{ extensions?: 'base' | 'all', radius?: number }} [opts]
 */
export function regeoByLngLat(longitude, latitude, opts) {
  const extensions = opts?.extensions || 'base';
  const radius = opts?.radius != null ? opts.radius : 800;
  const base = String(getApiBaseUrl() || '').replace(/\/+$/, '');
  const r = extensions === 'all' ? radius : 800;
  const qs = [
    `longitude=${encodeURIComponent(longitude)}`,
    `latitude=${encodeURIComponent(latitude)}`,
    `extensions=${encodeURIComponent(extensions)}`,
    `radius=${encodeURIComponent(r)}`
  ].join('&');
  const url = `${base}/public/geo/regeo?${qs}`;
  return new Promise((resolve, reject) => {
    uni.request({
      url,
      method: 'GET',
      success: (res) => {
        if (res.statusCode !== 200) {
          reject(new Error(`网络错误 ${res.statusCode}`));
          return;
        }
        const body = res.data;
        if (body && Number(body.code) === 200 && body.data) {
          const d = body.data;
          const out = {
            formattedAddress: d.formattedAddress || '',
            component: d.component || {},
            pois: Array.isArray(d.pois) ? d.pois : []
          };
          resolve(out);
          return;
        }
        reject(new Error(body?.message || '逆地理编码失败'));
      },
      fail: (e) => reject(e)
    });
  });
}

/**
 * 从逆地理周边 POI 中选「食堂/餐饮」参考点，用于商家注册落点到附近食堂
 */
export function pickNearestCanteenPoi(pois, refLng, refLat) {
  if (!pois || !pois.length) return null;
  const parseLoc = (locStr) => {
    if (!locStr || typeof locStr !== 'string') return null;
    const parts = locStr.split(',').map(Number);
    if (parts.length < 2 || !Number.isFinite(parts[0]) || !Number.isFinite(parts[1])) return null;
    return { lng: parts[0], lat: parts[1] };
  };
  const distM = (p) => {
    const d = parseFloat(p.distance);
    if (Number.isFinite(d)) return d;
    const pt = parseLoc(p.location);
    if (!pt || refLng == null || refLat == null) return Infinity;
    const R = 6371000;
    const toR = (x) => (x * Math.PI) / 180;
    const dLat = toR(pt.lat - refLat);
    const dLng = toR(pt.lng - refLng);
    const a =
      Math.sin(dLat / 2) ** 2 +
      Math.cos(toR(refLat)) * Math.cos(toR(pt.lat)) * Math.sin(dLng / 2) ** 2;
    return 2 * R * Math.asin(Math.sqrt(Math.min(1, a)));
  };
  const score = (p) => {
    const name = p.name || '';
    const type = p.type || '';
    if (/食堂/.test(name)) return 3;
    if (/餐厅|美食|风味|楼面|小吃|快餐/.test(name)) return 2;
    if (/餐饮服务|中餐厅|外国餐厅|甜品店|饮品店/.test(type)) return 1;
    return 0;
  };
  const pickMinDist = (list) => {
    let best = null;
    let bestD = Infinity;
    for (const p of list) {
      const d = distM(p);
      if (d < bestD) {
        bestD = d;
        best = p;
      }
    }
    return best;
  };
  const canteenNamed = pois.filter((p) => /食堂/.test(p.name || ''));
  let best = pickMinDist(canteenNamed.length ? canteenNamed : []);
  if (!best) {
    const food = pois.filter((p) => score(p) >= 1);
    best = pickMinDist(food);
  }
  if (!best) return null;
  const pt = parseLoc(best.location);
  if (!pt) return null;
  const label = [best.name, best.address].filter(Boolean).join(' ') || best.name;
  return { lng: pt.lng, lat: pt.lat, label, raw: best };
}
