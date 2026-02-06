package io.vacivor.validacion;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ValidationResult {

  private final List<ValidationError> errors;

  ValidationResult(List<ValidationError> errors) {
    this.errors = errors == null ? Collections.emptyList() : errors;
  }

  public boolean isValid() {
    return errors.isEmpty();
  }

  public List<ValidationError> getErrors() {
    return Collections.unmodifiableList(errors);
  }

  public Map<String, List<ValidationError>> errorsByField() {
    Map<String, List<ValidationError>> grouped = new LinkedHashMap<>();
    for (ValidationError error : errors) {
      grouped.computeIfAbsent(error.getParam(), k -> new java.util.ArrayList<>()).add(error);
    }
    return grouped;
  }

  public void throwIfInvalid() {
    if (!isValid()) {
      throw new ValidationException(errors);
    }
  }
}
