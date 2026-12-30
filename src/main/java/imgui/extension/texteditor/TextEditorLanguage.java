package imgui.extension.texteditor;

import imgui.binding.ImGuiStruct;

public final class TextEditorLanguage extends ImGuiStruct {
   public TextEditorLanguage(long ptr) {
      super(ptr);
   }

   public String getName() {
      return this.nGetName();
   }

   private native String nGetName();

   public boolean getCaseSensitive() {
      return this.nGetCaseSensitive();
   }

   private native boolean nGetCaseSensitive();

   public int getPreprocess() {
      return this.nGetPreprocess();
   }

   private native int nGetPreprocess();

   public String getSingleLineComment() {
      return this.nGetSingleLineComment();
   }

   private native String nGetSingleLineComment();

   public String getSingleLineCommentAlt() {
      return this.nGetSingleLineCommentAlt();
   }

   private native String nGetSingleLineCommentAlt();

   public String getCommentStart() {
      return this.nGetCommentStart();
   }

   private native String nGetCommentStart();

   public String getCommentEnd() {
      return this.nGetCommentEnd();
   }

   private native String nGetCommentEnd();

   public boolean getHasSingleQuotedStrings() {
      return this.nGetHasSingleQuotedStrings();
   }

   private native boolean nGetHasSingleQuotedStrings();

   public boolean getHasDoubleQuotedStrings() {
      return this.nGetHasDoubleQuotedStrings();
   }

   private native boolean nGetHasDoubleQuotedStrings();

   public String getOtherStringStart() {
      return this.nGetOtherStringStart();
   }

   private native String nGetOtherStringStart();

   public String getOtherStringEnd() {
      return this.nGetOtherStringEnd();
   }

   private native String nGetOtherStringEnd();

   public String getOtherStringAltStart() {
      return this.nGetOtherStringAltStart();
   }

   private native String nGetOtherStringAltStart();

   public String getOtherStringAltEnd() {
      return this.nGetOtherStringAltEnd();
   }

   private native String nGetOtherStringAltEnd();

   public int getStringEscape() {
      return this.nGetStringEscape();
   }

   private native int nGetStringEscape();

   public static TextEditorLanguage C() {
      return new TextEditorLanguage(nC());
   }

   private static native long nC();

   public static TextEditorLanguage Cpp() {
      return new TextEditorLanguage(nCpp());
   }

   private static native long nCpp();

   public static TextEditorLanguage Cs() {
      return new TextEditorLanguage(nCs());
   }

   private static native long nCs();

   public static TextEditorLanguage AngelScript() {
      return new TextEditorLanguage(nAngelScript());
   }

   private static native long nAngelScript();

   public static TextEditorLanguage Lua() {
      return new TextEditorLanguage(nLua());
   }

   private static native long nLua();

   public static TextEditorLanguage Python() {
      return new TextEditorLanguage(nPython());
   }

   private static native long nPython();

   public static TextEditorLanguage Glsl() {
      return new TextEditorLanguage(nGlsl());
   }

   private static native long nGlsl();

   public static TextEditorLanguage Hlsl() {
      return new TextEditorLanguage(nHlsl());
   }

   private static native long nHlsl();

   public static TextEditorLanguage Json() {
      return new TextEditorLanguage(nJson());
   }

   private static native long nJson();

   public static TextEditorLanguage Markdown() {
      return new TextEditorLanguage(nMarkdown());
   }

   private static native long nMarkdown();

   public static TextEditorLanguage Sql() {
      return new TextEditorLanguage(nSql());
   }

   private static native long nSql();
}
