# Clean Architecture - Kafka Messaging Implementation

## Tổng quan kiến trúc

Code Kafka đã được refactor theo chuẩn Clean Architecture với các layer rõ ràng:

```
┌─────────────────────────────────────────────────────────┐
│              Infrastructure Layer (Adapters)             │
│  - KafkaListener (PaymentCompletedListener)             │
│  - KafkaPublisher (OrderDecisionPublisher)              │
│  - KafkaConfig                                          │
│  - MessagingMapper                                      │
└─────────────────────────────────────────────────────────┘
                            ↓ ↑
┌─────────────────────────────────────────────────────────┐
│              Application Layer (Use Cases)               │
│  - Ports (Interfaces):                                  │
│    * Input: RestaurantApprovalRequestMessageListener    │
│    * Output: RestaurantApprovalMessagePublisher         │
│  - Handlers:                                            │
│    * RestaurantApprovalRequestMessageHandler            │
│    * RestaurantApprovalService                          │
└─────────────────────────────────────────────────────────┘
                            ↓ ↑
┌─────────────────────────────────────────────────────────┐
│                   Domain Layer                           │
│  - Entities: Restaurant, RestaurantApproval             │
│  - Value Objects: OrderId, RestaurantId                 │
│  - Domain Services: RestaurantDomainService             │
└─────────────────────────────────────────────────────────┘
```

## Các thành phần chính

### 1. Domain Layer (restaurant-domain-core)
**Pure business logic, không phụ thuộc vào framework**

- `RestaurantDomainService`: Chứa business rules validation
- `Restaurant`, `RestaurantApproval`: Domain entities
- `OrderId`, `RestaurantId`: Value objects

### 2. Application Layer (restaurant-application-service)

#### Input Ports (Use Cases)
- `RestaurantApprovalUseCase`: Interface cho business logic chính
- `RestaurantApprovalRequestMessageListener`: Interface cho message handling

#### Output Ports
- `RestaurantApprovalMessagePublisher`: Interface để publish messages
- `RestaurantRepository`, `RestaurantApprovalRepository`: Interfaces cho data access

#### Use Case Implementations
- `RestaurantApprovalService`: Core business logic
- `RestaurantApprovalRequestMessageHandler`: Message orchestration logic

### 3. Infrastructure Layer (restaurant-messaging)

#### Adapters (Implementations của Output Ports)
- `OrderDecisionPublisher`: Kafka implementation của `RestaurantApprovalMessagePublisher`
- `PaymentCompletedListener`: Kafka listener adapter
- `RestaurantMessagingMapper`: Convert giữa Kafka events và application DTOs

#### Configuration
- `KafkaConfig`: Kafka producer/consumer configuration

## Luồng xử lý

### Incoming Message Flow (Nhận message từ Kafka)
```
1. PaymentCompletedListener (Infrastructure)
   ↓ Nhận Kafka event
2. RestaurantMessagingMapper
   ↓ Convert event → ValidateOrderCommand
3. RestaurantApprovalRequestMessageHandler (Application)
   ↓ Orchestrate use case
4. RestaurantApprovalService (Application)
   ↓ Execute business logic
5. RestaurantDomainService (Domain)
   ↓ Apply business rules
6. RestaurantApprovalMessagePublisher (Output Port)
   ↓ Interface call
7. OrderDecisionPublisher (Infrastructure)
   ↓ Publish to Kafka
```

### Outgoing Message Flow (Gửi message tới Kafka)
```
1. Application Layer gọi RestaurantApprovalMessagePublisher interface
2. OrderDecisionPublisher (adapter) implement interface
3. Kafka publish event (OrderApprovedEvent/OrderRejectedEvent)
```

## Nguyên tắc Clean Architecture được áp dụng

### 1. Dependency Rule
- Dependencies chỉ trỏ vào trong (Infrastructure → Application → Domain)
- Domain layer không phụ thuộc vào bất kỳ layer nào
- Application layer chỉ phụ thuộc vào Domain
- Infrastructure phụ thuộc vào Application (thông qua interfaces)

### 2. Ports & Adapters Pattern
- **Input Ports**: Interfaces define use cases (RestaurantApprovalRequestMessageListener)
- **Output Ports**: Interfaces cho external systems (RestaurantApprovalMessagePublisher)
- **Adapters**: Concrete implementations (OrderDecisionPublisher, PaymentCompletedListener)

### 3. Separation of Concerns
- **Domain**: Business rules thuần túy
- **Application**: Use case orchestration, transaction management
- **Infrastructure**: Kafka, database, external integrations

### 4. Testability
- Domain logic có thể test độc lập
- Application services có thể test với mock ports
- Infrastructure adapters có thể test riêng

## Lợi ích

1. **Độc lập với Frameworks**: Domain không phụ thuộc Spring, Kafka
2. **Testability**: Dễ dàng test với mocks/stubs
3. **Flexibility**: Dễ thay đổi Kafka sang RabbitMQ, SNS/SQS...
4. **Maintainability**: Code rõ ràng, dễ bảo trì
5. **Business Logic Protection**: Domain logic được bảo vệ khỏi technical details

## Ví dụ sử dụng

### Test Application Layer (với mock)
```java
@Test
void shouldValidateAndPublishApproval() {
    // Mock output ports
    var mockPublisher = mock(RestaurantApprovalMessagePublisher.class);
    var mockUseCase = mock(RestaurantApprovalUseCase.class);
    
    // Test message handler
    var handler = new RestaurantApprovalRequestMessageHandler(
        mockUseCase, mockPublisher
    );
    
    // Execute
    handler.validateOrderForApproval(command);
    
    // Verify
    verify(mockPublisher).publishOrderApproved(any(), any());
}
```

### Test Domain Layer (pure logic)
```java
@Test
void shouldRejectWhenRestaurantInactive() {
    var domainService = new RestaurantDomainService();
    var inactiveRestaurant = createInactiveRestaurant();
    
    var approval = domainService.validateAndApprove(
        inactiveRestaurant, orderId, price, true
    );
    
    assertEquals(ApprovalStatus.REJECTED, approval.getStatus());
    assertTrue(approval.getFailureMessages().contains("RESTAURANT_INACTIVE"));
}
```

## Migration từ code cũ

### Trước (Tightly Coupled)
```java
@KafkaListener(...)
public void onPaymentCompleted(Event event) {
    // Business logic trộn lẫn với Kafka code
    // Khó test, phụ thuộc vào Kafka
}
```

### Sau (Clean Architecture)
```java
@KafkaListener(...)
public void onPaymentCompleted(Event event) {
    var command = mapper.toCommand(event);
    messageHandler.validateOrderForApproval(command);
    // Kafka chỉ là adapter, business logic ở Application layer
}
```

## Cấu trúc thư mục

```
restaurant-domain/
├── restaurant-domain-core/          # Domain Layer
│   └── domain/
│       ├── entity/
│       ├── valueobject/
│       ├── service/
│       └── config/
│
└── restaurant-application-service/  # Application Layer
    └── application/
        ├── ports/
        │   ├── input/
        │   │   ├── service/         # Use case interfaces
        │   │   └── message/         # Message listener interfaces
        │   └── output/
        │       ├── repository/      # Repository interfaces
        │       └── message/         # Message publisher interfaces
        ├── handler/                 # Use case implementations
        └── dtos/

restaurant-messaging/                # Infrastructure Layer
└── messaging/
    ├── listener/                    # Kafka listeners (adapters)
    ├── publisher/                   # Kafka publishers (adapters)
    ├── mapper/                      # Event ↔ DTO mappers
    ├── event/                       # Kafka event models
    └── config/                      # Kafka configuration
```

