package io.vacivor.validacion;

public final class V {

  private V() {
  }

  public static <T> Validator<T> on(T target) {
    return new Validator<>(target);
  }
}
