package org.reaction.engine.expression;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.*;
import static org.reaction.engine.expression.ExpressionInterpreter.VARIABLE;

public class ExpressionInterpreterTest {

	private ExpressionInterpreter expressionInterpreter;
	
	
	@Before
	public void setUp() {
		expressionInterpreter = new ExpressionInterpreter();
	}
	
	
	@Test
	public void testEvaluate_stringEquals_or_true() throws ReactionExecutionFlowException {
		String value = "kanya2";
		String expression = VARIABLE + ".equals(\"fecske\") || " + VARIABLE + ".equals(\"" + value + "\")";
		
		// call the method to be tested
		boolean result = expressionInterpreter.evaluate(value, expression);
		
		// check & verify
		assertTrue(result);
	}
	
	@Test
	public void testEvaluate_stringEquals_single_true() throws ReactionExecutionFlowException {
		String value = "OK";
		String expression = "$COMMAND_OUTPUT.equals(\"OK\")";
		
		// call the method to be tested
		boolean result = expressionInterpreter.evaluate(value, expression);
		
		// check & verify
		assertTrue(result);
	}
		
}