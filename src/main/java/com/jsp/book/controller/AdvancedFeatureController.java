package com.jsp.book.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jsp.book.entity.BookedTicket;
import com.jsp.book.entity.ShowSeat;
import com.jsp.book.entity.User;
import com.jsp.book.repository.ShowRepository;
import com.jsp.book.repository.ShowSeatRepository;
import com.jsp.book.repository.TicketRepository;
import com.jsp.book.service.RedisService;
import com.jsp.book.util.EmailHelper;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@SuppressWarnings("null")
public class AdvancedFeatureController {

	private final TicketRepository ticketRepository;
	private final ShowRepository showRepository;
	private final ShowSeatRepository showSeatRepository;
	private final RedisService redisService;
	private final EmailHelper emailHelper;

	/* ---------- Real-Time Seat Locking APIs ---------- */

	@PostMapping("/api/seats/lock")
	@ResponseBody
	public Map<String, Object> lockSeat(@RequestParam Long showId, @RequestParam Long seatId, HttpSession session) {
		Map<String, Object> response = new HashMap<>();
		User user = getUserFromSession(session);
		if (user == null) {
			response.put("success", false);
			response.put("message", "User not authenticated");
			return response;
		}

		String lockOwner = String.valueOf(user.getId());
		boolean locked = redisService.lockSeat(showId, seatId, lockOwner);

		response.put("success", locked);
		response.put("message", locked ? "Seat locked temporarily" : "Seat is currently reserved by another user");
		return response;
	}

	@GetMapping("/api/seats/status/{showId}")
	@ResponseBody
	public Set<Long> getSeatStatus(@PathVariable Long showId) {
		Set<Long> lockedSeats = redisService.getLockedSeatsForShow(showId);

		showRepository.findById(showId).ifPresent(show -> {
			Set<Long> bookedSeatIds = show.getSeats().stream()
					.filter(ShowSeat::isBooked)
					.map(ShowSeat::getId)
					.collect(Collectors.toSet());
			lockedSeats.addAll(bookedSeatIds);
		});

		return lockedSeats;
	}

	@GetMapping("/api/dev/otp")
	@ResponseBody
	public Map<String, Object> getDevOtp(@RequestParam String email) {
		Map<String, Object> res = new HashMap<>();
		int otp = redisService.getOtp(email);
		res.put("email", email);
		res.put("otp", otp != 0 ? otp : "Expired or Not Found");
		return res;
	}

	/* ---------- Booking History Dashboard (User) ---------- */

	@GetMapping("/bookings")
	public String myBookings(HttpSession session, ModelMap model, RedirectAttributes attributes) {
		User user = getUserFromSession(session);
		if (user == null) {
			attributes.addFlashAttribute("fail", "Login to view your bookings");
			return "redirect:/login";
		}

		List<BookedTicket> bookings = ticketRepository.findByUserOrderByBookingTimeDesc(user);
		model.put("bookings", bookings);
		return "my-bookings.html";
	}

	/* ---------- Ticket Cancellation & Refunds ---------- */

	@PostMapping("/cancel-ticket/{id}")
	public String cancelTicket(@PathVariable Long id, HttpSession session, RedirectAttributes attributes) {
		User user = getUserFromSession(session);
		if (user == null) {
			attributes.addFlashAttribute("fail", "Unauthorized session");
			return "redirect:/login";
		}

		BookedTicket ticket = ticketRepository.findById(id).orElse(null);
		if (ticket == null || (!ticket.getUser().getId().equals(user.getId()) && !"ADMIN".equals(user.getRole()))) {
			attributes.addFlashAttribute("fail", "Invalid Ticket Cancellation Request");
			return "redirect:/bookings";
		}

		if ("CANCELLED".equals(ticket.getStatus())) {
			attributes.addFlashAttribute("fail", "Ticket is already cancelled");
			return "redirect:/bookings";
		}

		// Update ticket status
		ticket.setStatus("CANCELLED");
		ticketRepository.save(ticket);

		// Instantly release corresponding seats
		if (ticket.getShowId() != null) {
			showRepository.findById(ticket.getShowId()).ifPresent(show -> {
				Set<String> cancelledSeatNumbers = Set.of(ticket.getSeatNumber());
				for (ShowSeat seat : show.getSeats()) {
					if (cancelledSeatNumbers.contains(seat.getSeat().getSeatNumber())) {
						seat.setBooked(false);
						showSeatRepository.save(seat);
					}
				}
			});
		}

		// Dispatch cancellation email
		String joinedSeats = String.join(", ", ticket.getSeatNumber());
		emailHelper.sendCancellationEmail(user.getName(), user.getEmail(), ticket.getMovieName(), joinedSeats);

		attributes.addFlashAttribute("pass", "Ticket successfully cancelled. Seats released instantly.");
		return "ADMIN".equals(user.getRole()) ? "redirect:/admin/bookings" : "redirect:/bookings";
	}

	/* ---------- Admin Bookings Dashboard ---------- */

	@GetMapping("/admin/bookings")
	public String adminBookings(ModelMap model) {
		List<BookedTicket> allBookings = ticketRepository.findAllByOrderByBookingTimeDesc();
		model.put("bookings", allBookings);
		return "admin-bookings.html";
	}

	/* ---------- Advanced Admin Analytics Dashboard ---------- */

	@GetMapping("/admin/analytics")
	public String adminAnalytics(ModelMap model) {
		List<BookedTicket> allTickets = ticketRepository.findAll();

		long totalBookings = allTickets.stream()
				.filter(t -> !"CANCELLED".equals(t.getStatus()))
				.count();

		double totalRevenue = allTickets.stream()
				.filter(t -> !"CANCELLED".equals(t.getStatus()))
				.mapToDouble(t -> t.getTotalAmount() != null ? t.getTotalAmount() : 0.0)
				.sum();

		long cancelledTickets = allTickets.stream()
				.filter(t -> "CANCELLED".equals(t.getStatus()))
				.count();

		// Most booked movies calculation
		Map<String, Long> movieCounts = allTickets.stream()
				.filter(t -> !"CANCELLED".equals(t.getStatus()) && t.getMovieName() != null)
				.collect(Collectors.groupingBy(BookedTicket::getMovieName, Collectors.counting()));

		model.put("totalBookings", totalBookings);
		model.put("totalRevenue", totalRevenue);
		model.put("cancelledTickets", cancelledTickets);
		model.put("movieCounts", movieCounts);

		return "admin-analytics.html";
	}

	/* ---------- Unauthorized Route ---------- */

	@GetMapping("/unauthorized")
	public String unauthorizedPage() {
		return "unauthorized.html";
	}

	private User getUserFromSession(HttpSession session) {
		return session != null ? (User) session.getAttribute("user") : null;
	}
}
