package com.chinhan.bookingroom.repository.httpClient;

import com.chinhan.bookingroom.dto.response.OutBoundUserClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "outbound-user-client",url = "https://www.googleapis.com")
public interface OutboundUserClient {
    @GetMapping("/oauth2/v1/userinfo")
    OutBoundUserClientResponse getUserInfo(@RequestParam("alt") String alt, @RequestParam("access_token") String accessToken);
}
