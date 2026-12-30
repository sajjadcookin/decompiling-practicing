package imgui.extension.imnodes;

import imgui.ImVec2;
import imgui.internal.ImGuiContext;
import imgui.type.ImBoolean;
import imgui.type.ImInt;

public final class ImNodes {
   private static final ImNodesIO _GETIO_1 = new ImNodesIO(0L);
   private static final ImNodesStyle _GETSTYLE_1 = new ImNodesStyle(0L);

   private ImNodes() {
   }

   public static void setImGuiContext(ImGuiContext ctx) {
      nSetImGuiContext(ctx.ptr);
   }

   private static native void nSetImGuiContext(long var0);

   public static ImNodesContext createContext() {
      return new ImNodesContext(nCreateContext());
   }

   private static native long nCreateContext();

   public static void destroyContext() {
      nDestroyContext();
   }

   public static void destroyContext(ImNodesContext ctx) {
      nDestroyContext(ctx.ptr);
   }

   private static native void nDestroyContext();

   private static native void nDestroyContext(long var0);

   public static ImNodesContext getCurrentContext() {
      return new ImNodesContext(nGetCurrentContext());
   }

   private static native long nGetCurrentContext();

   public static void setCurrentContext(ImNodesContext ctx) {
      nSetCurrentContext(ctx.ptr);
   }

   private static native void nSetCurrentContext(long var0);

   public static ImNodesEditorContext editorContextCreate() {
      return new ImNodesEditorContext(nEditorContextCreate());
   }

   private static native long nEditorContextCreate();

   public static void editorContextFree(ImNodesEditorContext context) {
      nEditorContextFree(context.ptr);
   }

   private static native void nEditorContextFree(long var0);

   public static void editorContextSet(ImNodesEditorContext context) {
      nEditorContextSet(context.ptr);
   }

   private static native void nEditorContextSet(long var0);

   public static ImVec2 editorContextGetPanning() {
      ImVec2 dst = new ImVec2();
      nEditorContextGetPanning(dst);
      return dst;
   }

   public static float editorContextGetPanningX() {
      return nEditorContextGetPanningX();
   }

   public static float editorContextGetPanningY() {
      return nEditorContextGetPanningY();
   }

   public static void editorContextGetPanning(ImVec2 dst) {
      nEditorContextGetPanning(dst);
   }

   private static native void nEditorContextGetPanning(ImVec2 var0);

   private static native float nEditorContextGetPanningX();

   private static native float nEditorContextGetPanningY();

   public static void editorContextResetPanning(ImVec2 pos) {
      nEditorContextResetPanning(pos.x, pos.y);
   }

   public static void editorContextResetPanning(float posX, float posY) {
      nEditorContextResetPanning(posX, posY);
   }

   private static native void nEditorContextResetPanning(float var0, float var1);

   public static void editorContextMoveToNode(int nodeId) {
      nEditorContextMoveToNode(nodeId);
   }

   private static native void nEditorContextMoveToNode(int var0);

   public static ImNodesIO getIO() {
      _GETIO_1.ptr = nGetIO();
      return _GETIO_1;
   }

   private static native long nGetIO();

   public static ImNodesStyle getStyle() {
      _GETSTYLE_1.ptr = nGetStyle();
      return _GETSTYLE_1;
   }

   private static native long nGetStyle();

   public static void styleColorsDark() {
      nStyleColorsDark();
   }

   public static void styleColorsDark(ImNodesStyle style) {
      nStyleColorsDark(style.ptr);
   }

   private static native void nStyleColorsDark();

   private static native void nStyleColorsDark(long var0);

   public static void styleColorsClassic() {
      nStyleColorsClassic();
   }

   public static void styleColorsClassic(ImNodesStyle style) {
      nStyleColorsClassic(style.ptr);
   }

   private static native void nStyleColorsClassic();

   private static native void nStyleColorsClassic(long var0);

   public static void styleColorsLight() {
      nStyleColorsLight();
   }

   public static void styleColorsLight(ImNodesStyle style) {
      nStyleColorsLight(style.ptr);
   }

   private static native void nStyleColorsLight();

   private static native void nStyleColorsLight(long var0);

   public static void beginNodeEditor() {
      nBeginNodeEditor();
   }

   private static native void nBeginNodeEditor();

