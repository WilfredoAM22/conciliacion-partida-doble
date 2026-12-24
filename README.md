# double-entry-ledger-service

Servicio central de contabilidad (Libro Mayor) del ecosistema de pagos. Su única responsabilidad es consumir eventos de pagos ingresados (`motor-conciliacion-pagos`) y traducirlos en asientos contables inmutables bajo el principio de partida doble, garantizando consistencia financiera estricta y trazabilidad de auditoría.

## Arquitectura y Decisiones Técnicas

El servicio implementa **Arquitectura Hexagonal (Ports & Adapters)** para aislar las invariantes matemáticas y contables del dominio respecto a la infraestructura de mensajería (Kafka) y persistencia (PostgreSQL).

```text
src/main/java/com/madebywilfredo/ledger/
├── domain/
│   ├── model/           # JournalEntry, LedgerLine, Money, AccountId (inmutables)
│   ├── exception/       # UnbalancedJournalEntryException, DuplicateEventException
│   └── port/out/        # LedgerRepository, EventPublisher, ProcessedEventRepository
├── application/
│   ├── port/in/         # RecordPaymentEntryUseCase
│   └── service/         # Orquestación transaccional e idempotencia
└── infrastructure/
    └── adapter/
        ├── in/kafka/    # Listener del tópico payments.created
        └── out/
            ├── kafka/   # Publicador del tópico ledger.posted
            └── persistence/ # Entidades JPA append-only, mappers y repositorios
