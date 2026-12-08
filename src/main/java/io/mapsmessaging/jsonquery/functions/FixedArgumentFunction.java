/*
 *
 *  Copyright [ 2020 - 2024 ] Matthew Buckton
 *  Copyright [ 2024 - 2026 ] MapsMessaging B.V.
 *
 *  Licensed under the Apache License, Version 2.0 with the Commons Clause
 *  (the "License"); you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at:
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *      https://commonsclause.com/
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.mapsmessaging.jsonquery.functions;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import io.mapsmessaging.jsonquery.JsonQueryCompiler;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

abstract class FixedArgumentFunction extends AbstractFunction {

  private final int argumentCount;

  protected FixedArgumentFunction(int argumentCount) {
    this.argumentCount = argumentCount;
  }

  @Override
  public final Function<JsonElement, JsonElement> compile(List<JsonElement> rawArgs, JsonQueryCompiler compiler) {
    requireArgCountExact(rawArgs, argumentCount, argumentCount + " arguments");
    List<Function<JsonElement, JsonElement>> expressions = rawArgs.stream()
        .map(argument -> compileArg(argument, compiler))
        .toList();

    return data -> {
      JsonElement[] values = new JsonElement[argumentCount];
      for (int i = 0; i < values.length; i++) {
        values[i] = expressions.get(i).apply(data);
        if (JsonQueryFunction.isNull(values[i])) {
          return JsonNull.INSTANCE;
        }
      }
      try {
        return evaluate(values);
      } catch (IllegalArgumentException | ArithmeticException exception) {
        return JsonNull.INSTANCE;
      }
    };
  }

  protected abstract JsonElement evaluate(JsonElement[] values);

  protected static double finiteNumber(JsonElement value) {
    double number = JsonQueryFunction.asNumber(value, "Expected a number");
    if (!Double.isFinite(number)) {
      throw new IllegalArgumentException("Expected a finite number");
    }
    return number;
  }

  protected static BigDecimal decimal(JsonElement value) {
    if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
      throw new IllegalArgumentException("Expected a number");
    }
    return new BigDecimal(value.getAsString());
  }

  protected static long integer(JsonElement value) {
    if (!value.isJsonPrimitive()) {
      throw new IllegalArgumentException("Expected an integer");
    }
    JsonPrimitive primitive = value.getAsJsonPrimitive();
    if (primitive.isString()) {
      return new BigDecimal(primitive.getAsString()).longValueExact();
    }
    if (!primitive.isNumber()) {
      throw new IllegalArgumentException("Expected an integer");
    }

    Number number = primitive.getAsNumber();
    if (number instanceof Double || number instanceof Float) {
      double floating = number.doubleValue();
      double safeLimit = number instanceof Float ? 16_777_215.0 : 9_007_199_254_740_991.0;
      if (!Double.isFinite(floating) || Math.abs(floating) > safeLimit || floating != Math.rint(floating)) {
        throw new IllegalArgumentException("Expected an exactly represented integer");
      }
      return (long) floating;
    }
    return decimal(value).longValueExact();
  }

  protected static String string(JsonElement value) {
    return JsonQueryFunction.asString(value, "Expected a string");
  }
}