   public static void endNodeEditor() {
      nEndNodeEditor();
   }

   private static native void nEndNodeEditor();

   public static void miniMap() {
      nMiniMap();
   }

   public static void miniMap(float miniMapSizeFraction) {
      nMiniMap(miniMapSizeFraction);
   }

   public static void miniMap(float miniMapSizeFraction, int miniMapLocation) {
      nMiniMap(miniMapSizeFraction, miniMapLocation);
   }

   private static native void nMiniMap();

   private static native void nMiniMap(float var0);

   private static native void nMiniMap(float var0, int var1);

   public static void pushColorStyle(int item, int color) {
      nPushColorStyle(item, color);
   }

   private static native void nPushColorStyle(int var0, int var1);

   public static void popColorStyle() {
      nPopColorStyle();
   }

   private static native void nPopColorStyle();

   public static void pushStyleVar(int styleItem, float value) {
      nPushStyleVar(styleItem, value);
   }

   private static native void nPushStyleVar(int var0, float var1);

   public static void pushStyleVar(int styleItem, ImVec2 value) {
      nPushStyleVar(styleItem, value.x, value.y);
   }

   public static void pushStyleVar(int styleItem, float valueX, float valueY) {
      nPushStyleVar(styleItem, valueX, valueY);
   }

   private static native void nPushStyleVar(int var0, float var1, float var2);

   public static void popStyleVar() {
      nPopStyleVar();
   }

   private static native void nPopStyleVar();

   public static void beginNode(int node) {
      nBeginNode(node);
   }

   private static native void nBeginNode(int var0);

   public static void endNode() {
      nEndNode();
   }

   private static native void nEndNode();

   public static ImVec2 getNodeDimensions(int id) {
      ImVec2 dst = new ImVec2();
      nGetNodeDimensions(dst, id);
      return dst;
   }

   public static float getNodeDimensionsX(int id) {
      return nGetNodeDimensionsX(id);
   }

   public static float getNodeDimensionsY(int id) {
      return nGetNodeDimensionsY(id);
   }

   public static void getNodeDimensions(ImVec2 dst, int id) {
      nGetNodeDimensions(dst, id);
   }

   private static native void nGetNodeDimensions(ImVec2 var0, int var1);

   private static native float nGetNodeDimensionsX(int var0);

   private static native float nGetNodeDimensionsY(int var0);

   public static void beginNodeTitleBar() {
      nBeginNodeTitleBar();
   }

   private static native void nBeginNodeTitleBar();

   public static void endNodeTitleBar() {
      nEndNodeTitleBar();
   }

   private static native void nEndNodeTitleBar();

   public static void beginInputAttribute(int id) {
      nBeginInputAttribute(id);
   }

   public static void beginInputAttribute(int id, int shape) {
      nBeginInputAttribute(id, shape);
   }

   private static native void nBeginInputAttribute(int var0);

   private static native void nBeginInputAttribute(int var0, int var1);

   public static void endInputAttribute() {
      nEndInputAttribute();
   }

   private static native void nEndInputAttribute();

   public static void beginOutputAttribute(int id) {
      nBeginOutputAttribute(id);
   }

   public static void beginOutputAttribute(int id, int shape) {
      nBeginOutputAttribute(id, shape);
   }

   private static native void nBeginOutputAttribute(int var0);

   private static native void nBeginOutputAttribute(int var0, int var1);

   public static void endOutputAttribute() {
      nEndOutputAttribute();
   }

   private static native void nEndOutputAttribute();

   public static void beginStaticAttribute(int id) {
      nBeginStaticAttribute(id);
   }

   private static native void nBeginStaticAttribute(int var0);

   public static void endStaticAttribute() {
      nEndStaticAttribute();
   }

   private static native void nEndStaticAttribute();

   public static void pushAttributeFlag(int flag) {
      nPushAttributeFlag(flag);
   }

   private static native void nPushAttributeFlag(int var0);

   public static void popAttributeFlag() {
      nPopAttributeFlag();
   }

   private static native void nPopAttributeFlag();

   public static void link(int id, int source, int target) {
      nLink(id, source, target);
   }

   private static native void nLink(int var0, int var1, int var2);

   public static void setNodeDraggable(int nodeId, boolean draggable) {
      nSetNodeDraggable(nodeId, draggable);
   }

