package net.lenni0451.classtransform.transformer.impl.redirect;

import java.util.List;
import net.lenni0451.classtransform.utils.ASMUtils;
import net.lenni0451.classtransform.utils.Types;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public interface IRedirectTarget {
   void inject(ClassNode var1, MethodNode var2, ClassNode var3, MethodNode var4, AbstractInsnNode var5, List<MethodInsnNode> var6);

   default InsnList[] getLoadStoreOpcodes(String owner, String desc, int freeVarIndex) {
      InsnList storeOpcodes = new InsnList();
      InsnList loadOpcodes = new InsnList();
      if (owner != null) {
         Type ownerType = Types.type(owner);
         storeOpcodes.add(new VarInsnNode(ASMUtils.getStoreOpcode(ownerType), freeVarIndex));
         loadOpcodes.add(new VarInsnNode(ASMUtils.getLoadOpcode(ownerType), freeVarIndex));
         freeVarIndex += ownerType.getSize();
      }

      Type[] argumentTypes = Types.argumentTypes(desc);

      for (Type argumentType : argumentTypes) {
         int storeOpcode = ASMUtils.getStoreOpcode(argumentType);
         int loadOpcode = ASMUtils.getLoadOpcode(argumentType);
         storeOpcodes.add(new VarInsnNode(storeOpcode, freeVarIndex));
         loadOpcodes.add(new VarInsnNode(loadOpcode, freeVarIndex));
         freeVarIndex += argumentType.getSize();
      }

      InsnList reversedStoreOpcodes = new InsnList();

      for (int i = storeOpcodes.size() - 1; i >= 0; i--) {
         reversedStoreOpcodes.add(storeOpcodes.get(i));
      }

      return new InsnList[]{reversedStoreOpcodes, loadOpcodes};
   }
}
