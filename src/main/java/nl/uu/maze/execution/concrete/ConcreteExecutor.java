package nl.uu.maze.execution.concrete;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import nl.uu.maze.execution.ArgMap;
import nl.uu.maze.execution.ArgMap.ObjectInstance;
import nl.uu.maze.execution.ArgMap.ObjectRef;
import nl.uu.maze.execution.EngineConfiguration;
import nl.uu.maze.util.ObjectUtils;
import nl.uu.maze.execution.MethodType;

public class ConcreteExecutor {
    private static final Logger logger = LoggerFactory.getLogger(ConcreteExecutor.class);

    /**
     * Run concrete execution on the given method, using the given constructor to
     * create an instance of the class containing the method if necessary.
     * 
     * @param ctor   The constructor to use to create an instance of the class
     *               containing the method
     * @param method The method to invoke
     * @param argMap {@link ArgMap} containing the arguments to pass to the
     *               constructor and method invocation
     * @return An instance of {@link ExecutionResult} containing the return value
     *         or the exception thrown by the constructor or method
     */
    public ExecutionResult execute(Constructor<?> ctor, Method method, ArgMap argMap) {
        // If not static, create an instance of the class
        Object instance = null;
        if (method == null || !Modifier.isStatic(method.getModifiers())) {
            ExecutionResult result = ObjectInstantiation.createInstance(ctor, argMap);
            // If constructor throws an exception, return it
            if (result.isException() || method == null) {
                return result;
            }
            instance = result.retval();
            if (EngineConfiguration.getInstance().allowCUTfieldschangeByReflection) {
            	System.out.println("### ConcreteExecutor.execute instance=" + instance) ;
                ObjectInstance o = (ObjectInstance) argMap.get("obj0") ;
                for (var field : o.getFields().entrySet()) {
                	try {
                    	Field javafield = ObjectUtils.findField(instance.getClass(), field.getKey());
                    	javafield.setAccessible(true);  
                    	// get the field's value from the argMap; if it is a reference to a heap-object
                    	// in the symbolic heap, convert the heap-object to a Java object
                    	Object fieldValue = field.getValue().getValue() ;
                    	if (fieldValue instanceof ObjectRef) {
                    		fieldValue = argMap.toJava(((ObjectRef) fieldValue).getVar(), javafield.getType()) ;
                    	}
                    	// override the field-value of the previously produced instance-object:
                    	javafield.set(instance,fieldValue);
                    	System.out.println("### setting field " + field.getKey() + " to " + fieldValue) ;
                	}
                	catch(Exception fx) { 
                		logger.error("Failed to override the value of field " + field.getKey() + " of CUT instance.");
                	}
                }
            	System.out.println("### adjusted instance=" + instance) ;

            } 
        }
        return execute(instance, method, argMap);
    }

    /**
     * Run concrete execution on the given method, using the given constructor to
     * create an instance of the class containing the method if necessary.
     * 
     * @param ctor     The constructor to use to create an instance of the class
     * @param method   The method to invoke
     * @param ctorArgs The arguments to pass to the constructor
     * @param args     The arguments to pass to the method
     * @return An instance of {@link ExecutionResult} containing the return value
     *         or the exception thrown by the constructor or method
     */
    public ExecutionResult execute(Constructor<?> ctor, Method method, Object[] ctorArgs, Object[] args) {
        // If not static, create an instance of the class
        Object instance = null;
        if (method == null || !Modifier.isStatic(method.getModifiers())) {
            ExecutionResult result = ObjectInstantiation.createInstance(ctor, ctorArgs);
            // If constructor throws an exception, return it
            if (result.isException() || method == null) {
                return result;
            }
            instance = result.retval();
        }
        return execute(instance, method, args);
    }

    /**
     * Run concrete execution on the given method, using the given instance to
     * invoke the method with the given arguments.
     * 
     * @param instance The instance to invoke the method on
     * @param method   The method to invoke
     * @param argMap   {@link ArgMap} containing the arguments to pass to the method
     * @return An instance of {@link ExecutionResult} containing the return value
     *         or the exception thrown by the constructor or method
     */
    public ExecutionResult execute(Object instance, Method method, ArgMap argMap) {
        try {
            Object[] args = ObjectInstantiation.generateArgs(method.getParameters(), MethodType.METHOD, argMap);
            return execute(instance, method, args);
        } catch (Exception e) {
            logger.warn("Failed to generate args for method {}: {}", method.getName(), e.getMessage());
            e.printStackTrace();
            return new ExecutionResult(null, e, false);
        }
    }

    /**
     * Run concrete execution on the given method, using the given instance to
     * invoke the method with the given arguments.
     * 
     * @param instance The instance to invoke the method on
     * @param method   The method to invoke
     * @param args     The arguments to pass to the method
     * @return An instance of {@link ExecutionResult} containing the return value
     *         or the exception thrown by the constructor or method
     */
    private ExecutionResult execute(Object instance, Method method, Object[] args) {
        try {
            logger.debug("Executing method {} with args: {}", method.getName(), args);
            method.setAccessible(true);
            Object result = method.invoke(instance, args);
            logger.debug("Retval: {}", result == null ? "null" : result.toString());
            return new ExecutionResult(result, null, false);
        } catch (Exception e) {
            if (logger.isWarnEnabled()) {
                String msg = e instanceof InvocationTargetException ? e.getCause().getMessage()
                        : e.getMessage();
                logger.warn("Execution of method {} threw an exception: {}", method.getName(), msg);
            }
            return new ExecutionResult(null, e, false);
        }
    }
}
