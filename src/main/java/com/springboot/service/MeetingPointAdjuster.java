package com.springboot.service;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.springboot.client.KakaoLocalClient;
import com.springboot.client.KakaoLocalClient.KakaoPlace;
import com.springboot.domain.Landmark;
import com.springboot.domain.MeetingPoint;

// 계산한 중간 지점을 실제로 만나기 좋은 곳으로 옮겨 주는 클래스.
// - 먼 거리 만남이면 관리자가 등록한 주요 거점(대표 역)으로, 가까운 만남이면 놀 곳이 없을 때만 가까운 역 → 주요 거점으로.
// "언제 옮길지, 어디로 옮길지" 판단만 하고, 카카오에 묻는 일은 KakaoLocalClient, 거점 찾기는 LandmarkService 가 한다.
@Service
public class MeetingPointAdjuster {

    private static final Logger log = LoggerFactory.getLogger(MeetingPointAdjuster.class);

    // 카카오 카테고리 코드
    private static final String RESTAURANT = "FD6";
    private static final String CAFE = "CE7";
    private static final String SUBWAY_STATION = "SW8";

    // 빈 곳 판정 기준: 반경 1km 안에 음식점 + 카페가 10개 미만이면 빈 곳
    private static final int DENSITY_RADIUS = 1000;
    private static final int MIN_PLACE_COUNT = 10;

    // 거점 찾기 기준
    private static final int ANCHOR_RADIUS = 20000;                  // 카카오 최대 반경 20km
    private static final String TRAIN_KEYWORD = "기차역";
    private static final String TRAIN_CATEGORY = "기차,철도 > 기차역";
    private static final String CLOSED_STATION = "폐역";

    
    // 먼 거리 만남 기준: 가장 먼 참가자까지 30km 가 넘으면(서울↔수원보다 멀면) 동네 역 대신 주요 거점으로 바로 옮긴다.
    private static final double LONG_DISTANCE_RADIUS = 30_000;

    private final KakaoLocalClient kakaoLocalClient;
    private final LandmarkService landmarkService;

    public MeetingPointAdjuster(KakaoLocalClient kakaoLocalClient, LandmarkService landmarkService) {
        this.kakaoLocalClient = kakaoLocalClient;
        this.landmarkService = landmarkService;
    }
    
    // 중간 지점을 검사해서, 필요하면 거점으로 옮긴 뒤 돌려준다. 옮기지 않으면 받은 그대로 돌려준다. (adjusted = false)
    // radiusMeters : 중간 지점에서 가장 먼 참가자까지의 거리 (MinimumEnclosingCircle 의 반지름)
    // - 먼 거리 만남(30km 초과): 주변을 확인하지 않고 주요 거점 중 가장 가까운 곳으로. (시골 읍내·시골 역 방지)
    //   등록된 거점이 없으면 아래 방식으로 넘어간다.
    // - 그 외: 놀 곳이 없을 때만 카카오 지하철역 → 카카오 기차역 → 주요 거점 순서로. 셋 다 없으면 anchorMissing.
    public MeetingPoint adjust(MeetingPoint point, double radiusMeters) {
        double lat = point.getMeetingLatitude();
        double lng = point.getMeetingLongitude();

        // && : 앞이 false(가까운 만남)면 뒤(거점 찾기)는 실행하지 않는다.
        if (radiusMeters > LONG_DISTANCE_RADIUS && moveToNearestLandmark(point, lat, lng)) {
            return point;
        }

        try {
            if (!needsAdjust(lat, lng)) {                 // 놀 곳이 충분하면 그대로.
                return point;
            }
        } catch (RuntimeException e) {
            // 옮길지 판단조차 못 했으면, 멀쩡한 곳을 옮기지 않도록 계산한 중간 지점을 그대로 쓴다.
            // 네트워크 오류(RestClientException)뿐 아니라 응답 해석 실패(NPE, 숫자 변환 오류 등)도 모두 잡는다.
            log.warn("중간 지점 판단 실패, 계산한 중간 지점을 그대로 사용합니다. ({}, {})", lat, lng, e);
            return point;
        }

        Optional<KakaoPlace> station = findStationSafely(lat, lng);
        if (station.isPresent()) {                        // 역이 있으면 역으로.
            KakaoPlace s = station.get();
            moveTo(point, s.name(), s.latitude(), s.longitude());
            return point;
        }

        // 역이 없거나 역 검색이 실패하면, 주요 거점 중 가장 가까운 곳으로. 거점도 없으면 못 찾았다고 표시한다.
        if (!moveToNearestLandmark(point, lat, lng)) {
            point.setAnchorMissing(true);
        }
        return point;
    }

