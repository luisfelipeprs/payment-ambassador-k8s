package org.silva;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.client.annotation.Client;

import java.util.Map;

@Client("${gateway.ambassador-url}")
public interface GatewayClient {
    @Post("/authorize")
    HttpResponse<String> authorize(@Body Map<String, Object> payload);
}
