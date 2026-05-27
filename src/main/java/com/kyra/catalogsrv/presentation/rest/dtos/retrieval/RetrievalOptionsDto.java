package com.kyra.catalogsrv.presentation.rest.dtos.retrieval;

import java.util.List;

public record RetrievalOptionsDto(List<String> pluginSources, List<String> hardcoverQueryTypes) {

}
