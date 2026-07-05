package org.silva;

import io.micronaut.http.HttpResponse;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
public class PaymentService {
    private static final Logger LOG = LoggerFactory.getLogger(PaymentService.class);

    private final GatewayClient gatewayClient;
    private final Map<UUID, Payment> payments = new ConcurrentHashMap<>();

    public PaymentService(GatewayClient gatewayClient) {
        this.gatewayClient = gatewayClient;
    }

    public Payment create(CreatePaymentRequest request) {
        UUID id = UUID.randomUUID();
        PaymentStatus status = authorize(request);

        Payment payment = new Payment(
                id,
                request.amount(),
                request.currency(),
                request.descricao(),
                status,
                Instant.now()
        );
        payments.put(id, payment);
        return payment;
    }

    public Optional<Payment> find(UUID id) {
        return Optional.ofNullable(payments.get(id));
    }

    public List<Payment> list() {
        return List.copyOf(payments.values());
    }

    private PaymentStatus authorize(CreatePaymentRequest request) {
        try {
            HttpResponse<String> response = gatewayClient.authorize(Map.of(
                    "amount", request.amount(),
                    "currency", request.currency()
            ));
            return response.getStatus().getCode() < 300
                    ? PaymentStatus.APROVADO
                    : PaymentStatus.DECLINADO;
        } catch (HttpClientResponseException e) {
            LOG.warn("Gateway recusou a autorização: {}", e.getMessage());
            return PaymentStatus.DECLINADO;
        } catch (Exception e) {
            LOG.error("Não foi possível alcançar o ambassador do gateway de pagamento", e);
            return PaymentStatus.ERRO;
        }
    }
}
