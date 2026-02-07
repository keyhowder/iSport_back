package com.isport.model;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.stream.Collectors;

public class BaseModel implements Serializable {
    private static final long serialVersionUID = 9876543210L;

    @Override
    public String toString() {
        Field[] fields = this.getClass().getDeclaredFields();
        String fieldValues = Arrays.stream(fields)
            .map(field -> {
                try {
                    field.setAccessible(true);
                    return field.getName() + "=" + field.get(this);
                } catch (IllegalAccessException e) {
                    return field.getName() + "=ERROR";
                }
            })
            .collect(Collectors.joining(", "));
        return this.getClass().getSimpleName() + "{" + fieldValues + "}";
    }
}