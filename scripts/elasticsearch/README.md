# Elasticsearch Scripts

The following scripts can be executed from the **Kibana Dev Tools Console** or using the Elasticsearch REST API.

**Kibana Console (dev):**  
http://localhost:5601/app/dev_tools#/console

---

## Restore catalog indexes

This process recreates the Elasticsearch indexes and reloads the initial dataset.

### 1. Delete existing indexes

```http
DELETE /catalog

DELETE /book_drafts
```

---

### 2. Create the indexes

Execute the mappings from the corresponding files.

```http
PUT /catalog
<catalog-index.json>

PUT /book_drafts
<book-drafts-index.json>
```

#### Using cURL

```bash
curl -X PUT "http://localhost:9200/catalog" \
  -H "Content-Type: application/json" \
  --data-binary @catalog-index.json

curl -X PUT "http://localhost:9200/book_drafts" \
  -H "Content-Type: application/json" \
  --data-binary @book-drafts-index.json
```

---

### 3. Load the initial catalog data

```http
POST /catalog/_bulk
<catalog-sample-data.txt>
```

#### Using cURL

```bash
curl -X POST "http://localhost:9200/catalog/_bulk" \
  -H "Content-Type: application/json" \
  --data-binary @catalog-sample-data.txt
```

---

## Files

| File                      | Description |
|---------------------------|-------------|
| `catalog-index.json`      | Mapping and settings for the `catalog` index. |
| `book-drafts-index.json`  | Mapping and settings for the `book_drafts` index. |
| `catalog-sample-data.txt` | Initial dataset loaded into the `catalog` index using the Bulk API. |