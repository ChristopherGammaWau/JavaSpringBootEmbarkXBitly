package com.embarkX.urlShortner.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.embarkX.urlShortner.dtos.ClickEventDto;
import com.embarkX.urlShortner.dtos.UrlMappingDto;
import com.embarkX.urlShortner.models.User;
import com.embarkX.urlShortner.service.UrlMappingService;
import com.embarkX.urlShortner.service.UserService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/urls")
@AllArgsConstructor
public class UrlMappingController {
	private UrlMappingService urlMappingService;
	private UserService userService;
	
	// Request to shorten a url and store it in db
	// Principal injected by Spring, the user information that sent the request
	@PostMapping("/shorten")
	// Base string for role is "ROLE_" + actual role name Spring uses
	// , so only need to pass in "USER" here
	@PreAuthorize("hasRole('USER')") // Must be authenticated before calling function
	public ResponseEntity<UrlMappingDto> createShortUrl(@RequestBody Map<String, String> request
			, Principal principal){
		
		// Key:value pair of originalUrl:ShortUrl
		String originalUrl = request.get("originalUrl");
		User user = userService.findByUsername(principal.getName());
		UrlMappingDto shortUrl = urlMappingService.createShortUrl(originalUrl, user);
		return ResponseEntity.ok(shortUrl);
	}
	
	// Retrieve a list of urls belonging to the user requesting them
	@PostMapping("/my-urls")
	@PreAuthorize("hasRole('USER')") // Must be authenticated before calling function
	public ResponseEntity<List<UrlMappingDto>> getUserUrls(Principal principal){
		User user = userService.findByUsername(principal.getName());
		List<UrlMappingDto> urls = urlMappingService.getUrlsByUser(user);
		return ResponseEntity.ok(urls);
	}
	
	// Retrieve analytics for a short url between 2 datetime:
	// 1. Date
	// 2. Clicks on said date
	@PostMapping("/analytics/{shortUrl}")
	@PreAuthorize("hasRole('USER')") // Must be authenticated before calling function
	public ResponseEntity<List<ClickEventDto>> getUrlAnalytics(@PathVariable String shortUrl
			, @RequestParam("startDate") String startDate
			, @RequestParam("endDate") String endDate){
		
		DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
		LocalDateTime start = LocalDateTime.parse(startDate, formatter);
		LocalDateTime end = LocalDateTime.parse(endDate, formatter);
		List<ClickEventDto> clickEventsDtos = urlMappingService.getClickEventsByDate(shortUrl, start, end);
		return ResponseEntity.ok(clickEventsDtos);
	}
	
	// Retrieve analytics for sum of clicks from short urls created by an user
	// Map of date:total click number pairs
	@PostMapping("/total-clicks")
	@PreAuthorize("hasRole('USER')") // Must be authenticated before calling function
	public ResponseEntity<Map<LocalDate, Long>> getTotalClicks(Principal principal
			, @RequestParam("startDate") String startDate
			, @RequestParam("endDate") String endDate){
		DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
		User user = userService.findByUsername(principal.getName());
		LocalDate start = LocalDate.parse(startDate, formatter);
		LocalDate end = LocalDate.parse(endDate, formatter);
		Map<LocalDate, Long> totalClicks = urlMappingService.getTotalClicksByUserAndDate(user, start, end);
		return ResponseEntity.ok(totalClicks);
	}
}
