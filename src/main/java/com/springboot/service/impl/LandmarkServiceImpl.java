package com.springboot.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.springboot.client.KakaoLocalClient;
import com.springboot.client.KakaoLocalClient.Coords;
import com.springboot.domain.Landmark;
import com.springboot.repository.LandmarkRepository;
import com.springboot.service.LandmarkService;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LandmarkServiceImpl implements LandmarkService {

    private final LandmarkRepository landmarkRepository;
    private final KakaoLocalClient kakaoLocalClient;

    public LandmarkServiceImpl(LandmarkRepository landmarkRepository, KakaoLocalClient kakaoLocalClient) {
        this.landmarkRepository = landmarkRepository;
        this.kakaoLocalClient = kakaoLocalClient;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Landmark> findAll() {
        return landmarkRepository.findAll(Sort.by("name"));
    }

    @Override 
    @Transactional
    public void add(String name, String address) {
        // 화면의 required 만 믿지 않고 서버에서도 확인한다. (공백만 넣거나, readonly 주소칸은 required 가 동작하지 않음)
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("admin.landmark.nameRequired");
        }
        if (address == null || address.isBlank()) { // 주소가 비면 카카오가 400 에러를 돌려줌.
            throw new IllegalArgumentException("admin.landmark.addressNotFound");
        }
        Coords coords = kakaoLocalClient.findCoordsByAddress(address)
                .orElseThrow(() -> new IllegalArgumentException("admin.landmark.addressNotFound"));
        landmarkRepository.save(new Landmark(name.trim(), address, coords.latitude(), coords.longitude()));
    }

    @Override 
    @Transactional 
    public void delete(Long id) {
        landmarkRepository.deleteById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Landmark> findNearest(double lat, double lng) {
        return landmarkRepository.findAll().stream()
                .min(Comparator.comparingDouble(
                        landmark -> distanceMeters(lat, lng, landmark.getLatitude(), landmark.getLongitude())));
    }

    private static final double EARTH_RADIUS_M = 6_371_000; // 지구 반지름 (m) 
    
    // 두 좌표 사이의 거리(m). 하버사인 공식: 지구를 공으로 보고 잰다.
    // (위도·경도를 평면처럼 빼면 틀린다. 경도 1도의 거리가 위도마다 다르기 때문)
    private static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * EARTH_RADIUS_M * Math.asin(Math.sqrt(a));
    }
}
