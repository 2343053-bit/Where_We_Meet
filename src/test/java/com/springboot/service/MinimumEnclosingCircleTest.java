package com.springboot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.springboot.domain.ParticipantLocation;

// 스프링·카카오 없이 계산만 검증한다.
class MinimumEnclosingCircleTest {

    ParticipantLocation p(double lat, double lng) {
        return new ParticipantLocation("참가자", lat, lng);
    }

    @Test
    void 두명이면_두사람의_중점이다() {
        var c = MinimumEnclosingCircle.findCenter(List.of(p(37.5, 127.0), p(37.5, 127.2)));

        assertThat(c.latitude()).isCloseTo(37.5, within(1e-9));
        assertThat(c.longitude()).isCloseTo(127.1, within(1e-9));
    }

    @Test
    void 두명이_몰려있어도_가장_먼_사람과의_중간이다() {
        // 평균이면 127.1 (멀리 있는 사람만 2배 이동), 최소 포함 원이면 127.15
        var c = MinimumEnclosingCircle.findCenter(List.of(p(37.5, 127.0), p(37.5, 127.0), p(37.5, 127.3)));

        assertThat(c.longitude()).isCloseTo(127.15, within(1e-9));
    }

    @Test
    void 둔각삼각형이면_가장_긴_변의_중점이다() {
        // 위쪽 점이 낮아서 가운데 각이 둔각 → 원은 아래 두 점을 지름으로 한다.
        var c = MinimumEnclosingCircle.findCenter(List.of(p(37.5, 127.0), p(37.5, 127.2), p(37.51, 127.1)));

        assertThat(c.latitude()).isCloseTo(37.5, within(1e-9));
        assertThat(c.longitude()).isCloseTo(127.1, within(1e-9));
    }

    @Test
    void 예각삼각형이면_세_사람에게서_같은_거리다() {
        var a = p(37.5, 127.0);
        var b = p(37.5, 127.2);
        var top = p(37.65, 127.1);
        var c = MinimumEnclosingCircle.findCenter(List.of(a, b, top));

        double scale = Math.cos(Math.toRadians((37.5 + 37.5 + 37.65) / 3)); // 클래스와 같은 기준
        double da = Math.hypot((a.getLongitude() - c.longitude()) * scale, a.getLatitude() - c.latitude());
        double dTop = Math.hypot((top.getLongitude() - c.longitude()) * scale, top.getLatitude() - c.latitude());

        assertThat(c.longitude()).isCloseTo(127.1, within(1e-9)); // 좌우 대칭
        assertThat(da).isCloseTo(dTop, within(1e-9));            // 아래 점과 위 점까지 거리가 같다
    }

    @Test
    void 다섯명이어도_가장_먼_두사람_사이가_중심이다() {
        // 양 끝(127.0, 127.3) 사이에 3명이 있고, 한 명은 위도가 조금 다르지만 원 안에 있다.
        var c = MinimumEnclosingCircle.findCenter(List.of(
                p(37.5, 127.0), p(37.5, 127.02), p(37.5, 127.05),
                p(37.51, 127.05), p(37.5, 127.3)));

        assertThat(c.latitude()).isCloseTo(37.5, within(1e-9));
        assertThat(c.longitude()).isCloseTo(127.15, within(1e-9)); // 평균이었다면 127.084
    }

    
    @Test
    void 반지름은_가장_먼_사람까지의_거리_m_다() {
        // 같은 경도에서 위도만 0.2도 차이 → 두 사람 사이 약 22.24km → 반지름은 그 절반 약 11.12km
        var c = MinimumEnclosingCircle.findCenter(List.of(p(37.0, 127.0), p(37.2, 127.0)));

        assertThat(c.radiusMeters()).isCloseTo(11_119.5, within(1.0));
    }

    @Test
    void 서울과_부산이면_반지름이_30km_를_훨씬_넘는다() {
        // 서울시청 ↔ 부산시청 직선거리 약 325km → 반지름 약 162.5km
        var c = MinimumEnclosingCircle.findCenter(List.of(p(37.5665, 126.9780), p(35.1796, 129.0756)));

        assertThat(c.radiusMeters()).isCloseTo(162_500, within(2_000.0));
    }
}