"use strict";
const CAMPUS_BOUNDS = {
  minLat: 30.432,
  maxLat: 30.47,
  minLng: 114.895,
  maxLng: 114.945
};
function isInsideCampus(lat, lng) {
  return lat >= CAMPUS_BOUNDS.minLat && lat <= CAMPUS_BOUNDS.maxLat && lng >= CAMPUS_BOUNDS.minLng && lng <= CAMPUS_BOUNDS.maxLng;
}
exports.isInsideCampus = isInsideCampus;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/campus.js.map
