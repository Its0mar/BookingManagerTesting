# Software Testing Semester Project Report — Milestone 1

## Cover Information

- **Course:** Software Testing (2010031410)
- **Milestone:** Milestone 2
- **Student names and IDs:** 
  - [Omar Jadallah / 2332725 / Its0mar]
  - [Sanad Silmi / 2332711 / silmisanad-jpg]
  - [Loiy Malaeb / 2434236 / loaymalaeb]
- **Repository URL:** https://github.com/Its0mar/BookingManagerTesting
- **Final commit hash:** `2e07773`

---

## 1. System and Test Scope

The system under test is an in-memory **Ticket Booking System** focused purely on domain logic and test quality.

### Implemented Scope
- **`BookingRequest`**: Validates input boundaries (non-blank IDs, 1–5 tickets, positive price) and computes total cost (`ticketQuantity * pricePerTicketInCents`).
- **`BookingManager`**: Coordinates four core workflows:
  - **M1-US1 (Success)**: Verifies availability, processes payment, persists booking, sends confirmation, and returns the transaction ID.
  - **M1-US2 (Invalid Request)**: Rejects invalid inputs early by throwing `IllegalArgumentException` with zero external calls.
  - **M1-US3 (Sold Out)**: Halts immediately if an event is sold out without charging or saving.
  - **M1-US4 (Payment Failure)**: Handles payment declines safely without saving or notifying.
- **Test Doubles**: All collaborators (`IEventRepository`, `IPaymentGateway`, `INotificationService`) are mocked using Mockito.
- **`CustomerType`**: Defines three customer categories: NEW, REGULAR, and PREMIUM.
- **`BookingRequest`**: Extended with customer type, total orders in the last year, and newsletter subscription status.
- **`DiscountCalculator`**: Calculates discounts based on business rules, validates invalid and infeasible inputs, and enforces the maximum discount of 15%.
- **`BookingManager`**: Integrates the discount calculation into the existing booking workflow and passes the final discounted amount to the payment gateway.
- **Input Space Partitioning (ISP)**: Defines complete and disjoint blocks for the three discount input characteristics.
- **Pair-Wise Coverage (PWC)**: Covers all 15 feasible pairs using six test cases.

### Intentionally Excluded Scope
- No GUI, web frontend, databases, REST APIs, or real third-party integrations (Stripe, SMTP).

---

## 2. Milestone 1: Design and Testability

### Design Overview
The system follows the **Single Responsibility** and **Dependency Inversion** principles. `BookingManager` acts strictly as a policy orchestrator and depends solely on three abstract interfaces:
- `IEventRepository`: Availability checks and persistence.
- `IPaymentGateway`: Financial transaction processing.
- `INotificationService`: Confirmation messaging.

### Dependency Injection and Testability
1. **Controllability**: Constructor Dependency Injection (DI) allows tests to substitute real systems with stubs and mocks, enabling effortless simulation of hard-to-reach edge cases (e.g., payment exceptions, sold-out events).
2. **Observability**: Key collaborator methods (`saveBooking`, `sendConfirmation`) return `void`. Constructor DI introduces an architectural seam, allowing Mockito to verify method invocations, execution order (`InOrder`), and inspect internal arguments using `ArgumentCaptor`.
3. **Trade-off**: Constructor DI requires callers to supply dependencies (slightly relaxing encapsulation), but achieves full component decoupling, modularity, and isolated unit testability.


## 3. Milestone 1: TDD Evidence

The development strictly followed the **Red–Green–Refactor** cycle for two core behaviors:

### Behavior 1: Invalid Request Validation (M1-US2)
* **Red (`612cd72`):** Added a `@ParameterizedTest` covering 12 invalid input cases (null/blank IDs, quantity outside 1–5, price $\le 0$). It failed because the stubbed `processBooking()` did not throw `IllegalArgumentException`.
* **Green (`cabe416`):** Added minimal validation logic (`if (!request.isValid()) throw ...`), satisfying all test cases immediately.
* **Refactor (`ba29af3`):** Extracted validation into a private `validateRequest()` helper method with clear, rule-specific exception messages while keeping tests green.

---

### Behavior 2: Successful Booking Workflow (M1-US1)
* **Red (`452cdfd`):** Added a workflow test asserting sequential execution (`isSoldOut` $\to$ `processPayment` $\to$ `saveBooking` $\to$ `sendConfirmation`). It failed because the method returned `null`.
* **Green (`aa1278d`):** Implemented minimal sequential orchestration across collaborators and returned `BookingResult.success(transactionId)`.
* **Refactor (`ceb6db6`):** Extracted `createBookingRecord()` to separate entity creation from workflow logic, and enhanced the test using Mockito's `ArgumentCaptor<Booking>` to verify persisted entity fields.

## 4. Limitation of Mocking

Mocks only test our assumptions about external dependencies rather than real third-party behavior. If the actual collaborator changes its return format, timing, or throws unhandled runtime exceptions, mocked unit tests will still pass ("false confidence") while the production system fails.

## Milestone 2 – Model-Driven Test Design

### DiscountCalculator and Booking Workflow

The system was extended by introducing a `DiscountCalculator` and adding three new attributes to `BookingRequest`: customer type, total orders in the last year, and newsletter subscription status.

The `BookingManager` uses the `DiscountCalculator` to determine the customer's discount percentage before processing the payment.

The final payment amount is calculated as follows:

- Subtotal = Ticket quantity × Price per ticket
- Discount amount = (Subtotal × Discount percentage) / 100
- Final amount = Subtotal − Discount amount

Integer division is used to discard fractional cents. The final discounted amount is passed to the payment gateway while preserving the original booking workflow.

