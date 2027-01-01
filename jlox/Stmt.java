abstract class Stmt {
	abstract <T> T accept(StmtVisitor<T> visitor);

	static class Declaration extends Stmt {
		final Token name;
		final Expr value;

		public Declaration(Token name, Expr value) {
			this.name = name;
			this.value = value;
		}

		<T> T accept(StmtVisitor<T> visitor) {
			return visitor.visitDeclaration(this);
		}
	}

	static class Expression extends Stmt {
		final Expr expr;

		public Expression(Expr expr) {
			this.expr = expr;
		}

		<T> T accept(StmtVisitor<T> visitor) {
			return visitor.visitExpression(this);
		}
	}

	static class Print extends Stmt {
		final Expr expr;

		public Print(Expr expr) {
			this.expr = expr;
		}

		<T> T accept(StmtVisitor<T> visitor) {
			return visitor.visitPrint(this);
		}
	}

	interface StmtVisitor<T> {
		T visitDeclaration(Declaration declaration);
		T visitExpression(Expression expression);
		T visitPrint(Print print);
	}
}
