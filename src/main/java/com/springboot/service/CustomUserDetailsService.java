package com.springboot.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.springboot.domain.Member;
import com.springboot.repository.MemberRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;
    private final List<String> adminIds; // 관리자 아이디 목록 (application.properties 의 app.admin-ids)

    // @Value : 설정 파일 값을 넣어 준다. "a,b" 처럼 쉼표로 적으면 List 로 알아서 나눠 준다.
    public CustomUserDetailsService(MemberRepository memberRepository,
            @Value("${app.admin-ids}") List<String> adminIds) {
        this.memberRepository = memberRepository;
        this.adminIds = adminIds;
    }
    // UserDetailsService 인터페이스의 메서드를 구현하여 사용자 정보를 로드합니다.
    @Override
    public UserDetails loadUserByUsername(String id) // 로그인 ID를 기반으로 회원 정보를 로드합니다.
            throws UsernameNotFoundException {
        Member member = memberRepository.findById(id) // 로그인 ID로 회원 정보를 조회합니다.
                .orElseThrow(() -> new UsernameNotFoundException( // 사용자 이름으로 회원 정보를 찾을 수 없는 경우 예외를 발생시킵니다.
                        "사용자를 찾을 수 없습니다: " + id));

        return User.builder() // User 객체를 생성하여 반환합니다. 이 객체는 Spring Security에서 인증 및 권한 부여에 사용됩니다.
                .username(member.getId())
                .password(member.getPassword())
                .roles(adminIds.contains(member.getId()) ? "ADMIN" : "USER") // ADMIN → ROLE_ADMIN, USER → ROLE_USER
                .build();
    }
}
