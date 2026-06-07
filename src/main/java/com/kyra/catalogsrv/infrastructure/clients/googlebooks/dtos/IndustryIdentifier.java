package com.kyra.catalogsrv.infrastructure.clients.googlebooks.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IndustryIdentifier {

  public static final String ISBN_13_TYPE = "ISBN_13";

  private String type;

  private String identifier;

}
