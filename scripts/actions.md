## Script actions

To launch in Kibana console ([Kibana Console](http://localhost:5601/app/dev_tools#/console))

### Restore catalog index to an initial state

- Remove indexes:
  ```
  DELETE /catalog
  
  DELETE /book_drafts
  
  DELETE /retrieval_tasks
  
  ```

- Catalog index creation:
  ```
  PUT /catalog
  <catalog-index.json>
  
  PUT /book_drafts
  <book-drafts-index.json>
  
  PUT /retrieval_tasks
  <retrieval-tasks-index.json>
  ```
    - Guide ES:
      ```shell
      curl -X PUT "http://localhost:9200/catalog" -H "Content-Type: application/json" --data-binary @catalog-mappings.json
      ```

- Fill indexes with data:
  ```
  POST /catalog/_bulk
  <catalog-data.txt>
  ```
    - Guide ES:
      ```shell
      curl -X POST "http://localhost:9200/catalog/_bulk" -H 'Content-Type: application/json' --data-binary @catalog-data.txt
      ```