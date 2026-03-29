package com.kyra.catalogsrv.model.exceptions;

import lombok.Getter;

@Getter
public abstract class InstancePropertyException extends InstanceException {

    private final String property;

    public InstancePropertyException(String name, String property, Object key) {
        super(name, key);
        this.property = property;
    }

}
