package com.embarkX.urlShortner.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.embarkX.urlShortner.models.UrlMapping;
import com.embarkX.urlShortner.models.User;

//https://docs.spring.io/spring-data/data-commons/docs/1.6.1.RELEASE/reference/html/repositories.html
// The declared method will be turned into a query based on name
// 	then injected by Spring JPA since it extends a spring repository
@Repository
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

	UrlMapping findByShortUrl(String shortUrl);
	List<UrlMapping> findByUser(User user);
	
}
