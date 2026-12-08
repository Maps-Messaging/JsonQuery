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

public final class GeohashFunction extends FixedArgumentFunction {

  private static final String ALPHABET = "0123456789bcdefghjkmnpqrstuvwxyz";

  public GeohashFunction() {
    super(3);
  }

  @Override
  public String getName() {
    return "geohash";
  }

  @Override
  protected JsonElement evaluate(JsonElement[] values) {
    double latitude = finiteNumber(values[0]);
    double longitude = finiteNumber(values[1]);
    long precision = integer(values[2]);
    if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180 || precision < 1 || precision > 12) {
      return JsonNull.INSTANCE;
    }

    double minLat = -90;
    double maxLat = 90;
    double minLon = -180;
    double maxLon = 180;
    StringBuilder hash = new StringBuilder((int) precision);
    boolean longitudeBit = true;
    int character = 0;
    for (int bit = 0; bit < precision * 5; bit++) {
      character <<= 1;
      if (longitudeBit) {
        double middle = (minLon + maxLon) / 2;
        if (longitude >= middle) {
          character |= 1;
          minLon = middle;
        } else {
          maxLon = middle;
        }
      } else {
        double middle = (minLat + maxLat) / 2;
        if (latitude >= middle) {
          character |= 1;
          minLat = middle;
        } else {
          maxLat = middle;
        }
      }
      longitudeBit = !longitudeBit;
      if (bit % 5 == 4) {
        hash.append(ALPHABET.charAt(character));
        character = 0;
      }
    }
    return new JsonPrimitive(hash.toString());
  }
}
