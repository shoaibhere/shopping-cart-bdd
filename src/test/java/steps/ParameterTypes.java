package steps;

import io.cucumber.java.ParameterType;

/**
 * Custom Cucumber parameter types used across the feature file.
 *   {money} turns "$12.50" into a double.
 *   {code}  captures a discount code token such as SAVE10 or BOGUS.
 */
public class ParameterTypes {

    /** Matches a dollar amount like $5 or $12.50 and returns the numeric value. */
    @ParameterType("\\$(\\d+(?:\\.\\d+)?)")
    public double money(String amount) {
        return Double.parseDouble(amount);
    }

    /** Matches an upper-case alphanumeric discount code such as SAVE20 or NONE. */
    @ParameterType("[A-Z0-9]+")
    public String code(String value) {
        return value;
    }
}
