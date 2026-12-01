package com.chinhan.bookingroom.repository.httpClient;

import com.chinhan.bookingroom.dto.response.GithubUserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.Map;

@FeignClient(name = "github-user", url = "https://api.github.com")
public interface GithubUserClient {

    @GetMapping("/user")
    GithubUserResponse getUserInfo(@RequestHeader("Authorization") String token);

    @GetMapping("/user/emails")
    List<Map<String,Object>> getEmails(@RequestHeader("Authorization") String token);
}

