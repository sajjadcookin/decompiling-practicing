package net.lenni0451.classtransform.utils;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicInterpreter;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.Frame;

public class MethodInliner {
   public static void wrappedInline(ClassNode classNode, MethodNode inlinedMethod, String inlinedMethodOwner) {
      for (MethodNode method : classNode.methods) {
         AbstractInsnNode[] inlinedInstructions = instructionCalling(
            method, Modifier.isStatic(inlinedMethod.access) ? 184 : 182, inlinedMethodOwner, inlinedMethod.name, inlinedMethod.desc
         );

         for (AbstractInsnNode inlinedInstruction : inlinedInstructions) {
            wrappedInline(classNode.name, method, inlinedInstruction, ASMUtils.cloneMethod(inlinedMethod));
         }
      }

      classNode.methods.remove(inlinedMethod);
   }

   public static AbstractInsnNode[] instructionCalling(MethodNode method, int callOpcode, String owner, String name, String desc) {
      List<AbstractInsnNode> insns = new ArrayList<>();

      for (AbstractInsnNode instruction : method.instructions) {
         if (instruction instanceof MethodInsnNode && instruction.getOpcode() == callOpcode) {
            MethodInsnNode methodInsn = (MethodInsnNode)instruction;
            if (methodInsn.owner.equals(owner) && methodInsn.name.equals(name) && methodInsn.desc.equals(desc)) {
               insns.add(instruction);
            }
         }
      }

      return insns.toArray(new AbstractInsnNode[0]);
   }

   public static void wrappedInline(String methodOwner, MethodNode method, AbstractInsnNode inlinedInstruction, MethodNode inlinedMethod) {
      int freeVarSpace = ASMUtils.getFreeVarIndex(method);
      Map<Integer, Integer> varMappings = new HashMap<>();
      List<MethodInliner.StackVariable> stackVariables = new ArrayList<>();
      Type[] inlinedMethodArgs = Type.getArgumentTypes(inlinedMethod.desc);
      Type inlinedReturnType = Type.getReturnType(inlinedMethod.desc);
      LabelNode returnLabel = new LabelNode();
      InsnList instructions = new InsnList();
      int offset = Modifier.isStatic(inlinedMethod.access) ? 0 : 1;

      for (Type argType : inlinedMethodArgs) {
         instructions.insert(new VarInsnNode(argType.getOpcode(54), freeVarSpace));
         varMappings.put(offset, freeVarSpace);
         freeVarSpace += argType.getSize();
         offset += argType.getSize();
      }

      if (!Modifier.isStatic(inlinedMethod.access)) {
         instructions.add(new VarInsnNode(58, freeVarSpace));
         varMappings.put(0, freeVarSpace);
         freeVarSpace++;
      }

      try {
         Analyzer<BasicValue> analyzer = new Analyzer(new BasicInterpreter());
         Frame<BasicValue>[] frames = analyzer.analyze(methodOwner, method);
         Frame<BasicValue> inlinedInstructionFrame = frames[method.instructions.indexOf(inlinedInstruction)];
         if (inlinedInstructionFrame != null) {
            int stackSize = inlinedInstructionFrame.getStackSize() - varMappings.size();

            for (int i = 0; i < stackSize; i++) {
               Type stackType = ((BasicValue)inlinedInstructionFrame.getStack(stackSize - i - 1)).getType();
               instructions.add(new VarInsnNode(stackType.getOpcode(54), freeVarSpace));
               stackVariables.add(new MethodInliner.StackVariable(stackType, freeVarSpace));
               freeVarSpace += stackType.getSize();
            }
         }
      } catch (Throwable var17) {
      }

      for (AbstractInsnNode instruction : inlinedMethod.instructions) {
         if (!(instruction instanceof FrameNode)) {
            if (instruction.getOpcode() >= 172 && instruction.getOpcode() <= 177) {
               instructions.add(new JumpInsnNode(167, returnLabel));
            } else {
               if (instruction instanceof MethodInsnNode methodInsn
                  && methodInsn.owner.equals("net/lenni0451/classtransform/InjectionCallback")
                  && methodInsn.name.equals("cancel")
                  && methodInsn.getOpcode() == 182) {
                  AbstractInsnNode prev = instruction.getPrevious();
                  if (prev instanceof VarInsnNode && prev.getOpcode() == 25) {
                     int callbackVar = findCallbackVar(method.instructions);
                     if (callbackVar != -1 && ((VarInsnNode)prev).var != callbackVar) {
                        ((VarInsnNode)prev).var = callbackVar;
                     }
                  }
               }

               if (instruction instanceof VarInsnNode varInsn) {
                  varMappings.putIfAbsent(varInsn.var, varInsn.var + freeVarSpace);
                  varInsn.var = varMappings.get(varInsn.var);
               } else if (instruction instanceof IincInsnNode iincInsn) {
                  varMappings.putIfAbsent(iincInsn.var, iincInsn.var + freeVarSpace);
                  iincInsn.var = varMappings.get(iincInsn.var);
               }

               instructions.add(instruction);
            }
         }
      }

      instructions.add(returnLabel);
      if (!stackVariables.isEmpty()) {
         offset = freeVarSpace + varMappings.values().stream().mapToInt(i -> i).max().orElse(0);
         if (!inlinedReturnType.equals(Type.VOID_TYPE)) {
            instructions.add(new VarInsnNode(inlinedReturnType.getOpcode(54), offset));
         }

         for (int i = stackVariables.size() - 1; i >= 0; i--) {
            MethodInliner.StackVariable stackVariable = stackVariables.get(i);
            instructions.add(new VarInsnNode(stackVariable.type.getOpcode(21), stackVariable.varIndex));
         }

         if (!inlinedReturnType.equals(Type.VOID_TYPE)) {
            instructions.add(new VarInsnNode(inlinedReturnType.getOpcode(21), offset));
         }
      }

      method.instructions.insertBefore(inlinedInstruction, instructions);
      method.instructions.remove(inlinedInstruction);
      method.tryCatchBlocks = mergeTryCatchBlockNodes(method.tryCatchBlocks, inlinedMethod.tryCatchBlocks);
      method.localVariables = mergeLocalVariableTable(method.localVariables, inlinedMethod.localVariables, freeVarSpace, varMappings);
      method.exceptions = mergeExceptions(method.exceptions, inlinedMethod.exceptions);
   }

