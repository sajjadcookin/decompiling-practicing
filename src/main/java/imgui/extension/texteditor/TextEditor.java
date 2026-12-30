package imgui.extension.texteditor;

import imgui.ImVec2;
import imgui.binding.ImGuiStructDestroyable;
import imgui.extension.texteditor.flag.TextEditorColor;
import imgui.extension.texteditor.flag.TextEditorScroll;
import imgui.internal.ImGuiContext;

public final class TextEditor extends ImGuiStructDestroyable {
   public TextEditor() {
   }

   public TextEditor(long ptr) {
      super(ptr);
   }

   @Override
   protected long create() {
      return this.nCreate();
   }

   private native long nCreate();

   public void setTabSize(int value) {
      this.nSetTabSize(value);
   }

   private native void nSetTabSize(int var1);

   public void setLanguage(TextEditorLanguage language) {
      this.nSetLanguage(language == null ? 0L : language.ptr);
   }

   private native void nSetLanguage(long var1);

   public int getTabSize() {
      return this.nGetTabSize();
   }

   private native int nGetTabSize();

   public void setInsertSpacesOnTabs(boolean value) {
      this.nSetInsertSpacesOnTabs(value);
   }

   private native void nSetInsertSpacesOnTabs(boolean var1);

   public boolean isInsertSpacesOnTabs() {
      return this.nIsInsertSpacesOnTabs();
   }

   private native boolean nIsInsertSpacesOnTabs();

   public void setLineSpacing(float value) {
      this.nSetLineSpacing(value);
   }

   private native void nSetLineSpacing(float var1);

   public float getLineSpacing() {
      return this.nGetLineSpacing();
   }

   private native float nGetLineSpacing();

   public void setReadOnlyEnabled(boolean value) {
      this.nSetReadOnlyEnabled(value);
   }

   private native void nSetReadOnlyEnabled(boolean var1);

   public boolean isReadOnlyEnabled() {
      return this.nIsReadOnlyEnabled();
   }

   private native boolean nIsReadOnlyEnabled();

   public void setAutoIndentEnabled(boolean value) {
      this.nSetAutoIndentEnabled(value);
   }

   private native void nSetAutoIndentEnabled(boolean var1);

   public boolean isAutoIndentEnabled() {
      return this.nIsAutoIndentEnabled();
   }

   private native boolean nIsAutoIndentEnabled();

   public void setShowWhitespacesEnabled(boolean value) {
      this.nSetShowWhitespacesEnabled(value);
   }

   private native void nSetShowWhitespacesEnabled(boolean var1);

   public boolean isShowWhitespacesEnabled() {
      return this.nIsShowWhitespacesEnabled();
   }

   private native boolean nIsShowWhitespacesEnabled();

   public void setShowSpacesEnabled(boolean value) {
      this.nSetShowSpacesEnabled(value);
   }

   private native void nSetShowSpacesEnabled(boolean var1);

   public boolean isShowSpacesEnabled() {
      return this.nIsShowSpacesEnabled();
   }

   private native boolean nIsShowSpacesEnabled();

   public void setShowTabsEnabled(boolean value) {
      this.nSetShowTabsEnabled(value);
   }

   private native void nSetShowTabsEnabled(boolean var1);

   public boolean isShowTabsEnabled() {
      return this.nIsShowTabsEnabled();
   }

   private native boolean nIsShowTabsEnabled();

   public void setShowLineNumbersEnabled(boolean value) {
      this.nSetShowLineNumbersEnabled(value);
   }

   private native void nSetShowLineNumbersEnabled(boolean var1);

   public boolean isShowLineNumbersEnabled() {
      return this.nIsShowLineNumbersEnabled();
   }

   private native boolean nIsShowLineNumbersEnabled();

   public void setShowScrollbarMiniMapEnabled(boolean value) {
      this.nSetShowScrollbarMiniMapEnabled(value);
   }

   private native void nSetShowScrollbarMiniMapEnabled(boolean var1);

   public boolean isShowScrollbarMiniMapEnabled() {
      return this.nIsShowScrollbarMiniMapEnabled();
   }

   private native boolean nIsShowScrollbarMiniMapEnabled();

   public void setShowPanScrollIndicatorEnabled(boolean value) {
      this.nSetShowPanScrollIndicatorEnabled(value);
   }

   private native void nSetShowPanScrollIndicatorEnabled(boolean var1);

