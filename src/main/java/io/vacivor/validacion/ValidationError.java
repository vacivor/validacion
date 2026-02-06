package io.vacivor.validacion;

public final class ValidationError {

  private final String param;
  private final String message;
  private final String code;

  public ValidationError(String param, String message) {
    this(param, message, "INVALID");
  }

  public ValidationError(String param, String message, String code) {
    this.param = param;
    this.message = message;
    this.code = code == null || code.trim().isEmpty() ? "INVALID" : code;
  }

  public String getParam() {
    return param;
  }

  public String getMessage() {
    return message;
  }

  public String getCode() {
    return code;
  }

  @Override
  public String toString() {
    return param + ": " + message;
  }
}
