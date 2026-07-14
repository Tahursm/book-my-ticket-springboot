package com.jsp.book.util;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@SuppressWarnings("null")
public class EmailHelper {

	private static final String FROM_EMAIL = "placeholder@gmail.com";
	private static final String FROM_NAME = "Book-My-Ticket";
	private static final String SUBJECT = "Otp for Creating Account with BookMyTicket";
	private static final String TEMPLATE = "email-template.html";

	private final JavaMailSender mailSender;
	private final TemplateEngine templateEngine;

	@Async
	public void sendOtp(int otp, String name, String email) {

		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true);

			helper.setFrom(FROM_EMAIL, FROM_NAME);
			helper.setTo(email);
			helper.setSubject(SUBJECT);

			Context context = new Context();
			context.setVariable("name", name);
			context.setVariable("otp", otp);

			String body = templateEngine.process(TEMPLATE, context);
			helper.setText(body, true);

			mailSender.send(message);

		} catch (Exception ex) {
			System.err.println("Failed to send OTP mail for email: " + email);
			ex.printStackTrace();
			System.err.println("----------------------------------------");
			System.err.println("DEVELOPMENT MODE OTP: " + otp);
			System.err.println("----------------------------------------");
		}
	}

	@Async
	public void sendBookingConfirmationEmail(String name, String email, String movieName, String seats, double amount) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true);
			helper.setFrom(FROM_EMAIL, FROM_NAME);
			helper.setTo(email);
			helper.setSubject("Ticket Booking Confirmation - BookMyTicket");

			Context context = new Context();
			context.setVariable("name", name);
			context.setVariable("movieName", movieName);
			context.setVariable("seats", seats);
			context.setVariable("amount", amount);

			String body = templateEngine.process("booking-email.html", context);
			helper.setText(body, true);
			mailSender.send(message);
		} catch (Exception ex) {
			System.err.println("Failed to send booking confirmation mail for email: " + email + ", Movie: " + movieName);
		}
	}

	@Async
	public void sendCancellationEmail(String name, String email, String movieName, String seats) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true);
			helper.setFrom(FROM_EMAIL, FROM_NAME);
			helper.setTo(email);
			helper.setSubject("Ticket Cancellation Confirmation - BookMyTicket");

			Context context = new Context();
			context.setVariable("name", name);
			context.setVariable("movieName", movieName);
			context.setVariable("seats", seats);

			String body = templateEngine.process("cancel-email.html", context);
			helper.setText(body, true);
			mailSender.send(message);
		} catch (Exception ex) {
			System.err.println("Failed to send cancellation confirmation mail for email: " + email);
		}
	}
}
