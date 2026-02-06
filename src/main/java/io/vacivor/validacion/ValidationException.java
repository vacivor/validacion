package io.vacivor.validacion;

import java.util.Collections;
import java.util.List;

public class ValidationException extends RuntimeException {

  private final List<ValidationError> errors;

  public ValidationException(List<ValidationError> errors) {
    super(buildMessage(errors));
    this.errors = Collections.unmodifiableList(errors);
  }

  public List<ValidationError> getErrors() {
    return errors;
  }

  private static String buildMessage(List<ValidationError> errors) {
    if (errors == null || errors.isEmpty()) {
      return "Validation failed";
    }
    StringBuilder sb = new StringBuilder("Validation failed: ");
    for (int i = 0; i < errors.size(); i++) {
      if (i > 0) {
        sb.append("; ");
      }
      sb.append(errors.get(i).toString());
    }
    return sb.toString();
  }
}
