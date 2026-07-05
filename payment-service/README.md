# payment-service + Ambassador (Kubernetes)

Exemplo mínimo do padrão **Ambassador** (do livro *Designing Distributed
Systems*, de Brendan Burns) aplicado a um serviço de pagamento em
Micronaut/Java.

## A ideia

Um Pod do Kubernetes com **dois containers**, compartilhando a mesma rede
(o mesmo `localhost`):

- `payment-service`: a aplicação Java/Micronaut. Só sabe fazer POST para
  `http://localhost:9000/authorize`. Não sabe (nem precisa saber) onde
  fica o gateway de pagamento de verdade.
- `gateway-ambassador`: um proxy nginx que recebe essa chamada em
  `localhost:9000` e a repassa para o gateway real (aqui, para fins de
  demonstração, para `httpbin.org`, que simplesmente ecoa o payload
  recebido).

Trocar de gateway, adicionar TLS, retries, circuit breaker, etc. vira
**mudança de configuração do ambassador**, sem tocar no código Java nem
rebuildar a aplicação.

```
┌─────────────── Pod ───────────────┐
│  payment-service   gateway-       │
│  (porta 8080)  ->  ambassador     │
│                     (porta 9000)  │──▶ gateway real (ou mock)
└────────────────────────────────────┘
```

## Pré-requisitos

- Docker (você já tem)
- `kubectl`
- Um cluster local: `kind` ou `minikube` (ou o Kubernetes embutido no
  Docker Desktop)

## Passo a passo

### 1. Build das imagens

```bash
cd payment-service
docker build -t payment-service:local .
cd ../ambassador
docker build -t payment-ambassador:local .
cd ..
```

### 2. Suba um cluster local (se ainda não tiver um)

Com `kind`:
```bash
kind create cluster --name payments-demo
```

Com `minikube`:
```bash
minikube start
```

### 3. Coloque as imagens dentro do cluster

Imagens locais do Docker não são visíveis pelo cluster automaticamente
(diferente de rodar `docker run` direto). Você precisa "carregá-las":

Com `kind`:
```bash
kind load docker-image payment-service:local --name payments-demo
kind load docker-image payment-ambassador:local --name payments-demo
```

Com `minikube`:
```bash
minikube image load payment-service:local
minikube image load payment-ambassador:local
```

### 4. Aplique os manifests

```bash
kubectl apply -f k8s/configmap-ambassador.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
```

### 5. Acompanhe o Pod subir

```bash
kubectl get pods -w
```

Você vai ver `1/2` containers prontos e depois `2/2` — os dois
containers do mesmo Pod (`payment-service` e `gateway-ambassador`).

Se algo não ficar `Running`, veja os logs de cada container
separadamente:
```bash
kubectl logs deploy/payment-service -c payment-service
kubectl logs deploy/payment-service -c gateway-ambassador
```

### 6. Acesse o serviço

Sem Ingress configurado, a forma mais simples é `port-forward`:

```bash
kubectl port-forward svc/payment-service 8080:80
```

Em outro terminal, teste:

```bash
curl -X POST http://localhost:8080/payments \
  -H "Content-Type: application/json" \
  -d '{"amount": 150.00, "currency": "BRL", "description": "pedido 123"}'
```

Resposta esperada (status `APPROVED`, pois o mock sempre responde 200):

```json
{
  "id": "...",
  "amount": 150.0,
  "currency": "BRL",
  "description": "pedido 123",
  "status": "APPROVED",
  "createdAt": "..."
}
```

Listar pagamentos:
```bash
curl http://localhost:8080/payments
```

### 7. Limpar

```bash
kubectl delete -f k8s/
kind delete cluster --name payments-demo   # ou: minikube delete
```

## Próximos passos sugeridos

- Trocar o nginx por um ambassador mais sofisticado (ex.: Envoy) com
  circuit breaker de verdade.
- Editar só o `ConfigMap` para apontar para outro gateway e rodar
  `kubectl rollout restart deploy/payment-service` — sem rebuild da
  aplicação.
- Adicionar `resources.requests/limits` nos containers.
- Trocar o armazenamento em memória do `PaymentService` por um banco
  de verdade.
