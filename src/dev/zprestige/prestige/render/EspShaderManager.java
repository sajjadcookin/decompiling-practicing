package dev.zprestige.prestige.render;

import dev.zprestige.prestige.type.ShaderMode;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_583;
import net.minecraft.class_897;
import net.minecraft.class_922;

public class EspShaderManager implements MinecraftAccess {
   private static PostShader activeShader = ShaderMode.NORMAL.getShader();
   public static final Map modelMatchCache = new ConcurrentHashMap();
   public static EntityTypeSet targetTypes = new EntityTypeSet(new class_1299[0]);
   public static boolean enabled = false;
   public static boolean renderInvisible = false;
   private static final Map rendererModelCache = new ConcurrentHashMap();
   private static final Class MISSING_MODEL = Void.class;

   public static void setShaderMode(ShaderMode mode) {
      if (mode != null && mode != ShaderMode.NONE && mode.getShader() != null) {
         activeShader = mode.getShader();
      }
   }

   public static PostShader getActiveShader() {
      return activeShader;
   }

   public static boolean isModelOfTypes(class_583 model, EntityTypeSet types) {
      Class modelClass = model.getClass();
      Boolean cached = (Boolean)modelMatchCache.get(modelClass);
      if (cached != null) {
         return cached;
      } else if (!types.isEmpty() && mc.field_1687 != null) {
         Iterator typeIterator = types.iterator();

         while (true) {
            class_1297 entity;
            boolean discardAfter;
            while (true) {
               if (!typeIterator.hasNext()) {
                  modelMatchCache.put(modelClass, false);
                  return false;
               }

               class_1299 type = (class_1299)typeIterator.next();
               if (type == class_1299.field_6097) {
                  entity = mc.field_1724;
                  discardAfter = false;
                  if (entity == null) {
                     continue;
                  }
                  break;
               } else {
                  entity = createEntity(type);
                  if (entity != null) {
                     discardAfter = true;
                     break;
                  }
               }
            }

            try {
               class_897 renderer = mc.method_1561().method_3953(entity);
               Class rendererModelClass = getRendererModelClass(renderer);
               if (rendererModelClass != null && rendererModelClass == modelClass) {
                  modelMatchCache.put(modelClass, true);
                  return true;
               }
            } finally {
               if (discardAfter) {
                  entity.method_31472();
               }
            }
         }
      } else {
         return false;
      }
   }

   private static class_1297 createEntity(class_1299 type) {
      try {
         return type.method_5883(mc.field_1687, null);
      } catch (Throwable var2) {
         return null;
      }
   }

   private static Class getRendererModelClass(class_897 renderer) {
      Class rendererClass = renderer.getClass();
      Class cached = (Class)rendererModelCache.get(rendererClass);
      if (cached != null) {
         return cached == MISSING_MODEL ? null : cached;
      } else {
         Class modelClass = null;
         if (renderer instanceof class_922 livingRenderer) {
            modelClass = livingRenderer.method_4038().getClass();
         } else {
            for (Field field : rendererClass.getDeclaredFields()) {
               if (class_583.class.isAssignableFrom(field.getType())) {
                  field.setAccessible(true);

                  try {
                     class_583 model = (class_583)field.get(renderer);
                     if (model != null) {
                        modelClass = model.getClass();
                        break;
                     }
                  } catch (IllegalAccessException var10) {
                  }
               }
            }
         }

         rendererModelCache.put(rendererClass, modelClass == null ? MISSING_MODEL : modelClass);
         return modelClass;
      }
   }

   public static boolean isTargetModel(class_583 model) {
      Class modelClass = model.getClass();
      Boolean cached = (Boolean)modelMatchCache.get(modelClass);
      if (cached != null) {
         return cached;
      } else if (!targetTypes.isEmpty() && mc.field_1687 != null) {
         Iterator typeIterator = targetTypes.iterator();

         while (true) {
            class_1297 entity;
            boolean discardAfter;
            while (true) {
               if (!typeIterator.hasNext()) {
                  modelMatchCache.put(modelClass, false);
                  return false;
               }

               class_1299 type = (class_1299)typeIterator.next();
               if (type == class_1299.field_6097) {
                  entity = mc.field_1724;
                  discardAfter = false;
                  if (entity == null) {
                     continue;
                  }
                  break;
               } else {
                  entity = createEntity(type);
                  if (entity != null) {
                     discardAfter = true;
                     break;
                  }
               }
            }

            try {
               class_897 renderer = mc.method_1561().method_3953(entity);
               Class rendererModelClass = getRendererModelClass(renderer);
               if (rendererModelClass != null && rendererModelClass == modelClass) {
                  modelMatchCache.put(modelClass, true);
                  return true;
               }
            } finally {
               if (discardAfter) {
                  entity.method_31472();
               }
            }
         }
      } else {
         return false;
      }
   }

   public static boolean matchesTargetTypes(class_583 model) {
      return isModelOfTypes(model, targetTypes);
   }

   static {
      RenderEvents.AFTER_HUD_RENDER.register((buffers, context) -> {
         if (activeShader != null && enabled) {
            activeShader.renderComposite(buffers, context);
         }
      });
      RenderEvents.WORLD_RENDER.register((worldBuffers, worldContext) -> {
         if (activeShader != null && enabled) {
            activeShader.prepareMask(worldBuffers, worldContext);
         }
      });
   }
}
