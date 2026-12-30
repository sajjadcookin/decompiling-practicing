package net.lenni0451.classtransform.transformer.impl.redirect;

import java.lang.reflect.Modifier;
import java.util.List;
import net.lenni0451.classtransform.exceptions.TransformerException;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Codifier;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

public class CRedirectNew implements IRedirectTarget {
   @Override
   public void inject(
      ClassNode targetClass,
      MethodNode targetMethod,
      ClassNode transformer,
      MethodNode transformerMethod,
      AbstractInsnNode targetNode,
      List<MethodInsnNode> transformerMethodCalls
   ) {
      MethodInsnNode methodInsnNode = (MethodInsnNode)targetNode;
      Type returnType = Types.returnType(transformerMethod.desc);
      Type[] argumentTypes = Types.argumentTypes(transformerMethod.desc);
      Type originalReturnType = Types.type(methodInsnNode.owner);
      Type[] originalArgumentTypes = Types.argumentTypes(methodInsnNode.desc);
      if (!ASMUtils.compareType(originalReturnType, returnType)) {
         throw new TransformerException(transformerMethod, transformer, "does not have same return type as original object")
            .help(Codifier.of(transformerMethod).returnType(originalReturnType).param(null).params(originalArgumentTypes));
      } else {
         boolean cast = !originalReturnType.equals(returnType);
         if (!ASMUtils.compareTypes(originalArgumentTypes, argumentTypes)) {
            throw new TransformerException(transformerMethod, transformer, "does not have same argument types as original constructor")
               .help(Codifier.of(transformerMethod).param(null).params(originalArgumentTypes));
         } else {
            int freeVarIndex = ASMUtils.getFreeVarIndex(targetMethod);
            InsnList[] loadStoreOpcodes = this.getLoadStoreOpcodes(null, methodInsnNode.desc, freeVarIndex);
            InsnList storeOpcodes = loadStoreOpcodes[0];
            InsnList loadOpcodes = loadStoreOpcodes[1];
            targetMethod.instructions.insertBefore(methodInsnNode, storeOpcodes);
            targetMethod.instructions.insertBefore(methodInsnNode, new InsnNode(88));
            if (cast) {
               targetMethod.instructions.insert(methodInsnNode, new TypeInsnNode(192, Types.returnType(methodInsnNode.desc).getInternalName()));
            }

            MethodInsnNode transformerCall;
            if (!Modifier.isStatic(transformerMethod.access)) {
               targetMethod.instructions.insertBefore(methodInsnNode, loadOpcodes);
               targetMethod.instructions.insertBefore(methodInsnNode, new TypeInsnNode(187, transformer.name));
               targetMethod.instructions.insertBefore(methodInsnNode, new InsnNode(89));
               targetMethod.instructions.insertBefore(methodInsnNode, new MethodInsnNode(183, transformer.name, "<init>", "()V", false));
               transformerCall = new MethodInsnNode(
                  Modifier.isInterface(transformer.access) ? 185 : 182, transformer.name, transformerMethod.name, transformerMethod.desc
               );
            } else {
               targetMethod.instructions.insertBefore(methodInsnNode, loadOpcodes);
               transformerCall = new MethodInsnNode(
                  184, transformer.name, transformerMethod.name, transformerMethod.desc, Modifier.isInterface(targetClass.access)
               );
            }

            targetMethod.instructions.set(methodInsnNode, transformerCall);
            transformerMethodCalls.add(transformerCall);
         }
      }
   }
}