   public boolean isShowPanScrollIndicatorEnabled() {
      return this.nIsShowPanScrollIndicatorEnabled();
   }

   private native boolean nIsShowPanScrollIndicatorEnabled();

   public void setShowMatchingBrackets(boolean value) {
      this.nSetShowMatchingBrackets(value);
   }

   private native void nSetShowMatchingBrackets(boolean var1);

   public boolean isShowingMatchingBrackets() {
      return this.nIsShowingMatchingBrackets();
   }

   private native boolean nIsShowingMatchingBrackets();

   public void setCompletePairedGlyphs(boolean value) {
      this.nSetCompletePairedGlyphs(value);
   }

   private native void nSetCompletePairedGlyphs(boolean var1);

   public boolean isCompletingPairedGlyphs() {
      return this.nIsCompletingPairedGlyphs();
   }

   private native boolean nIsCompletingPairedGlyphs();

   public void setOverwriteEnabled(boolean value) {
      this.nSetOverwriteEnabled(value);
   }

   private native void nSetOverwriteEnabled(boolean var1);

   public boolean isOverwriteEnabled() {
      return this.nIsOverwriteEnabled();
   }

   private native boolean nIsOverwriteEnabled();

   public void setMiddleMousePanMode() {
      this.nSetMiddleMousePanMode();
   }

   private native void nSetMiddleMousePanMode();

   public void setMiddleMouseScrollMode() {
      this.nSetMiddleMouseScrollMode();
   }

   private native void nSetMiddleMouseScrollMode();

   public boolean isMiddleMousePanMode() {
      return this.nIsMiddleMousePanMode();
   }

   private native boolean nIsMiddleMousePanMode();

   public void setText(String text) {
      this.nSetText(text);
   }

   private native void nSetText(String var1);

   public String getText() {
      return this.nGetText();
   }

   private native String nGetText();

   public String getCursorText(long cursor) {
      return this.nGetCursorText(cursor);
   }

   private native String nGetCursorText(long var1);

   public String getLineText(int line) {
      return this.nGetLineText(line);
   }

   private native String nGetLineText(int var1);

   public String getSectionText(int startLine, int startColumn, int endLine, int endColumn) {
      return this.nGetSectionText(startLine, startColumn, endLine, endColumn);
   }

   private native String nGetSectionText(int var1, int var2, int var3, int var4);

   public void replaceSectionText(int startLine, int startColumn, int endLine, int endColumn, String text) {
      this.nReplaceSectionText(startLine, startColumn, endLine, endColumn, text);
   }

   private native void nReplaceSectionText(int var1, int var2, int var3, int var4, String var5);

   public void clearText() {
      this.setText("");
   }

   public boolean isEmpty() {
      return this.nIsEmpty();
   }

   private native boolean nIsEmpty();

   public int getLineCount() {
      return this.nGetLineCount();
   }

   private native int nGetLineCount();

   public void render(String title) {
      this.nRender(title);
   }

   public void render(String title, ImVec2 size) {
      this.nRender(title, size.x, size.y);
   }

   public void render(String title, float sizeX, float sizeY) {
      this.nRender(title, sizeX, sizeY);
   }

   public void render(String title, ImVec2 size, boolean border) {
      this.nRender(title, size.x, size.y, border);
   }

   public void render(String title, float sizeX, float sizeY, boolean border) {
      this.nRender(title, sizeX, sizeY, border);
   }

   private native void nRender(String var1);

   private native void nRender(String var1, float var2, float var3);

   private native void nRender(String var1, float var2, float var3, boolean var4);

   public void render(String title, boolean border) {
      this.render(title, new ImVec2(), border);
   }

   public void setFocus() {
      this.nSetFocus();
   }

   private native void nSetFocus();

   public void cut() {
      this.nCut();
   }

   private native void nCut();

   public void copy() {
      this.nCopy();
   }

   private native void nCopy();

   public void paste() {
      this.nPaste();
   }

   private native void nPaste();

   public void undo() {
      this.nUndo();
   }

   private native void nUndo();

   public void redo() {
      this.nRedo();
   }

   private native void nRedo();

   public boolean canUndo() {
      return this.nCanUndo();
   }

   private native boolean nCanUndo();

   public boolean canRedo() {
      return this.nCanRedo();
   }

   private native boolean nCanRedo();

   public long getUndoIndex() {
      return this.nGetUndoIndex();
   }

   private native long nGetUndoIndex();

