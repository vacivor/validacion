package io.vacivor.validacion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class Validator<T> {

  private final T target;
  private final List<Rule<T, ?>> rules = new ArrayList<>();
  private boolean failFast = false;

  Validator(T target) {
    this.target = target;
  }

  public Validator<T> failFast() {
    this.failFast = true;
    return this;
  }

  public Validator<T> collectAll() {
    this.failFast = false;
    return this;
  }

  public boolean isFailFast() {
    return failFast;
  }

  public <R> RuleChain<T, R> rule(String field, Function<T, R> extractor) {
    Rule<T, R> rule = new Rule<>(field, extractor);
    rules.add(rule);
    return new RuleBuilder<>(this, rule);
  }

  public <R> RuleChain<T, R> field(String field, Function<T, R> extractor) {
    return rule(field, extractor);
  }

  public RuleChain<T, T> param(String name) {
    return rule(name, Function.identity());
  }

  public Validator<T> include(RuleSet<T> ruleSet) {
    ruleSet.apply(this);
    return this;
  }


  public ValidationResult validate() {
    List<ValidationError> errors = new ArrayList<>();
    for (Rule<T, ?> rule : rules) {
      List<ValidationError> ruleErrors = rule.evaluate(target, failFast);
      if (!ruleErrors.isEmpty()) {
        errors.addAll(ruleErrors);
        if (failFast) {
          break;
        }
      }
    }
    return new ValidationResult(errors);
  }

  public void validateAndThrow() {
    validate().throwIfInvalid();
  }
}
