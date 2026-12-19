# Database setup

1. Open pgAdmin, connect as `postgres`, open the Query Tool on the `postgres` database
   and run each statement on its own:

```sql
CREATE USER dorm WITH PASSWORD 'dorm';
CREATE DATABASE dorm OWNER dorm;
```

2. Register a new server connection that logs in as the `dorm` user
   (host `localhost`, port `5432`, maintenance database `dorm`, password `dorm`).
3. Open the Query Tool on the `dorm` database **as the `dorm` user**, paste the whole
   `schema.sql`, and press F5.

You should now see `buildings`, `rooms` and `students`, each with two rows.