   public void setCursor(int line, int column) {
      this.nSetCursor(line, column);
   }

   private native void nSetCursor(int var1, int var2);

   public void selectAll() {
      this.nSelectAll();
   }

   private native void nSelectAll();

   public void selectLine(int line) {
      this.nSelectLine(line);
   }

   private native void nSelectLine(int var1);

   public void selectLines(int start, int end) {
      this.nSelectLines(start, end);
   }

   private native void nSelectLines(int var1, int var2);

   public void selectRegion(int startLine, int startColumn, int endLine, int endColumn) {
      this.nSelectRegion(startLine, startColumn, endLine, endColumn);
   }

   private native void nSelectRegion(int var1, int var2, int var3, int var4);

   public void selectToBrackets() {
      this.nSelectToBrackets();
   }

   public void selectToBrackets(boolean includeBrackets) {
      this.nSelectToBrackets(includeBrackets);
   }

   private native void nSelectToBrackets();

   private native void nSelectToBrackets(boolean var1);

   public void growSelectionsToCurlyBrackets() {
      this.nGrowSelectionsToCurlyBrackets();
   }

   private native void nGrowSelectionsToCurlyBrackets();

   public void shrinkSelectionsToCurlyBrackets() {
      this.nShrinkSelectionsToCurlyBrackets();
   }

   private native void nShrinkSelectionsToCurlyBrackets();

   public void addNextOccurrence() {
      this.nAddNextOccurrence();
   }

   private native void nAddNextOccurrence();

   public void selectAllOccurrences() {
      this.nSelectAllOccurrences();
   }

   private native void nSelectAllOccurrences();

   public boolean anyCursorHasSelection() {
      return this.nAnyCursorHasSelection();
   }

   private native boolean nAnyCursorHasSelection();

   public boolean allCursorsHaveSelection() {
      return this.nAllCursorsHaveSelection();
   }

   private native boolean nAllCursorsHaveSelection();

   public boolean currentCursorHasSelection() {
      return this.nCurrentCursorHasSelection();
   }

   private native boolean nCurrentCursorHasSelection();

   public void clearCursors() {
      this.nClearCursors();
   }

   private native void nClearCursors();

   public long getNumberOfCursors() {
      return this.nGetNumberOfCursors();
   }

   private native long nGetNumberOfCursors();

   public TextEditorCursorPosition getMainCursorPosition() {
      TextEditorCursorPosition dst = new TextEditorCursorPosition();
      this.nGetMainCursorPosition(dst);
      return dst;
   }

   public void getMainCursorPosition(TextEditorCursorPosition dst) {
      this.nGetMainCursorPosition(dst);
   }

   private native void nGetMainCursorPosition(TextEditorCursorPosition var1);

   public TextEditorCursorPosition getCurrentCursorPosition() {
      TextEditorCursorPosition dst = new TextEditorCursorPosition();
      this.nGetCurrentCursorPosition(dst);
      return dst;
   }

   public void getCurrentCursorPosition(TextEditorCursorPosition dst) {
      this.nGetCurrentCursorPosition(dst);
   }

   private native void nGetCurrentCursorPosition(TextEditorCursorPosition var1);

   public TextEditorCursorPosition getCursorPosition(long cursor) {
      TextEditorCursorPosition dst = new TextEditorCursorPosition();
      this.nGetCursorPosition(dst, cursor);
      return dst;
   }

   public void getCursorPosition(TextEditorCursorPosition dst, long cursor) {
      this.nGetCursorPosition(dst, cursor);
   }

   private native void nGetCursorPosition(TextEditorCursorPosition var1, long var2);

   public TextEditorCursorSelection getCursorSelection(long cursor) {
      TextEditorCursorSelection dst = new TextEditorCursorSelection();
      this.nGetCursorSelection(dst, cursor);
      return dst;
   }

   public void getCursorSelection(TextEditorCursorSelection dst, long cursor) {
      this.nGetCursorSelection(dst, cursor);
   }

   private native void nGetCursorSelection(TextEditorCursorSelection var1, long var2);

   public TextEditorCursorSelection getMainCursorSelection() {
      TextEditorCursorSelection dst = new TextEditorCursorSelection();
      this.nGetMainCursorSelection(dst);
      return dst;
   }

   public void getMainCursorSelection(TextEditorCursorSelection dst) {
      this.nGetMainCursorSelection(dst);
   }

   private native void nGetMainCursorSelection(TextEditorCursorSelection var1);

