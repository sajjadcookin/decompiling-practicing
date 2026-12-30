package dev.zprestige.prestige.module.visual;

import dev.zprestige.prestige.BoolSetting;
import dev.zprestige.prestige.Module;
import dev.zprestige.prestige.Subscribe;
import dev.zprestige.prestige.event.BlockVisibilityEvent;
import dev.zprestige.prestige.event.FullBrightEvent;
import dev.zprestige.prestige.ui.bridge.Bootstrap;
import java.util.Arrays;
import java.util.List;
import net.minecraft.class_2246;
import net.minecraft.class_2248;

public class XRay extends Module {
   private BoolSetting fullBright;
   public static List xrayBlocks;

   public XRay() {
      Bootstrap.pre(this);
   }

   @Override
   public void onEnable() {
      this.reloadChunks();
   }

   @Override
   public void onDisable() {
      this.reloadChunks();
   }

   @Subscribe
   public void onFullBright(FullBrightEvent event) {
      if (this.fullBright.getValue()) {
         event.cancel();
      }
   }

   @Subscribe
   public void onBlockVisibility(BlockVisibilityEvent event) {
      if (event.getBlock() != null && this.isXrayBlock(event.getBlock())) {
         event.setVisible(true);
      }

      event.cancel();
   }

   public boolean isXrayBlock(class_2248 block) {
      return xrayBlocks.contains(block);
   }

   public void reloadChunks() {
      if (mc.field_1769 != null) {
         mc.field_1769.method_3279();
         mc.field_1769.method_3292();
      }
   }

   static {
      long[] slotIndices = new long[]{
         -965180847646834672L,
         -4560921742666629086L,
         8926569193743056950L,
         -2692947904796033016L,
         -5341203359162433522L,
         -8772031253911175139L,
         4452274398816108577L,
         8145793621648474163L,
         -1652677113121079279L,
         3146527104435224615L,
         -7982608722943803344L,
         -8189377747177439206L,
         8467311858359992366L,
         -7691443587048800234L,
         3707995835305295902L,
         2996114386201870360L,
         556036769766703136L,
         -1130760903583596533L,
         -3911967465734668275L,
         -9165016964744085479L,
         -4361975451606843350L,
         -3399299295743049681L,
         405124933383880711L,
         -5938611710645501933L,
         -8795471080878768119L,
         542933309877911579L,
         -9135026719944605668L,
         5335918290235555855L,
         1628068299134730275L,
         -65652401935220724L,
         7789352679435665460L,
         -392972435088998351L,
         -1650343343856549870L,
         -1390015927117938667L,
         -7181382681249185755L,
         -1773966826351362038L,
         645987347883622445L,
         -5139079277634912225L,
         -374112086935994315L,
         -7644537617848991706L,
         -5167832597622947817L,
         -8010885589324791758L,
         -6404928211326599132L,
         4273689366590652460L,
         -3635677455148122069L,
         5671192315058716712L,
         2588953419276353542L,
         -8924114486789406679L,
         -4278980353982463980L
      };
      class_2248[] blockArray = new class_2248[]{
         class_2246.field_10013,
         class_2246.field_10234,
         class_2246.field_10442,
         class_2246.field_10201,
         class_2246.field_10571,
         class_2246.field_10205,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null
      };
      blockArray[(int)slotIndices[46]] = class_2246.field_10212;
      blockArray[(int)slotIndices[22]] = class_2246.field_10085;
      blockArray[(int)slotIndices[3]] = class_2246.field_10418;
      blockArray[(int)slotIndices[24]] = class_2246.field_10381;
      blockArray[(int)slotIndices[35]] = class_2246.field_10080;
      blockArray[(int)slotIndices[17]] = class_2246.field_10002;
      blockArray[(int)slotIndices[29]] = class_2246.field_10090;
      blockArray[(int)slotIndices[18]] = class_2246.field_10441;
      blockArray[(int)slotIndices[4]] = class_2246.field_10213;
      blockArray[(int)slotIndices[27]] = class_2246.field_23077;
      blockArray[(int)slotIndices[0]] = class_2246.field_29220;
      blockArray[(int)slotIndices[8]] = class_2246.field_29029;
      blockArray[(int)slotIndices[32]] = class_2246.field_29026;
      blockArray[(int)slotIndices[23]] = class_2246.field_29027;
      blockArray[(int)slotIndices[48]] = class_2246.field_29219;
      blockArray[(int)slotIndices[33]] = class_2246.field_22109;
      blockArray[(int)slotIndices[13]] = class_2246.field_10382;
      blockArray[(int)slotIndices[40]] = class_2246.field_10164;
      blockArray[(int)slotIndices[15]] = class_2246.field_10540;
      blockArray[(int)slotIndices[19]] = class_2246.field_22423;
      blockArray[(int)slotIndices[11]] = class_2246.field_10327;
      blockArray[(int)slotIndices[25]] = class_2246.field_10443;
      blockArray[(int)slotIndices[26]] = class_2246.field_10034;
      blockArray[(int)slotIndices[5]] = class_2246.field_10380;
      blockArray[(int)slotIndices[14]] = class_2246.field_16328;
      blockArray[(int)slotIndices[37]] = class_2246.field_10312;
      blockArray[(int)slotIndices[16]] = class_2246.field_10181;
      blockArray[(int)slotIndices[6]] = class_2246.field_16333;
      blockArray[(int)slotIndices[1]] = class_2246.field_16334;
      blockArray[(int)slotIndices[28]] = class_2246.field_10535;
      blockArray[(int)slotIndices[42]] = class_2246.field_10485;
      blockArray[(int)slotIndices[34]] = class_2246.field_10333;
      blockArray[(int)slotIndices[39]] = class_2246.field_10200;
      blockArray[(int)slotIndices[9]] = class_2246.field_10228;
      blockArray[(int)slotIndices[45]] = class_2246.field_10171;
      blockArray[(int)slotIndices[47]] = class_2246.field_10174;
      blockArray[(int)slotIndices[20]] = class_2246.field_10336;
      blockArray[(int)slotIndices[44]] = class_2246.field_22092;
      blockArray[(int)slotIndices[43]] = class_2246.field_17350;
      blockArray[(int)slotIndices[36]] = class_2246.field_23860;
      blockArray[(int)slotIndices[12]] = class_2246.field_10260;
      blockArray[(int)slotIndices[21]] = class_2246.field_10398;
      blockArray[(int)slotIndices[10]] = class_2246.field_10613;
      blockArray[(int)slotIndices[31]] = class_2246.field_10316;
      blockArray[(int)slotIndices[41]] = class_2246.field_9989;
      blockArray[(int)slotIndices[7]] = class_2246.field_10056;
      blockArray[(int)slotIndices[30]] = class_2246.field_10161;
      blockArray[(int)slotIndices[38]] = class_2246.field_10179;
      xrayBlocks = Arrays.asList(blockArray);
   }
}
