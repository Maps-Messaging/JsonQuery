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

import java.util.List;

final class BuiltInFunctionDocumentation {

  private BuiltInFunctionDocumentation() {}

  static FunctionDocumentation get(String name) {
    return switch (name) {
      case "abs" -> documentation("Math", "Absolute value of the input or supplied number.", "number", "abs(.value)", List.of(), List.of("value: number"));
      case "and" -> documentation("Logic", "True when all supplied expressions are truthy.", "boolean", "and(.enabled, .healthy)", List.of("values...: expression"));
      case "array" -> documentation("Collections", "Builds an array from evaluated expressions.", "array", "array(.x, .y)", List.of("values...: expression"));
      case "epoch_to_iso" -> documentation("Time", "Converts epoch seconds or milliseconds to an ISO 8601 UTC string. Absolute values below 10^12 are treated as seconds.", "string", "epoch_to_iso(.timestamp)", List.of("value: number or string"));
      case "exists" -> documentation("Logic", "Tests whether a literal property path exists (including a null leaf), or whether another expression resolves to a non-null value.", "boolean", "exists(.name)", List.of("expr: expression"));
      case "filter" -> documentation("Collections", "Keeps array elements for which the predicate is truthy.", "array", "filter(.age >= 21)", List.of("predicate: expression"));
      case "selector" -> documentation("Collections", "Filters using a literal JMS selector.", "array", "selector(\"age >= 21\")", List.of("selector: string"));
      case "flatten" -> documentation("Collections", "Flattens an input array.", "array", "flatten()", List.of());
      case "get" -> documentation("Collections", "Reads a path from the input using property names or integer array indices.", "JSON", "get(\"position\", \"latitude\")", List.of("segments...: string or integer"));
      case "groupBy" -> documentation("Collections", "Groups input array elements by the evaluated key.", "object", "groupBy(.type)", List.of("keySelector: expression"));
      case "if" -> documentation("Logic", "Evaluates the selected branch according to the condition.", "JSON", "if(.enabled, .value, null)", List.of("condition: expression", "thenExpr: expression", "elseExpr: expression"));
      case "in" -> documentation("Logic", "Tests membership in an array.", "boolean", ".id in [1, 2]", List.of("value: expression", "array: expression"));
      case "join" -> documentation("Text", "Joins input array elements into a string using an optional separator.", "string", "join(\",\")", List.of(), List.of("separator: string"));
      case "keyBy" -> documentation("Collections", "Indexes input array elements by the evaluated key.", "object", "keyBy(.id)", List.of("keySelector: expression"));
      case "keys" -> documentation("Collections", "Returns the property names of the input object.", "array", "keys()", List.of());
      case "limit" -> documentation("Collections", "Limits the number of input elements.", "array", "limit(10)", List.of("count: number"));
      case "map" -> documentation("Collections", "Evaluates a query for each array element.", "array", "map(.name)", List.of("mapper: expression"));
      case "mapKeys" -> documentation("Collections", "Evaluates the mapper against each key string, retaining only entries with a string result.", "object", "", List.of("mapper: expression"));
      case "mapObject" -> documentation("Collections", "Maps each input {key, value} pair to a replacement pair; entries without a string key are skipped.", "object", "mapObject({key: .key, value: .value})", List.of("mapper: expression"));
      case "mapValues" -> documentation("Collections", "Transforms object values using a mapper.", "object", "", List.of("mapper: expression"));
      case "matchAll" -> documentation("Text", "Returns all regular expression matches with capture groups when present.", "array", "matchAll(.text, \"[0-9]+\")", List.of("text: string", "pattern: string"), List.of("text: string", "pattern: string", "flags: string"));
      case "match" -> documentation("Text", "Returns the first regular expression match with capture groups, or null.", "object or null", "match(.text, \"[0-9]+\")", List.of("text: string", "pattern: string"), List.of("text: string", "pattern: string", "flags: string"));
      case "max" -> documentation("Math", "Returns the maximum of the input numeric array.", "number", "max()", List.of());
      case "min" -> documentation("Math", "Returns the minimum of the input numeric array.", "number", "min()", List.of());
      case "not" -> documentation("Logic", "Negates the truth value of an expression.", "boolean", "not(.enabled)", List.of("value: expression"));
      case "not in" -> documentation("Logic", "Tests whether a value is absent from an array.", "boolean", ".id not in [1, 2]", List.of("value: expression", "array: expression"));
      case "number" -> documentation("Conversion", "Converts the supplied value to a number.", "number", "number(.value)", List.of("value: expression"));
      case "object" -> documentation("Collections", "Builds an object from a mapping of keys to expressions.", "object", "{name: .name, speed: .speed}", List.of("fields: object"));
      case "or" -> documentation("Logic", "True when any supplied expression is truthy.", "boolean", "or(.enabled, .healthy)", List.of("values...: expression"));
      case "pick" -> documentation("Collections", "Selects properties from an input object or each object in an input array.", "object or array", "pick(\"name\", \"age\")", List.of("selectors...: expression"));
      case "pipe" -> documentation("Collections", "Passes each stage's result to the next stage.", "JSON", "map(.age) | max()", List.of("stages...: expression"));
      case "regex" -> documentation("Text", "Tests whether a regular expression finds a match.", "boolean", "regex(.name, \"^A\")", List.of("text: string", "pattern: string"), List.of("text: string", "pattern: string", "flags: string"));
      case "reverse" -> documentation("Collections", "Reverses the input array.", "array", "reverse()", List.of());
      case "round" -> documentation("Math", "Rounds a number with an optional number of decimal digits.", "number", "round(.speed, 2)", List.of("value: number"), List.of("value: number", "digits: number"));
      case "size" -> documentation("Collections", "Returns the number of array elements, object properties or string characters; otherwise zero.", "number", "size()", List.of());
      case "sort" -> documentation("Collections", "Sorts input array elements, optionally by an expression and direction.", "array", "sort(.age, \"desc\")", List.of(), List.of("direction: string"), List.of("selector: expression"), List.of("selector: expression", "direction: string"));
      case "split" -> documentation("Text", "Splits input or supplied text on whitespace or a literal delimiter.", "array", "split(.text, \",\")", List.of(), List.of("value: string"), List.of("value: string", "delimiter: string"));
      case "string" -> documentation("Conversion", "Converts a supplied value to a string.", "string", "string(.value)", List.of("value: expression"));
      case "substring" -> documentation("Text", "Extracts text from a zero-based start index, optionally to an exclusive end index.", "string", "substring(.name, 0, 3)", List.of("start: number"), List.of("value: string", "start: number"), List.of("value: string", "start: number", "end: number"));
      case "sum" -> documentation("Math", "Sums the input numeric array.", "number", "sum()", List.of());
      case "uniqBy" -> documentation("Collections", "Removes duplicate array entries according to an evaluated key.", "array", "uniqBy(.id)", List.of("keySelector: expression"));
      case "uniq" -> documentation("Collections", "Removes duplicate input array elements.", "array", "uniq()", List.of());
      case "values" -> documentation("Collections", "Returns values from the input object.", "array", "values()", List.of());
      case "add" -> documentation("Math", "Adds numbers or concatenates values if either is a string; returns null if either is null.", "number or string", "add(.x, .y)", List.of("a: expression", "b: expression"));
      case "divide" -> documentation("Math", "Divides the first number by the second.", "number", "divide(.distance, .time)", List.of("a: number", "b: number"));
      case "multiply" -> documentation("Math", "Multiplies two numbers.", "number", "multiply(.x, .y)", List.of("a: number", "b: number"));
      case "pow" -> documentation("Math", "Raises the first number to the power of the second.", "number", "pow(.x, 2)", List.of("a: number", "b: number"));
      case "subtract" -> documentation("Math", "Subtracts the second number from the first.", "number", "subtract(.x, .y)", List.of("a: number", "b: number"));
      case "mod" -> documentation("Math", "Returns the remainder after division.", "number", "mod(.value, 2)", List.of("a: number", "b: number"));
      case "prod" -> documentation("Math", "Multiplies elements of the input numeric array.", "number", "prod()", List.of());
      case "average" -> documentation("Math", "Returns the mean of the input numeric array.", "number", "average()", List.of());
      case "eq" -> documentation("Logic", "Tests equality of two values.", "boolean", "eq(.x, .y)", List.of("a: expression", "b: expression"));
      case "gte" -> documentation("Logic", "Tests whether the first value is greater than or equal to the second.", "boolean", "gte(.x, .y)", List.of("a: expression", "b: expression"));
      case "gt" -> documentation("Logic", "Tests whether the first value is greater than the second.", "boolean", "gt(.x, .y)", List.of("a: expression", "b: expression"));
      case "lte" -> documentation("Logic", "Tests whether the first value is less than or equal to the second.", "boolean", "lte(.x, .y)", List.of("a: expression", "b: expression"));
      case "lt" -> documentation("Logic", "Tests whether the first value is less than the second.", "boolean", "lt(.x, .y)", List.of("a: expression", "b: expression"));
      case "ne" -> documentation("Logic", "Tests inequality of two values.", "boolean", "ne(.x, .y)", List.of("a: expression", "b: expression"));
      case "atan2" -> documentation("Math", "Returns an angle in radians in [-pi, pi] using the signs of both finite numeric coordinates. Invalid inputs return null.", "number", "atan2(.east, .north)", List.of("y: number", "x: number"));
      case "sqrt" -> documentation("Math", "Returns the square root of a finite non-negative number. Invalid inputs return null.", "number", "sqrt(.x * .x + .y * .y)", List.of("value: number"));
      case "floor" -> documentation("Math", "Rounds a finite number toward negative infinity. Invalid inputs return null.", "number", "floor(.value)", List.of("value: number"));
      case "bitAnd" -> documentation("Bitwise", "Bitwise AND of exact signed 64-bit integers or decimal integer strings.", "integer", "bitAnd(.enabled, .mask)", List.of("a: integer or string", "b: integer or string"));
      case "bitOr" -> documentation("Bitwise", "Bitwise OR of exact signed 64-bit integers or decimal integer strings.", "integer", "bitOr(.enabled, .mask)", List.of("a: integer or string", "b: integer or string"));
      case "bitNot" -> documentation("Bitwise", "Two's-complement bitwise NOT of an exact signed 64-bit integer.", "integer", "bitNot(.healthy)", List.of("value: integer or string"));
      case "shiftRight" -> documentation("Bitwise", "Arithmetic right shift of a signed 64-bit integer, preserving the sign; shift count 0–63.", "integer", "shiftRight(.version, 24)", List.of("value: integer or string", "bits: integer or string"));
      case "toHex" -> documentation("Conversion", "Lowercase hexadecimal without prefix or padding; negative integers use 16-digit two's complement.", "string", "toHex(.mask)", List.of("value: integer or string"));
      case "trim" -> documentation("Text", "Removes leading and trailing Java Character.isWhitespace whitespace.", "string", "trim(.name)", List.of("value: string"));
      case "duration" -> documentation("Time", "Formats a number of seconds as an ISO 8601 duration, with exact nanosecond precision.", "string", "duration(.remainingSeconds)", List.of("seconds: number"));
      case "geohash" -> documentation("Geospatial", "Encodes latitude [-90, 90] and longitude [-180, 180] in decimal degrees using standard base32 and precision 1–12 characters.", "string", "geohash(.latitude, .longitude, 8)", List.of("lat: number", "lon: number", "precision: integer"));
      case "uuidFromName" -> documentation("Conversion", "Produces a lowercase version-3 UUID from the exact UTF-8 bytes of a string, without a namespace prefix.", "string", "uuidFromName(.name)", List.of("value: string"));
      default -> null;
    };
  }

  @SafeVarargs
  private static FunctionDocumentation documentation(String category, String description,
      String returnType, String example, List<String>... signatures) {
    return new FunctionDocumentation(category, description, returnType, List.of(signatures), example);
  }
}