   public String getWordAtScreenPos(ImVec2 screenPos) {
      return this.nGetWordAtScreenPos(screenPos.x, screenPos.y);
   }

   public String getWordAtScreenPos(float screenPosX, float screenPosY) {
      return this.nGetWordAtScreenPos(screenPosX, screenPosY);
   }

   private native String nGetWordAtScreenPos(float var1, float var2);

   public void scrollToLine(int line, int alignment) {
      this.nScrollToLine(line, alignment);
   }

   private native void nScrollToLine(int var1, int var2);

   public void scrollToLine(int line, TextEditorScroll alignment) {
      this.scrollToLine(line, alignment.value);
   }

   public int getFirstVisibleLine() {
      return this.nGetFirstVisibleLine();
   }

   private native int nGetFirstVisibleLine();

   public int getLastVisibleLine() {
      return this.nGetLastVisibleLine();
   }

   private native int nGetLastVisibleLine();

   public int getFirstVisibleColumn() {
      return this.nGetFirstVisibleColumn();
   }

   private native int nGetFirstVisibleColumn();

   public int getLastVisibleColumn() {
      return this.nGetLastVisibleColumn();
   }

   private native int nGetLastVisibleColumn();

   public float getLineHeight() {
      return this.nGetLineHeight();
   }

   private native float nGetLineHeight();

   public float getGlyphWidth() {
      return this.nGetGlyphWidth();
   }

   private native float nGetGlyphWidth();

   public void selectFirstOccurrenceOf(String text) {
      this.nSelectFirstOccurrenceOf(text);
   }

   public void selectFirstOccurrenceOf(String text, boolean caseSensitive) {
      this.nSelectFirstOccurrenceOf(text, caseSensitive);
   }

   public void selectFirstOccurrenceOf(String text, boolean caseSensitive, boolean wholeWord) {
      this.nSelectFirstOccurrenceOf(text, caseSensitive, wholeWord);
   }

   private native void nSelectFirstOccurrenceOf(String var1);

   private native void nSelectFirstOccurrenceOf(String var1, boolean var2);

   private native void nSelectFirstOccurrenceOf(String var1, boolean var2, boolean var3);

   public void selectNextOccurrenceOf(String text) {
      this.nSelectNextOccurrenceOf(text);
   }

   public void selectNextOccurrenceOf(String text, boolean caseSensitive) {
      this.nSelectNextOccurrenceOf(text, caseSensitive);
   }

   public void selectNextOccurrenceOf(String text, boolean caseSensitive, boolean wholeWord) {
      this.nSelectNextOccurrenceOf(text, caseSensitive, wholeWord);
   }

   private native void nSelectNextOccurrenceOf(String var1);

   private native void nSelectNextOccurrenceOf(String var1, boolean var2);

   private native void nSelectNextOccurrenceOf(String var1, boolean var2, boolean var3);

   public void selectAllOccurrencesOf(String text) {
      this.nSelectAllOccurrencesOf(text);
   }

   public void selectAllOccurrencesOf(String text, boolean caseSensitive) {
      this.nSelectAllOccurrencesOf(text, caseSensitive);
   }

   public void selectAllOccurrencesOf(String text, boolean caseSensitive, boolean wholeWord) {
      this.nSelectAllOccurrencesOf(text, caseSensitive, wholeWord);
   }

   private native void nSelectAllOccurrencesOf(String var1);

   private native void nSelectAllOccurrencesOf(String var1, boolean var2);

   private native void nSelectAllOccurrencesOf(String var1, boolean var2, boolean var3);

   public void replaceTextInCurrentCursor(String text) {
      this.nReplaceTextInCurrentCursor(text);
   }

   private native void nReplaceTextInCurrentCursor(String var1);

   public void replaceTextInAllCursors(String text) {
      this.nReplaceTextInAllCursors(text);
   }

   private native void nReplaceTextInAllCursors(String var1);

   public void openFindReplaceWindow() {
      this.nOpenFindReplaceWindow();
   }

   private native void nOpenFindReplaceWindow();

   public void closeFindReplaceWindow() {
      this.nCloseFindReplaceWindow();
   }

   private native void nCloseFindReplaceWindow();

   public void setFindButtonLabel(String label) {
      this.nSetFindButtonLabel(label);
   }

   private native void nSetFindButtonLabel(String var1);

   public void setFindAllButtonLabel(String label) {
      this.nSetFindAllButtonLabel(label);
   }

