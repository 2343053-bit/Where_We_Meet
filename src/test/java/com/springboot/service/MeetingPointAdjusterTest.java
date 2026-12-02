package com.springboot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;

import com.springboot.client.KakaoLocalClient;
import com.springboot.client.KakaoLocalClient.KakaoPlace;
import com.springboot.domain.Landmark;
import com.springboot.domain.MeetingPoint;

// 가짜 KakaoLocalClient 로 MeetingPointAdjuster 의 판단만 검증한다. (실제 카카오 API 호출 없음)
@ExtendWith(MockitoExtension.class)   // 스프링 없이 Mockito 만 사용 → 빠르다.
class MeetingPointAdjusterTest {

    @Mock
    KakaoLocalClient client;          // 가짜 Client. 답을 우리가 정해 준다.

    
    @Mock
    LandmarkService landmarkService;  // 가짜 거점 서비스. 답을 정하지 않으면 Optional.empty() 를 돌려준다.

    @InjectMocks
    MeetingPointAdjuster adjuster;    // 가짜 Client 를 넣어서 만든 진짜 Adjuster.

    // 테스트용 장소들 (2단계 실제 결과에서 가져옴)
    KakaoPlace subway = new KakaoPlace("서면역 부산1호선", 35.1579, 129.0593, 65, "교통,수송 > 지하철,전철 > 부산1호선");
    KakaoPlace train  = new KakaoPlace("김천(구미)역", 36.1137, 128.1812, 403, "교통,수송 > 기차,철도 > 기차역 > KTX정차역");
    KakaoPlace closed = new KakaoPlace("대신역 (폐역)", 36.10, 128.20, 300, "교통,수송 > 기차,철도 > 기차역 > 폐역");
    KakaoPlace shop   = new KakaoPlace("던킨 김천구미역점", 36.11, 128.18, 100, "음식점 > 간식 > 도넛 > 던킨");
    Landmark gimcheonGumi = new Landmark("김천구미역", "경북 김천시 남면 혁신1로 51", 36.1137, 128.1812);

    // 최소 포함 원의 반지름(가장 먼 참가자까지 거리). 기준은 30km.
    static final double NEAR = 5_000;     // 같은 생활권 (기존 테스트는 모두 이 경우)
    static final double FAR = 160_000;   // 서울↔부산 정도

    // Service 가 만드는 것처럼 meeting* 과 average* 에 같은 좌표(계산한 중간 지점)를 넣은 MeetingPoint.
    MeetingPoint point(double lat, double lng) {
        MeetingPoint p = new MeetingPoint();
        p.setMeetingLatitude(lat);
        p.setMeetingLongitude(lng);
        p.setAverageLatitude(lat);
        p.setAverageLongitude(lng);
        return p;
    }

    @Test
    void 도심이면_조정하지_않는다() {
        when(client.hasAddress(anyDouble(), anyDouble())).thenReturn(true);
        when(client.countByCategory(anyString(), anyDouble(), anyDouble(), anyInt())).thenReturn(100);

        MeetingPoint result = adjuster.adjust(point(35.15, 129.06), NEAR);

        assertThat(result.isAdjusted()).isFalse();
        assertThat(result.getMeetingLatitude()).isEqualTo(35.15);
    }