   private static native void nSetNodeDraggable(int var0, boolean var1);

   public static void setNodeScreenSpacePos(int nodeId, ImVec2 screenSpacePos) {
      nSetNodeScreenSpacePos(nodeId, screenSpacePos.x, screenSpacePos.y);
   }

   public static void setNodeScreenSpacePos(int nodeId, float screenSpacePosX, float screenSpacePosY) {
      nSetNodeScreenSpacePos(nodeId, screenSpacePosX, screenSpacePosY);
   }

   private static native void nSetNodeScreenSpacePos(int var0, float var1, float var2);

   public static void setNodeEditorSpacePos(int nodeId, ImVec2 editorSpacePos) {
      nSetNodeEditorSpacePos(nodeId, editorSpacePos.x, editorSpacePos.y);
   }

   public static void setNodeEditorSpacePos(int nodeId, float editorSpacePosX, float editorSpacePosY) {
      nSetNodeEditorSpacePos(nodeId, editorSpacePosX, editorSpacePosY);
   }

   private static native void nSetNodeEditorSpacePos(int var0, float var1, float var2);

   public static void setNodeGridSpacePos(int nodeId, ImVec2 gridPos) {
      nSetNodeGridSpacePos(nodeId, gridPos.x, gridPos.y);
   }

   public static void setNodeGridSpacePos(int nodeId, float gridPosX, float gridPosY) {
      nSetNodeGridSpacePos(nodeId, gridPosX, gridPosY);
   }

   private static native void nSetNodeGridSpacePos(int var0, float var1, float var2);

   public static ImVec2 getNodeScreenSpacePos(int nodeId) {
      ImVec2 dst = new ImVec2();
      nGetNodeScreenSpacePos(dst, nodeId);
      return dst;
   }

   public static float getNodeScreenSpacePosX(int nodeId) {
      return nGetNodeScreenSpacePosX(nodeId);
   }

   public static float getNodeScreenSpacePosY(int nodeId) {
      return nGetNodeScreenSpacePosY(nodeId);
   }

   public static void getNodeScreenSpacePos(ImVec2 dst, int nodeId) {
      nGetNodeScreenSpacePos(dst, nodeId);
   }

   private static native void nGetNodeScreenSpacePos(ImVec2 var0, int var1);

   private static native float nGetNodeScreenSpacePosX(int var0);

   private static native float nGetNodeScreenSpacePosY(int var0);

   public static ImVec2 getNodeEditorSpacePos(int nodeId) {
      ImVec2 dst = new ImVec2();
      nGetNodeEditorSpacePos(dst, nodeId);
      return dst;
   }

   public static float getNodeEditorSpacePosX(int nodeId) {
      return nGetNodeEditorSpacePosX(nodeId);
   }

   public static float getNodeEditorSpacePosY(int nodeId) {
      return nGetNodeEditorSpacePosY(nodeId);
   }

   public static void getNodeEditorSpacePos(ImVec2 dst, int nodeId) {
      nGetNodeEditorSpacePos(dst, nodeId);
   }

   private static native void nGetNodeEditorSpacePos(ImVec2 var0, int var1);

   private static native float nGetNodeEditorSpacePosX(int var0);

   private static native float nGetNodeEditorSpacePosY(int var0);

   public static ImVec2 getNodeGridSpacePos(int nodeId) {
      ImVec2 dst = new ImVec2();
      nGetNodeGridSpacePos(dst, nodeId);
      return dst;
   }

   public static float getNodeGridSpacePosX(int nodeId) {
      return nGetNodeGridSpacePosX(nodeId);
   }

   public static float getNodeGridSpacePosY(int nodeId) {
      return nGetNodeGridSpacePosY(nodeId);
   }

   public static void getNodeGridSpacePos(ImVec2 dst, int nodeId) {
      nGetNodeGridSpacePos(dst, nodeId);
   }

   private static native void nGetNodeGridSpacePos(ImVec2 var0, int var1);

   private static native float nGetNodeGridSpacePosX(int var0);

   private static native float nGetNodeGridSpacePosY(int var0);

   public static void snapNodeToGrid(int nodeId) {
      nSnapNodeToGrid(nodeId);
   }

   private static native void nSnapNodeToGrid(int var0);

