package com.example.app.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.app.domain.TourGuide;
import com.example.app.service.AuthService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final HttpSession session;
	
	@GetMapping({"/", "login"})
	public String showLoginForm(Model model) {
		// すでにログインしている場合
		if(session.getAttribute("tourGuide") != null) {
			return "redirect:/admin/tours";
		}
		
		model.addAttribute("tourGuide", new TourGuide());
		return "login";
	}
	
	@PostMapping({"/", "login"})
	public String proceedLogin(@Valid TourGuide tourGuide,
			Errors errors) {
		// 未入力チェック
		if(errors.hasErrors()) {
			return "login";
		}
		
		// メールアドレスとパスワードのチェック
		TourGuide authGuide = authService.getAuthenticatedTourGuide(tourGuide.getEmail(), tourGuide.getPassword());
		if(authGuide == null) {
			errors.reject("error.login");
			return "login";			
		}
		
		// ログイン成功
		session.setAttribute("tourGuide", authGuide);
		return "redirect:/admin/tours";
	}
	
	@GetMapping("/logout")
	public String proceedLogout(RedirectAttributes redirectAttributes) {
		session.invalidate();
		redirectAttributes.addFlashAttribute("flashMessage", "ログアウトしました");
		return "redirect:/";
	}

}