    @Test
    void 바다면_가까운_지하철역으로_옮긴다() {
        when(client.hasAddress(anyDouble(), anyDouble())).thenReturn(false);
        when(client.findNearestByCategory(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenReturn(Optional.of(subway));

        MeetingPoint result = adjuster.adjust(point(35.14, 129.20), NEAR);

        assertThat(result.isAdjusted()).isTrue();
        assertThat(result.getAnchorName()).isEqualTo("서면역 부산1호선");
        assertThat(result.getMeetingLatitude()).isEqualTo(subway.latitude());
        assertThat(result.getAverageLatitude()).isEqualTo(35.14);   // 계산한 중간 지점은 그대로.
    }

    @Test
    void 지하철이_없으면_폐역과_가게를_건너뛰고_기차역으로_옮긴다() {
        when(client.hasAddress(anyDouble(), anyDouble())).thenReturn(true);
        when(client.countByCategory(anyString(), anyDouble(), anyDouble(), anyInt())).thenReturn(0);
        when(client.findNearestByCategory(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenReturn(Optional.empty());
        when(client.searchKeywordByDistance(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenReturn(List.of(shop, closed, train));   // 가까운 순서. 진짜 역은 세 번째.

        MeetingPoint result = adjuster.adjust(point(36.0, 128.0), NEAR);

        assertThat(result.isAdjusted()).isTrue();
        assertThat(result.getAnchorName()).isEqualTo("김천(구미)역");
    }

    @Test
    void 거점이_없으면_조정하지_않는다() {
        when(client.hasAddress(anyDouble(), anyDouble())).thenReturn(false);
        when(client.findNearestByCategory(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenReturn(Optional.empty());
        when(client.searchKeywordByDistance(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenReturn(List.of());

        MeetingPoint result = adjuster.adjust(point(34.0, 128.0), NEAR);   // 먼 바다

        assertThat(result.isAdjusted()).isFalse();
        assertThat(result.getMeetingLatitude()).isEqualTo(34.0);
        assertThat(result.isAnchorMissing()).isTrue();
    }

    @Test
    void 카카오_호출이_실패해도_예외없이_계산한_좌표를_유지한다() {
        when(client.hasAddress(anyDouble(), anyDouble())).thenThrow(new RestClientException("카카오 장애"));

        MeetingPoint result = adjuster.adjust(point(35.15, 129.06), NEAR);

        assertThat(result.isAdjusted()).isFalse();
        assertThat(result.getMeetingLatitude()).isEqualTo(35.15);
    }

    
    @Test
    void 역이_없으면_등록된_주요_거점으로_옮긴다() {
        when(client.hasAddress(anyDouble(), anyDouble())).thenReturn(false);       // 바다
        when(client.findNearestByCategory(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenReturn(Optional.empty());                                     // 지하철 없음
        when(client.searchKeywordByDistance(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenReturn(List.of());                                            // 기차역 없음
        when(landmarkService.findNearest(anyDouble(), anyDouble()))
                .thenReturn(Optional.of(new Landmark("제주국제공항", "제주 제주시 공항로 2", 33.5070, 126.4930)));

        MeetingPoint result = adjuster.adjust(point(33.36, 126.53), NEAR);               // 한라산 근처

        assertThat(result.isAdjusted()).isTrue();
        assertThat(result.getAnchorName()).isEqualTo("제주국제공항");
        assertThat(result.getMeetingLatitude()).isEqualTo(33.5070);
        assertThat(result.isAnchorMissing()).isFalse();
    }

    @Test
    void 역_검색이_실패하면_주요_거점으로_옮긴다() {
        when(client.hasAddress(anyDouble(), anyDouble())).thenReturn(false);
        when(client.findNearestByCategory(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenThrow(new RestClientException("카카오 장애"));                // 역 검색 중 오류
        when(landmarkService.findNearest(anyDouble(), anyDouble()))
                .thenReturn(Optional.of(new Landmark("제주국제공항", "제주 제주시 공항로 2", 33.5070, 126.4930)));

        MeetingPoint result = adjuster.adjust(point(33.36, 126.53), NEAR);

        assertThat(result.isAdjusted()).isTrue();
        assertThat(result.getAnchorName()).isEqualTo("제주국제공항");
    }

    // ---------- 먼 거리 만남 (반지름 30km 초과) ----------

    @Test
    void 먼_거리면_주변을_확인하지_않고_주요_거점으로_옮긴다() {
        // 서울↔부산: 중간이 시골 읍내여도(카페가 있어도) 그대로 두지 않고 대표 역으로 간다.
        when(landmarkService.findNearest(anyDouble(), anyDouble())).thenReturn(Optional.of(gimcheonGumi));

        MeetingPoint result = adjuster.adjust(point(36.37, 128.03), FAR);

        assertThat(result.isAdjusted()).isTrue();
        assertThat(result.getAnchorName()).isEqualTo("김천구미역");
        assertThat(result.getMeetingLatitude()).isEqualTo(gimcheonGumi.getLatitude());
        assertThat(result.getAverageLatitude()).isEqualTo(36.37);   // 계산한 중간 지점은 그대로 보관.
        verifyNoInteractions(client);                               // 주변 확인·역 검색을 하지 않았다.
    }

    @Test
    void 먼_거리여도_거점이_없으면_기존_방식으로_찾는다() {
        // 관리자가 거점을 아직 등록하지 않은 경우. (landmarkService 는 답을 정하지 않아서 Optional.empty())
        when(client.hasAddress(anyDouble(), anyDouble())).thenReturn(false);
        when(client.findNearestByCategory(anyString(), anyDouble(), anyDouble(), anyInt()))
                .thenReturn(Optional.of(subway));

        MeetingPoint result = adjuster.adjust(point(35.14, 129.20), FAR);

        assertThat(result.isAdjusted()).isTrue();
        assertThat(result.getAnchorName()).isEqualTo("서면역 부산1호선");
    }

    @Test
    void 가까운_만남이면_주요_거점을_먼저_찾지_않는다() {
        // 같은 생활권이면 지금처럼 주변부터 확인한다. 놀 곳이 충분하니 그대로.
        when(client.hasAddress(anyDouble(), anyDouble())).thenReturn(true);
        when(client.countByCategory(anyString(), anyDouble(), anyDouble(), anyInt())).thenReturn(100);

        MeetingPoint result = adjuster.adjust(point(37.50, 127.03), NEAR);

        assertThat(result.isAdjusted()).isFalse();
        verifyNoInteractions(landmarkService);                      // 거점은 아예 보지 않았다.
    }
}
