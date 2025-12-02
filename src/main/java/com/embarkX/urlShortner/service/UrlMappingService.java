package com.embarkX.urlShortner.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.embarkX.urlShortner.dtos.ClickEventDto;
import com.embarkX.urlShortner.dtos.UrlMappingDto;
import com.embarkX.urlShortner.models.ClickEvent;
import com.embarkX.urlShortner.models.UrlMapping;
import com.embarkX.urlShortner.models.User;
import com.embarkX.urlShortner.repository.ClickEventRepository;
import com.embarkX.urlShortner.repository.UrlMappingRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UrlMappingService {
	
	private UrlMappingRepository urlMappingRepository;
	private ClickEventRepository clickEventRepository;

	public UrlMappingDto createShortUrl(String originalUrl, User user) {
		
		String shortUrl = generateShortUrl();
		UrlMapping urlMapping = new UrlMapping();
		urlMapping.setOriginalUrl(originalUrl);
		urlMapping.setShortUrl(shortUrl);
		urlMapping.setUser(user);
		urlMapping.setCreatedDate(LocalDateTime.now());
		UrlMapping savedUrlMapping = urlMappingRepository.save(urlMapping);
		
		return modelToDto(savedUrlMapping);
	}
	
	private UrlMappingDto modelToDto(UrlMapping urlMapping) {
		UrlMappingDto urlMappingDto = new UrlMappingDto();
		urlMappingDto.setId(urlMapping.getId());
		urlMappingDto.setOriginalUrl(urlMapping.getOriginalUrl());
		urlMappingDto.setCreatedDate(urlMapping.getCreatedDate());
		urlMappingDto.setClickCount(urlMapping.getClickCount());
		urlMappingDto.setShortUrl(urlMapping.getShortUrl());
		urlMappingDto.setUsername(urlMapping.getUser().getUsername());
		return urlMappingDto;
	}

	private String generateShortUrl() {
		
		// TODO: Move shortUrl length to config for customizability
		String saltString = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
		Random random = new Random();
		StringBuilder shortUrl = new StringBuilder(8);
		
		for (int i = 0; i < 8; i++) {
			shortUrl.append(saltString.charAt(random.nextInt(saltString.length())));
		}

		return shortUrl.toString();
	}

	public List<UrlMappingDto> getUrlsByUser(User user) {
		return urlMappingRepository.findByUser(user).stream()
				.map(this::modelToDto).toList();
	}

	public List<ClickEventDto> getClickEventsByDate(String shortUrl, LocalDateTime start, LocalDateTime end) {
		UrlMapping urlMapping = urlMappingRepository.findByShortUrl(shortUrl);
		// If the shortUrl is registered
		if (urlMapping != null) {
			// Sort by click date
			// TODO: Can only count based on date, not by hour or any smaller periods 
			return clickEventRepository.findByUrlMappingAndClickDateBetween(urlMapping, start, end).stream()
					.collect(Collectors.groupingBy(click -> click.getClickDate().toLocalDate(), Collectors.counting()))
					.entrySet().stream()
					.map(entry -> {
						ClickEventDto clickEventDto = new ClickEventDto();
						clickEventDto.setClickDateTime(entry.getKey());
						clickEventDto.setCount(entry.getValue());
						return clickEventDto;
					}).collect(Collectors.toList());
		}
		return null;
	}

	public Map<LocalDate, Long> getTotalClicksByUserAndDate(User user, LocalDate start, LocalDate end) {
			List<UrlMapping> urlMappings = urlMappingRepository.findByUser(user);
			List<ClickEvent> clickEvents = clickEventRepository.findByUrlMappingInAndClickDateBetween(
					 urlMappings, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
			
		return clickEvents.stream().collect(
				Collectors.groupingBy(click -> click.getClickDate().toLocalDate(), Collectors.counting()));
	}

	public UrlMapping getOriginalUrl(String shortUrl) {
		UrlMapping urlMapping = urlMappingRepository.findByShortUrl(shortUrl);
		// Record click event
		if (urlMapping != null) {
			urlMapping.setClickCount(urlMapping.getClickCount() + 1);
			urlMapping = urlMappingRepository.save(urlMapping);
			
			ClickEvent clickEvent = new ClickEvent();
			clickEvent.setClickDate(LocalDateTime.now());
			clickEvent.setUrlMapping(urlMapping);
			clickEventRepository.save(clickEvent);
		}
		
		return urlMapping;
	}
	
}
