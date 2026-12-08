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

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import io.mapsmessaging.jsonquery.functions.FunctionRegistry;
import io.mapsmessaging.jsonquery.functions.JsonQueryFunction;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExtendedFunctionsTest {

  private final JsonQueryCompiler compiler = JsonQueryCompiler.createDefault();

  private JsonElement query(String query) {
    return compiler.compile(query).apply(JsonNull.INSTANCE);
  }

  private JsonElement query(String query, String input) {
    return compiler.compile(query).apply(JsonParser.parseString(input));
  }

  private JsonElement provider(String name, JsonElement... args) {
    JsonQueryFunction function = FunctionRegistry.builtIns().get(name);
    assertNotNull(function, name);
    return function.compile(List.of(args), compiler).apply(JsonNull.INSTANCE);
  }

  @Test
  void providersAreDiscoverableAndEvaluateDirectly() {
    JsonPrimitive two = new JsonPrimitive(2);
    JsonPrimitive three = new JsonPrimitive(3);
    assertEquals(Math.atan2(2, 3), provider("atan2", two, three).getAsDouble(), 1e-12);
    assertEquals(2.0, provider("sqrt", new JsonPrimitive(4)).getAsDouble(), 0);
    assertEquals(-2.0, provider("floor", new JsonPrimitive(-1.2)).getAsDouble(), 0);
    assertEquals("2", provider("bitAnd", two, three).getAsString());
    assertEquals("3", provider("bitOr", two, three).getAsString());
    assertEquals("-3", provider("bitNot", two).getAsString());
    assertEquals("0", provider("shiftRight", three, two).getAsString());
    assertEquals("ff", provider("toHex", new JsonPrimitive(255)).getAsString());
    assertEquals("hi", provider("trim", new JsonPrimitive(" hi ")).getAsString());
    assertEquals("PT2S", provider("duration", two).getAsString());
    assertEquals("s", provider("geohash", two, three, new JsonPrimitive(1)).getAsString());
    assertEquals("5d41402a-bc4b-3a76-b971-9d911017c592", provider("uuidFromName", new JsonPrimitive("hello")).getAsString());
  }

  @Test
  void mathematicalFunctions() {
    assertEquals(Math.PI / 4, query("atan2(1, 1)").getAsDouble(), 1e-12);
    assertEquals(3 * Math.PI / 4, query("atan2(1, -1)").getAsDouble(), 1e-12);
    assertEquals(-3 * Math.PI / 4, query("atan2(-1, -1)").getAsDouble(), 1e-12);
    assertEquals(-Math.PI / 4, query("atan2(-1, 1)").getAsDouble(), 1e-12);
    assertEquals(0.0, query("atan2(0, 0)").getAsDouble(), 0);
    assertEquals(Math.PI, provider("atan2", new JsonPrimitive(0.0), new JsonPrimitive(-0.0)).getAsDouble(), 0);
    assertEquals(0.0, query("sqrt(0)").getAsDouble(), 0);
    assertEquals(3.0, query("sqrt(9)").getAsDouble(), 0);
    assertTrue(query("sqrt(-1)").isJsonNull());
    assertEquals(-2.0, query("floor(-1.1)").getAsDouble(), 0);
    assertEquals(1.0, query("floor(sqrt(2))").getAsDouble(), 0);
    assertEquals(2.0, query("floor(2)").getAsDouble(), 0);
    assertEquals(1e100, query("floor(1e100)").getAsDouble(), 0);
    assertTrue(provider("sqrt", new JsonPrimitive(Double.NaN)).isJsonNull());
    assertTrue(provider("floor", new JsonPrimitive(Double.POSITIVE_INFINITY)).isJsonNull());
  }

  @Test
  void exactIntegersAndShiftBoundaries() {
    assertEquals("4294967295", query("bitAnd(4294967295, 4294967295)").getAsString());
    assertEquals("4294967295", query("bitOr(2147483648, 2147483647)").getAsString());
    assertEquals("-4294967296", query("bitNot(4294967295)").getAsString());
    assertEquals("9223372036854775807", query("bitAnd(.value, .value)", "{\"value\":9223372036854775807}").getAsString());
    assertEquals("9007199254740993", query("bitOr(.value, 1)", "{\"value\":9007199254740992}").getAsString());
    assertEquals("-9223372036854775808", query("bitNot(\"9223372036854775807\")").getAsString());
    assertEquals("9223372036854775807", query("bitNot(\"-9223372036854775808\")").getAsString());
    assertEquals("-1", query("shiftRight(\"-9223372036854775808\", 63)").getAsString());
    assertEquals("0", query("shiftRight(\"9223372036854775807\", 63)").getAsString());
    assertEquals("9223372036854775807", query("shiftRight(\"9223372036854775807\", 0)").getAsString());
    assertEquals("-2", query("shiftRight(-3, 1)").getAsString());
    assertTrue(query("shiftRight(1, -1)").isJsonNull());
    assertTrue(query("shiftRight(1, 64)").isJsonNull());
    assertTrue(query("shiftRight(1, 1.5)").isJsonNull());
    assertTrue(query("bitAnd(1.5, 1)").isJsonNull());
    assertTrue(query("bitOr(\"9223372036854775808\", 0)").isJsonNull());
    assertTrue(query("bitNot(9007199254740993)").isJsonNull());
    assertTrue(provider("bitNot", new JsonPrimitive(Float.valueOf(16_777_216))).isJsonNull());
    assertEquals("9007199254740993", compiler.compile(JsonParser.parseString("[\"bitOr\",9007199254740993,0]"))
        .apply(JsonNull.INSTANCE).getAsString());
  }

  @Test
  void formattingAndIdentity() {
    assertEquals("0", query("toHex(0)").getAsString());
    assertEquals("ffffffff", query("toHex(4294967295)").getAsString());
    assertEquals("ffffffffffffffff", query("toHex(-1)").getAsString());
    assertEquals("7fffffffffffffff", query("toHex(\"9223372036854775807\")").getAsString());
    assertEquals("a b", query("trim(.value)", "{\"value\":\" \\t a b \\n\"}").getAsString());
    assertEquals("", query("trim(\"   \")").getAsString());
    assertEquals("x", provider("trim", new JsonPrimitive("\u2003x\u2003")).getAsString());
    assertEquals("PT0S", query("duration(0)").getAsString());
    assertEquals("PT1H1M1S", query("duration(3661)").getAsString());
    assertEquals("PT24H", query("duration(86400)").getAsString());
    assertEquals("PT0.123456789S", query("duration(0.123456789)").getAsString());
    assertEquals("PT-0.5S", query("duration(-0.5)").getAsString());
    assertTrue(query("duration(0.0000000001)").isJsonNull());
    assertTrue(query("duration(1e30)").isJsonNull());
    assertEquals("5d41402a-bc4b-3a76-b971-9d911017c592", query("uuidFromName(trim(\" hello \"))").getAsString());
    assertEquals("d41d8cd9-8f00-3204-a980-0998ecf8427e", query("uuidFromName(\"\")").getAsString());
    assertEquals("66ddcd97-cfde-3bb2-b6fb-8a999b4bc76f", query("uuidFromName(\"é\")").getAsString());
    assertNotEquals(query("uuidFromName(\"hello\")"), query("uuidFromName(\"Hello\")"));
  }

  @Test
  void geohashKnownVectorsAndBounds() {
    assertEquals("ezs42", query("geohash(42.6, -5.6, 5)").getAsString());
    assertEquals("u4pruydqqvj", query("geohash(57.64911, 10.40744, 11)").getAsString());
    assertEquals("s", query("geohash(0, 0, 1)").getAsString());
    assertEquals("000000000000", query("geohash(-90, -180, 12)").getAsString());
    assertEquals("zzzzzzzzzzzz", query("geohash(90, 180, 12)").getAsString());
    for (String invalid : List.of("geohash(91, 0, 5)", "geohash(-91, 0, 5)", "geohash(0, 181, 5)",
        "geohash(0, -181, 5)", "geohash(0, 0, 0)", "geohash(0, 0, 13)", "geohash(0, 0, 1.5)")) {
      assertTrue(query(invalid).isJsonNull(), invalid);
    }
    assertTrue(provider("geohash", new JsonPrimitive(Double.NaN), new JsonPrimitive(0), new JsonPrimitive(5)).isJsonNull());
  }

  @Test
  void invalidTypesNullsAndArityForEveryProvider() {
    String[] names = {"atan2", "sqrt", "floor", "bitAnd", "bitOr", "bitNot", "shiftRight",
        "toHex", "trim", "duration", "geohash", "uuidFromName"};
    int[] arities = {2, 1, 1, 2, 2, 1, 2, 1, 1, 1, 3, 1};
    for (int i = 0; i < names.length; i++) {
      String name = names[i];
      int arity = arities[i];
      JsonQueryFunction function = FunctionRegistry.builtIns().get(name);
      assertNotNull(function, name);
      List<JsonElement> args = new ArrayList<>();
      for (int j = 0; j < arity; j++) {
        args.add(new JsonPrimitive(1));
      }
      assertThrows(IllegalArgumentException.class, () -> function.compile(args.subList(0, arity - 1), compiler), name);
      args.add(new JsonPrimitive(1));
      assertThrows(IllegalArgumentException.class, () -> function.compile(args, compiler), name);
      assertThrows(IllegalArgumentException.class, () -> compiler.compile(name + "()"), name);
      args.remove(arity);
      for (int j = 0; j < arity; j++) {
        JsonElement old = args.set(j, JsonNull.INSTANCE);
        assertTrue(function.compile(args, compiler).apply(JsonNull.INSTANCE).isJsonNull(), name);
        args.set(j, new JsonPrimitive(true));
        assertTrue(function.compile(args, compiler).apply(JsonNull.INSTANCE).isJsonNull(), name);
        args.set(j, old);
      }
      JsonArray ast = new JsonArray();
      ast.add(name);
      for (int j = 0; j < arity; j++) {
        ast.add(JsonNull.INSTANCE);
      }
      assertTrue(compiler.compile(ast).apply(JsonNull.INSTANCE).isJsonNull(), name);
    }
    assertTrue(query("trim(123)").isJsonNull());
    assertTrue(query("uuidFromName(123)").isJsonNull());
    assertTrue(query("sqrt(\"2\")").isJsonNull());
    assertTrue(query("bitNot(\"garbage\")").isJsonNull());
    assertTrue(query("duration(\"2\")").isJsonNull());
    assertTrue(query("atan2(.missing, 1)", "{}").isJsonNull());
  }

  @Test
  void representativeTelemetryExpressions() {
    String data = "{\"east\":3,\"north\":4,\"enabled\":4294967295,\"healthy\":2147483647,"
        + "\"version\":16909060,\"capacity\":720,\"rate\":2,\"name\":\" hello \"}";
    assertEquals(Math.atan2(3, 4), query("atan2(.east, .north)", data).getAsDouble(), 1e-12);
    assertEquals(5.0, query("sqrt(.east * .east + .north * .north)", data).getAsDouble(), 0);
    assertEquals("2147483648", query("bitAnd(.enabled, bitNot(.healthy))", data).getAsString());
    assertEquals("1", query("bitAnd(shiftRight(.version, 24), 255)", data).getAsString());
    assertEquals("2", query("bitAnd(shiftRight(.version, 16), 255)", data).getAsString());
    assertEquals("3", query("bitAnd(shiftRight(.version, 8), 255)", data).getAsString());
    assertEquals("4", query("bitAnd(.version, 255)", data).getAsString());
    assertEquals("PT6M", query("duration(.capacity / .rate)", data).getAsString());
    assertEquals("5d41402a-bc4b-3a76-b971-9d911017c592", query("uuidFromName(trim(.name))", data).getAsString());
  }
}
