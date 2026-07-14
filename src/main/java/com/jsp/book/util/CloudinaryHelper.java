package com.jsp.book.util;

import java.io.File;
import java.io.FileOutputStream;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CloudinaryHelper {

	private static final String FALLBACK_IMAGE = "https://placehold.co/600x400/EEE/31343C";
	private static final String UPLOAD_DIR = "uploads/";

	public CloudinaryHelper() {
		try {
			File dir = new File(UPLOAD_DIR);
			if (!dir.exists()) {
				if (dir.mkdirs()) {
					log.info("Created uploads directory at: {}", dir.getAbsolutePath());
				}
			}
		} catch (Exception e) {
			log.error("Failed to initialize uploads directory: {}", e.getMessage());
		}
	}

	public String generateImageLink(MultipartFile file) {
		return upload(file);
	}

	public String getTheaterImageLink(MultipartFile file) {
		return upload(file);
	}

	public String saveTicketQr(byte[] qr) {
		return upload(qr);
	}

	/* ---------- Private helpers ---------- */

	private String upload(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return FALLBACK_IMAGE;
		}
		try {
			return upload(file.getBytes());
		} catch (Exception e) {
			log.error("Failed to read upload file: {}", e.getMessage());
			return FALLBACK_IMAGE;
		}
	}

	private String upload(byte[] data) {
		try {
			String filename = UUID.randomUUID().toString() + ".jpg";
			File dest = new File(UPLOAD_DIR + filename);
			try (FileOutputStream fos = new FileOutputStream(dest)) {
				fos.write(data);
			}
			return "/uploads/" + filename;
		} catch (Exception e) {
			log.error("File upload failed: {}", e.getMessage());
			return FALLBACK_IMAGE;
		}
	}
}
