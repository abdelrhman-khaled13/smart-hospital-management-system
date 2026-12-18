# CareFlow: patterns and failure scenarios

This note records how the implementation follows the team architecture and the advanced scenarios in the Programming II brief. The brief defines required behavior; the architecture plan assigns package ownership. P1 owns `AppContext`, `Main`, service implementations, service rules, the security proxy core, events, and the booking/queue patterns.

## Eight design patterns

| Pattern | Main implementation | Where it is used |
| --- | --- | --- |
| MVC | `UI.screen.*` and `UI.*` View/Panel/Presenter pairs | Swing panels forward actions to presenters; presenters call service interfaces and update views. |
| Factory | `domain.people.AccountFactory` | Creates user accounts from validated account fields and roles. |
| Adapter | `UI.patients.PatientTableAdapter` | Converts patient objects into rows consumed by the shared table component. |
| Facade | `workflow.VisitWorkflowFacade` | Completes a visit across consultation, prescription, appointment, and queue services. |
| Observer | `events.EventBus`, typed events, `events.ActivityLog` | Notifies dashboard/activity subscribers after committed business changes. |
| Proxy | `security.Secured*Service`, `AuthorizationGuard` | Checks the signed-in role before exposing service operations. |
| Chain of Responsibility | `service.rules.BookingRuleChain` and booking rules | Applies required-field, future-time, working-hours, and scheduling checks in sequence. |
| Strategy | `QueuePolicy`, `PriorityFifoPolicy`, `PureFifoPolicy` | Changes queue ordering policy without changing queue persistence or transitions. |

## Advanced scenarios

| Scenario | Handling in the project |
| --- | --- |
| Book for a missing patient or doctor | `AppointmentServiceImpl.book` checks both references and returns a `NOT_FOUND` result. |
| Book for an inactive patient or doctor | Booking returns an invalid-state result before writing the appointment. |
| Book outside working hours, in the past, or over an occupied slot | `BookingRuleChain` and the overlap check reject the request before persistence. |
| Cancel a completed appointment | `AppointmentServiceImpl.cancel` rejects the transition and leaves the appointment unchanged. |
| Dispense unavailable medication | `PharmacyServiceImpl.dispense` checks every requested item and stock amount before changing any row. |
| Invalid or excessive payment | Billing rejects non-positive amounts and payments above the remaining invoice balance. |
| Unauthorized operation | Secured proxies deny calls when the current role lacks the permission; navigation hides screens the role cannot view. |
| Invalid patient, consultation, medication, or invoice input | Services return a validation result with a direct message; the UI presenters show it to the user. |
| Data file is missing or unreadable | `Store` attempts the backup, quarantines damaged primary data, and exposes a startup recovery notice. |
| Save fails | `StorageException` reaches the presenter as a clear operation failure; `UnitOfWork` restores in-memory snapshots and attempts to restore already-written stores. |
| A multi-step visit fails partway through | `VisitWorkflowFacade` runs nested mutations in one `UnitOfWork`, batches events, and discards the events on rollback. |
| Stored row has invalid columns or values | Store codecs validate headers and field formats; invalid rows trigger backup recovery instead of being used as live records. |

## Visit completion sequence

1. Queue check-in moves the appointment to `CHECKED_IN` and persists a queue token.
2. Starting consultation moves the appointment to `IN_PROGRESS` and opens its patient summary.
3. The facade validates and saves consultation data, then creates any prescription.
4. It completes the appointment and closes the queue token in the same unit of work.
5. If any step fails, the store snapshots are restored and the event batch is discarded. On commit, the observer events are delivered.

## Java type usage

Parameterized Java type declarations and diamond operators were removed from the source tree to match the request. Collections now use raw declarations with explicit casts at boundaries; this keeps the build compatible but produces unchecked-operation warnings from `javac`.
