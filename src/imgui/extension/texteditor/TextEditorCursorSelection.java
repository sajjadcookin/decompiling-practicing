package imgui.extension.texteditor;

import java.util.Objects;

public final class TextEditorCursorSelection implements Cloneable {
   public final TextEditorCursorPosition start = new TextEditorCursorPosition();
   public final TextEditorCursorPosition end = new TextEditorCursorPosition();

   public TextEditorCursorSelection() {
   }

   public TextEditorCursorSelection(int startLine, int startColumn, int endLine, int endColumn) {
      this.set(startLine, startColumn, endLine, endColumn);
   }

   public TextEditorCursorSelection(TextEditorCursorSelection value) {
      this.set(value);
   }

   public TextEditorCursorSelection set(int startLine, int startColumn, int endLine, int endColumn) {
      this.start.set(startLine, startColumn);
      this.end.set(endLine, endColumn);
      return this;
   }

   public TextEditorCursorSelection set(TextEditorCursorPosition start, TextEditorCursorPosition end) {
      this.start.set(start);
      this.end.set(end);
      return this;
   }

   public TextEditorCursorSelection set(TextEditorCursorSelection value) {
      return this.set(value.start, value.end);
   }

   @Override
   public String toString() {
      return "TextEditorCursorSelection{start=" + this.start + ", end=" + this.end + '}';
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         TextEditorCursorSelection that = (TextEditorCursorSelection)o;
         return Objects.equals(this.start, that.start) && Objects.equals(this.end, that.end);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.start, this.end);
   }

   public TextEditorCursorSelection clone() {
      return new TextEditorCursorSelection(this);
   }
}
