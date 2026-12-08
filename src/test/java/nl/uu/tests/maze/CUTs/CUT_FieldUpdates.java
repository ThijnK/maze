package nl.uu.tests.maze.CUTs;

/**
 * An example CUT with some fields that are left unset by its constructor,
 * but we have a method whose behavior depends on some specific values of
 * these fields. To test the behavior MAZE will need to be able to do
 * field-updates on the CUT. It will do so via Reflection. This CUT is
 * used to test this feature.
 */
public class CUT_FieldUpdates {
	
	public static class XX {
		int a ;
		//public String toString() { return "== XX a="+ a ; }
	}
	
	public int x ;
	int y ;
	int z ;
	public String s ;
	XX u ;

	public CUT_FieldUpdates(int y, XX xx) { 
		this.y = y*y ;
		this.x = xx.a + 1;
	}
	
	
	public int foo() {
		if (z>0) return 1 ;
		if (x>0) return 2 ;
		if (u != null) return 3 ;
		return z ;
	}
	
	//public String toString() {
	//	return "== x="  + x + ", y=" + y + ", z=" + z + ", s=" + s + ", u=" + u ;
	//}


}
