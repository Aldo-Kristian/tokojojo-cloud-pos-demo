# UAS deployment override (aldokristian.dpdns.org)

This directory adapts the upstream `infra/README.md` runbook to the UAS topology.
The upstream runbook (Cloudflare Tunnel, Caddy, GHCR images, `hasino.dev`) remains
untouched as the group reference; this override is what the UAS deployment uses.

## Differences from the upstream runbook

| Upstream runbook | UAS deployment (this directory) |
| --- | --- |
| Cloudflare Tunnel + Caddy + `tokojojo-demo.hasino.dev` | Cloudflare proxy -> A record -> Elastic IP -> host nginx (TLS) -> API on `127.0.0.1:3000` |
| TLS ends at Cloudflare (tunnel) | Edge: Cloudflare Universal SSL; origin: Let's Encrypt via DNS-01; SSL/TLS mode Full (strict) |
| Hostnames not tied to a static IP | `tokojojo.` (web + `/graphql`), `panel.` (Cockpit via nginx), `ssh.` (DNS-only to EIP) |
| No host ports | Only `127.0.0.1:3000` is published for nginx; PostgreSQL has no host port |
| Caddy container serves web | Built web bundle is served by host nginx; only API + PostgreSQL run in rootless Podman |
| 4 Podman secrets (includes tunnel token) | 3 Podman secrets: `postgres_password`, `password_pepper`, `paseto_active_private_key` |
| Seed with `SEED_ALLOW=1` only | Production seed also requires an explicit `SEED_PASSWORD` (>=12 chars, not the development default) |
| CORS empty | `CORS_ORIGINS=https://tokojojo.aldokristian.dpdns.org` (explicit allowlist; same-origin also accepted) |
| GHCR images | Build `localhost/tokojojo-api:uas` from `origin/main` + `deploy/uas` fixes; or publish fork images |

## Files

- `compose.yaml` - API + PostgreSQL, rootless Podman, external secrets, API bound to `127.0.0.1`.
- `env.production.example` - non-secret runtime values; copy to `/opt/tokojojo/.env` (mode 600) and replace placeholders.

## First start (as the rootless service user)

```bash
# from the repository root, build the API image
podman build -t localhost/tokojojo-api:uas -f apps/api/Dockerfile .

# create the three Podman secrets from root-only files (never commit or log values)
podman secret create postgres_password /root/secrets/postgres_password
podman secret create password_pepper /root/secrets/password_pepper
podman secret create paseto_active_private_key /root/secrets/paseto_active_private_key

cd infra/uas
cp env.production.example .env   # edit non-secret values, PASETO_ACTIVE_PUBLIC_KEY, chmod 600
podman-compose --env-file .env -f compose.yaml up -d postgres
podman-compose --env-file .env -f compose.yaml run --rm api pnpm --filter @tokojojo/api db:migrate
podman-compose --env-file .env -f compose.yaml up -d
```

For the one-off seed, keep `SEED_ALLOW=1` and `SEED_PASSWORD` out of argv/logs:
write a temporary root-only env file (mode 600) with `DATABASE_URL`,
`PASSWORD_PEPPER`, `SEED_ALLOW=1`, and `SEED_PASSWORD`, then run:

```bash
api_container="$(podman ps --filter name=api --format '{{.Names}}' | head -1)"
podman exec --env-file /root/secrets/seed.env "$api_container" \
  pnpm --filter @tokojojo/api db:seed
shred -u /root/secrets/seed.env
```

Rotate the seeded accounts and create a restricted demo account immediately;
never use the development seed password in this deployment.
