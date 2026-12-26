# Governance

OpenSV authenticates control-plane users with server sessions and authorises API access by role. Teams, environments, project permissions, and the audit log support shared use of the catalogue.

## Sign in and out

`POST /api/v1/auth/login` accepts email and password and sets the `OPENSVSESSION` cookie. The cookie is HTTP-only with `SameSite=Lax`.

`GET /api/v1/auth/me` returns the current user. `POST /api/v1/auth/logout` ends the session.

Unauthenticated API calls receive `401` with `{"detail":"Authentication required"}`. Insufficient role receives `403` with `{"detail":"Insufficient permission"}`.

The UI keeps every page behind the login gate.

## Roles

| Role | Access |
|---|---|
| `VIEWER` | Read catalogue, logs, analytics, scenarios, and specifications |
| `DEVELOPER` | Viewer access plus create, update, delete, start, stop, generate, and test |
| `ADMIN` | Developer access plus users, teams, and environment create/update/delete |

`GET /api/v1/**` is open to all three roles. Other `/api/v1/**` methods require `DEVELOPER` or `ADMIN`, except the admin-only user, team, and environment write routes.

The seeded local user is `ADMIN`.

## Users and teams

**Teams and Users** is an admin screen.

- Create a team by name
- Create a user with email, display name, password, and role

Passwords are stored as BCrypt hashes. New users default to `VIEWER` if no role is sent.

Team membership exists in the data model. The current Teams screen creates teams and users. Project ownership is recorded when a project is created.

## Project permissions

Admins and developers can grant a project role to an existing user:

```http
POST /api/v1/projects/{id}/permissions
Content-Type: application/json

{"email":"dev@example.com","roleName":"DEVELOPER"}
```

`GET /api/v1/projects/{id}/permissions` lists grants. The seeded Retail payments project grants `OWNER` to the local admin.

## Environments

Seeded environments:

- DEV
- SIT
- UAT
- PRE-PRODUCTION

Any signed-in role can list environments. Only `ADMIN` can create, update, or delete them. Codes are stored in uppercase.

A virtual service always belongs to one environment.

## Audit log

**Settings** shows the latest audit events. Catalogue and operations writes record actor, action, resource type, resource id, detail, and time. The API returns the latest 100 events from `GET /api/v1/audit`.

## Local development account

| Field | Value |
|---|---|
| Email | `local@opensv.dev` |
| Password | `opensv-local-dev` |
| Role | `ADMIN` |

Replace this password before any shared or production deployment. See [Security model](../concepts/security.md) and [SECURITY.md](../../SECURITY.md).
