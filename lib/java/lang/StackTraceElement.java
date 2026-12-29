package java.lang;

import java.util.Objects;

/** The model of java.lang.StackTraceElement: a place in a program, and its text as the specification writes it. */
public final class StackTraceElement implements java.io.Serializable {
    private final String classLoaderName, moduleName, moduleVersion, declaringClass, methodName, fileName;
    private final int lineNumber;

    public StackTraceElement(String declaringClass, String methodName, String fileName, int lineNumber) {
        this(null, null, null, declaringClass, methodName, fileName, lineNumber);
    }

    public StackTraceElement(String classLoaderName, String moduleName, String moduleVersion, String declaringClass, String methodName, String fileName, int lineNumber) {
        this.classLoaderName = classLoaderName;
        this.moduleName = moduleName;
        this.moduleVersion = moduleVersion;
        this.declaringClass = Objects.requireNonNull(declaringClass, "Declaring class is null");
        this.methodName = Objects.requireNonNull(methodName, "Method name is null");
        this.fileName = fileName;
        this.lineNumber = lineNumber;
    }

    public String getFileName() {
        return fileName;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getModuleVersion() {
        return moduleVersion;
    }

    public String getClassLoaderName() {
        return classLoaderName;
    }

    public String getClassName() {
        return declaringClass;
    }

    public String getMethodName() {
        return methodName;
    }

    /** A native method's line is -2. */
    public boolean isNativeMethod() {
        return lineNumber == -2;
    }

    @Override
    public String toString() {
        String loader = classLoaderName == null || classLoaderName.isEmpty() ? "" : classLoaderName + "/";
        String module = moduleName == null || moduleName.isEmpty() ? "" : moduleName + (moduleVersion == null || moduleVersion.isEmpty() ? "" : "@" + moduleVersion);
        // A loader named and no module: two bars.
        String from = loader.isEmpty() && module.isEmpty() ? "" : loader + module + "/";
        String at = isNativeMethod() ? "Native Method" : fileName == null ? "Unknown Source" : lineNumber >= 0 ? fileName + ":" + lineNumber : fileName;
        return from + declaringClass + "." + methodName + "(" + at + ")";
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof StackTraceElement e && lineNumber == e.lineNumber && declaringClass.equals(e.declaringClass) && Objects.equals(classLoaderName, e.classLoaderName) && Objects.equals(moduleName, e.moduleName)
                && Objects.equals(moduleVersion, e.moduleVersion) && methodName.equals(e.methodName) && Objects.equals(fileName, e.fileName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(declaringClass, methodName, fileName, lineNumber);
    }
}