   public static boolean isEditorHovered() {
      return nIsEditorHovered();
   }

   private static native boolean nIsEditorHovered();

   public static boolean isNodeHovered(ImInt nodeId) {
      return nIsNodeHovered(nodeId != null ? nodeId.getData() : null);
   }

   private static native boolean nIsNodeHovered(int[] var0);

   public static boolean isLinkHovered(ImInt linkId) {
      return nIsLinkHovered(linkId != null ? linkId.getData() : null);
   }

   private static native boolean nIsLinkHovered(int[] var0);

   public static boolean isPinHovered(ImInt attributeId) {
      return nIsPinHovered(attributeId != null ? attributeId.getData() : null);
   }

   private static native boolean nIsPinHovered(int[] var0);

   public static native int getHoveredNode();

   public static native int getHoveredLink();

   public static native int getHoveredPin();

   public static int numSelectedNodes() {
      return nNumSelectedNodes();
   }

   private static native int nNumSelectedNodes();

   public static int numSelectedLinks() {
      return nNumSelectedLinks();
   }

   private static native int nNumSelectedLinks();

   public static void getSelectedNodes(int[] nodeIds) {
      nGetSelectedNodes(nodeIds);
   }

   private static native void nGetSelectedNodes(int[] var0);

   public static void getSelectedLinks(int[] linkIds) {
      nGetSelectedLinks(linkIds);
   }

   private static native void nGetSelectedLinks(int[] var0);

   public static void clearNodeSelection() {
      nClearNodeSelection();
   }

   private static native void nClearNodeSelection();

   public static void clearLinkSelection() {
      nClearLinkSelection();
   }

   private static native void nClearLinkSelection();

   public static void selectNode(int nodeId) {
      nSelectNode(nodeId);
   }

   private static native void nSelectNode(int var0);

   public static void clearNodeSelection(int nodeId) {
      nClearNodeSelection(nodeId);
   }

   private static native void nClearNodeSelection(int var0);

   public static boolean isNodeSelected(int nodeId) {
      return nIsNodeSelected(nodeId);
   }

   private static native boolean nIsNodeSelected(int var0);

   public static void selectLink(int linkId) {
      nSelectLink(linkId);
   }

   private static native void nSelectLink(int var0);

   public static void clearLinkSelection(int linkId) {
      nClearLinkSelection(linkId);
   }

   private static native void nClearLinkSelection(int var0);

   public static boolean isLinkSelected(int linkId) {
      return nIsLinkSelected(linkId);
   }

   private static native boolean nIsLinkSelected(int var0);

   public static boolean isAttributeActive() {
      return nIsAttributeActive();
   }

   private static native boolean nIsAttributeActive();

   public static boolean isAnyAttributeActive() {
      return nIsAnyAttributeActive();
   }

   public static boolean isAnyAttributeActive(ImInt attributeId) {
      return nIsAnyAttributeActive(attributeId != null ? attributeId.getData() : null);
   }

   private static native boolean nIsAnyAttributeActive();

   private static native boolean nIsAnyAttributeActive(int[] var0);

   public static native int getActiveAttribute();

   public static boolean isLinkStarted(ImInt startedAtAttributeId) {
      return nIsLinkStarted(startedAtAttributeId != null ? startedAtAttributeId.getData() : null);
   }

   private static native boolean nIsLinkStarted(int[] var0);

   public static boolean isLinkDropped() {
      return nIsLinkDropped();
   }

   public static boolean isLinkDropped(ImInt startedAtAttributeId) {
      return nIsLinkDropped(startedAtAttributeId != null ? startedAtAttributeId.getData() : null);
   }

   public static boolean isLinkDropped(ImInt startedAtAttributeId, boolean includingDetachedLinks) {
      return nIsLinkDropped(startedAtAttributeId != null ? startedAtAttributeId.getData() : null, includingDetachedLinks);
   }

   public static boolean isLinkDropped(boolean includingDetachedLinks) {
      return nIsLinkDropped(includingDetachedLinks);
   }

   private static native boolean nIsLinkDropped();

   private static native boolean nIsLinkDropped(int[] var0);

   private static native boolean nIsLinkDropped(int[] var0, boolean var1);

   private static native boolean nIsLinkDropped(boolean var0);

