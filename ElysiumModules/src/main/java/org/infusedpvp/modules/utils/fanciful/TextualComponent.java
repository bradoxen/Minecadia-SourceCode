package org.infusedpvp.modules.utils.fanciful;

import com.google.common.base.Preconditions;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;

public abstract class TextualComponent implements Cloneable {
  static {
    ConfigurationSerialization.registerClass(ArbitraryTextTypeComponent.class);
    ConfigurationSerialization.registerClass(ComplexTextTypeComponent.class);
  }
  
  static TextualComponent deserialize(Map<String, Object> map) {
    if (map.containsKey("key") && map.size() == 2 && map.containsKey("value"))
      return ArbitraryTextTypeComponent.deserialize(map); 
    if (map.size() >= 2 && map.containsKey("key") && !map.containsKey("value"))
      return ComplexTextTypeComponent.deserialize(map); 
    return null;
  }
  
  static boolean isTextKey(String key) {
    return (key.equals("translate") || key.equals("text") || key.equals("score") || key.equals("selector"));
  }
  
  static boolean isTranslatableText(TextualComponent component) {
    return (component instanceof ComplexTextTypeComponent && component.getKey().equals("translate"));
  }
  
  public static TextualComponent rawText(String textValue) {
    return new ArbitraryTextTypeComponent("text", textValue);
  }
  
  public static TextualComponent localizedText(String translateKey) {
    return new ArbitraryTextTypeComponent("translate", translateKey);
  }
  
  private static void throwUnsupportedSnapshot() {
    throw new UnsupportedOperationException("This feature is only supported in snapshot releases.");
  }
  
  public static TextualComponent selector(String selector) {
    throwUnsupportedSnapshot();
    return new ArbitraryTextTypeComponent("selector", selector);
  }
  
  public String toString() {
    return getReadableString();
  }
  
  public abstract String getKey();
  
  public abstract String getReadableString();
  
  public abstract TextualComponent clone() throws CloneNotSupportedException;
  
  public abstract void writeJson(JsonWriter paramJsonWriter) throws IOException;
  
  private static final class ArbitraryTextTypeComponent extends TextualComponent implements ConfigurationSerializable {
    private String _key;
    
    private String _value;
    
    public ArbitraryTextTypeComponent(String key, String value) {
      setKey(key);
      setValue(value);
    }
    
    public static ArbitraryTextTypeComponent deserialize(Map<String, Object> map) {
      return new ArbitraryTextTypeComponent(map.get("key").toString(), map.get("value").toString());
    }
    
    public String getKey() {
      return this._key;
    }
    
    public void setKey(String key) {
      Preconditions.checkArgument((key != null && !key.isEmpty()), "The key must be specified.");
      this._key = key;
    }
    
    public String getValue() {
      return this._value;
    }
    
    public void setValue(String value) {
      Preconditions.checkArgument((value != null), "The value must be specified.");
      this._value = value;
    }
    
    public TextualComponent clone() throws CloneNotSupportedException {
      return new ArbitraryTextTypeComponent(getKey(), getValue());
    }
    
    public void writeJson(JsonWriter writer) throws IOException {
      writer.name(getKey()).value(getValue());
    }
    
    public Map<String, Object> serialize() {
      return new HashMap<String, Object>() {
          {
            put("key", ArbitraryTextTypeComponent.this.getKey());
            put("value", ArbitraryTextTypeComponent.this.getValue());
          }
        };
    }
    
    public String getReadableString() {
      return getValue();
    }
  }
  
  private static final class ComplexTextTypeComponent extends TextualComponent implements ConfigurationSerializable {
    private String _key;
    
    private Map<String, String> _value;
    
    public ComplexTextTypeComponent(String key, Map<String, String> values) {
      setKey(key);
      setValue(values);
    }
    
    public static ComplexTextTypeComponent deserialize(Map<String, Object> map) {
      String key = null;
      Map<String, String> value = new HashMap<>();
      for (Map.Entry<String, Object> valEntry : map.entrySet()) {
        if (valEntry.getKey().equals("key")) {
          key = (String)valEntry.getValue();
          continue;
        } 
        if (valEntry.getKey().startsWith("value."))
          value.put(valEntry.getKey().substring(6), valEntry.getValue().toString()); 
      } 
      return new ComplexTextTypeComponent(key, value);
    }
    
    public String getKey() {
      return this._key;
    }
    
    public void setKey(String key) {
      Preconditions.checkArgument((key != null && !key.isEmpty()), "The key must be specified.");
      this._key = key;
    }
    
    public Map<String, String> getValue() {
      return this._value;
    }
    
    public void setValue(Map<String, String> value) {
      Preconditions.checkArgument((value != null), "The value must be specified.");
      this._value = value;
    }
    
    public TextualComponent clone() throws CloneNotSupportedException {
      return new ComplexTextTypeComponent(getKey(), getValue());
    }
    
    public void writeJson(JsonWriter writer) throws IOException {
      writer.name(getKey());
      writer.beginObject();
      for (Map.Entry<String, String> jsonPair : this._value.entrySet())
        writer.name(jsonPair.getKey()).value(jsonPair.getValue()); 
      writer.endObject();
    }
    
    public Map<String, Object> serialize() {
      return new HashMap<String, Object>() {
          {
            put("key", ComplexTextTypeComponent.this.getKey());
            for (Map.Entry<String, String> valEntry : ComplexTextTypeComponent.this.getValue().entrySet())
              put("value." + valEntry.getKey(), valEntry.getValue());
          }
        };
    }
    
    public String getReadableString() {
      return getKey();
    }
  }
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */