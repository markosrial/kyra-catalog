package com.kyra.catalogsrv.core.domain.retrieval;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.kyra.catalogsrv.core.application.services.retrieval.BookSourceConstants;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(
        value = GoogleBooksSearchParams.class,
        name = BookSourceConstants.GOOGLE_PLUGIN
    ),
    @JsonSubTypes.Type(
        value = HardcoverSearchParams.class,
        name = BookSourceConstants.HARDCOVER_PLUGIN
    )
})
public interface PluginSearchParams {

}
