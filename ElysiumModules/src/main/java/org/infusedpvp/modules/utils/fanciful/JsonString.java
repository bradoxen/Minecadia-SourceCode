package org.infusedpvp.modules.utils.fanciful;

import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

final class JsonString implements JsonRepresentedObject, ConfigurationSerializable {
  private final String _value;
  
  public JsonString(CharSequence value) {
    this._value = (value == null) ? null : value.toString();
  }
  
  public static JsonString deserialize(Map<String, Object> map) {
    return new JsonString(map.get("stringValue").toString());
  }
  
  public void writeJson(JsonWriter writer) throws IOException {
    writer.value(getValue());
  }
  
  public String getValue() {
    return this._value;
  }
  
  public Map<String, Object> serialize() {
    HashMap<String, Object> theSingleValue = new HashMap<>();
    theSingleValue.put("stringValue", this._value);
    return theSingleValue;
  }
  
  public String toString() {
    return this._value;
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */