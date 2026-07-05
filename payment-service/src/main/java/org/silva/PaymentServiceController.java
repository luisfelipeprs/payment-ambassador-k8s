package org.silva;


import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller("/payment-service")
@Produces
public class PaymentServiceController {

    @Get(uri = "/", produces = "text/plain")
    public String index() {
        return "Example Response";
    }

    @Get(uri = "/test", produces = "application/json")
    public HttpResponse<List<User>> testApi(){
        List<User> users = List.of(new User("small"), new User("big"));
        return HttpResponse.ok(users);
    }
}