   private static List<TryCatchBlockNode> mergeTryCatchBlockNodes(List<TryCatchBlockNode> tryCatchBlockNodes, List<TryCatchBlockNode> inlinedTryCatchBlockNodes) {
      List<TryCatchBlockNode> mergedTryCatchBlockNodes = new ArrayList<>();
      if (tryCatchBlockNodes != null) {
         mergedTryCatchBlockNodes.addAll(tryCatchBlockNodes);
      }

      if (inlinedTryCatchBlockNodes != null) {
         mergedTryCatchBlockNodes.addAll(inlinedTryCatchBlockNodes);
      }

      return mergedTryCatchBlockNodes;
   }

   private static List<LocalVariableNode> mergeLocalVariableTable(
      List<LocalVariableNode> localVariables, List<LocalVariableNode> inlinedLocalVariables, int freeVarSpace, Map<Integer, Integer> varMappings
   ) {
      List<LocalVariableNode> mergedLocalVariables = new ArrayList<>();
      if (localVariables != null) {
         mergedLocalVariables.addAll(localVariables);
      }

      if (inlinedLocalVariables != null) {
         for (LocalVariableNode inlinedLocalVariable : inlinedLocalVariables) {
            if (varMappings.containsKey(inlinedLocalVariable.index)) {
               inlinedLocalVariable.index = varMappings.get(inlinedLocalVariable.index);
            } else {
               inlinedLocalVariable.index += freeVarSpace;
            }

            mergedLocalVariables.add(inlinedLocalVariable);
         }
      }

      return mergedLocalVariables;
   }

   private static List<String> mergeExceptions(List<String> exceptions, List<String> inlinedExceptions) {
      Set<String> mergedExceptions = new HashSet<>();
      if (exceptions != null) {
         mergedExceptions.addAll(exceptions);
      }

      if (inlinedExceptions != null) {
         mergedExceptions.addAll(inlinedExceptions);
      }

      return new ArrayList<>(mergedExceptions);
   }

   private static int findCallbackVar(InsnList instructions) {
      for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
         if (insn instanceof MethodInsnNode methodInsn) {
            boolean isCallbackCreation;
            if (methodInsn.getOpcode() == 183) {
               isCallbackCreation = methodInsn.owner.equals("net/lenni0451/classtransform/InjectionCallback")
                  && methodInsn.name.equals("<init>")
                  && methodInsn.desc.equals("(Z)V");
            } else {
               isCallbackCreation = methodInsn.getOpcode() == 184
                  && methodInsn.owner.equals("net/lenni0451/classtransform/InjectionCallback")
                  && methodInsn.name.equals("obtain");
            }

            if (isCallbackCreation) {
               AbstractInsnNode next = insn.getNext();
               if (next instanceof VarInsnNode) {
                  return ((VarInsnNode)next).var;
               }
            }
         }
      }

      return -1;
   }

   private static String insnToString(AbstractInsnNode insn) {
      if (insn instanceof MethodInsnNode m) {
         return m.owner + "." + m.name + m.desc + " (opcode: " + m.getOpcode() + ")";
      } else if (insn instanceof VarInsnNode v) {
         return "var=" + v.var + " (opcode: " + v.getOpcode() + ")";
      } else if (insn instanceof InsnNode i) {
         return "opcode: " + i.getOpcode();
      } else if (insn instanceof LabelNode l) {
         return "Label";
      } else if (insn instanceof JumpInsnNode j) {
         return "Jump to " + j.label;
      } else if (insn instanceof FrameNode) {
         return "Frame";
      } else {
         return insn instanceof LineNumberNode l ? "Line: " + l.line : insn.toString();
      }
   }

   private static class StackVariable {
      private final Type type;
      private final int varIndex;

      private StackVariable(Type type, int varIndex) {
         this.type = type;
         this.varIndex = varIndex;
      }
   }
}
