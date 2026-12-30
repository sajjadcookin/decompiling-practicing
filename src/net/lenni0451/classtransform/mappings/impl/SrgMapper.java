package net.lenni0451.classtransform.mappings.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.lenni0451.classtransform.mappings.AMapper;
import net.lenni0451.classtransform.mappings.MapperConfig;
import net.lenni0451.classtransform.utils.IOSupplier;

public class SrgMapper extends AMapper {
   private static final String CLASS_LINE = "^CL: (\\S+) (\\S+)$";
   private static final String FIELD_LINE = "^FD: (\\S+)/(\\S+) (\\S+)/(\\S+)$";
   private static final String METHOD_LINE = "^MD: (\\S+)/(\\S+) (\\(\\S*\\)\\S+) (\\S+)/(\\S+) (\\(\\S*\\)\\S+)$";
   private final IOSupplier<InputStream> mappingsSupplier;

   public SrgMapper(MapperConfig config, InputStream mappingsStream) {
      super(config);
      this.mappingsSupplier = () -> mappingsStream;
   }

   public SrgMapper(MapperConfig config, File mappingsFile) {
      super(config);
      this.mappingsSupplier = () -> new FileInputStream(mappingsFile);
   }

   @Override
   protected void init() throws Throwable {
      for (String line : this.readLines(this.mappingsSupplier.get())) {
         if (!line.trim().isEmpty()) {
            String error = null;
            if (line.matches("^CL: (\\S+) (\\S+)$")) {
               Matcher m = Pattern.compile("^CL: (\\S+) (\\S+)$").matcher(line);
               if (m.find()) {
                  String obfName = m.group(1);
                  String deobfName = m.group(2);
                  this.remapper.addClassMapping(obfName, deobfName);
               } else {
                  error = "Could not parse class line: " + line;
               }
            } else if (line.matches("^FD: (\\S+)/(\\S+) (\\S+)/(\\S+)$")) {
               Matcher m = Pattern.compile("^FD: (\\S+)/(\\S+) (\\S+)/(\\S+)$").matcher(line);
               if (m.find()) {
                  String obfOwner = m.group(1);
                  String obfName = m.group(2);
                  String deobfName = m.group(4);
                  this.remapper.addFieldMapping(obfOwner, obfName, deobfName);
               } else {
                  error = "Could not parse field line: " + line;
               }
            } else if (line.matches("^MD: (\\S+)/(\\S+) (\\(\\S*\\)\\S+) (\\S+)/(\\S+) (\\(\\S*\\)\\S+)$")) {
               Matcher m = Pattern.compile("^MD: (\\S+)/(\\S+) (\\(\\S*\\)\\S+) (\\S+)/(\\S+) (\\(\\S*\\)\\S+)$").matcher(line);
               if (m.find()) {
                  String obfOwner = m.group(1);
                  String obfName = m.group(2);
                  String obfDesc = m.group(3);
                  String deobfName = m.group(5);
                  this.remapper.addMethodMapping(obfOwner, obfName, obfDesc, deobfName);
               } else {
                  error = "Could not parse method line: " + line;
               }
            } else {
               error = "Unknown line: " + line;
            }

            if (error != null) {
               throw new IllegalStateException(error);
            }
         }
      }
   }
}
