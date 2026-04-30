/**
 * 校内宿舍楼及近似坐标（gcj02），与地址编辑页一致
 */
export const DORM_BUILDINGS = [
  { name: '柳园1栋', lat: 30.444, lng: 114.91 },
  { name: '柳园2栋', lat: 30.444, lng: 114.914 },
  { name: '柳园3栋', lat: 30.444, lng: 114.918 },
  { name: '柳园4栋', lat: 30.444, lng: 114.922 },
  { name: '柳园5栋', lat: 30.444, lng: 114.926 },
  { name: '柳园6栋', lat: 30.445, lng: 114.91 },
  { name: '柳园7栋', lat: 30.445, lng: 114.914 },
  { name: '柳园8栋', lat: 30.445, lng: 114.918 },
  { name: '柳园9栋', lat: 30.445, lng: 114.922 },
  { name: '柳园10栋', lat: 30.445, lng: 114.926 },
  { name: '紫园1栋', lat: 30.444, lng: 114.93 },
  { name: '紫园2栋', lat: 30.444, lng: 114.934 },
  { name: '紫园3栋', lat: 30.444, lng: 114.938 },
  { name: '紫园4栋', lat: 30.445, lng: 114.93 },
  { name: '紫园5栋', lat: 30.445, lng: 114.934 },
  { name: '紫园6栋', lat: 30.445, lng: 114.938 },
  { name: '紫园7栋', lat: 30.446, lng: 114.93 },
  { name: '紫园8栋', lat: 30.446, lng: 114.934 },
  { name: '紫园9栋', lat: 30.446, lng: 114.938 },
  { name: '兰园1栋', lat: 30.46, lng: 114.908 },
  { name: '兰园2栋', lat: 30.46, lng: 114.912 },
  { name: '兰园3栋', lat: 30.46, lng: 114.916 },
  { name: '兰园4栋', lat: 30.461, lng: 114.908 },
  { name: '兰园5栋', lat: 30.461, lng: 114.912 },
  { name: '兰园6栋', lat: 30.461, lng: 114.916 },
  { name: '兰园7栋', lat: 30.462, lng: 114.908 },
  { name: '兰园8栋', lat: 30.462, lng: 114.912 },
  { name: '兰园9栋', lat: 30.462, lng: 114.916 },
  { name: '兰园10栋', lat: 30.463, lng: 114.908 },
  { name: '兰园11栋', lat: 30.463, lng: 114.912 },
  { name: '荷园1栋', lat: 30.464, lng: 114.908 },
  { name: '荷园2栋', lat: 30.464, lng: 114.912 },
  { name: '荷园3栋', lat: 30.464, lng: 114.916 },
  { name: '荷园4栋', lat: 30.465, lng: 114.908 },
  { name: '荷园5栋', lat: 30.465, lng: 114.912 },
  { name: '荷园6栋', lat: 30.465, lng: 114.916 }
];

function distanceMeters(a, b) {
  const R = 6371000;
  const toRad = (d) => (d * Math.PI) / 180;
  const dLat = toRad(b.lat - a.lat);
  const dLng = toRad(b.lng - a.lng);
  const la1 = toRad(a.lat);
  const la2 = toRad(b.lat);
  const h =
    Math.sin(dLat / 2) ** 2 + Math.cos(la1) * Math.cos(la2) * Math.sin(dLng / 2) ** 2;
  return 2 * R * Math.asin(Math.sqrt(Math.min(1, h)));
}

export function findNearestDorm(lat, lng) {
  let best = DORM_BUILDINGS[0];
  let bestD = Infinity;
  for (const d of DORM_BUILDINGS) {
    const dist = distanceMeters({ lat, lng }, { lat: d.lat, lng: d.lng });
    if (dist < bestD) {
      bestD = dist;
      best = d;
    }
  }
  return best;
}

export function parseDetailToBuildingRoom(detail) {
  if (!detail || !detail.trim()) {
    return { building: '', room: '' };
  }
  const t = detail.trim();
  for (const d of DORM_BUILDINGS) {
    if (t.startsWith(d.name)) {
      const room = t.slice(d.name.length).trim().replace(/^[\s\-\/]+/, '');
      return { building: d.name, room };
    }
  }
  return { building: '', room: t };
}

/** 从地址 detail 解析宿舍楼近似坐标（用于地图） */
export function getDormLngLatFromDetail(detail) {
  const { building } = parseDetailToBuildingRoom(detail || '');
  const d = DORM_BUILDINGS.find((x) => x.name === building);
  return d ? { lat: d.lat, lng: d.lng, name: d.name } : null;
}

/**
 * 根据高德逆地理结果（格式化地址、行政区、周边 POI 文本）匹配宿舍楼名称
 * @param {{ formattedAddress?: string, component?: Record<string, unknown>, pois?: Array<{ name?: string, address?: string, type?: string }> }} geo
 * @returns {string} 匹配到的宿舍楼名，未匹配返回空串
 */
export function matchDormNameFromAmapPayload(geo) {
  if (!geo) return '';
  const chunks = [];
  if (geo.formattedAddress) chunks.push(String(geo.formattedAddress));
  const c = geo.component || {};
  ['neighborhood', 'township', 'district', 'streetNumber', 'building'].forEach((k) => {
    const v = c[k];
    if (typeof v === 'string') chunks.push(v);
    else if (v && typeof v === 'object' && v.street) chunks.push(String(v.street));
  });
  if (Array.isArray(geo.pois)) {
    geo.pois.forEach((p) => {
      chunks.push(p.name || '', p.address || '', p.type || '');
    });
  }
  const text = chunks.join('\u0001');
  const sorted = [...DORM_BUILDINGS].sort((a, b) => b.name.length - a.name.length);
  for (const d of sorted) {
    if (text.includes(d.name)) return d.name;
  }
  return '';
}
