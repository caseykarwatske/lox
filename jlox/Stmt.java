abstract class Stmt {
	abstract <T> T accept(StmtVisitor<T> visitor);

	static class Print extends Stmt {
		final Expr expr;

		public Print(Expr expr) {
			this.expr = expr;
		}

		<T> T accept(StmtVisitor<T> visitor) {
			return visitor.visitPrint(this);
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

	interface StmtVisitor<T> {
		T visitPrint(Print print);
		T visitExpression(Expression expression);
	}
}
