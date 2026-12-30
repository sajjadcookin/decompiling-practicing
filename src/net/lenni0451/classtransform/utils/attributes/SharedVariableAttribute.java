package net.lenni0451.classtransform.utils.attributes;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.ByteVector;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Type;

public class SharedVariableAttribute extends Attribute {
   public static final String NAME = "ClassTransformSharedVariable";
   private final List<SharedVariableAttribute.SharedVariable> variables = new ArrayList<>();

   public SharedVariableAttribute() {
      super("ClassTransformSharedVariable");
   }

   public SharedVariableAttribute(Attribute attribute) throws IOException {
      this();
      SharedVariableAttribute.Serializer.read(AttributeAccessor.getContent(attribute), this);
   }

   public SharedVariableAttribute.SharedVariable addVariable(String transformer, String name, int index, Type type, boolean global) {
      SharedVariableAttribute.SharedVariable sharedVariable = new SharedVariableAttribute.SharedVariable(transformer, name, index, type, global);
      this.variables.add(sharedVariable);
      return sharedVariable;
   }

   public SharedVariableAttribute.SharedVariable getVariableIndex(String transformer, String name, boolean global) {
      for (SharedVariableAttribute.SharedVariable variable : this.variables) {
         if (variable.name.equals(name) && global == variable.global) {
            if (global) {
               return variable;
            }

            if (variable.transformer.equals(transformer)) {
               return variable;
            }
         }
      }

      return null;
   }

   protected ByteVector write(ClassWriter classWriter, byte[] code, int codeLength, int maxStack, int maxLocals) {
      return AttributeAccessor.newByteVector(SharedVariableAttribute.Serializer.write(this));
   }

   private static class Serializer {
      public static byte[] write(SharedVariableAttribute attribute) {
         try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutput dos = new DataOutputStream(baos);
            dos.writeInt(attribute.variables.size());

            for (SharedVariableAttribute.SharedVariable sharedVariable : attribute.variables) {
               dos.writeUTF(sharedVariable.getTransformer());
               dos.writeUTF(sharedVariable.getName());
               dos.writeInt(sharedVariable.getVariableIndex());
               dos.writeUTF(sharedVariable.getType().getInternalName());
               dos.writeBoolean(sharedVariable.isGlobal());
            }

            return baos.toByteArray();
         } catch (Throwable var5) {
            throw var5;
         }
      }

      public static SharedVariableAttribute read(byte[] data, SharedVariableAttribute attribute) throws IOException {
         DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
         int size = dis.readInt();

         for (int i = 0; i < size; i++) {
            String transformer = dis.readUTF();
            String name = dis.readUTF();
            int variableIndex = dis.readInt();
            Type type = Type.getObjectType(dis.readUTF());
            boolean global = dis.readBoolean();
            attribute.addVariable(transformer, name, variableIndex, type, global);
         }

         return attribute;
      }
   }

   public static class SharedVariable {
      private final String transformer;
      private final String name;
      private final int variableIndex;
      private final Type type;
      private final boolean global;

      private SharedVariable(String transformer, String name, int variableIndex, Type type, boolean global) {
         this.transformer = transformer;
         this.name = name;
         this.variableIndex = variableIndex;
         this.type = type;
         this.global = global;
      }

      public String getTransformer() {
         return this.transformer;
      }

      public String getName() {
         return this.name;
      }

      public int getVariableIndex() {
         return this.variableIndex;
      }

      public Type getType() {
         return this.type;
      }

      public boolean isGlobal() {
         return this.global;
      }
   }
}
