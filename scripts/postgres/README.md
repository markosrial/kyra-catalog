# PostgreSQL Scripts

This directory contains the SQL scripts required to initialize the PostgreSQL database.

---

## Prerequisites

Create an empty database before executing the scripts.

Example:

```sql
CREATE DATABASE kyra;
```

---

## Create database schema

Execute the following script:

```sql
\i create-tables.sql
```

Or using `psql`:

```bash
psql -U postgres -d kyra -f create-tables.sql
```

---

## Load sample data (Optional)

A sample dataset is provided to populate the database with reading trackers for development and testing purposes.

Execute:

```sql
\i trackers-sample-data.sql
```

Or using `psql`:

```bash
psql -U postgres -d kyra -f trackers-sample-data.sql
```

> **Note**
>
> The sample data uses a placeholder username. Before using the application, update it to the Keycloak username assigned to your user.


### Update sample username

Replace the placeholder username with your own Keycloak username.

Example:

```sql
UPDATE trackers
SET username = '<your-keycloak-username>'
WHERE username = 'mock-user1';
```

---

## Database schema

The script creates the following tables:

| Table | Description |
|-------|-------------|
| `retrieval_tasks` | Stores catalog retrieval jobs and their execution status. |
| `trackers` | Stores users' reading trackers. |
| `tracker_status_event` | Stores the history of status changes for each tracker. |
| `fav_chapters` | Stores the favorite chapters associated with a tracker. |

---

## Indexes

The script also creates indexes to improve query performance for:

- Retrieval task status
- Retrieval task creation date
- Tracker user and status
- Tracker status history

---

## Constraints

The schema defines the following constraints:

- Primary keys for all entities.
- Foreign keys with `ON DELETE CASCADE` for tracker-related tables.
- Unique tracker per user and book.
- Unique sequence number for tracker status events.