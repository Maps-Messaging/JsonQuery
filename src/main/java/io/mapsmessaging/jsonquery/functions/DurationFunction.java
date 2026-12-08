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
import com.google.gson.JsonPrimitive;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

public final class DurationFunction extends FixedArgumentFunction {

  public DurationFunction() {
    super(1);
  }

  @Override
  public String getName() {
    return "duration";
  }

  @Override
  protected JsonElement evaluate(JsonElement[] values) {
    BigDecimal seconds = decimal(values[0]);
    BigDecimal wholeSeconds = seconds.setScale(0, RoundingMode.FLOOR);
    long whole = wholeSeconds.longValueExact();
    int nanos = seconds.subtract(wholeSeconds).movePointRight(9).intValueExact();
    return new JsonPrimitive(Duration.ofSeconds(whole, nanos).toString());
  }
}
