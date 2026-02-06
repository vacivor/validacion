package io.vacivor.validacion;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class RuleBuilder<T, R> implements RuleMeta<T, R> {

  private final Validator<T> validator;
  private final Rule<T, R> rule;

  RuleBuilder(Validator<T> validator, Rule<T, R> rule) {
    this.validator = validator;
    this.rule = rule;
  }

  @Override
  public RuleMeta<T, R> notNull() {
    return addCheck(Objects::nonNull, "NOT_NULL", "{param} must not be null", false, false);
  }


  @Override
  public RuleChain<T, R> nullable() {
    rule.setNullable(true);
    return this;
  }

  @Override
  public RuleChain<T, R> optional() {
    return nullable();
  }

  @Override
  public RuleChain<T, R> required() {
    rule.setNullable(false);
    return this;
  }

  @Override
  public RuleMeta<T, R> notEmpty() {
    return addCheck(this::isNotEmpty, "NOT_EMPTY", "{param} must not be empty", false, null);
  }


  @Override
  public RuleMeta<T, R> notBlank() {
    return addCheck(this::isNotBlank, "NOT_BLANK", "{param} must not be blank", false, null);
  }


  @Override
  public RuleMeta<T, R> minLength(int min) {
    return addCheck(value -> lengthMin(value, min), "MIN_LENGTH", "{param} length must be >= {min}",
        false, null, "min", min);
  }


  @Override
  public RuleMeta<T, R> maxLength(int max) {
    return addCheck(value -> lengthMax(value, max), "MAX_LENGTH", "{param} length must be <= {max}",
        false, null, "max", max);
  }


  @Override
  public RuleMeta<T, R> matches(Pattern pattern) {
    return addCheck(value -> matchesPattern(value, pattern), "INVALID", "{param} format is invalid",
        false, null);
  }

  @Override
  public RuleMeta<T, R> matches(Pattern pattern, String message) {
    return addCheck(value -> matchesPattern(value, pattern), "INVALID", message, true, null);
  }


  @Override
  public RuleMeta<T, R> matches(String regex) {
    return matches(Pattern.compile(regex));
  }

  @Override
  public RuleMeta<T, R> matches(String regex, String message) {
    return matches(Pattern.compile(regex), message);
  }


  @Override
  public RuleMeta<T, R> in(Collection<R> items) {
    return addCheck(value -> items != null && items.contains(value), "INVALID",
        "{param} must be one of allowed values", false, null);
  }


  @Override
  public RuleMeta<T, R> min(double min) {
    return addCheck(value -> numberMinDouble(value, min), "OUT_OF_RANGE",
        "{param} must be >= {min}", false, null, "min", min);
  }

  @Override
  public RuleMeta<T, R> min(long min) {
    return addCheck(value -> numberMinLong(value, min), "OUT_OF_RANGE", "{param} must be >= {min}",
        false, null, "min", min);
  }


  @Override
  public RuleMeta<T, R> min(Comparable<? super R> min) {
    return addCheck(value -> compare(value, min) != null && compare(value, min) >= 0,
        "OUT_OF_RANGE", "{param} must be >= {min}", false, null, "min", min);
  }


  @Override
  public RuleMeta<T, R> max(double max) {
    return addCheck(value -> numberMaxDouble(value, max), "OUT_OF_RANGE",
        "{param} must be <= {max}", false, null, "max", max);
  }

  @Override
  public RuleMeta<T, R> max(long max) {
    return addCheck(value -> numberMaxLong(value, max), "OUT_OF_RANGE", "{param} must be <= {max}",
        false, null, "max", max);
  }


  @Override
  public RuleMeta<T, R> max(Comparable<? super R> max) {
    return addCheck(value -> compare(value, max) != null && compare(value, max) <= 0,
        "OUT_OF_RANGE", "{param} must be <= {max}", false, null, "max", max);
  }


  @Override
  public RuleMeta<T, R> range(double min, double max) {
    return addCheck(value -> numberRangeDouble(value, min, max), "OUT_OF_RANGE",
        "{param} must be between {min} and {max}", false, null, "min", min, "max", max);
  }

  @Override
  public RuleMeta<T, R> range(long min, long max) {
    return addCheck(value -> numberRangeLong(value, min, max), "OUT_OF_RANGE",
        "{param} must be between {min} and {max}", false, null, "min", min, "max", max);
  }


  @Override
  public RuleMeta<T, R> range(Comparable<? super R> min, Comparable<? super R> max) {
    return addCheck(value -> compareBetween(value, min, max), "OUT_OF_RANGE",
        "{param} must be between {min} and {max}", false, null, "min", min, "max", max);
  }


  @Override
  public RuleMeta<T, R> greaterThan(Comparable<? super R> min) {
    return addCheck(value -> compareGreaterThan(value, min), "OUT_OF_RANGE",
        "{param} must be > {min}", false, null, "min", min);
  }


  @Override
  public RuleMeta<T, R> gt(Comparable<? super R> min) {
    return greaterThan(min);
  }

  @Override
  public RuleMeta<T, R> lessThan(Comparable<? super R> max) {
    return addCheck(value -> compareLessThan(value, max), "OUT_OF_RANGE", "{param} must be < {max}",
        false, null, "max", max);
  }


  @Override
  public RuleMeta<T, R> lt(Comparable<? super R> max) {
    return lessThan(max);
  }

  @Override
  public RuleMeta<T, R> between(Comparable<? super R> min, Comparable<? super R> max) {
    return addCheck(value -> compareBetween(value, min, max), "OUT_OF_RANGE",
        "{param} must be between {min} and {max}", false, null, "min", min, "max", max);
  }


  @Override
  public RuleMeta<T, R> gte(Comparable<? super R> min) {
    return addCheck(value -> compareGte(value, min), "OUT_OF_RANGE", "{param} must be >= {min}",
        false, null, "min", min);
  }


  @Override
  public RuleMeta<T, R> lte(Comparable<? super R> max) {
    return addCheck(value -> compareLte(value, max), "OUT_OF_RANGE", "{param} must be <= {max}",
        false, null, "max", max);
  }


  @Override
  public RuleMeta<T, R> email() {
    return addCheck(value -> matchesPattern(value, EMAIL_PATTERN), "INVALID_EMAIL",
        "{param} must be a valid email", false, null);
  }


  @Override
  public RuleMeta<T, R> startsWith(String prefix) {
    return addCheck(value -> startsWithValue(value, prefix), "INVALID",
        "{param} must start with {prefix}", false, null, "prefix", prefix);
  }


  @Override
  public RuleMeta<T, R> endsWith(String suffix) {
    return addCheck(value -> endsWithValue(value, suffix), "INVALID",
        "{param} must end with {suffix}", false, null, "suffix", suffix);
  }


  @Override
  public RuleMeta<T, R> must(Predicate<R> predicate) {
    return addCheck(predicate, "INVALID", "{param} is invalid", false, null);
  }

  @Override
  public RuleMeta<T, R> must(Predicate<R> predicate, String message) {
    return addCheck(predicate, "INVALID", message, true, null);
  }

  @Override
  public RuleMeta<T, R> must(Predicate<R> predicate, Function<R, String> messageSupplier) {
    return addCheck(predicate, "INVALID", messageSupplier, null);
  }

  @Override
  public RuleMeta<T, R> withMessage(String message) {
    rule.setLastMessageSupplier(value -> message);
    return this;
  }

  @Override
  public RuleMeta<T, R> withMessage(Function<R, String> messageSupplier) {
    rule.setLastMessageSupplier(ctx -> messageSupplier.apply(ctx.getValue()));
    return this;
  }

  @Override
  public RuleMeta<T, R> withCode(String code) {
    rule.setLastCodeSupplier(value -> code);
    return this;
  }

  @Override
  public RuleMeta<T, R> withCode(Function<R, String> codeSupplier) {
    rule.setLastCodeSupplier(ctx -> codeSupplier.apply(ctx.getValue()));
    return this;
  }

  @Override
  public RuleChain<T, R> include(RuleSet<T> ruleSet) {
    validator.include(ruleSet);
    return this;
  }

  private RuleMeta<T, R> addCheck(
      Predicate<R> predicate,
      String code,
      String template,
      boolean templateIsFinal,
      Boolean skipOnNullOverride,
      Object... pairs
  ) {
    Function<RuleContext<R>, String> messageSupplier = ctx -> formatTemplate(template, ctx, pairs);
    if (templateIsFinal) {
      messageSupplier = ctx -> template;
    }
    Function<RuleContext<R>, String> codeSupplier = ctx -> code;
    rule.addCheck(predicate, messageSupplier, codeSupplier, skipOnNullOverride);
    return this;
  }

  private RuleMeta<T, R> addCheck(
      Predicate<R> predicate,
      String code,
      Function<R, String> messageSupplier,
      Boolean skipOnNullOverride
  ) {
    Function<RuleContext<R>, String> wrapped = ctx -> messageSupplier.apply(ctx.getValue());
    Function<RuleContext<R>, String> codeSupplier = ctx -> code;
    rule.addCheck(predicate, wrapped, codeSupplier, skipOnNullOverride);
    return this;
  }

  private String formatTemplate(String template, RuleContext<R> ctx, Object... pairs) {
    String result = template;
    if (result.contains("{param}")) {
      result = result.replace("{param}", String.valueOf(ctx.getParam()));
    }
    if (result.contains("{value}")) {
      result = result.replace("{value}", String.valueOf(ctx.getValue()));
    }
    for (int i = 0; i + 1 < pairs.length; i += 2) {
      String key = String.valueOf(pairs[i]);
      String val = String.valueOf(pairs[i + 1]);
      result = result.replace("{" + key + "}", val);
    }
    return result;
  }

  private boolean isNotEmpty(Object value) {
    if (value == null) {
      return false;
    }
    if (value instanceof CharSequence) {
      return ((CharSequence) value).length() > 0;
    }
    if (value instanceof Collection) {
      return !((Collection<?>) value).isEmpty();
    }
    if (value instanceof Map) {
      return !((Map<?, ?>) value).isEmpty();
    }
    if (value.getClass().isArray()) {
      return Array.getLength(value) > 0;
    }
    return false;
  }

  private boolean isNotBlank(Object value) {
    if (value == null) {
      return false;
    }
    if (!(value instanceof CharSequence)) {
      return false;
    }
    String s = value.toString();
    return !s.trim().isEmpty();
  }

  private boolean lengthMin(Object value, int min) {
    if (value == null) {
      return false;
    }
    if (!(value instanceof CharSequence)) {
      return false;
    }
    return value.toString().length() >= min;
  }

  private boolean lengthMax(Object value, int max) {
    if (value == null) {
      return false;
    }
    if (!(value instanceof CharSequence)) {
      return false;
    }
    return value.toString().length() <= max;
  }

  private boolean matchesPattern(Object value, Pattern pattern) {
    if (value == null) {
      return false;
    }
    if (!(value instanceof CharSequence)) {
      return false;
    }
    return pattern.matcher(value.toString()).matches();
  }

  private boolean startsWithValue(Object value, String prefix) {
    if (!(value instanceof CharSequence)) {
      return false;
    }
    return value.toString().startsWith(prefix);
  }

  private boolean endsWithValue(Object value, String suffix) {
    if (!(value instanceof CharSequence)) {
      return false;
    }
    return value.toString().endsWith(suffix);
  }

  private boolean numberMinDouble(Object value, double min) {
    return value instanceof Number && ((Number) value).doubleValue() >= min;
  }

  private boolean numberMinLong(Object value, long min) {
    return value instanceof Number && ((Number) value).longValue() >= min;
  }

  private boolean numberMaxDouble(Object value, double max) {
    return value instanceof Number && ((Number) value).doubleValue() <= max;
  }

  private boolean numberMaxLong(Object value, long max) {
    return value instanceof Number && ((Number) value).longValue() <= max;
  }

  private boolean numberRangeDouble(Object value, double min, double max) {
    if (!(value instanceof Number)) {
      return false;
    }
    double v = ((Number) value).doubleValue();
    return v >= min && v <= max;
  }

  private boolean numberRangeLong(Object value, long min, long max) {
    if (!(value instanceof Number)) {
      return false;
    }
    long v = ((Number) value).longValue();
    return v >= min && v <= max;
  }

  private boolean compareBetween(Object value, Comparable<? super R> min,
      Comparable<? super R> max) {
    Integer cmpMin = compare(value, min);
    Integer cmpMax = compare(value, max);
    return cmpMin != null && cmpMax != null && cmpMin >= 0 && cmpMax <= 0;
  }

  private boolean compareGreaterThan(Object value, Comparable<? super R> min) {
    Integer cmp = compare(value, min);
    return cmp != null && cmp > 0;
  }

  private boolean compareLessThan(Object value, Comparable<? super R> max) {
    Integer cmp = compare(value, max);
    return cmp != null && cmp < 0;
  }

  private boolean compareGte(Object value, Comparable<? super R> min) {
    Integer cmp = compare(value, min);
    return cmp != null && cmp >= 0;
  }

  private boolean compareLte(Object value, Comparable<? super R> max) {
    Integer cmp = compare(value, max);
    return cmp != null && cmp <= 0;
  }

  @Override
  public Validator<T> done() {
    return validator;
  }

  @Override
  public <NR> RuleChain<T, NR> rule(String field, Function<T, NR> extractor) {
    return validator.rule(field, extractor);
  }

  @Override
  public <NR> RuleChain<T, NR> field(String field, Function<T, NR> extractor) {
    return validator.field(field, extractor);
  }

  @Override
  public RuleChain<T, T> param(String name) {
    return validator.param(name);
  }

  @Override
  public Validator<T> failFast() {
    return validator.failFast();
  }

  @Override
  public Validator<T> collectAll() {
    return validator.collectAll();
  }

  @Override
  public ValidationResult validate() {
    return validator.validate();
  }

  @Override
  public void validateAndThrow() {
    validator.validateAndThrow();
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private Integer compare(Object value, Comparable<?> limit) {
    if (value == null) {
      return null;
    }
    if (!(value instanceof Comparable)) {
      return null;
    }
    try {
      return ((Comparable) value).compareTo(limit);
    } catch (RuntimeException ex) {
      return null;
    }
  }

  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", Pattern.CASE_INSENSITIVE);
}
