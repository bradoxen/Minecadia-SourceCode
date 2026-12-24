package org.infusedpvp.modules.utils.fanciful;

import com.google.gson.stream.JsonWriter;
import java.io.IOException;

interface JsonRepresentedObject {
  void writeJson(JsonWriter paramJsonWriter) throws IOException;
}


/*
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.2.26
 */