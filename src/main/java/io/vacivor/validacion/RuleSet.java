package io.vacivor.validacion;

@FunctionalInterface
public interface RuleSet<T> {

  void apply(Validator<T> validator);
}
