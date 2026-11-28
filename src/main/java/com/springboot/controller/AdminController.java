package com.springboot.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.springboot.service.LandmarkService;
import com.springboot.service.MemberService;

// 관리자 페이지. /admin/** 는 SecurityConfig 에서 ADMIN 만 들어오게 막음.
@Controller 
@RequestMapping("/admin")
public class AdminController {

    private final MemberService memberService;
    private final LandmarkService landmarkService;

    public AdminController(MemberService memberService, LandmarkService landmarkService) {
        this.memberService = memberService;
        this.landmarkService = landmarkService;
    }
    
    // /admin 으로 오면 회원 관리 화면으로 보낸다. 임시임. 나중에 어드민 메인 페이지 만들것.
    @GetMapping
    public String home() {
        return "redirect:/admin/members";
    }

    // 회원 목록
    @GetMapping("/members")
    public String members(Model model, Authentication authentication) {
        model.addAttribute("members", memberService.findAll());
        model.addAttribute("currentId", authentication.getName()); // 로그인한 관리자 아이디 (탈퇴버튼x)
        return "admin/members";
    }

    // 강제 탈퇴. 탈퇴 처리(친구 관계·사진 정리)는 회원탈퇴와 같은 메서드를 쓴다.
    @PostMapping("/members/delete")
    public String deleteMember(@RequestParam("memberId") String memberId,
            Authentication authentication, RedirectAttributes redirectAttributes) {
        if (memberId.equals(authentication.getName())) {
            redirectAttributes.addFlashAttribute("errorMessage", "admin.selfNotAllowed");
        } else {
            memberService.deleteAccount(memberId);
        }
        return "redirect:/admin/members";
    }

    // 주요 거점 목록 + 추가 폼
    @GetMapping("/landmarks")
    public String landmarks(Model model) {
        model.addAttribute("landmarks", landmarkService.findAll());
        return "admin/landmarks";
    }

    // 거점 추가. 주소를 못 찾으면 서비스가 사전 키를 담아 예외를 던진다.
    @PostMapping("/landmarks")
    public String addLandmark(@RequestParam("name") String name, @RequestParam("address") String address,
            RedirectAttributes redirectAttributes) {
        try {
            landmarkService.add(name, address);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/landmarks";
    }

    // 거점 삭제
    @PostMapping("/landmarks/delete")
    public String deleteLandmark(@RequestParam("landmarkId") Long landmarkId) {
        landmarkService.delete(landmarkId);
        return "redirect:/admin/landmarks";
    }
}
