abstract class Expr {
	abstract void accept(ExprVisitor visitor);

	static class Literal extends Expr {
		final Object lit;

		public Literal(Object lit) {
			this.lit = lit;
		}

		void accept(ExprVisitor visitor) {
			visitor.visitLiteral(this);
		}
	}

	static class Binary extends Expr {
		final Expr left;
		final Expr right;
		final Token op;

		public Binary(Expr left, Expr right, Token op) {
			this.left = left;
			this.right = right;
			this.op = op;
		}

		void accept(ExprVisitor visitor) {
			visitor.visitBinary(this);
		}
	}

	static class Grouping extends Expr {
		final Expr expr;

		public Grouping(Expr expr) {
			this.expr = expr;
		}

		void accept(ExprVisitor visitor) {
			visitor.visitGrouping(this);
		}
	}

	static class Unary extends Expr {
		final Expr expr;
		final Token op;

		public Unary(Expr expr, Token op) {
			this.expr = expr;
			this.op = op;
		}

		void accept(ExprVisitor visitor) {
			visitor.visitUnary(this);
		}
	}

	interface ExprVisitor<T> {
		T visitLiteral(Literal literal);
		T visitBinary(Binary binary);
		T visitGrouping(Grouping grouping);
		T visitUnary(Unary unary);
	}
}
