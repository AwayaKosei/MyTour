package com.example.app.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.app.domain.Tour;
import com.example.app.domain.TourGuide;
import com.example.app.service.TourService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/tours")
@RequiredArgsConstructor
public class TourController {

	@Value("${upload.directory}")
	private String UPLOAD_DIRECTORY;
	
	private final TourService tourService;
	private final HttpSession session;

	// ツアーリスト
	@GetMapping
	public String tourList(Model model) {
		model.addAttribute("tourList", tourService.getTours(getTourGuide()));
		return "tourList";
	}

	// ツアー詳細
	@GetMapping("/detail/{id}")
	public String tourDetail(
			@PathVariable Integer id,
			Model model) {
		model.addAttribute("tour", tourService.getTourById(id, getTourGuide()));
		return "tourDetail";
	}

	// ツアー登録
	@GetMapping("/register")
	public String tourRegister(Model model) {
		model.addAttribute("tour", new Tour());
		return "tourRegister";
	}
	
	@PostMapping("/register")
	public String tourRegister(
			@Valid Tour tour,
			Errors errors,
			@RequestParam(required = false) String tempFileName,
			RedirectAttributes ra,
			Model model) throws Exception {

		// バリデーションエラー
		if (errors.hasErrors()) {
			model.addAttribute("tempFileName", tempFileName);
			return "tourRegister";
		}

		// 画像ファイルが存在する場合
		if(tempFileName != null && !tempFileName.isEmpty()) {
			// ファイルアップロードを完了
			moveToPermanentDirectory(tempFileName);
			// DBに画像ファイル名を保存する準備
			tour.setPhoto(tempFileName);
			// 一時ファイルの削除
			cleanUpTempFiles();
		}
		
		// DBに登録
		tourService.registerTour(tour, getTourGuide());
		
		ra.addFlashAttribute("flashMessage", "ツアーを登録しました");
		return "redirect:/admin/tours";
	}
	
	// 画像の一時アップロード用エンドポイント
	@PostMapping("/upload-temp-image")
	@ResponseBody
	public String uploadTempImage(@RequestParam MultipartFile upfile) throws IOException {
		if (!upfile.getContentType().startsWith("image/")) {
			System.out.println("画像ファイルではない");
			return "ERROR";
		}
		
		// 画像の保存(アップロード)
		String tempFileName = saveImageTemporally(upfile);
		return tempFileName;
	}
	
	// ツアーのステータス変更(アクティブ⇔非公開の切替)
	@GetMapping("/toggle-status/{id}")
	public String toggleStatus(@PathVariable Integer id,
			RedirectAttributes ra) {
		TourGuide guide = getTourGuide();
		Tour tour = tourService.getTourById(id, guide);
		
		// ステータスの反転
		byte newStatus = (byte) (tour.isActive() ? 0 : 1);
		tour.setStatus(newStatus);
			
		// ツアー情報の更新
		tour.setGuide(guide);
		tourService.editTour(tour, guide);
		
		ra.addFlashAttribute("flashMessage", "ステータスを変更しました");
		return "redirect:/admin/tours/detail/" + id;
	}
	
	// ツアーの削除
	@GetMapping("/delete/{id}")
	public String tourDelete(@PathVariable Integer id,
			RedirectAttributes ra) throws IOException {
		TourGuide guide = getTourGuide();
		Tour tour = tourService.getTourById(id, guide);
		
		// 画像ファイルの削除
		if(tour.getPhoto() != null && !tour.getPhoto().isEmpty()) {
			Path photo = Paths.get(UPLOAD_DIRECTORY + tour.getPhoto()); 
			Files.deleteIfExists(photo);
		}
		
		// DBからデータを削除
		tourService.deleteTourById(id, guide);
		
		ra.addFlashAttribute("flashMessage", "ツアーを削除しました");
		return "redirect:/admin/tours";
	}
	
	// 一時ファイルのクリーンナップ
	private void cleanUpTempFiles() throws IOException {
		Integer guideId = getTourGuide().getId();
		Path tempDir = Paths.get(UPLOAD_DIRECTORY + "temp");
		
		try(Stream<Path> files = Files.list(tempDir)) {
			files
			.filter((path) -> {
				String fileName = path.getFileName().toString();
				return fileName.startsWith(guideId + "_");
			})
			.forEach((path) -> {
				try {
					Files.deleteIfExists(path);
				} catch (IOException e) {
					System.out.println("一時ファイルの削除に失敗しました");
				}
			});
		}
	}
	
	// ファイルの保存(一時ファイル置き場からの移動)
	private void moveToPermanentDirectory(String tempFileName) throws IOException {
		Path tempPath = Paths.get(UPLOAD_DIRECTORY + "temp/" + tempFileName);
		Path permanentPath = Paths.get(UPLOAD_DIRECTORY + tempFileName);
		Files.move(tempPath, permanentPath, StandardCopyOption.REPLACE_EXISTING);
	}
	
	// ファイルの一時保存
	private String saveImageTemporally(MultipartFile upfile) throws IOException {
		String extension = getExtension(upfile.getOriginalFilename());
		String fileName = generateDateTimeBasedFileName(extension);
		upfile.transferTo(new File(UPLOAD_DIRECTORY + "temp/" + fileName));
		return fileName;
	}
	
	// ファイル名から拡張子を取得
	private String getExtension(String fileName) {
		return fileName.substring(fileName.lastIndexOf("."));
	}
	
	// ツアーガイドIDと日時ベースのファイル名を生成
	private String generateDateTimeBasedFileName(String extension) {
		String dateTimeBasedName = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")
	            .withZone(ZoneId.systemDefault())
	            .format(Instant.now()); 
		return getTourGuide().getId() + "_" + dateTimeBasedName + extension;
	}

	// ログイン中のツアーガイド情報を取得
	private TourGuide getTourGuide() {
		return (TourGuide) session.getAttribute("tourGuide");
	}

}
