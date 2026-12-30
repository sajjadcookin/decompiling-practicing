package net.lenni0451.classtransform.targets.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.lenni0451.classtransform.annotations.CSlice;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.targets.IInjectionTarget;
import net.lenni0451.classtransform.utils.ASMUtils;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class ConstantTarget implements IInjectionTarget {
   @Override
   public List<AbstractInsnNode> getTargets(Map<String, IInjectionTarget> injectionTargets, MethodNode method, CTarget target, CSlice slice) {
      List<AbstractInsnNode> targets = new ArrayList<>();
      List<AbstractInsnNode> instructions = this.getSlice(injectionTargets, method, slice);
      if (target.target().equalsIgnoreCase("null")) {
         this.findNull(targets, instructions);
      } else if (target.target().toLowerCase(Locale.ROOT).startsWith("int")) {
         this.findInt(targets, instructions, target.target());
      } else if (target.target().toLowerCase(Locale.ROOT).startsWith("long")) {
         this.findLong(targets, instructions, target.target());
      } else if (target.target().toLowerCase(Locale.ROOT).startsWith("float")) {
         this.findFloat(targets, instructions, target.target());
      } else if (target.target().toLowerCase(Locale.ROOT).startsWith("double")) {
         this.findDouble(targets, instructions, target.target());
      } else if (target.target().toLowerCase(Locale.ROOT).startsWith("string")) {
         this.findString(targets, instructions, target.target());
      } else {
         if (!target.target().toLowerCase(Locale.ROOT).startsWith("type")) {
            throw new IllegalArgumentException("Unknown constant type '" + target.target() + "'");
         }

         this.findType(targets, instructions, target.target());
      }

      if (target.ordinal() != -1) {
         return target.ordinal() >= 0 && target.ordinal() < targets.size() ? Collections.singletonList(targets.get(target.ordinal())) : Collections.emptyList();
      } else {
         return targets;
      }
   }

   private void findNull(List<AbstractInsnNode> targets, List<AbstractInsnNode> instructions) {
      for (AbstractInsnNode instruction : instructions) {
         if (instruction.getOpcode() == 1) {
            targets.add(instruction);
         }
      }
   }

   private void findInt(List<AbstractInsnNode> targets, List<AbstractInsnNode> instructions, String value) {
      int val = this.parse(value, "int", len -> len == 2, Integer::parseInt);

      for (AbstractInsnNode instruction : instructions) {
         Number number = ASMUtils.getNumber(instruction);
         if ((number instanceof Byte || number instanceof Short || number instanceof Integer) && number.intValue() == val) {
            targets.add(instruction);
         }
      }
   }

   private void findLong(List<AbstractInsnNode> targets, List<AbstractInsnNode> instructions, String value) {
      long val = this.parse(value, "long", len -> len == 2, Long::parseLong);

      for (AbstractInsnNode instruction : instructions) {
         Number number = ASMUtils.getNumber(instruction);
         if (number instanceof Long && number.longValue() == val) {
            targets.add(instruction);
         }
      }
   }

   private void findFloat(List<AbstractInsnNode> targets, List<AbstractInsnNode> instructions, String value) {
      float val = this.parse(value, "float", len -> len == 2, Float::parseFloat);

      for (AbstractInsnNode instruction : instructions) {
         Number number = ASMUtils.getNumber(instruction);
         if (number instanceof Float && number.floatValue() == val) {
            targets.add(instruction);
         }
      }
   }

   private void findDouble(List<AbstractInsnNode> targets, List<AbstractInsnNode> instructions, String value) {
      double val = this.parse(value, "double", len -> len == 2, Double::parseDouble);

      for (AbstractInsnNode instruction : instructions) {
         Number number = ASMUtils.getNumber(instruction);
         if (number instanceof Double && number.doubleValue() == val) {
            targets.add(instruction);
         }
      }
   }

   private void findString(List<AbstractInsnNode> targets, List<AbstractInsnNode> instructions, String value) {
      String val = this.parse(value, "String", len -> len >= 2, s -> s);

      for (AbstractInsnNode instruction : instructions) {
         if (instruction instanceof LdcInsnNode && val.equals(((LdcInsnNode)instruction).cst)) {
            targets.add(instruction);
         }
      }
   }

   private void findType(List<AbstractInsnNode> targets, List<AbstractInsnNode> instructions, String value) {
      Type val = this.parse(value, "type", len -> len == 2, Type::getType);

      for (AbstractInsnNode instruction : instructions) {
         if (instruction instanceof LdcInsnNode && val.equals(((LdcInsnNode)instruction).cst)) {
            targets.add(instruction);
         }
      }
   }

   private <T> T parse(String value, String constantName, Function<Integer, Boolean> sizeChecker, Function<String, T> parser) {
      String[] parts = value.split(" ");
      if (!sizeChecker.apply(parts.length)) {
         throw new IllegalArgumentException(constantName + " constant does not have " + this.getAorAN(constantName) + " " + constantName + " as argument");
      } else {
         String unparsedVal = value.substring(parts[0].length() + 1);

         try {
            return parser.apply(unparsedVal);
         } catch (Throwable var9) {
            throw new IllegalArgumentException(constantName + " constant value can not be parsed as " + this.getAorAN(constantName) + " " + constantName);
         }
      }
   }

   private String getAorAN(String s) {
      char c = s.toUpperCase().charAt(0);
      return c != 'A' && c != 'E' && c != 'I' && c != 'O' && c != 'U' ? "a" : "an";
   }
}
