# Architecture

## Product split

Two products share one payments platform but **must not** share one mobile UI:

1. **Renter Android app** (this repository) — pay utilities for *your* unit only.
2. **Owner portal** (separate repo / web app) — manage properties, link utility accounts, view all tenants, disbursements.

Renters must never navigate to owner routes, even by deep link. Enforce separation at:

- **App packaging** — different `applicationId` / bundle IDs.
- **API hostname** — e.g. `tenant-api.example.com` vs `owner-api.example.com`.
- **Authorization** — JWT `role` claim; middleware denies cross-role access.
- **OAuth clients** — separate client IDs for renter vs owner apps.

## Tenant API contract (v1)

All paths are prefixed with `/tenant/v1/`.

| Method | Path | Description |
|--------|------|-------------|
| POST | `/auth/login` | Returns renter JWT + profile |
| GET | `/utilities` | Utilities linked to the renter's lease |
| GET | `/utilities/{accountId}/bills` | Bills for one account |
| POST | `/payments` | Pay a bill |
| GET | `/payments/history` | Renter's payment history |

### Headers

- `Authorization: Bearer <token>`
- `X-Client-App: renter-android`
- `X-Api-Version: 1`

### Login body

```json
{
  "email": "renter@example.com",
  "password": "***",
  "lease_code": "LEASE-4B-2026"
}
```

### Authorization rules

- Token must include `role: "renter"` and `lease_id` (or list of allowed lease IDs).
- `GET /utilities` returns only accounts attached to that lease.
- `POST /payments` validates `bill_id` belongs to the same lease before charging.
- Owner endpoints (`/owner/v1/*`) return **404** or **403** for renter tokens (do not leak that owner UI exists).

## Payments

Integrate a PCI-compliant provider (Stripe, Adyen, etc.) on the **backend**. The Android app should receive a payment intent or hosted checkout URL, not store card numbers in MVP.

## Future work

- Push notifications for due bills
- Autopay per utility
- Plaid or utility-aggregator APIs for live balances
- Biometric unlock for returning sessions
