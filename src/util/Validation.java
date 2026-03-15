package util;

import exceptions.ValidationException;

@FunctionalInterface
public interface Validation<String> {
    void validateString(String value) throws ValidationException;
}
