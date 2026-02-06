package io.vacivor.validacion;

import java.util.Collection;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public interface RuleChain<T, R> {

  RuleMeta<T, R> notNull();

  RuleChain<T, R> nullable();

  RuleChain<T, R> optional();

  RuleChain<T, R> required();

  RuleMeta<T, R> notEmpty();

  RuleMeta<T, R> notBlank();

  RuleMeta<T, R> minLength(int min);

  RuleMeta<T, R> maxLength(int max);

  RuleMeta<T, R> matches(Pattern pattern);

  RuleMeta<T, R> matches(Pattern pattern, String message);

  RuleMeta<T, R> matches(String regex);

  RuleMeta<T, R> matches(String regex, String message);

  RuleMeta<T, R> in(Collection<R> items);

  RuleMeta<T, R> min(double min);

  RuleMeta<T, R> min(long min);

  RuleMeta<T, R> min(Comparable<? super R> min);

  RuleMeta<T, R> max(double max);

  RuleMeta<T, R> max(long max);

  RuleMeta<T, R> max(Comparable<? super R> max);

  RuleMeta<T, R> range(double min, double max);

  RuleMeta<T, R> range(long min, long max);

  RuleMeta<T, R> range(Comparable<? super R> min, Comparable<? super R> max);

  RuleMeta<T, R> greaterThan(Comparable<? super R> min);

  RuleMeta<T, R> gt(Comparable<? super R> min);

  RuleMeta<T, R> lessThan(Comparable<? super R> max);

  RuleMeta<T, R> lt(Comparable<? super R> max);

  RuleMeta<T, R> between(Comparable<? super R> min, Comparable<? super R> max);

  RuleMeta<T, R> gte(Comparable<? super R> min);

  RuleMeta<T, R> lte(Comparable<? super R> max);

  RuleMeta<T, R> email();

  RuleMeta<T, R> startsWith(String prefix);

  RuleMeta<T, R> endsWith(String suffix);

  RuleMeta<T, R> must(Predicate<R> predicate);

  RuleMeta<T, R> must(Predicate<R> predicate, String message);

  RuleMeta<T, R> must(Predicate<R> predicate, Function<R, String> messageSupplier);

  RuleChain<T, R> include(RuleSet<T> ruleSet);

  <NR> RuleChain<T, NR> rule(String field, Function<T, NR> extractor);

  <NR> RuleChain<T, NR> field(String field, Function<T, NR> extractor);

  RuleChain<T, T> param(String name);

  Validator<T> done();

  Validator<T> failFast();

  Validator<T> collectAll();

  ValidationResult validate();

  void validateAndThrow();
}
