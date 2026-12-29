# Manual Testing Checklist

Use this checklist to verify the CLI application without modifying existing data or code. Remember that the CLI uses `InMemoryStore` and resets on exit.

## Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| Customer | `customer@rental.local` | `Password123!` |
| Manager | `manager@rental.local` | `Password123!` |
| Admin | `admin@rental.local` | `Password123!` |

## 1. Automated Domain Checks

- [ ] Compile sources with `javac --release 21` (or `mvn test`).
- [ ] Run `com.vehiclerental.DomainContractChecks` and confirm exit code `0`.

## 2. Customer Menu

- [ ] Sign in as `customer@rental.local`.
- [ ] Browse available vehicles (`V001` should be listed).
- [ ] Create a booking with a valid future pickup date and later return date.
- [ ] Confirm a booking ID is generated and the vehicle becomes unavailable.
- [ ] Verify invalid date ranges (return date before or equal to pickup date) are rejected.

## 3. Manager Menu

- [ ] Sign in as `manager@rental.local`.
- [ ] Process pickup for the `CONFIRMED` booking and confirm status changes to `ACTIVE`.
- [ ] Process return for the `ACTIVE` booking and confirm status changes to `COMPLETED` and the vehicle is released.

## 4. Admin Menu

- [ ] Sign in as `admin@rental.local`.
- [ ] Review booking and revenue summary reports.
- [ ] Check notifications recorded in the in-memory inbox.
