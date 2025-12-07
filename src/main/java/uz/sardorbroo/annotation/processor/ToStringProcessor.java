package uz.sardorbroo.annotation.processor;

import com.google.auto.service.AutoService;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.tools.*;
import java.net.URI;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;

@AutoService(Processor.class)
@SupportedSourceVersion(SourceVersion.RELEASE_17)
@SupportedAnnotationTypes("uz.sardorbroo.annotation.ToString")
public class ToStringProcessor extends AbstractProcessor {

//    private ProcessingEnvironment penv;

//    @Override
//    public synchronized void init(ProcessingEnvironment penv) {
//        super.init(processingEnv);
//        this.penv = penv;
//    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment renv) {

        annotations
                .forEach(ann -> {

                    System.out.println("Annotation: " + ann);
                    renv.getElementsAnnotatedWith(ann)
                            .forEach(this::modify);
                });

        return true;
    }

    // find class which has annotated with @ToString annotation

    // check toString() method has override or not

    // generate new toString() method

    // modify existing source code to the class
    private void modify(Element element) {
        System.out.println("Element: " + element);

        var kind = element.getKind();
        if (!Objects.equals(ElementKind.CLASS, kind)) {
            System.err.println("Not supported element kind! Kind: " + kind);
            return;
        }

        System.out.println("Kind: " + kind);

        var name = element.getSimpleName().toString();
        String pac = element.getEnclosingElement().toString();
        pac = pac.replace(".", "/");

        name = "HelloWorld";
        var pathAsString = String.join("/", "target", "classes", pac, name);
        var path = Path.of(pathAsString + ".java");

        System.out.println("Package name: %s\tClass name: %s\tFull path: %s".formatted(pac, name, pathAsString));

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager manager = compiler.getStandardFileManager(null, null, null);

        String sourceCode = generate("A");
        JavaFileObject compilationUnit = new SimpleJavaFileObject(
                URI.create("string:///" + pac + "/A.java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return sourceCode;
            }
        };

        // Create a diagnostic listener to capture compilation errors
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

        // Create a file manager to handle output (e.g., in-memory or to a directory)
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null);
        // If you want to store compiled classes in memory, you'll need a custom file manager.

        // Prepare compilation options (e.g., classpath)
        Iterable<String> options = Arrays.asList("-classpath", System.getProperty("java.class.path"));

        JavaCompiler.CompilationTask task = compiler.getTask(
                null, // Writer for compilation output (can be null for no output)
                fileManager,
                diagnostics,
                options,
                null, // Annotation processors
                Arrays.asList(compilationUnit)
        );

        boolean success = task.call();
        if (success) {
            System.out.println("Compilation successful!");
            // Now you can load and use the compiled class
        } else {
            System.err.println("Compilation failed:");
            for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
                System.err.println(diagnostic);
            }
        }
//        manager.getJavaFileObjects(path)
//                .forEach(jfo -> {
//
//                    System.out.println("Java file object: " + jfo);
//                    var method = generate(name);
//
//                    // target/classes/uz/devops/felms/domain/CollectionRegistry.class
//
//                    try (PrintWriter writer = new PrintWriter(jfo.openWriter())) {
//
//                        writer.println(method);
//
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }
//                });
    }

    private boolean isToStringExists() {
        return false;
    }

    private String generate(String clazz) {
        return """
                public class %s {
                
                    public static void main(String[] args) {
                        System.out.println(str());
                    }
                
                    public static String str() {
                        return "Hello annotation processor!";
                    }
                }
                """
                .formatted(clazz);
    }

    private void replace(String clazz, String method) {

    }
}
