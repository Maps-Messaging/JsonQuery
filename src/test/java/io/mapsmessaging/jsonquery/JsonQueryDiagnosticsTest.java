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

package io.mapsmessaging.jsonquery;

import com.google.gson.JsonPrimitive;
import io.mapsmessaging.jsonquery.functions.FunctionRegistry;
import io.mapsmessaging.jsonquery.functions.JsonQueryFunction;
import java.util.Map;
import java.util.List;
import java.util.function.Function;
import com.google.gson.JsonElement;
import io.mapsmessaging.jsonquery.parser.JsonQueryParseException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonQueryDiagnosticsTest {

  private final JsonQueryCompiler compiler = JsonQueryCompiler.createDefault();

  @Test
  void unknownFunctionUsesActualCallRange() {
    String query = "{sqrtt: 1, text: \"sqrtt\", value: sqrt(sqrtt(.x))}";
    JsonQueryCompileException error = assertThrows(JsonQueryCompileException.class,
        () -> compiler.compileWithDiagnostics(query));
    assertEquals(query.lastIndexOf("sqrtt"), error.getStartOffset());
    assertEquals("sqrtt", query.substring(error.getStartOffset(), error.getEndOffset()));
    assertEquals("Unknown function \"sqrtt\"", error.getMessage());
  }

  @Test
  void repeatedNameReportsInvalidOccurrence() {
    String query = "{first: sqrt(4), second: sqrt()}";
    JsonQueryCompileException error = assertThrows(JsonQueryCompileException.class,
        () -> compiler.compileWithDiagnostics(query));
    assertEquals(query.lastIndexOf("sqrt"), error.getStartOffset());
    assertEquals("sqrt", query.substring(error.getStartOffset(), error.getEndOffset()));
  }

  @Test
  void legacyCompileAndEvaluationRemainUnchanged() {
    assertEquals(IllegalArgumentException.class, assertThrows(IllegalArgumentException.class,
        () -> compiler.compile("sqrtt(4)")).getClass());
    assertEquals(compiler.compile("sqrt(4)").apply(new JsonPrimitive(0)),
        compiler.compileWithDiagnostics("sqrt(4)").apply(new JsonPrimitive(0)));
  }

  @Test
  void parseErrorKeepsPosition() {
    JsonQueryParseException error = assertThrows(JsonQueryParseException.class,
        () -> compiler.compileWithDiagnostics("sqrt("));
    assertEquals(5, error.getPosition());
  }

  @Test
  void customFunctionOverrideDoesNotInheritBuiltInDocumentation() {
    JsonQueryFunction custom = new JsonQueryFunction() {
      @Override
      public String getName() {
        return "sqrt";
      }

      @Override
      public Function<JsonElement, JsonElement> compile(List<JsonElement> rawArgs, JsonQueryCompiler compiler) {
        return input -> new JsonPrimitive(42);
      }
    };
    FunctionRegistry registry = FunctionRegistry.merge(FunctionRegistry.builtIns(), new FunctionRegistry(Map.of("sqrt", custom)));
    assertNull(registry.getDocumentation("sqrt"));
    assertEquals(new JsonPrimitive(42), new JsonQueryCompiler(registry).compileWithDiagnostics("sqrt()").apply(new JsonPrimitive(0)));
  }

  @Test
  void allBuiltInFunctionsHaveDocumentation() {
    FunctionRegistry registry = FunctionRegistry.builtIns();
    registry.asMap().keySet().forEach(name -> assertNotNull(registry.getDocumentation(name), name));
    assertNull(registry.getDocumentation("sqrtt"));
    assertEquals("atan2(y: number, x: number) : number",
        registry.getDocumentation("atan2").signature("atan2",
            registry.getDocumentation("atan2").signatures().get(0)));
  }
}
