package org.infusedpvp.commons.utils;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import javax.net.ssl.HttpsURLConnection;

public class WebHookUtils {
   private final String url;
   private final List<WebHookUtils.EmbedObject> embeds = new ArrayList();
   private String content;
   private String username;
   private String avatarUrl;
   private boolean tts;

   public WebHookUtils(String url) {
      this.url = url;
   }

   public void setContent(String content) {
      this.content = content;
   }

   public void setUsername(String username) {
      this.username = username;
   }

   public void setAvatarUrl(String avatarUrl) {
      this.avatarUrl = avatarUrl;
   }

   public void setTts(boolean tts) {
      this.tts = tts;
   }

   public void addEmbed(WebHookUtils.EmbedObject embed) {
      this.embeds.add(embed);
   }

   public void execute() throws IOException {
      if (this.content == null && this.embeds.isEmpty()) {
         throw new IllegalArgumentException("Set content or add at least one EmbedObject");
      } else {
         WebHookUtils.JSONObject json = new WebHookUtils.JSONObject();
         json.put("content", this.content);
         json.put("username", this.username);
         json.put("avatar_url", this.avatarUrl);
         json.put("tts", this.tts);
         if (!this.embeds.isEmpty()) {
            ArrayList<WebHookUtils.JSONObject> embedObjects = new ArrayList();
            Iterator var3 = this.embeds.iterator();

            while(var3.hasNext()) {
               WebHookUtils.EmbedObject embed = (WebHookUtils.EmbedObject)var3.next();
               WebHookUtils.JSONObject jsonEmbed = new WebHookUtils.JSONObject();
               jsonEmbed.put("title", embed.getTitle());
               jsonEmbed.put("description", embed.getDescription());
               jsonEmbed.put("url", embed.getUrl());
               if (embed.getColor() != null) {
                  Color color = embed.getColor();
                  int rgb = color.getRed();
                  rgb = (rgb << 8) + color.getGreen();
                  rgb = (rgb << 8) + color.getBlue();
                  jsonEmbed.put("color", rgb);
               }

               WebHookUtils.EmbedObject.Footer footer = embed.getFooter();
               WebHookUtils.EmbedObject.Image image = embed.getImage();
               WebHookUtils.EmbedObject.Thumbnail thumbnail = embed.getThumbnail();
               WebHookUtils.EmbedObject.Author author = embed.getAuthor();
               List<WebHookUtils.EmbedObject.Field> fields = embed.getFields();
               WebHookUtils.JSONObject jsonAuthor;
               if (footer != null) {
                  jsonAuthor = new WebHookUtils.JSONObject();
                  jsonAuthor.put("text", footer.getText());
                  jsonAuthor.put("icon_url", footer.getIconUrl());
                  jsonEmbed.put("footer", jsonAuthor);
               }

               if (image != null) {
                  jsonAuthor = new WebHookUtils.JSONObject();
                  jsonAuthor.put("url", image.getUrl());
                  jsonEmbed.put("image", jsonAuthor);
               }

               if (thumbnail != null) {
                  jsonAuthor = new WebHookUtils.JSONObject();
                  jsonAuthor.put("url", thumbnail.getUrl());
                  jsonEmbed.put("thumbnail", jsonAuthor);
               }

               if (author != null) {
                  jsonAuthor = new WebHookUtils.JSONObject();
                  jsonAuthor.put("name", author.getName());
                  jsonAuthor.put("url", author.getUrl());
                  jsonAuthor.put("icon_url", author.getIconUrl());
                  jsonEmbed.put("author", jsonAuthor);
               }

               ArrayList<WebHookUtils.JSONObject> jsonFields = new ArrayList();
               Iterator var12 = fields.iterator();

               while(var12.hasNext()) {
                  WebHookUtils.EmbedObject.Field field = (WebHookUtils.EmbedObject.Field)var12.next();
                  WebHookUtils.JSONObject jsonField = new WebHookUtils.JSONObject();
                  jsonField.put("name", field.getName());
                  jsonField.put("value", field.getValue());
                  jsonField.put("inline", field.isInline());
                  jsonFields.add(jsonField);
               }

               jsonEmbed.put("fields", jsonFields.toArray());
               embedObjects.add(jsonEmbed);
            }

            json.put("embeds", embedObjects.toArray());
         }

         URL url = new URL(this.url);
         HttpsURLConnection connection = (HttpsURLConnection)url.openConnection();
         connection.addRequestProperty("Content-Type", "application/json");
         connection.addRequestProperty("User-Agent", "Java-DiscordWebhook-BY-Gelox_");
         connection.setDoOutput(true);
         connection.setRequestMethod("POST");
         OutputStream stream = connection.getOutputStream();
         stream.write(json.toString().getBytes(StandardCharsets.UTF_8));
         stream.flush();
         stream.close();
         connection.getInputStream().close();
         connection.disconnect();
      }
   }

   private class JSONObject {
      private final HashMap<String, Object> map;

      private JSONObject() {
         this.map = new HashMap();
      }

      void put(String key, Object value) {
         if (value != null) {
            this.map.put(key, value);
         }

      }