   public static boolean isLinkCreated(ImInt startedAtAttributeId, ImInt endedAtAttributeId) {
      return nIsLinkCreated(
         startedAtAttributeId != null ? startedAtAttributeId.getData() : null, endedAtAttributeId != null ? endedAtAttributeId.getData() : null
      );
   }

   public static boolean isLinkCreated(ImInt startedAtAttributeId, ImInt endedAtAttributeId, ImBoolean createdFromSnap) {
      return nIsLinkCreated(
         startedAtAttributeId != null ? startedAtAttributeId.getData() : null,
         endedAtAttributeId != null ? endedAtAttributeId.getData() : null,
         createdFromSnap != null ? createdFromSnap.getData() : null
      );
   }

   private static native boolean nIsLinkCreated(int[] var0, int[] var1);

   private static native boolean nIsLinkCreated(int[] var0, int[] var1, boolean[] var2);

   public static boolean isLinkCreated(ImInt startedAtNodeId, ImInt startedAtAttributeId, ImInt endedAtNodeId, ImInt endedAtAttributeId) {
      return nIsLinkCreated(
         startedAtNodeId != null ? startedAtNodeId.getData() : null,
         startedAtAttributeId != null ? startedAtAttributeId.getData() : null,
         endedAtNodeId != null ? endedAtNodeId.getData() : null,
         endedAtAttributeId != null ? endedAtAttributeId.getData() : null
      );
   }

   public static boolean isLinkCreated(
      ImInt startedAtNodeId, ImInt startedAtAttributeId, ImInt endedAtNodeId, ImInt endedAtAttributeId, ImBoolean createdFromSnap
   ) {
      return nIsLinkCreated(
         startedAtNodeId != null ? startedAtNodeId.getData() : null,
         startedAtAttributeId != null ? startedAtAttributeId.getData() : null,
         endedAtNodeId != null ? endedAtNodeId.getData() : null,
         endedAtAttributeId != null ? endedAtAttributeId.getData() : null,
         createdFromSnap != null ? createdFromSnap.getData() : null
      );
   }

   private static native boolean nIsLinkCreated(int[] var0, int[] var1, int[] var2, int[] var3);

   private static native boolean nIsLinkCreated(int[] var0, int[] var1, int[] var2, int[] var3, boolean[] var4);

   public static boolean isLinkDestroyed(ImInt linkId) {
      return nIsLinkDestroyed(linkId != null ? linkId.getData() : null);
   }

   private static native boolean nIsLinkDestroyed(int[] var0);

   public static String saveCurrentEditorStateToIniString() {
      return nSaveCurrentEditorStateToIniString();
   }

   private static native String nSaveCurrentEditorStateToIniString();

   public static String saveEditorStateToIniString(ImNodesEditorContext editor) {
      return nSaveEditorStateToIniString(editor.ptr);
   }

   private static native String nSaveEditorStateToIniString(long var0);

   public static void loadCurrentEditorStateFromIniString(String data, int dataSize) {
      nLoadCurrentEditorStateFromIniString(data, dataSize);
   }

   private static native void nLoadCurrentEditorStateFromIniString(String var0, int var1);

   public static void loadEditorStateFromIniString(ImNodesEditorContext editor, String data, int dataSize) {
      nLoadEditorStateFromIniString(editor.ptr, data, dataSize);
   }

   private static native void nLoadEditorStateFromIniString(long var0, String var2, int var3);

   public static void saveCurrentEditorStateToIniFile(String fileName) {
      nSaveCurrentEditorStateToIniFile(fileName);
   }

   private static native void nSaveCurrentEditorStateToIniFile(String var0);

   public static void saveEditorStateToIniFile(ImNodesEditorContext editor, String fileName) {
      nSaveEditorStateToIniFile(editor.ptr, fileName);
   }

   private static native void nSaveEditorStateToIniFile(long var0, String var2);

   public static void loadCurrentEditorStateFromIniFile(String fileName) {
      nLoadCurrentEditorStateFromIniFile(fileName);
   }

   private static native void nLoadCurrentEditorStateFromIniFile(String var0);

   public static void loadEditorStateFromIniFile(ImNodesEditorContext editor, String fileName) {
      nLoadEditorStateFromIniFile(editor.ptr, fileName);
   }

   private static native void nLoadEditorStateFromIniFile(long var0, String var2);
}
