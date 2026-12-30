package net.lenni0451.classtransform.transformer.impl;

import java.lang.reflect.Modifier;
import java.util.function.BiConsumer;
import net.lenni0451.classtransform.TransformerManager;
import net.lenni0451.classtransform.annotations.CStub;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.transformer.types.RemovingAnnotationHandler;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Codifier;
import net.lenni0451.classtransform.utils.MemberDeclaration;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CStubAnnotationHandler extends RemovingAnnotationHandler<CStub> {
   public CStubAnnotationHandler() {
      super(CStub.class);
   }

   public void transform(
      CStub annotation, TransformerManager transformerManager, ClassNode transformedClass, ClassNode transformer, MethodNode transformerMethod
   ) {
      if (!Modifier.isStatic(transformerMethod.access)) {
         throw TransformerException.wrongStaticAccess(transformerMethod, transformer, true);
      } else {
         Type[] stubArgs = Type.getArgumentTypes(transformerMethod.desc);
         Type stubReturn = Type.getReturnType(transformerMethod.desc);
         MemberDeclaration memberDeclaration = ASMUtils.splitMemberDeclaration(annotation.value());
         if (memberDeclaration == null) {
            throw TransformerException.invalidMemberDeclaration(transformerMethod, transformer, annotation.value());
         } else {
            ClassNode stubOwner = null;
            if (annotation.memberValidation()) {
               try {
                  stubOwner = ASMUtils.fromBytes(transformerManager.getClassProvider().getClass(memberDeclaration.getOwner()));
               } catch (Throwable var19) {
                  throw new TransformerException(transformerMethod, transformer, "has unknown stub class '" + memberDeclaration.getOwner() + "'");
               }
            }

            BiConsumer<MethodNode, InsnList> instructionGenerator;
            if (memberDeclaration.isFieldMapping()) {
               boolean isStatic;
               if (annotation.memberValidation()) {
                  FieldNode field = ASMUtils.getField(stubOwner, memberDeclaration.getName(), memberDeclaration.getDesc());
                  if (field == null) {
                     throw new TransformerException(transformerMethod, transformer, "has unknown stub field '" + memberDeclaration.getName() + "'");
                  }

                  isStatic = Modifier.isStatic(field.access);
                  if (annotation.access() == CStub.Access.STATIC && !isStatic) {
                     throw new TransformerException(
                        transformerMethod, transformer, "has static stub field '" + memberDeclaration.getName() + "' but the field is not static"
                     );
                  }

                  if (annotation.access() == CStub.Access.NON_STATIC && isStatic) {
                     throw new TransformerException(
                        transformerMethod, transformer, "has non-static stub field '" + memberDeclaration.getName() + "' but the field is static"
                     );
                  }
               } else {
                  if (annotation.access() == CStub.Access.AUTO) {
                     throw new TransformerException(transformerMethod, transformer, "has invalid access type AUTO");
                  }

                  isStatic = annotation.access() == CStub.Access.STATIC;
               }

               Type memberType = Type.getType(memberDeclaration.getDesc());
               if (isStatic) {
                  if (stubArgs.length == 0 && ASMUtils.compareType(memberType, stubReturn)) {
                     instructionGenerator = (methodx, instructionsx) -> {
                        instructionsx.add(new FieldInsnNode(178, memberDeclaration.getOwner(), memberDeclaration.getName(), memberDeclaration.getDesc()));
                        if (!stubReturn.equals(memberType)) {
                           instructionsx.add(ASMUtils.getCast(stubReturn));
                        }
                     };
                  } else {
                     if (stubArgs.length != 1 || !ASMUtils.compareType(memberType, stubArgs[0]) || !stubReturn.equals(Type.VOID_TYPE)) {
                        String getHelp = Codifier.get().access(264).returnType(memberType).name(transformerMethod.name).build();
                        String setHelp = Codifier.get().access(264).returnType(Type.VOID_TYPE).param(memberType).name(transformerMethod.name).build();
                        throw new TransformerException(transformerMethod, transformer, "has invalid signature").help("'" + getHelp + "' or '" + setHelp + "'");
                     }

                     instructionGenerator = (methodx, instructionsx) -> {
                        if (!stubArgs[0].equals(memberType)) {
                           instructionsx.add(ASMUtils.getCast(memberType));
                        }

                        instructionsx.add(new FieldInsnNode(179, memberDeclaration.getOwner(), memberDeclaration.getName(), memberDeclaration.getDesc()));
                     };
                  }
               } else {
                  Type memberOwnerType = Type.getObjectType(memberDeclaration.getOwner());
                  if (stubArgs.length == 1 && ASMUtils.compareType(memberOwnerType, stubArgs[0]) && ASMUtils.compareType(memberType, stubReturn)) {
                     instructionGenerator = (methodx, instructionsx) -> {
                        if (!memberOwnerType.equals(stubArgs[0])) {
                           instructionsx.add(ASMUtils.getCast(memberOwnerType));
                        }

                        instructionsx.add(new FieldInsnNode(180, memberDeclaration.getOwner(), memberDeclaration.getName(), memberDeclaration.getDesc()));
                        if (!stubReturn.equals(memberType)) {
                           instructionsx.add(ASMUtils.getCast(stubReturn));
                        }
                     };
                  } else {
                     if (stubArgs.length != 2
                        || !ASMUtils.compareType(memberOwnerType, stubArgs[0])
                        || !ASMUtils.compareType(memberType, stubArgs[1])
                        || !stubReturn.equals(Type.VOID_TYPE)) {
                        String getHelp = Codifier.get().access(264).returnType(memberType).param(memberOwnerType).name(transformerMethod.name).build();
                        String setHelp = Codifier.get()
                           .access(264)
                           .returnType(Type.VOID_TYPE)
                           .params(memberOwnerType, memberType)
                           .name(transformerMethod.name)
                           .build();
                        throw new TransformerException(transformerMethod, transformer, "has invalid parameters").help("'" + getHelp + "' or '" + setHelp + "'");
                     }

                     instructionGenerator = (methodx, instructionsx) -> {
                        if (!memberOwnerType.equals(stubArgs[0])) {
                           instructionsx.add(ASMUtils.swap(stubArgs[0], stubArgs[1]));
                           instructionsx.add(ASMUtils.getCast(memberOwnerType));
                           instructionsx.add(ASMUtils.swap(stubArgs[1], memberOwnerType));
                        }

                        if (!memberType.equals(stubArgs[1])) {
                           instructionsx.add(ASMUtils.getCast(memberType));
                        }

                        instructionsx.add(new FieldInsnNode(181, memberDeclaration.getOwner(), memberDeclaration.getName(), memberDeclaration.getDesc()));
                     };
                  }
               }
            } else {
               boolean isStaticx;
               if (annotation.memberValidation()) {
                  MethodNode method = ASMUtils.getMethod(stubOwner, memberDeclaration.getName(), memberDeclaration.getDesc());
                  if (method == null) {
                     throw new TransformerException(transformerMethod, transformer, "has unknown stub method '" + memberDeclaration.getName() + "'");
                  }

                  isStaticx = Modifier.isStatic(method.access);
                  if (annotation.access() == CStub.Access.STATIC && !isStaticx) {
                     throw new TransformerException(
                        transformerMethod, transformer, "has static stub method '" + memberDeclaration.getName() + "' but the method is not static"
                     );
                  }

                  if (annotation.access() == CStub.Access.NON_STATIC && isStaticx) {
                     throw new TransformerException(
                        transformerMethod, transformer, "has non-static stub method '" + memberDeclaration.getName() + "' but the method is static"
                     );
                  }
               } else {
                  if (annotation.access() == CStub.Access.AUTO) {
                     throw new TransformerException(transformerMethod, transformer, "has invalid access type AUTO");
                  }

                  isStaticx = annotation.access() == CStub.Access.STATIC;
               }

               Type[] memberArgs = Type.getArgumentTypes(memberDeclaration.getDesc());
               Type memberReturn = Type.getReturnType(memberDeclaration.getDesc());
               if (isStaticx) {
                  if (!ASMUtils.compareTypes(stubArgs, memberArgs) || !ASMUtils.compareType(stubReturn, memberReturn)) {
                     throw new TransformerException(transformerMethod, transformer, "has invalid parameters")
                        .help(Codifier.get().access(264).returnType(memberReturn).params(memberArgs).name(transformerMethod.name));
                  }

                  instructionGenerator = (methodx, instructionsx) -> {
                     int currentArgIndex = ASMUtils.getFreeVarIndex(methodx);
                     int[] argsIndices = new int[stubArgs.length];

                     for (int i = stubArgs.length - 1; i >= 0; i--) {
                        argsIndices[i] = currentArgIndex;
                        instructionsx.add(new VarInsnNode(stubArgs[i].getOpcode(54), currentArgIndex));
                        currentArgIndex += stubArgs[i].getSize();
                     }

                     for (int i = 0; i < memberArgs.length; i++) {
                        instructionsx.add(new VarInsnNode(memberArgs[i].getOpcode(21), argsIndices[i]));
                        if (!memberArgs[i].equals(stubArgs[i])) {
                           instructionsx.add(ASMUtils.getCast(memberArgs[i]));
                        }
                     }

                     instructionsx.add(new MethodInsnNode(184, memberDeclaration.getOwner(), memberDeclaration.getName(), memberDeclaration.getDesc()));
                  };
               } else {
                  Type memberOwnerType = Type.getObjectType(memberDeclaration.getOwner());
                  if (!ASMUtils.compareTypes(memberArgs, stubArgs, true, memberOwnerType) || !ASMUtils.compareType(stubReturn, memberReturn)) {
                     throw new TransformerException(transformerMethod, transformer, "has invalid parameters")
                        .help(Codifier.get().access(264).returnType(memberReturn).param(memberOwnerType).params(memberArgs).name(transformerMethod.name));
                  }

                  instructionGenerator = (methodx, instructionsx) -> {
                     int currentArgIndex = ASMUtils.getFreeVarIndex(methodx);
                     int[] argsIndices = new int[stubArgs.length];

                     for (int i = stubArgs.length - 1; i >= 0; i--) {
                        argsIndices[i] = currentArgIndex;
                        instructionsx.add(new VarInsnNode(stubArgs[i].getOpcode(54), currentArgIndex));
                        currentArgIndex += stubArgs[i].getSize();
                     }

                     instructionsx.add(new VarInsnNode(memberOwnerType.getOpcode(21), argsIndices[0]));
                     if (!memberOwnerType.equals(stubArgs[0])) {
                        instructionsx.add(ASMUtils.getCast(memberOwnerType));
                     }

                     for (int i = 0; i < memberArgs.length; i++) {
                        instructionsx.add(new VarInsnNode(memberArgs[i].getOpcode(21), argsIndices[i + 1]));
                        if (!memberArgs[i].equals(stubArgs[i + 1])) {
                           instructionsx.add(ASMUtils.getCast(memberArgs[i]));
                        }
                     }

                     instructionsx.add(new MethodInsnNode(182, memberDeclaration.getOwner(), memberDeclaration.getName(), memberDeclaration.getDesc()));
                  };
               }
            }

            for (MethodNode methodx : transformer.methods) {
               for (AbstractInsnNode instruction : methodx.instructions.toArray()) {
                  if (instruction instanceof MethodInsnNode methodInsn
                     && methodInsn.getOpcode() == 184
                     && methodInsn.owner.equals(transformer.name)
                     && methodInsn.name.equals(transformerMethod.name)
                     && methodInsn.desc.equals(transformerMethod.desc)) {
                     InsnList instructions = new InsnList();
                     instructionGenerator.accept(methodx, instructions);
                     methodx.instructions.insert(instruction, instructions);
                     methodx.instructions.remove(instruction);
                  }
               }
            }
         }
      }
   }
}
