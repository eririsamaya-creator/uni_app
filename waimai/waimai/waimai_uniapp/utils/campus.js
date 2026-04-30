/**
 * 黄冈师范学院主校区范围（矩形包络，gcj02，与 uni.getLocation 一致）
 */
export const CAMPUS_BOUNDS = {
  minLat: 30.432,
  maxLat: 30.47,
  minLng: 114.895,
  maxLng: 114.945
};

export function isInsideCampus(lat, lng) {
  return (
    lat >= CAMPUS_BOUNDS.minLat &&
    lat <= CAMPUS_BOUNDS.maxLat &&
    lng >= CAMPUS_BOUNDS.minLng &&
    lng <= CAMPUS_BOUNDS.maxLng
  );
}
