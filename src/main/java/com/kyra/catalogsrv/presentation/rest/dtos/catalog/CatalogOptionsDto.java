package com.kyra.catalogsrv.presentation.rest.dtos.catalog;

import java.util.List;

public record CatalogOptionsDto(List<String> genres, List<String> tropes) {

}