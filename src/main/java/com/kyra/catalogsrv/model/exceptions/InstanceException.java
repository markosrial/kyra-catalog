package com.kyra.catalogsrv.model.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public abstract class InstanceException extends Exception {

    private final String name;
    private final Object key;

}
