package io.vacivor.validacion;

import java.util.function.Function;

public interface RuleMeta<T, R> extends RuleChain<T, R> {

  RuleMeta<T, R> withMessage(String message);

  RuleMeta<T, R> withMessage(Function<R, String> messageSupplier);

  RuleMeta<T, R> withCode(String code);

  RuleMeta<T, R> withCode(Function<R, String> codeSupplier);
}
