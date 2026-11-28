package com.springboot.service.impl;

import java.util.List;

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
    
}
