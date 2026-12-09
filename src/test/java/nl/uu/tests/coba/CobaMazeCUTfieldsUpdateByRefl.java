package nl.uu.tests.coba;

import nl.uu.maze.main.Application;
import nl.uu.maze.main.cli.MazeCLI;
import picocli.CommandLine;

import java.nio.file.Files;

import org.junit.jupiter.api.Test;

// Just for trying out Maze-application, for convenience, invoked from here
public class CobaMazeCUTfieldsUpdateByRefl {
	
	@Test
	void coba_Maze() {
				
		String[] args_ = { "--help" } ;
		
		String cobabenchPath = "../my_simple_bench" ;
		String CUT = "cobabench.CobaCUTObjectConstruction" ;
		
		String sp = " " ;

		String argz =   "--classpath=" + cobabenchPath + "/target/classes"
				      + sp + "--class-name=" + CUT 
				      + sp + "--output-path=" + cobabenchPath + "/src/test/java/"
				      + sp + "-s=BFS"
				      + sp + "--minimization=true"
				      + sp + "--allow-field-changes-by-reflection=true"
				      + sp + "-b=60"				      
				      //+ sp + "--export-jimple=log"
				      + sp
				      ;

		args_ = argz.split(" ") ;
		
		// Application.main(args_);  --> this call System.exit() which causes Maven test runner to crash
		
		// we'll do this instead, which is what the main() above does:
        int exitCode = new CommandLine(new MazeCLI()).execute(args_);
    }

}