### Milestone 2: Input Space Model

Three characteristics were identified based on the inputs of the `DiscountCalculator`.

| Characteristic | Block | Description | Validity |
|---|---|---|---|
| Customer Type | C1 | NEW | Valid |
| Customer Type | C2 | REGULAR | Valid |
| Customer Type | C3 | PREMIUM | Valid |
| Customer Type | C4 | Null | Invalid |
| Order Count | O1 | Less than 0 | Invalid |
| Order Count | O2 | 0–9 | Valid |
| Order Count | O3 | 10 or more | Valid |
| Newsletter Subscription | N1 | True | Valid |
| Newsletter Subscription | N2 | False | Valid |

The partitions are **disjoint** because no input value belongs to more than one block within the same characteristic. They are **complete** because every possible input value belongs to one of the defined blocks.

### 6. Constraints and Infeasible Combinations

The following constraints were identified:

- Customer type must not be null.
- The order count must not be negative.
- A NEW customer cannot have 10 or more previous orders.

The combination of C1 and O3 is infeasible according to the business rules, regardless of newsletter subscription status.

Invalid and infeasible combinations were excluded from the valid pairwise model and tested separately using focused tests that verify an `IllegalArgumentException` is thrown.

| Test | Customer Type | Order Count | Newsletter | Expected Result |
|---|---|---:|---|---|
| I1 | Null | 5 | False | IllegalArgumentException |
| I2 | REGULAR | -1 | False | IllegalArgumentException |
| I3 | NEW | 10 | True | IllegalArgumentException |

### 7. Pair-Wise Test Set
After excluding invalid blocks and infeasible combinations, the following test cases were selected:

| Test | Customer Type | Order Count | Newsletter | Expected Discount |
|---|---|---:|---|---:|
| T1 | NEW | 5 | True | 7% |
| T2 | NEW | 5 | False | 5% |
| T3 | REGULAR | 5 | True | 10% |
| T4 | REGULAR | 10 | False | 13% |
| T5 | PREMIUM | 10 | True | 15% |
| T6 | PREMIUM | 5 | False | 10% |

Test T5 also verifies the maximum discount cap. The calculated discount before applying the cap is 17%, which must be reduced to 15%.

All six test cases were implemented using a JUnit 5 parameterized test with `@CsvSource`.

#### Coverage Justification

| Characteristic Pair | Feasible Pairs | Covered Pairs |
|---|---:|---:|
| Customer Type × Order Count | 5 | 5 |
| Customer Type × Newsletter | 6 | 6 |
| Order Count × Newsletter | 4 | 4 |
| Total | 15 | 15 |


### 8. Limitation of Pair-Wise Testing

Although pairwise testing reduces the number of test cases, it does not guarantee that all defects will be detected.

Some defects may occur only when three characteristics interact simultaneously. Pairwise testing does not guarantee coverage of these combinations.

Additionally, selecting one representative value from each block may miss boundary-related defects. For example, testing five orders as a representative of the 0–9 block does not guarantee correct behavior at zero or nine orders.

Therefore, complementary focused tests were used to verify invalid inputs, infeasible combinations, and the discount cap. A focused BookingManager test was also implemented to verify that the correct discounted payment amount is passed to the payment gateway.

## 9. Team Contribution Matrix

| Student name and ID | Main responsibilities | Key files or report sections | Representative commit hashes | Contribution confirmed by team |
|---|---|---|---|---|
| Omar Jadallah / 2332725 | Architecture design, interfaces, M1-US2 TDD cycle, ISP model, constraints analysis, pairwise test design, and final report | System architecture, ISP and PWC sections, project documentation | `8a13cbf`, `612cd72`, `cabe416`, `ba29af3` | Yes |
| Loiy Malaeb / 2434236 | M1-US1 TDD cycle, Mockito verification, discount integration, regression test updates, and discounted payment verification | `BookingManager.java`, `BookingRequest.java`, `BookingManagerTest.java`, `BookingFactory.java` | `452cdfd`, `aa1278d`, `ceb6db6`, `53240f5` | Yes |
| Sanad Silmi / 2332711 | M1-US3 and M1-US4, discount calculator implementation, parameterized pairwise tests, and invalid-input tests | `BookingManagerTest.java`, `DiscountCalculator.java`, `DiscountCalculatorTest.java`, `CustomerType.java` | `9928f7c`, `27e9664`, `eafb902` | Yes |

## Appendix A: AI Use Log

| Date | Tool | Purpose and prompt summary | Files or sections affected | How the output was checked | Decision |
|---|---|---|---|---|---|
| 2026-11-22 | Antigravity AI | Reviewed project specification to clarify Milestone 1 requirements, scope boundaries, and grading rubric | `PROJECT_SPECIFICATION.md`, Report Sec 1 | Checked the specification on Moodle again | Accepted |
| 2026-11-22 | Antigravity AI | Assisted in designing the system architecture, domain models, and constructor dependency injection | `BookingManager.java`, service interfaces | Understanding the suggested design and comparing it of what is required | Accepted |
| 2026-11-28 | ChatGPT | Checked correctness of test and production code | `BookingManagerTest.java`, `BookingManager.java` | Tested | Modified & Accepted |
| 2026-11-28 | ChatGPT | Assisted in resolving environment configuration and Git remote/repository setup issues | Git configuration, `pom.xml`, build setup | Tested and worked | Accepted |

AI helped us format this document.

### Student Confirmation
We confirm that all AI-assisted suggestions were reviewed, independently verified against project requirements, and that our team understands and takes full responsibility for all submitted code, tests, and documentation.
