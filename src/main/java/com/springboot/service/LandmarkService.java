package com.springboot.service;

import java.util.List;
import java.util.Optional;

import com.springboot.domain.Landmark;

// 주요 거점 기능 목록 (인터페이스). 오류는 사전 키(admin.landmark.*)로 던진다.
public interface LandmarkService {
    
    // 전체 거점 목록 (이름 순)
    List<Landmark> findAll();

    // 거점 추가. 주소를 카카오로 좌표로 바꿔 저장.
    // 이름이 비면 "admin.landmark.nameRequired" 오류,
    // 주소를 못 찾으면 "admin.landmark.addressNotFound" 오류
    void add(String name, String address);

    // 거점 삭제
    void delete(Long id);

    
    // 기준 좌표에서 가장 가까운 거점. 등록된 거점이 없으면 Optional.empty(). (거리 제한 없음)
    // MeetingPointAdjuster 가 근처에 역이 없을 때 차선책으로 쓴다.
    Optional<Landmark> findNearest(double lat, double lng);
}
