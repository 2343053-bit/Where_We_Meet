package com.springboot.domain;

public class MeetingPoint {
    private Double meetingLatitude; // 기존: 최종 중간지점 (조정됐으면 거점 좌표)
    private Double meetingLongitude; // 기존
    private boolean adjusted; // 추가: 조정 여부
    private Double averageLatitude; // 옮기기 전 계산된 중간 지점 (이름은 프론트와의 약속이라 유지)
    private Double averageLongitude; // 추가
    private String anchorName; // 추가: 옮겨간 거점 이름
    private boolean anchorMissing; // 추가: 옮겨야 하는데 거점을 못 찾았는지
    
    public Double getMeetingLatitude() {
        return meetingLatitude;
    }
    public void setMeetingLatitude(Double meetingLatitude) {
        this.meetingLatitude = meetingLatitude;
    }
    public Double getMeetingLongitude() {
        return meetingLongitude;
    }
    public void setMeetingLongitude(Double meetingLongitude) {
        this.meetingLongitude = meetingLongitude;
    }
    public boolean isAdjusted() {
        return adjusted;
    }
    public void setAdjusted(boolean adjusted) {
        this.adjusted = adjusted;
    }
    public Double getAverageLatitude() {
        return averageLatitude;
    }
    public void setAverageLatitude(Double averageLatitude) {
        this.averageLatitude = averageLatitude;
    }
    public Double getAverageLongitude() {
        return averageLongitude;
    }
    public void setAverageLongitude(Double averageLongitude) {
        this.averageLongitude = averageLongitude;
    }
    public String getAnchorName() {
        return anchorName;
    }
    public void setAnchorName(String anchorName) {
        this.anchorName = anchorName;
    }
    public boolean isAnchorMissing() {
        return anchorMissing;
    }
    public void setAnchorMissing(boolean anchorMissing) {
        this.anchorMissing = anchorMissing;
    }
}