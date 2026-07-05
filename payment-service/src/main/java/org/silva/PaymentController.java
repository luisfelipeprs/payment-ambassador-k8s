package org.silva;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Post;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

@Controller("/payments")
@ExecuteOn(TaskExecutors.BLOCKING)
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Post
    public HttpResponse<Payment> create(@Valid @Body CreatePaymentRequest request) {
        Payment payment = paymentService.create(request);
        return HttpResponse.created(payment);
    }

    @Get("/{id}")
    public HttpResponse<Payment> get(UUID id) {
        return paymentService.find(id)
                .map(HttpResponse::ok)
                .orElseGet(HttpResponse::notFound);
    }

    @Get
    public List<Payment> list() {
        return paymentService.list();
    }
}
