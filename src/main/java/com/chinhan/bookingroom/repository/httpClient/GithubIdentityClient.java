package com.chinhan.bookingroom.repository.httpClient;

import com.chinhan.bookingroom.dto.response.GithubTokenResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name="github-identity",
        url="https://github.com"
)
public interface GithubIdentityClient {

    @PostMapping(
            value = "/login/oauth/access_token",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE,
            headers = "Accept=application/json"
    )
    GithubTokenResponse exchange(
            @RequestParam("client_id") String clientId,
            @RequestParam("client_secret") String clientSecret,
            @RequestParam("code") String code,
            @RequestParam("redirect_uri") String redirectUri
    );
}


