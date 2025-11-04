# Order Service
**Microserviço de Pedidos com Spring Boot / JPA**

---

## Visão Geral

`order-service` é um **microserviço REST** para processamento de pedidos com integração assíncrona a dois sistemas externos:

- **Product A** → Calcula valores dos itens
- **Product B** → Recebe o pedido calculado
---

## Fluxo de Dados


- envia post dos pedidos
- pedido criado
- status = received
- calcula pedido
- produto A "simulado"
- status vira calculado
- envia para external b
- produto b calculado
- status: sent_to_b
- cliente faz get no api/orders/1
- busca o status (sent_to_b)

---

## Endpoints


| Método | URL | Descrição |
|-------|-----|----------|
| `POST` | `/api/orders` | Cria um pedido |
| `GET`  | `/api/orders/{id}` | Consulta pedido por ID |
| `POST` | `/api/orders/{id}/send-to-b` | Força envio ao Product B |

---

## Exemplo de Uso (Postman)

## Criar Pedido

```http
POST http://localhost:8080/api/orders
Content-Type: application/json

{
  "externalId": "PED123",
  "payload": "camisa, calça, tênis"
}
```
### Resposta

```http
{
  "id": 1,
  "externalId": "PED123",
  "status": "RECEIVED"
}
```

## Consulta

```http
GET http://localhost:8080/api/orders/1
```

### Resposta

```http
{
  "id": 1,
  "externalId": "PED123",
  "requestPayload": "camisa, calça, tênis",
  "calculatedPayload": "camisa:10,calça:20,tênis:30",
  "status": "SENT_TO_B",
  "totalProducts": 3
}
```

---

## Testes 

2 testes unitários passando:

- `processOrder()` → cria e dispara cálculo
- `preventDuplicateOrder()` → evita duplicidade
---

## Status do pedido

| Status       | Descrição               |
|--------------|-------------------------|
| `RECEIVED`   | Pedido recebido         |
| `CALCULATED` | Product A Calculado     |
| `SENT_TO_B`  | Enviado ao Product B    |
| `SENT_TO_B`  | Falha em qualquer etapa |

---


## Bruno Martins dos Santos
### Desenvolvedor de Software