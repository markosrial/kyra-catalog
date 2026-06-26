package com.kyra.catalogsrv.presentation.rest.dtos.tracking;

import java.util.List;

public record TrackerOptionsDto(List<String> formats, List<BookReactionDto> reactions,
                                List<String> statuses) {
}