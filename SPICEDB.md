# Local SpiceDB development

Spring Security continues to authenticate the in-memory demo accounts. The request authorization manager sends every route decision to SpiceDB; SpiceDB uses the authenticated username as the stable `user` subject ID.

## Start and initialize

Provide a development token in the shell. Keep it out of committed files:

```sh
export SPICEDB_TOKEN="$(openssl rand -hex 32)"
docker compose up -d spicedb postgres
./scripts/init-spicedb.sh
./gradlew --no-daemon bootRun
```

Use a fresh Gradle process so it inherits the exported token; an already-running Gradle daemon can retain its earlier environment. If you prefer the daemon, stop it with `./gradlew --stop` after setting the variables, then run `./gradlew bootRun`. The SpiceDB container uses its in-memory datastore, so schema and relationships are lost when that container is recreated. Run the initialization script after each fresh start. `SPICEDB_ENDPOINT` defaults to `http://localhost:8443`; set it when SpiceDB is hosted elsewhere. The application reads `SPICEDB_TOKEN` and `SPICEDB_ENDPOINT`. Permission requests use a one-second connect/read timeout and fail closed.

The checked-in schema at `src/main/resources/spicedb/schema.json` defines route access and role membership. The relationships file gives `dvega` organizer, speaker, and attendee role membership; `lenak` speaker membership; and `jordan` attendee membership. The extra organizer memberships preserve the existing Spring role hierarchy. The root landing page has its own public `route:home` relationship; other public routes use `route:public`. Both use the `user:*` subject wildcard. The authenticated-only group also accepts any authenticated username; anonymous requests to that group are rejected by Spring Security's authentication exception handling before the SpiceDB check.

The initialization script writes the schema and then touches the demo relationships, so it is safe to rerun. It verifies `user:dvega` can access both `route:organizer` and `route:home`, and exits with an error if either permission is missing. To reinitialize after a SpiceDB in-memory datastore is recreated, run `./scripts/init-spicedb.sh` again with the same `SPICEDB_TOKEN` and endpoint. Do not expose the development SpiceDB ports or development token outside a trusted local environment. A production deployment needs a persistent datastore, managed secret, and an intentional schema/relationship deployment process.
