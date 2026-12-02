package com.springboot.service.impl;

import com.springboot.domain.MeetingPoint;
import com.springboot.domain.ParticipantLocation;
import com.springboot.service.MeetingPointAdjuster;
import com.springboot.service.MeetingPointService;
import com.springboot.service.MinimumEnclosingCircle;

import org.springframework.stereotype.Service;

import java.util.List;

// MeetingPointService(인터페이스)의 실제 구현.
@Service
public class MeetingPointServiceImpl implements MeetingPointService {

    // 최소 및 최대 참가자 수를 정의
    private static final int MIN_PARTICIPANTS = 2;
    private static final int MAX_PARTICIPANTS = 5;

    private final MeetingPointAdjuster meetingPointAdjuster;

    public MeetingPointServiceImpl(MeetingPointAdjuster meetingPointAdjuster) {
        this.meetingPointAdjuster = meetingPointAdjuster;
    }

    // 참가자들의 위치를 기반으로 중간 지점을 계산하는 메서드
    @Override
    public MeetingPoint findMeetingPoint(List<ParticipantLocation> participants) {

        // 참가자 수와 각 참가자의 위도 및 경도를 검증
        validateParticipants(participants);

        // 참가자 전원을 감싸는 가장 작은 원의 중심 = 가장 멀리 오는 사람의 거리가 가장 짧은 지점.
        MinimumEnclosingCircle.Center center = MinimumEnclosingCircle.findCenter(participants);

        // MeetingPoint 객체 생성
        MeetingPoint meetingPoint = new MeetingPoint();

        // 최종 중간 지점은 일단 계산한 중심으로 두고, 이 좌표도 따로 보관한다. (옮겨지면 회색 마커로 표시)
        meetingPoint.setMeetingLatitude(center.latitude());
        meetingPoint.setMeetingLongitude(center.longitude());
        meetingPoint.setAverageLatitude(center.latitude());
        meetingPoint.setAverageLongitude(center.longitude());
        
        // 계산한 지점을 만나기 좋은 곳으로 옮긴다. 반지름(가장 먼 참가자까지 거리)으로 먼 거리 만남인지 판단한다. (MeetingPointAdjuster)
        return meetingPointAdjuster.adjust(meetingPoint, center.radiusMeters());
    }

    // 참가자 수와 각 참가자의 위도 및 경도를 검증하는 메서드
    private void validateParticipants(List<ParticipantLocation> participants) {
        // 참가자 수가 최소 및 최대 범위 내에 있는지 확인
        if (participants == null
                || participants.size() < MIN_PARTICIPANTS
                || participants.size() > MAX_PARTICIPANTS) {
            throw new IllegalArgumentException("참가자는 2명 이상 5명 이하로 입력해야 합니다.");
        }
        // 각 참가자의 위도와 경도가 null이 아닌지 확인
        for (ParticipantLocation participant : participants) {
            if (participant == null
                    || participant.getLatitude() == null
                    || participant.getLongitude() == null) {
                throw new IllegalArgumentException("모든 참가자의 위도와 경도를 입력해야 합니다.");
            }
        }
    }
}
