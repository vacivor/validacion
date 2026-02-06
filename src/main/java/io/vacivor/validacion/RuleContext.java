package io.vacivor.validacion;

final class RuleContext<R> {

  private final String param;
  private final R value;

  RuleContext(String param, R value) {
    this.param = param;
    this.value = value;
  }

  String getParam() {
    return param;
  }

  R getValue() {
    return value;
  }
}
