package com.example.app.service;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.example.app.domain.TourGuide;
import com.example.app.mapper.TourGuideMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final TourGuideMapper tourGuideMapper;
	
	@Override
	public TourGuide getAuthenticatedTourGuide(String email, String password) {
		TourGuide authGuide = tourGuideMapper.selectByEmail(email);
		if(authGuide  == null) {
			System.out.println("ログイン失敗: メールアドレス間違い");
			return null;
		}
		
		if(!BCrypt.checkpw(password, authGuide.getPassword())) {
			System.out.println("ログイン失敗: パスワード間違い");
			return null;
		}
		
		return authGuide;
	}

}
