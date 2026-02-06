package io.vacivor.validacion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

final class Rule<T, R> {

  private final String field;
  private final Function<T, R> extractor;
  private final List<Check<R>> checks = new ArrayList<>();
  private boolean nullable = false;

  Rule(String field, Function<T, R> extractor) {
    this.field = field;
    this.extractor = extractor;
  }

  void setNullable(boolean nullable) {
    this.nullable = nullable;
  }

  boolean isNullable() {
    return nullable;
  }

  void addCheck(
      Predicate<R> predicate,
      Function<RuleContext<R>, String> messageSupplier,
      Function<RuleContext<R>, String> codeSupplier,
      Boolean skipOnNullOverride
  ) {
    checks.add(new Check<>(predicate, messageSupplier, codeSupplier, skipOnNullOverride));
  }

  void setLastMessageSupplier(Function<RuleContext<R>, String> messageSupplier) {
    if (checks.isEmpty()) {
      return;
    }
    checks.get(checks.size() - 1).messageSupplier = messageSupplier;
  }

  void setLastCodeSupplier(Function<RuleContext<R>, String> codeSupplier) {
    if (checks.isEmpty()) {
      return;
    }
    checks.get(checks.size() - 1).codeSupplier = codeSupplier;
  }

  boolean hasChecks() {
    return !checks.isEmpty();
  }

  public List<ValidationError> evaluate(T target, boolean failFast) {
    List<ValidationError> errors = new ArrayList<>();
    R value;
    try {
      value = extractor.apply(target);
    } catch (RuntimeException ex) {
      errors.add(new ValidationError(field, "failed to read value"));
      return errors;
    }
    for (Check<R> check : checks) {
      if (value == null) {
        boolean skip = check.skipOnNullOverride != null ? check.skipOnNullOverride : nullable;
        if (skip) {
          continue;
        }
      }
      boolean ok;
      try {
        ok = check.predicate.test(value);
      } catch (RuntimeException ex) {
        ok = false;
      }
      if (!ok) {
        RuleContext<R> context = new RuleContext<>(field, value);
        String message;
        try {
          message = check.messageSupplier.apply(context);
        } catch (RuntimeException ex) {
          message = null;
        }
        if (message == null || message.trim().isEmpty()) {
          message = "invalid";
        }
        String code;
        try {
          code = check.codeSupplier.apply(context);
        } catch (RuntimeException ex) {
          code = null;
        }
        if (code == null || code.trim().isEmpty()) {
          code = "INVALID";
        }
        errors.add(new ValidationError(field, message, code));
        if (failFast) {
          break;
        }
      }
    }
    return errors;
  }

  private static final class Check<R> {

    private final Predicate<R> predicate;
    private Function<RuleContext<R>, String> messageSupplier;
    private Function<RuleContext<R>, String> codeSupplier;
    private final Boolean skipOnNullOverride;

    private Check(
        Predicate<R> predicate,
        Function<RuleContext<R>, String> messageSupplier,
        Function<RuleContext<R>, String> codeSupplier,
        Boolean skipOnNullOverride
    ) {
      this.predicate = predicate;
      this.messageSupplier = messageSupplier;
      this.codeSupplier = codeSupplier;
      this.skipOnNullOverride = skipOnNullOverride;
    }
  }
}