      public String toString() {
         StringBuilder builder = new StringBuilder();
         Set<Entry<String, Object>> entrySet = this.map.entrySet();
         builder.append("{");
         int i = 0;
         Iterator var4 = entrySet.iterator();

         while(var4.hasNext()) {
            Entry<String, Object> entry = (Entry)var4.next();
            Object val = entry.getValue();
            builder.append(this.quote((String)entry.getKey())).append(":");
            if (val instanceof String) {
               builder.append(this.quote(String.valueOf(val)));
            } else if (val instanceof Integer) {
               builder.append(Integer.valueOf(String.valueOf(val)));
            } else if (val instanceof Boolean) {
               builder.append(val);
            } else if (val instanceof WebHookUtils.JSONObject) {
               builder.append(val);
            } else if (val.getClass().isArray()) {
               builder.append("[");
               int len = Array.getLength(val);

               for(int j = 0; j < len; ++j) {
                  builder.append(Array.get(val, j).toString()).append(j != len - 1 ? "," : "");
               }

               builder.append("]");
            }

            ++i;
            builder.append(i == entrySet.size() ? "}" : ",");
         }

         return builder.toString();
      }

      private String quote(String string) {
         return "\"" + string + "\"";
      }

      // $FF: synthetic method
      JSONObject(Object x1) {
         this();
      }
   }

   public static class EmbedObject {
      private final List<WebHookUtils.EmbedObject.Field> fields = new ArrayList();
      private String title;
      private String description;
      private String url;
      private Color color;
      private WebHookUtils.EmbedObject.Footer footer;
      private WebHookUtils.EmbedObject.Thumbnail thumbnail;
      private WebHookUtils.EmbedObject.Image image;
      private WebHookUtils.EmbedObject.Author author;

      public String getTitle() {
         return this.title;
      }

      public WebHookUtils.EmbedObject setTitle(String title) {
         this.title = title;
         return this;
      }

      public String getDescription() {
         return this.description;
      }

      public WebHookUtils.EmbedObject setDescription(String description) {
         this.description = description;
         return this;
      }

      public String getUrl() {
         return this.url;
      }

      public WebHookUtils.EmbedObject setUrl(String url) {
         this.url = url;
         return this;
      }

      public Color getColor() {
         return this.color;
      }

      public WebHookUtils.EmbedObject setColor(Color color) {
         this.color = color;
         return this;
      }

      public WebHookUtils.EmbedObject.Footer getFooter() {
         return this.footer;
      }

      public WebHookUtils.EmbedObject.Thumbnail getThumbnail() {
         return this.thumbnail;
      }

      public WebHookUtils.EmbedObject setThumbnail(String url) {
         this.thumbnail = new WebHookUtils.EmbedObject.Thumbnail(url);
         return this;
      }

      public WebHookUtils.EmbedObject.Image getImage() {
         return this.image;
      }

      public WebHookUtils.EmbedObject setImage(String url) {
         this.image = new WebHookUtils.EmbedObject.Image(url);
         return this;
      }

      public WebHookUtils.EmbedObject.Author getAuthor() {
         return this.author;
      }

      public List<WebHookUtils.EmbedObject.Field> getFields() {
         return this.fields;
      }

      public WebHookUtils.EmbedObject setFooter(String text, String icon) {
         this.footer = new WebHookUtils.EmbedObject.Footer(text, icon);
         return this;
      }

      public WebHookUtils.EmbedObject setAuthor(String name, String url, String icon) {
         this.author = new WebHookUtils.EmbedObject.Author(name, url, icon);
         return this;
      }

      public WebHookUtils.EmbedObject addField(String name, String value, boolean inline) {
         this.fields.add(new WebHookUtils.EmbedObject.Field(name, value, inline));
         return this;
      }

      private class Field {
         private final String name;
         private final String value;
         private final boolean inline;

         private Field(String name, String value, boolean inline) {
            this.name = name;
            this.value = value;
            this.inline = inline;
         }

         private String getName() {
            return this.name;
         }

         private String getValue() {
            return this.value;
         }

         private boolean isInline() {
            return this.inline;
         }

         // $FF: synthetic method
         Field(String x1, String x2, boolean x3, Object x4) {
            this(x1, x2, x3);
         }
      }

      private class Author {
         private final String name;
         private final String url;
         private final String iconUrl;

         private Author(String name, String url, String iconUrl) {
            this.name = name;
            this.url = url;
            this.iconUrl = iconUrl;
         }

         private String getName() {
            return this.name;
         }

         private String getUrl() {
            return this.url;
         }

         private String getIconUrl() {
            return this.iconUrl;
         }

         // $FF: synthetic method
         Author(String x1, String x2, String x3, Object x4) {
            this(x1, x2, x3);
         }
      }

      private class Image {
         private final String url;

         private Image(String url) {
            this.url = url;
         }

         private String getUrl() {
            return this.url;
         }

         // $FF: synthetic method
         Image(String x1, Object x2) {
            this(x1);
         }
      }

      private class Thumbnail {
         private final String url;

         private Thumbnail(String url) {
            this.url = url;
         }

         private String getUrl() {
            return this.url;
         }

         // $FF: synthetic method
         Thumbnail(String x1, Object x2) {
            this(x1);
         }
      }

      private class Footer {
         private final String text;
         private final String iconUrl;

         private Footer(String text, String iconUrl) {
            this.text = text;
            this.iconUrl = iconUrl;
         }

         private String getText() {
            return this.text;
         }

         private String getIconUrl() {
            return this.iconUrl;
         }

         // $FF: synthetic method
         Footer(String x1, String x2, Object x3) {
            this(x1, x2);
         }
      }
   }
}
