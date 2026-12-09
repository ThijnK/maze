package nl.uu.tests.maze;

import nl.uu.maze.analysis.JavaAnalyzer;
import nl.uu.maze.execution.DSEController;
import nl.uu.maze.main.cli.MazeCLI;
import nl.uu.tests.maze.CUTs.CUT_FieldUpdates;
import nl.uu.tests.maze.CUTs.CUT_FieldUpdatesRecursive;
import picocli.CommandLine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;

/**
 * For testing the --allow-field-changes-by-reflection option. This allows MAZE
 * to set the fields of CUT by using Reflection. Only those fields that were
 * not set of the chosen construction will be set.
 */
public class FieldsUpdate_Test {
	
	String binClassesDir = "./target/test-classes" ;
	String outputDir = "./tmp" ;	
	Class CUT  = CUT_FieldUpdates.class ;
	Class CUT2 = CUT_FieldUpdatesRecursive.class ;
	
	String sp = " " ;
	
	LoggerInterceptor interceptor ;
	
	@BeforeEach
	void setup() {
		// make the JavaAnalyzer to drop its current instance, to force a fresh one
		// to be created:
		JavaAnalyzer.dropInstance();
		
		// setting logger interceptor:
		Logger logger = (Logger) LoggerFactory.getLogger(DSEController.class);
		this.interceptor = new LoggerInterceptor() ;
		interceptor.start(); 
		logger.addAppender(interceptor);
		logger.setLevel(Level.INFO);	
		
		// remove the output-test-file produced by MAZE:
		TestUtils.removeFile(Path.of(outputDir, CUT.getSimpleName() + "Test.java"));
	}
	
	@Test
	void test_fieldsUpdates_enabled() throws IOException {
		
		String argz =   "--classpath=" + binClassesDir 
				      + sp + "--class-name=" + CUT.getName() 
				      + sp + "--output-path=" + outputDir
				      + sp + "-s=BFS"
				      + sp + "--minimization=true"
				      + sp + "--do-not-close-z3-context=true" 
				      + sp + "--allow-field-changes-by-reflection=true"
				      + sp + "-b=60"				      
				      + sp
				      ;

		int exitCode = new CommandLine(new MazeCLI()).execute(argz.split(" "));
		
		assertTrue(interceptor.anyMatch(msg -> msg.contains("#generated") && msg.contains(": 5"))) ;
	    
	    var outputFile = new TxtFileContent(Path.of(outputDir, CUT.getSimpleName() + "Test.java")) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 0;"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 1;"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 2;"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 3;"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(cut, \"u\", null)"))) ;
	   
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(cut, \"u\", obj2)"))) ;

	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(cut, \"z\", 1)"))) ;
	    
	    assertEquals(3, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(cut, \"z\", 0)"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(carg1, \"a\", 0)"))) ;

	    assertEquals(2, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(carg1, \"a\", -1)"))) ;

    }
	
	@Test
	void test_fieldUpdates_disabled() throws IOException {
		
		String argz =   "--classpath=" + binClassesDir 
				      + sp + "--class-name=" + CUT.getName() 
				      + sp + "--output-path=" + outputDir
				      + sp + "-s=BFS"
				      + sp + "--minimization=true"
				      + sp + "--do-not-close-z3-context=true" 
				      + sp + "-b=60"				      
				      + sp
				      ;

		int exitCode = new CommandLine(new MazeCLI()).execute(argz.split(" "));
		
		assertTrue(interceptor.anyMatch(msg -> msg.contains("#generated") && msg.contains(": 3"))) ;
	    
	    var outputFile = new TxtFileContent(Path.of(outputDir, CUT.getSimpleName() + "Test.java")) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 0;"))) ;
	    
	    assertEquals(0, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 1;"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 2;"))) ;
	    
	    assertEquals(0, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 3;"))) ;
	    
	    assertEquals(0, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(cut"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(carg1, \"a\", 0)"))) ;

	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(carg1, \"a\", -1)"))) ;

    }
	
	@Test
	void test_fieldsUpdates_enabled_on_recursiveField() throws IOException {
		
		String argz =   "--classpath=" + binClassesDir 
				      + sp + "--class-name=" + CUT2.getName() 
				      + sp + "--output-path=" + outputDir
				      + sp + "-s=BFS"
				      + sp + "--minimization=true"
				      + sp + "--do-not-close-z3-context=true" 
				      + sp + "--allow-field-changes-by-reflection=true"
				      + sp + "-b=60"				      
				      + sp
				      ;

		int exitCode = new CommandLine(new MazeCLI()).execute(argz.split(" "));
		
		assertTrue(interceptor.anyMatch(msg -> msg.contains("#generated") && msg.contains(": 4"))) ;
	    
	    var outputFile = new TxtFileContent(Path.of(outputDir, CUT2.getSimpleName() + "Test.java")) ;
	    
	    assertEquals(3, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains("expected = 1;"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(cut, \"next\", null)"))) ;
	   
	    assertEquals(2, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(cut, \"next\", obj1)"))) ;

	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(obj1, \"val\", 1)"))) ;
	    
	    assertEquals(1, outputFile.countMatchingLines(z -> ! Preds.isCommentLine(z) 
	    		&& z.contains(" setField(obj1, \"val\", 2)"))) ;
	    

    }


}