    // 주요 거점 중 가장 가까운 곳으로 옮긴다. 옮겼으면 true, 등록된 거점이 없으면 옮기지 않고 false.
    private boolean moveToNearestLandmark(MeetingPoint point, double lat, double lng) {
        Optional<Landmark> landmark = landmarkService.findNearest(lat, lng);
        landmark.ifPresent(l -> moveTo(point, l.getName(), l.getLatitude(), l.getLongitude()));
        return landmark.isPresent();
    }
    // findAnchor 를 부르되, 카카오가 실패하면 "역 없음"으로 본다. (그러면 주요 거점으로 넘어간다)
    private Optional<KakaoPlace> findStationSafely(double lat, double lng) {
        try {
            return findAnchor(lat, lng);
        } catch (RuntimeException e) {
            log.warn("역 검색 실패, 주요 거점에서 찾습니다. ({}, {})", lat, lng, e);
            return Optional.empty();
        }
    }

    // 옮겨야 하는 곳인지 판단한다. 바다이거나, 주변에 음식점·카페가 거의 없으면 true.
    private boolean needsAdjust(double lat, double lng) {
        if (!kakaoLocalClient.hasAddress(lat, lng)) {     // 주소가 없다 = 바다.
            return true;
        }
        int count = kakaoLocalClient.countByCategory(RESTAURANT, lat, lng, DENSITY_RADIUS)
                  + kakaoLocalClient.countByCategory(CAFE, lat, lng, DENSITY_RADIUS);
        return count < MIN_PLACE_COUNT;
    }

    // 옮겨 갈 거점을 찾는다. 지하철역 → 기차역 순서로 찾고, 둘 다 없으면 Optional.empty().
    private Optional<KakaoPlace> findAnchor(double lat, double lng) {
        Optional<KakaoPlace> subway =
                kakaoLocalClient.findNearestByCategory(SUBWAY_STATION, lat, lng, ANCHOR_RADIUS);
        if (subway.isPresent()) {
            return subway;
        }
        // 지하철이 없으면 기차역. 키워드 검색은 "○○역점" 가게도 섞여 나오므로 진짜 기차역만 고른다.
        // 결과가 이미 가까운 순서라서, 조건에 맞는 첫 번째가 가장 가까운 기차역이다.
        return kakaoLocalClient.searchKeywordByDistance(TRAIN_KEYWORD, lat, lng, ANCHOR_RADIUS)
                .stream()
                .filter(this::isTrainStation)
                .findFirst();
    }

    // 운영 중인 기차역인지 확인한다. (가게, 주차장, 폐역 제외)
    private boolean isTrainStation(KakaoPlace place) {
        String category = place.categoryName();
        return category.contains(TRAIN_CATEGORY) && !category.contains(CLOSED_STATION);
    }

    // 중간 지점을 거점으로 옮긴다. 옮기기 전 중간 지점은 MeetingPointService 가 이미 넣어 두었으므로 건드리지 않는다.
    private void moveTo(MeetingPoint point, String name, double lat, double lng) {
        point.setMeetingLatitude(lat);
        point.setMeetingLongitude(lng);
        point.setAdjusted(true);
        point.setAnchorName(name);
    }
}
