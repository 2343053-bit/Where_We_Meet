package com.springboot.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.springboot.domain.Landmark;

// 저장(save), 목록(findAll), 삭제(deleteById) 는 JpaRepository 에 이미 있어서 따로 쓸 게 없다.
public interface LandmarkRepository extends JpaRepository<Landmark, Long> {
    
}
