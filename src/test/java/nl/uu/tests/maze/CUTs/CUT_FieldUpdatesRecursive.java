package nl.uu.tests.maze.CUTs;

/**
 * An example CUT with one field ("next") that are left unset by its constructor,
 * but we have a method whose behavior depends on some specific values of
 * this field. Moreover, the field "next" is recursive.
 * 
 * <p>To test the behavior MAZE will need to be able to do
 * field-updates on the CUT. It will do so via Reflection. This CUT is
 * used to test this feature.
 */
public class CUT_FieldUpdatesRecursive {
	
	public int val ;
	public CUT_FieldUpdatesRecursive next ;

	public CUT_FieldUpdatesRecursive(int x) { 
		if (x < 0)
			throw new IllegalArgumentException("x should be non-negative") ;
		this.val = x+1 ;
	}
	
	public int min() {
		if (next == null) 
			return val ;
		// recursion may not terminate if the structure is circular
		// but for testing MAZE this does not matter as MAZE is
		// depth bounded
		int x = next.min() ;
		if (val < x)
			return val ;
		return x ;
	}

}
