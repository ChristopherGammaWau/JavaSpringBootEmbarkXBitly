package com.embarkX.urlShortner.dtos;

import java.time.LocalDate;

import lombok.Data;

@Data
public class ClickEventDto {
	private LocalDate clickDateTime;
	private Long count;
}
