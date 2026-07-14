package com.jsp.book.exception;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.razorpay.RazorpayException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(NoResourceFoundException.class)
	public String handleNoResourceFound(NoResourceFoundException ex) {
		return "404.html";
	}

	@ExceptionHandler(AccessDeniedException.class)
	public String handleAccessDenied(AccessDeniedException ex) {
		log.warn("Access denied: {}", ex.getMessage());
		return "redirect:/unauthorized";
	}

	@ExceptionHandler(RazorpayException.class)
	public ModelAndView handleRazorpayException(RazorpayException ex) {
		log.error("Payment Gateway Failure: {}", ex.getMessage(), ex);
		ModelAndView mav = new ModelAndView("error.html");
		mav.addObject("errorMessage", "Payment Gateway encountered an issue. Please verify your payment details or try again later.");
		return mav;
	}

	@ExceptionHandler(Exception.class)
	public ModelAndView handleGeneralException(Exception ex) {
		log.error("Uncaught exception: {}", ex.getMessage(), ex);
		ModelAndView mav = new ModelAndView("error.html");
		mav.addObject("errorMessage", ex.getMessage() != null ? ex.getMessage() : "An unexpected system error occurred.");
		return mav;
	}
}
