# Supervisor service — section 2

The service owns an in-memory table of forks. Fork ids are zero-based and range from `0` to `supervisor.fork-count - 1` (default: `4`).

| Operation | Request | Result |
| --- | --- | --- |
| Check availability | `GET /api/forks/{forkId}/availability` | `200` with `forkId` and `available` |
| Take one fork | `POST /api/forks/{forkId}/take` with `{"philosopherId": 0}` | `204` if taken, `409` if already held |
| Release a fork | `DELETE /api/forks/{forkId}/holder/{philosopherId}` | `204` if released, `409` if the philosopher is not its owner |

Availability is only an observation; the take request makes the actual reservation. The supervisor manages each fork independently and does not decide whether a philosopher is allowed to eat or owns another fork.