   private native void nSetFindAllButtonLabel(String var1);

   public void setReplaceButtonLabel(String label) {
      this.nSetReplaceButtonLabel(label);
   }

   private native void nSetReplaceButtonLabel(String var1);

   public void setReplaceAllButtonLabel(String label) {
      this.nSetReplaceAllButtonLabel(label);
   }

   private native void nSetReplaceAllButtonLabel(String var1);

   public boolean hasFindString() {
      return this.nHasFindString();
   }

   private native boolean nHasFindString();

   public void findNext() {
      this.nFindNext();
   }

   private native void nFindNext();

   public void findAll() {
      this.nFindAll();
   }

   private native void nFindAll();

   public void addMarker(int line, int lineNumberColor, int textColor, String lineNumberTooltip, String textTooltip) {
      this.nAddMarker(line, lineNumberColor, textColor, lineNumberTooltip, textTooltip);
   }

   private native void nAddMarker(int var1, int var2, int var3, String var4, String var5);

   public void addMarker(int line, int lineNumberColor, int textColor) {
      this.addMarker(line, lineNumberColor, textColor, "", "");
   }

   public void addMarker(int line, int lineNumberColor, int textColor, String lineNumberTooltip) {
      this.addMarker(line, lineNumberColor, textColor, lineNumberTooltip, "");
   }

   public void clearMarkers() {
      this.nClearMarkers();
   }

   private native void nClearMarkers();

   public boolean hasMarkers() {
      return this.nHasMarkers();
   }

   private native boolean nHasMarkers();

   public void indentLines() {
      this.nIndentLines();
   }

   private native void nIndentLines();

   public void deindentLines() {
      this.nDeindentLines();
   }

   private native void nDeindentLines();

   public void moveUpLines() {
      this.nMoveUpLines();
   }

   private native void nMoveUpLines();

   public void moveDownLines() {
      this.nMoveDownLines();
   }

   private native void nMoveDownLines();

   public void toggleComments() {
      this.nToggleComments();
   }

   private native void nToggleComments();

   public void selectionToLowerCase() {
      this.nSelectionToLowerCase();
   }

   private native void nSelectionToLowerCase();

   public void selectionToUpperCase() {
      this.nSelectionToUpperCase();
   }

   private native void nSelectionToUpperCase();

   public void stripTrailingWhitespaces() {
      this.nStripTrailingWhitespaces();
   }

   private native void nStripTrailingWhitespaces();

   public void tabsToSpaces() {
      this.nTabsToSpaces();
   }

   private native void nTabsToSpaces();

   public void spacesToTabs() {
      this.nSpacesToTabs();
   }

   private native void nSpacesToTabs();

   public native int[] getPalette();

   public void setPalette(int[] palette) {
      this.nSetPalette(palette);
   }

   private native void nSetPalette(int[] var1);

   public static native int[] getDefaultPalette();

   public static void setDefaultPalette(int[] palette) {
      nSetDefaultPalette(palette);
   }

   private static native void nSetDefaultPalette(int[] var0);

   public static native int[] getDarkPalette();

   public static native int[] getLightPalette();

   public void setDarkPalette() {
      this.setPalette(getDarkPalette());
   }

   public void setLightPalette() {
      this.setPalette(getLightPalette());
   }

   public native int getPaletteColor(int var1);

   public int getPaletteColor(TextEditorColor color) {
      return this.getPaletteColor(color.value);
   }

   public native void setPaletteColor(int var1, int var2);

   public void setPaletteColor(TextEditorColor color, int value) {
      this.setPaletteColor(color.value, value);
   }

   public TextEditorLanguage getLanguage() {
      return new TextEditorLanguage(this.nGetLanguage());
   }

   private native long nGetLanguage();

   public boolean hasLanguage() {
      return this.nHasLanguage();
   }

   private native boolean nHasLanguage();

   public String getLanguageName() {
      return this.nGetLanguageName();
   }

   private native String nGetLanguageName();

   public static void setImGuiContext(ImGuiContext ctx) {
      nSetImGuiContext(ctx.ptr);
   }

   private static native void nSetImGuiContext(long var0);

   public void setUserData(int line, long data) {
      this.nSetUserData(line, data);
   }

   private native void nSetUserData(int var1, long var2);

   public long getUserData(int line) {
      return this.nGetUserData(line);
   }

   private native long nGetUserData(int var1);
}
