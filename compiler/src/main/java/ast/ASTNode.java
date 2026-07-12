package ast;

public abstract class ASTNode {
	public abstract void accept(ASTVisitor visitor);
	public int linea;
	public int columna;

	// Default hook for IR visitor; nodes that support IR should override this.
	public String acceptIR(IntermediateVisitor v) { return null; }
}
