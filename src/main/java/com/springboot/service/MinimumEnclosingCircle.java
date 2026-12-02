package com.springboot.service;

import java.util.ArrayList;
import java.util.List;

import com.springboot.domain.ParticipantLocation;

// 참가자 전원을 감싸는 가장 작은 원의 중심을 구한다. (최소 포함 원, minimax)
// = "가장 멀리 오는 사람의 직선거리"가 가장 짧아지는 지점. 2명이면 두 사람의 중점과 같다.
// 이 원은 항상 참가자 2명(지름) 또는 3명(외접원)으로 정해지므로,
// 모든 2명 쌍의 중점과 3명 조합의 외접원 중심을 후보로 놓고, 가장 먼 사람까지 거리가 가장 짧은 후보를 고른다.
// 참가자가 최대 5명이라 후보는 최대 10 + 10 = 20개다.
public final class MinimumEnclosingCircle {
    private static final double COLLINEAR_EPSILON = 1e-12; // 세 점이 거의 일직선이면 외접원을 만들지 않는다.

    // 위도 1도의 길이(m) = 지구 반지름 6,371km × π / 180 ≈ 111.2km.
    // 아래 계산은 "위도 1도"를 단위로 하는 평면 좌표에서 하므로, 반지름을 m로 바꿀 때 곱한다.
    private static final double METERS_PER_DEGREE = 6_371_000 * Math.PI / 180;

    private MinimumEnclosingCircle() {
    }

    // 계산 결과: 중심(위도, 경도)과 반지름(m).
    // 반지름 = 중심에서 가장 먼 참가자까지의 직선거리. 먼 거리 만남인지 판단할 때 쓴다.
    public record Center(double latitude, double longitude, double radiusMeters) {
    }

    public static Center findCenter(List<ParticipantLocation> participants) {
        int n = participants.size();
        
        // 1) 기준점 = 평균 좌표. 여기를 (0, 0)으로 두고 계산하면 큰 숫자끼리 빼는 오차가 줄어든다.
        double originLat = 0;
        double originLng = 0;
        for (ParticipantLocation p : participants) {
            originLat += p.getLatitude();
            originLng += p.getLongitude();
        }
        originLat /= n;
        originLng /= n;

        // 2) 위도·경도를 평면 좌표로 바꾼다. 경도 1도는 위도 1도보다 짧으므로(서울 약 0.8배) cos(위도)를 곱한다.
        double lngScale = Math.cos(Math.toRadians(originLat));
        double[] xs = new double[n];
        double[] ys = new double[n];
        for (int i = 0; i < n; i++) {
            xs[i] = (participants.get(i).getLongitude() - originLng) * lngScale;
            ys[i] = participants.get(i).getLatitude() - originLat;
        }

        // 3) 후보 중심 모으기
        List<double[]> candidates = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                // 3-1) 두 사람의 중점
                candidates.add(new double[] {(xs[i] + xs[j]) / 2, (ys[i] + ys[j]) / 2});
                for (int k = j + 1; k < n; k++) {
                    // 3-2)  3명: 외접원의 중심 (일직선이면 건너뜀)
                    double[] c = circumcenter(xs[i], ys[i], xs[j], ys[j], xs[k], ys[k]);
                    if (c != null) {
                        candidates.add(c);
                    }
                }
            }
        }

        // 4) 가장 먼 사람까지 거리가 가장 짧은 후보를 고른다.
        double[] best = candidates.get(0);
        double bestRadius = Double.MAX_VALUE;
        for (double[] c : candidates) {
            double r = farthestDistance(xs, ys, c[0], c[1]);
            if (r < bestRadius) {
                bestRadius = r;
                best = c;
            }
        }
        
        // 5) 평면 좌표를 위도·경도로 되돌린다.
        return new Center(originLat + best[1], originLng + best[0] / lngScale, bestRadius * METERS_PER_DEGREE);
    }

    // 세 점을 지나는 원의 중심. 세 점이 일직선이면 원이 없으므로 null.
    private static double[] circumcenter(double x1, double y1, double x2, double y2, double x3, double y3) {
        double d = 2 * (x1 * (y2 - y3) + x2 * (y3 - y1) + x3 * (y1 - y2));
        if (Math.abs(d) < COLLINEAR_EPSILON) {
            return null;
        }
        double s1 = x1 * x1 + y1 * y1;
        double s2 = x2 * x2 + y2 * y2;
        double s3 = x3 * x3 + y3 * y3;
        double ux = (s1 * (y2 - y3) + s2 * (y3 - y1) + s3 * (y1 - y2)) / d;
        double uy = (s1 * (x3 - x2) + s2 * (x1 - x3) + s3 * (x2 - x1)) / d;
        return new double[] {ux, uy};
    }

    // (cx, cy)에서 가장 먼 참가자까지의 거리
    private static double farthestDistance(double[] xs, double[] ys, double cx, double cy)  {
        double max = 0;
        for (int i = 0; i < xs.length; i++) {
            max = Math.max(max, Math.hypot(xs[i] - cx, ys[i] - cy));
        }
        return max;
    }


}
