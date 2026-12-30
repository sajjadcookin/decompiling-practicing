package imgui.extension.texteditor;

import java.util.Objects;

public final class TextEditorCursorPosition implements Cloneable {
   public int line;
   public int column;

   public TextEditorCursorPosition() {
   }

   public TextEditorCursorPosition(int line, int column) {
      this.set(line, column);
   }

   public TextEditorCursorPosition(TextEditorCursorPosition value) {
      this.set(value.line, value.column);
   }

   public TextEditorCursorPosition set(int line, int column) {
      this.line = line;
      this.column = column;
      return this;
   }

   public TextEditorCursorPosition set(TextEditorCursorPosition value) {
      return this.set(value.line, value.column);
   }

   @Override
   public String toString() {
      return "TextEditorCursorPosition{line=" + this.line + ", column=" + this.column + '}';
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         TextEditorCursorPosition that = (TextEditorCursorPosition)o;
         return this.line == that.line && this.column == that.column;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.line, this.column);
   }

   public TextEditorCursorPosition clone() {
      return new TextEditorCursorPosition(this);
   }
}
