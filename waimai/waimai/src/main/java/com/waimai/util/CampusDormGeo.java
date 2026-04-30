package com.waimai.util;

import java.util.List;

/**
 * 校内宿舍楼近似坐标（gcj02），与前端 utils/dorms.js 保持一致；修改时请同步两端。
 */
public final class CampusDormGeo {

    private record Dorm(String name, double lat, double lng) {}

    private static final List<Dorm> BUILDINGS = List.of(
            new Dorm("柳园1栋", 30.444, 114.91),
            new Dorm("柳园2栋", 30.444, 114.914),
            new Dorm("柳园3栋", 30.444, 114.918),
            new Dorm("柳园4栋", 30.444, 114.922),
            new Dorm("柳园5栋", 30.444, 114.926),
            new Dorm("柳园6栋", 30.445, 114.91),
            new Dorm("柳园7栋", 30.445, 114.914),
            new Dorm("柳园8栋", 30.445, 114.918),
            new Dorm("柳园9栋", 30.445, 114.922),
            new Dorm("柳园10栋", 30.445, 114.926),
            new Dorm("紫园1栋", 30.444, 114.93),
            new Dorm("紫园2栋", 30.444, 114.934),
            new Dorm("紫园3栋", 30.444, 114.938),
            new Dorm("紫园4栋", 30.445, 114.93),
            new Dorm("紫园5栋", 30.445, 114.934),
            new Dorm("紫园6栋", 30.445, 114.938),
            new Dorm("紫园7栋", 30.446, 114.93),
            new Dorm("紫园8栋", 30.446, 114.934),
            new Dorm("紫园9栋", 30.446, 114.938),
            new Dorm("兰园1栋", 30.46, 114.908),
            new Dorm("兰园2栋", 30.46, 114.912),
            new Dorm("兰园3栋", 30.46, 114.916),
            new Dorm("兰园4栋", 30.461, 114.908),
            new Dorm("兰园5栋", 30.461, 114.912),
            new Dorm("兰园6栋", 30.461, 114.916),
            new Dorm("兰园7栋", 30.462, 114.908),
            new Dorm("兰园8栋", 30.462, 114.912),
            new Dorm("兰园9栋", 30.462, 114.916),
            new Dorm("兰园10栋", 30.463, 114.908),
            new Dorm("兰园11栋", 30.463, 114.912),
            new Dorm("荷园1栋", 30.464, 114.908),
            new Dorm("荷园2栋", 30.464, 114.912),
            new Dorm("荷园3栋", 30.464, 114.916),
            new Dorm("荷园4栋", 30.465, 114.908),
            new Dorm("荷园5栋", 30.465, 114.912),
            new Dorm("荷园6栋", 30.465, 114.916)
    );

    private CampusDormGeo() {
    }

    /**
     * 从地址 detail（宿舍楼 + 宿舍号）解析近似经纬度；无法识别时返回 null
     */
    public static double[] resolveLngLatFromDetail(String detail) {
        if (detail == null) {
            return null;
        }
        String t = detail.trim();
        for (Dorm d : BUILDINGS) {
            if (t.startsWith(d.name)) {
                return new double[]{d.lat, d.lng};
            }
        }
        return null;
    }
}
