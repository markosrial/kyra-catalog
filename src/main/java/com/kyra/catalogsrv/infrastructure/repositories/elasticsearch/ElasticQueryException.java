package com.kyra.catalogsrv.infrastructure.repositories.elasticsearch;

public class ElasticQueryException extends RuntimeException {

  public ElasticQueryException() {
    super();
  }

  public ElasticQueryException(Throwable cause) {
    super(cause);
  }

}
