package com.kyra.catalogsrv.presentation.rest;

import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

public class AuthorizationMixin {

  public static final RequestPostProcessor ADMIN =
      SecurityMockMvcRequestPostProcessors.httpBasic("admin", "admin");


  public static final RequestPostProcessor USER =
      SecurityMockMvcRequestPostProcessors.httpBasic("user", "user");

}
