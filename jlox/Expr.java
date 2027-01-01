abstract class Expr {
	abstract <T> T accept(ExprVisitor<T> visitor);

	static class Binary extends Expr {
		final Expr left;
		final Expr right;
		final Token op;

		public Binary(Expr left, Expr right, Token op) {
			this.left = left;
			this.right = right;
			this.op = op;
		}

		<T> T accept(ExprVisitor<T> visitor) {
			return visitor.visitBinary(this);
		}
	}

	static class Literal extends Expr {
		final Object lit;

		public Literal(Object lit) {
			this.lit = lit;
		}

		<T> T accept(ExprVisitor<T> visitor) {
			return visitor.visitLiteral(this);
		}
	}

	static class Assignment extends Expr {
		final Token name;
		final Expr value;

		public Assignment(Token name, Expr value) {
			this.name = name;
			this.value = value;
		}

		<T> T accept(ExprVisitor<T> visitor) {
			return visitor.visitAssignment(this);
		}
	}

	static class Access extends Expr {
		final Token name;

		public Access(Token name) {
			this.name = name;
		}

		<T> T accept(ExprVisitor<T> visitor) {
			return visitor.visitAccess(this);
		}
	}

	static class Grouping extends Expr {
		final Expr expr;

		public Grouping(Expr expr) {
			this.expr = expr;
		}

		<T> T accept(ExprVisitor<T> visitor) {
			return visitor.visitGrouping(this);
		}
	}

	static class Unary extends Expr {
		final Expr expr;
		final Token op;

		public Unary(Expr expr, Token op) {
			this.expr = expr;
			this.op = op;
		}

		<T> T accept(ExprVisitor<T> visitor) {
			return visitor.visitUnary(this);
		}
	}

	interface ExprVisitor<T> {
		T visitBinary(Binary binary);
		T visitLiteral(Literal literal);
		T visitAssignment(Assignment assignment);
		T visitAccess(Access access);
		T visitGrouping(Grouping grouping);
		T visitUnary(Unary unary);
	}
}
