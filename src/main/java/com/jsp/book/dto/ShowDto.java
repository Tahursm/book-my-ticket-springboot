package com.jsp.book.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShowDto {

	@NotNull(message = "* Show Date is Required")
	private LocalDate showDate;

	@NotNull(message = "* Start Time is Required")
	private LocalTime startTime;

	@NotNull(message = "* Movie is Required")
	private Long movieId;

	@NotNull(message = "* VIP Price is Required")
	private Double vipPrice;

	@NotNull(message = "* Premium Price is Required")
	private Double premiumPrice;

	@NotNull(message = "* Standard Price is Required")
	private Double standardPrice;

	private Double ticketPrice;

	@NotNull(message = "* Screen is Required")
	private Long screenId;
}
