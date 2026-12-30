package net.lenni0451.classtransform.mappings.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.lenni0451.classtransform.mappings.AMapper;
import net.lenni0451.classtransform.mappings.MapperConfig;
import net.lenni0451.classtransform.utils.IOSupplier;
import net.lenni0451.classtransform.utils.mappings.MapRemapper;

public class TinyV2Mapper extends AMapper {
   private final IOSupplier<InputStream> mappingsSupplier;
   private final String from;
   private final String to;

   public TinyV2Mapper(MapperConfig config, InputStream mappingsStream, String from, String to) {
      super(config);
      this.mappingsSupplier = () -> mappingsStream;
      this.from = from;
      this.to = to;
   }

   public TinyV2Mapper(MapperConfig config, File mappingsFile, String from, String to) {
      super(config);
      this.mappingsSupplier = () -> new FileInputStream(mappingsFile);
      this.from = from;
      this.to = to;
   }

   @Override
   protected void init() throws Throwable {
      MapRemapper descriptorRemapper = new MapRemapper();
      List<TinyV2Mapper.TempMapping> tempMappings = new ArrayList<>();
      List<String> lines = this.readLines(this.mappingsSupplier.get());
      int fromIndex = -1;
      int toIndex = -1;
      String currentClass = null;

      for (String line : lines) {
         String trimmedLine = line.trim().replaceAll("\\s{2,}", "\t");
         if (!trimmedLine.isEmpty()) {
            String[] parts = trimmedLine.split("\t");
            if (fromIndex == -1) {
               this.verifyHeader(parts);
               String[] mappingNames = Arrays.copyOfRange(parts, 3, parts.length);
               List<String> mappingNamesList = Arrays.asList(mappingNames);
               fromIndex = mappingNamesList.indexOf(this.from);
               toIndex = mappingNamesList.indexOf(this.to);
               if (fromIndex == -1) {
                  throw new IllegalArgumentException("Unable to find from mapping '" + this.from + "'");
               }

               if (toIndex == -1) {
                  throw new IllegalArgumentException("Unable to find to mapping '" + this.to + "'");
               }
            } else if (line.startsWith("c\t")) {
               String baseName = parts[1];
               currentClass = parts[1 + fromIndex];
               String toName = parts[1 + toIndex];
               descriptorRemapper.addClassMapping(baseName, currentClass);
               this.remapper.addClassMapping(currentClass, toName);
               this.classParsed(baseName, currentClass, toName);
            } else if (line.startsWith("\tf\t")) {
               if (currentClass == null) {
                  throw new IllegalStateException("Field mapping without class mapping");
               }

               String descriptor = parts[1];
               String fromName = parts[2 + fromIndex];
               String toName = parts[2 + toIndex];
               tempMappings.add(new TinyV2Mapper.TempMapping(false, currentClass, fromName, descriptor, toName));
               this.fieldParsed(currentClass, fromName, toName, descriptor);
            } else if (line.startsWith("\tm\t")) {
               if (currentClass == null) {
                  throw new IllegalStateException("Method mapping without class mapping");
               }

               String descriptor = parts[1];
               String fromName = parts[2 + fromIndex];
               String toName = parts[2 + toIndex];
               tempMappings.add(new TinyV2Mapper.TempMapping(true, currentClass, fromName, descriptor, toName));
               this.methodParsed(currentClass, fromName, toName, descriptor);
            } else if (line.startsWith("\t\tp")) {
               this.parseParameter(currentClass, parts);
            } else {
               if (!trimmedLine.startsWith("c")) {
                  throw new IllegalStateException("Unknown line: " + line);
               }

               this.parseComment(currentClass, line, parts);
            }
         }
      }

      for (TinyV2Mapper.TempMapping tempMapping : tempMappings) {
         if (tempMapping.method) {
            this.remapper.addMethodMapping(tempMapping.owner, tempMapping.name, descriptorRemapper.mapMethodDesc(tempMapping.descriptor), tempMapping.newName);
         } else {
            this.remapper.addFieldMapping(tempMapping.owner, tempMapping.name, descriptorRemapper.mapDesc(tempMapping.descriptor), tempMapping.newName);
         }
      }

      this.postInit(descriptorRemapper);
   }

   private void verifyHeader(String[] parts) {
      if (!parts[0].equals("tiny")) {
         throw new IllegalStateException("Invalid tiny header (magic)");
      } else if (!parts[1].equals("2")) {
         throw new IllegalStateException("Invalid tiny header (major version)");
      } else if (!parts[2].equals("0")) {
         throw new IllegalStateException("Invalid tiny header (minor version)");
      } else if (parts.length < 5) {
         throw new IllegalStateException("Invalid tiny header (missing columns)");
      }
   }

   protected void classParsed(String baseName, String fromName, String toName) {
   }

   protected void fieldParsed(String currentClass, String fromName, String toName, String descriptor) {
   }

   protected void methodParsed(String currentClass, String fromName, String toName, String descriptor) {
   }

   protected void parseParameter(String currentClass, String[] parts) {
   }

   protected void parseComment(String currentClass, String line, String[] parts) {
   }

   protected void postInit(MapRemapper descriptorRemapper) {
   }

   private static class TempMapping {
      private final boolean method;
      private final String owner;
      private final String name;
      private final String descriptor;
      private final String newName;

      private TempMapping(boolean method, String owner, String name, String descriptor, String newName) {
         this.method = method;
         this.owner = owner;
         this.name = name;
         this.descriptor = descriptor;
         this.newName = newName;
      }
   }
}
