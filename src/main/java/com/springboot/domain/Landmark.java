package com.springboot.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// 관리자가 등록하는 주요 거점. 중간 지점 근처에 역이 없을 때 차선책으로 옮겨 갈 곳.
@Entity
public class Landmark {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name; // 거점 이름
    private String address; // 거점 주소
    private double latitude; // 거점 위도
    private double longitude; // 거점 경도

    // JPA 스펙상 기본 생성자가 필요하다. protected 로 막아두면 외부에서 new Landmark() 못함.
    protected Landmark() {
    }

    public Landmark(String name, String address, double latitude, double longitude) {
        this.name = name;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    // 등록한 뒤에는 바꿀 일이 없어서 getter 만 둔다. (고치려면 지우고 다시 등록)
    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getAddress() {
        return address;
    }
    public double getLatitude() {
        return latitude;
    }
    public double getLongitude() {
        return longitude;
    }
}
