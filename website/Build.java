import java.io.File;
import org.teavm.backend.javascript.JSModuleType;
import org.teavm.diagnostics.Problem;
import org.teavm.tooling.TeaVMTool;
import org.teavm.vm.TeaVMOptimizationLevel;

// Turns the compiled Java classes into public/lostfound.js. Started by build.bat.
public class Build {
    public static void main(String[] args) throws Exception {
        TeaVMTool tool = new TeaVMTool();
        tool.setClassLoader(Build.class.getClassLoader());
        tool.setMainClass("lostfound.WebApp");
        tool.setTargetDirectory(new File("public"));
        tool.setTargetFileName("lostfound.js");
        tool.setJsModuleType(JSModuleType.ES2015);
        tool.setObfuscated(true);
        tool.setOptimizationLevel(TeaVMOptimizationLevel.ADVANCED);
        tool.generate();

        for (Problem problem : tool.getProblemProvider().getProblems()) {
            System.out.println(problem.getSeverity() + ": " + problem.getText() + " "
                    + java.util.Arrays.toString(problem.getParams()) + " in " + problem.getLocation().getMethod());
        }
        if (!tool.getProblemProvider().getSevereProblems().isEmpty()) {
            System.exit(1);
        }
        System.out.println("Made public/lostfound.js");
    }
}
